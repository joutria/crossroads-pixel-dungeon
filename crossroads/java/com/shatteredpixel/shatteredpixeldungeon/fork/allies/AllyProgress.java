/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * Pixel dungeon fork additions
 * Copyright (C) 2026 fork contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.fork.allies;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.fork.ui.Locks;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corruption;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.BoneMinion;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.Sockets;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collection;

/**
 * Allies that grow: they earn experience from fights (more for the kills they land), level up
 * to 10 (hitting harder and taking less), feed themselves from level 3 (slow healing on their own),
 * and carry items for you from level 5. They also wear their own gear (collar, barding and charm),
 * which can only drop from enemies while you have an ally with you on the floor.
 *
 * Hooks: Char.attack (damageMulti), Char.damage (incomingDamage), ForkHooks.mobDied.
 */
public class AllyProgress {

	public static final int MAX_LEVEL = 10;
	public static final int FORAGE_LEVEL = 3;
	public static final int PACK_LEVEL = 5;
	public static final float GEAR_CHANCE = 0.03f;
	//AllyData.cooldowns: one per skill, then the tree's Last Stand
	public static final int LAST_STAND_CD = AllySkills.Skill.values().length;

	public static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.ALLY_PROGRESS);
	}

	public static AllyData data( Mob m ){
		AllyData d = m.buff(AllyData.class);
		return d != null ? d : Buff.affect(m, AllyData.class);
	}

	public static int xpToNext( int lvl ){
		return 5 + 5 * lvl;
	}

	public static int packSize( int lvl ){
		return lvl >= 8 ? 6 : (lvl >= PACK_LEVEL ? 4 : 0);
	}

	// ---- hooks ----

	public static float damageMulti( Char ch ){
		if (ch.alignment != Char.Alignment.ALLY || !(ch instanceof Mob) || !on()) return 1f;
		AllyData d = ch.buff(AllyData.class);
		if (d == null) return 1f;
		float m = 1f + 0.06f * (d.lvl - 1);
		if (d.collar != null) m *= 1.15f + 0.05f * d.collar.buffedLvl();
		return m * AllyTree.damageMulti(ch);
	}

	//Char.attackProc
	public static int attackProc( Char ch, Char enemy, int damage ){
		if (ch.alignment != Char.Alignment.ALLY || !(ch instanceof Mob) || !on() || !Gem.on()) return damage;
		AllyData d = ch.buff(AllyData.class);
		if (d == null || d.collar == null || d.collar.gem == null) return damage;
		return Sockets.proc(ch, enemy, damage, d.collar.gem, d.collar.grade, false);
	}

	public static int incomingDamage( Char ch, int dmg, Object src ){
		if (dmg <= 0 || ch.alignment != Char.Alignment.ALLY || !(ch instanceof Mob) || !on()) return dmg;
		AllyData d = ch.buff(AllyData.class);
		if (d == null) return dmg;
		float taken = dmg * (1f - 0.03f * (d.lvl - 1));
		if (d.barding != null && src instanceof Char){
			taken -= Random.NormalIntRange(0, 2 + 2 * d.barding.buffedLvl());
		}
		return AllyTree.incomingDamage(ch, Math.max(dmg > 0 ? 1 : 0, Math.round(taken)), src);
	}

	//Mob.destroy: an ally that dies or vanishes gives you back what it wore and carried
	public static void gone( Mob mob ){
		AllyData d = mob.buff(AllyData.class);
		if (d != null) AllySenses.handBack(mob, d.dropAll());
	}

	public static void mobDied( Mob mob, Object cause ){
		if (!on() || Dungeon.level == null) return;

		if (mob.alignment != Char.Alignment.ENEMY) return;
		ArrayList<Mob> allies = AllyOrders.allies();
		if (allies.isEmpty()) return;

		//experience: the killer gets double, every ally that saw the fight gets a share
		int xp = Math.max(1, mob.EXP);
		for (Mob a : allies){
			boolean killer = cause == a;
			boolean near = Dungeon.level.distance(a.pos, mob.pos) <= 6;
			if (!killer && !near) continue;
			data(a).gainXp(a, killer ? 2 * xp : xp);
		}

		//ally gear, at most one piece per floor, only while you have an ally here
		if (cause == Chasm.class) return;
		String key = "allygear_" + Dungeon.depth + "_" + Dungeon.branch;
		if (ForkQuests.get(key) > 0 || Random.Float() >= GEAR_CHANCE) return;
		ForkQuests.set(key, 1);
		AllyGear g = Random.oneOf(new Collar(), new Barding(), new BondCharm());
		if (Dungeon.depth >= 10 && Random.Int(2) == 0) g.upgrade();
		if (Dungeon.depth >= 20 && Random.Int(2) == 0) g.upgrade();
		drop(g, mob.pos);
	}

	private static void drop( Item it, int pos ){
		Heap h = Dungeon.level.drop(it, pos);
		if (h != null && h.sprite != null) h.sprite.drop();
	}

	/** Level, experience, gear and the pack of one ally. */
	public static class AllyData extends Buff {

		public int lvl = 1;
		public int xp = 0;
		public Collar collar;
		public Barding barding;
		public BondCharm charm;
		public ArrayList<Item> pack = new ArrayList<>();
		private int regenTick = 0;
		//skill tree: learned nodes ("branch:tier"), whether it uses its skills on its own, cooldowns
		public ArrayList<String> learned = new ArrayList<>();
		public boolean autoSkills = true;
		public int[] cooldowns = new int[LAST_STAND_CD + 1];
		//top level, roaming: loot it picked up and is bringing back to you
		public ArrayList<Item> loot = new ArrayList<>();

		public void gainXp( Mob m, int amount ){
			if (lvl >= MAX_LEVEL) return;
			xp += amount;
			while (lvl < MAX_LEVEL && xp >= xpToNext(lvl)){
				xp -= xpToNext(lvl);
				lvl++;
				if (m.sprite != null && m.sprite.visible){
					m.sprite.showStatus(CharSprite.POSITIVE, Messages.get(AllyProgress.class, "level_up", lvl));
					m.sprite.emitter().burst(Speck.factory(Speck.UP), 4);
				}
				if (lvl == FORAGE_LEVEL) GLog.p(Messages.get(AllyProgress.class, "forages", m.name()));
				if (lvl == AllySenses.VISION_LEVEL) GLog.p(Messages.get(AllySenses.class, "learned_vision", m.name()));
				if (lvl == MAX_LEVEL) GLog.p(Messages.get(AllySenses.class, "learned_loot", m.name()));
				if (lvl == PACK_LEVEL) GLog.p(Messages.get(AllyProgress.class, "carries", m.name()));
				if (lvl == PetFlight.FLEE_LEVEL && m instanceof com.shatteredpixel.shatteredpixeldungeon.fork.fate.Pet)
					GLog.p(Messages.get(PetFlight.class, "learned", m.name()));
			}
			if (lvl >= MAX_LEVEL) xp = 0;
		}

		@Override
		public boolean act() {
			if (on() && target.isAlive() && target.HP < target.HT && target instanceof Mob
					&& target.buff(Corruption.class) == null
					&& !(target instanceof BoneMinion && ((BoneMinion) target).kind() != BoneMinion.ETERNAL)){
				Mob m = (Mob) target;
				//foraging from level 3: slow healing away from fights; the bond charm heals faster, always
				int every = Integer.MAX_VALUE;
				if (lvl >= FORAGE_LEVEL && m.state != m.HUNTING) every = 10;
				if (AllyTree.perk(m, AllyTree.Perk.FORAGER) > 0 && m.state != m.HUNTING) every = 5;
				if (charm != null) every = Math.min(every, Math.max(2, 7 - charm.buffedLvl()));
				if (every != Integer.MAX_VALUE && ++regenTick >= every){
					regenTick = 0;
					target.HP = Math.min(target.HT, target.HP + 1);
				}
			}
			for (int i = 0; i < cooldowns.length; i++) if (cooldowns[i] > 0) cooldowns[i]--;
			if (target instanceof Mob && target.alignment == Char.Alignment.ALLY){
				AllyTree.auto((Mob) target, this);
				AllySenses.act((Mob) target, this);
			}
			spend(TICK);
			return true;
		}

		//what it carries, but not what it wears
		public ArrayList<Item> unload(){
			ArrayList<Item> all = new ArrayList<>(pack);
			all.addAll(loot);
			pack.clear();
			loot.clear();
			return all;
		}

		public ArrayList<Item> dropAll(){
			ArrayList<Item> all = unload();
			if (collar != null) all.add(collar);
			if (barding != null) all.add(barding);
			if (charm != null) all.add(charm);
			collar = null; barding = null; charm = null;
			return all;
		}

		public AllyGear slot( int i ){
			return i == 0 ? collar : (i == 1 ? barding : charm);
		}

		public void slot( int i, AllyGear g ){
			if (i == 0) collar = (Collar) g;
			else if (i == 1) barding = (Barding) g;
			else charm = (BondCharm) g;
		}

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle(bundle);
			bundle.put("lvl", lvl);
			bundle.put("xp", xp);
			if (collar != null) bundle.put("collar", collar);
			if (barding != null) bundle.put("barding", barding);
			if (charm != null) bundle.put("charm", charm);
			bundle.put("pack", pack);
			bundle.put("learned", learned.toArray(new String[0]));
			bundle.put("auto_skills", autoSkills);
			bundle.put("cooldowns", cooldowns);
			bundle.put("loot", loot);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle(bundle);
			lvl = Math.max(1, bundle.getInt("lvl"));
			xp = bundle.getInt("xp");
			if (bundle.contains("collar")) collar = (Collar) bundle.get("collar");
			if (bundle.contains("barding")) barding = (Barding) bundle.get("barding");
			if (bundle.contains("charm")) charm = (BondCharm) bundle.get("charm");
			pack.clear();
			if (bundle.contains("pack")){
				for (Bundlable b : bundle.getCollection("pack")) if (b instanceof Item) pack.add((Item) b);
			}
			//older saves have no tree yet: the roots are free and the points wait to be spent
			learned.clear();
			if (bundle.contains("learned")) java.util.Collections.addAll(learned, bundle.getStringArray("learned"));
			autoSkills = !bundle.contains("auto_skills") || bundle.getBoolean("auto_skills");
			loot.clear();
			if (bundle.contains("loot")){
				for (Bundlable b : bundle.getCollection("loot")) if (b instanceof Item) loot.add((Item) b);
			}
			if (bundle.contains("cooldowns")){
				int[] cd = bundle.getIntArray("cooldowns");
				System.arraycopy(cd, 0, cooldowns, 0, Math.min(cd.length, cooldowns.length));
			}
		}
	}

	// ---- gear ----

	public static abstract class AllyGear extends Item {

		public static final String AC_PUT_ON = "PUT_ON";

		{
			levelKnown = true;
			cursedKnown = true;
			defaultAction = AC_PUT_ON;
		}

		@Override
		public ArrayList<String> actions( Hero hero ) {
			ArrayList<String> actions = super.actions(hero);
			actions.add(0, AC_PUT_ON);
			return actions;
		}

		@Override
		public String actionName( String action, Hero hero ) {
			if (action.equals(AC_PUT_ON)) return Messages.get(AllyProgress.class, "ac_put_on");
			return super.actionName(action, hero);
		}

		@Override
		public void execute( Hero hero, String action ) {
			super.execute(hero, action);
			if (!action.equals(AC_PUT_ON)) return;
			ArrayList<Mob> allies = AllyOrders.allies();
			if (allies.isEmpty()){
				GLog.w(Messages.get(AllyProgress.class, "no_ally_here"));
			} else if (allies.size() == 1){
				putOn(hero, allies.get(0));
			} else {
				//more than one ally: you pick who wears it
				final Hero h = hero;
				GameScene.selectCell(new com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector.Listener() {
					@Override
					public void onSelect( Integer cell ) {
						if (cell == null) return;
						com.shatteredpixel.shatteredpixeldungeon.actors.Char ch = com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar(cell);
						if (AllyOrders.commandable(ch)){
							if (h.belongings.backpack.contains(AllyGear.this)) putOn(h, (Mob) ch);
						} else {
							GLog.w(Messages.get(AllyProgress.class, "not_an_ally"));
						}
					}
					@Override
					public String prompt() {
						return Messages.get(AllyProgress.class, "which_ally");
					}
				});
			}
		}

		//puts this on the ally; whatever it wore in that slot comes back to your bag
		public void putOn( Hero hero, Mob ally ){
			equip(hero, ally, this);
			hero.sprite.operate(ally.pos);
			hero.spendAndNext(1f);
		}

		public abstract int slot();

		@Override
		public boolean isUpgradable() {
			return true;
		}

		@Override
		public boolean isIdentified() {
			return true;
		}

		@Override
		public int value() {
			return 30 * (level() + 1);
		}

		@Override
		public String info() {
			return super.info() + "\n\n" + Messages.get(AllyProgress.class, "gear_how");
		}
	}

	//moves gear from your bag onto the ally; what it wore in that slot comes back to you
	public static void equip( Hero hero, Mob ally, AllyGear g ){
		AllyData d = data(ally);
		AllyGear worn = d.slot(g.slot());
		g.detach(hero.belongings.backpack);
		d.slot(g.slot(), g);
		if (worn != null){
			if (!worn.collect()) drop(worn, hero.pos);
			GLog.i(Messages.get(AllyProgress.class, "took_off", worn.name()));
		}
		GLog.i(Messages.get(AllyProgress.class, "put_on", g.name(), ally.name()));
	}

	//takes the gear in that slot back into your bag, if there is room
	public static boolean takeOff( Hero hero, Mob ally, int slot ){
		AllyData d = data(ally);
		AllyGear worn = d.slot(slot);
		if (worn == null || !toBag(hero, worn)) return false;
		d.slot(slot, null);
		GLog.i(Messages.get(AllyProgress.class, "took_off", worn.name()));
		return true;
	}

	private static boolean toBag( Hero hero, Item it ){
		if (it.collect(hero.belongings.backpack)) return true;
		GLog.w(Messages.get(AllyProgress.class, "bag_full"));
		return false;
	}

	// ---- pack ----

	//an equal stack it already carries, which more of the same can join without taking up room
	private static Item stackFor( AllyData d, Item it ){
		if (it.stackable) for (Item p : d.pack) if (p.isSimilar(it)) return p;
		return null;
	}

	//ally gear is put on; anything else goes in the pack, if there is one with room
	public static boolean canGive( Hero hero, Mob ally, Item it ){
		if (it == null || it.isEquipped(hero) || it instanceof CommandWhistle
				|| it instanceof com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag) return false;
		if (it instanceof AllyGear) return true;
		AllyData d = data(ally);
		int size = packSize(d.lvl);
		return size > 0 && (d.pack.size() < size || stackFor(d, it) != null);
	}

	//why canGive says no, for an item that is there
	public static String whyNotGive( Hero hero, Mob ally, Item it ){
		if (it == null || canGive(hero, ally, it)) return null;
		if (it.isEquipped(hero)) return Messages.get(Locks.class, "ally_equipped");
		if (it instanceof CommandWhistle || it instanceof com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag)
			return Messages.get(Locks.class, "ally_keep");
		AllyData d = data(ally);
		if (packSize(d.lvl) <= 0) return Messages.get(WndAllyInventory.class, "pack_locked", PACK_LEVEL);
		return Messages.get(Locks.class, "ally_full");
	}

	public static boolean give( Hero hero, Mob ally, Item it ){
		if (!canGive(hero, ally, it) || !hero.belongings.backpack.contains(it)) return false;
		if (it instanceof AllyGear){
			equip(hero, ally, (AllyGear) it);
			return true;
		}
		AllyData d = data(ally);
		Item stack = stackFor(d, it);
		Item given = it.detachAll(hero.belongings.backpack);
		if (stack != null) stack.merge(given);
		else d.pack.add(given);
		return true;
	}

	//it stays with the ally if your bag is full
	public static boolean takeBack( Hero hero, Mob ally, Item it ){
		AllyData d = data(ally);
		if (!d.pack.contains(it) || !toBag(hero, it)) return false;
		d.pack.remove(it);
		return true;
	}

	public static class Collar extends AllyGear {
		{ image = ForkItemSprites.FORK_ALLY_COLLAR; }
		@Override public int slot(){ return 0; }
		//a gem set in the alchemy pot gives its effect to the ally's hits
		private Gem.Kind gem = null;
		private int grade = 0;

		public void setGem( Gem.Kind kind, int g ){
			gem = kind;
			grade = g;
		}

		public Gem.Kind gem(){
			return gem;
		}

		@Override
		public String name() {
			return gem == null ? super.name() : Messages.get(this, "name_gem", Gem.name(gem, grade));
		}

		@Override
		public ItemSprite.Glowing glowing() {
			return gem == null ? super.glowing() : new ItemSprite.Glowing(Sockets.color(gem) & 0xFFFFFF, 1.5f);
		}

		@Override
		public String desc() {
			String s = Messages.get(this, "desc", 15 + 5 * buffedLvl());
			if (gem == null) return s;
			return s + "\n\n" + (gem == Gem.Kind.AMETHYST
					? Messages.get(this, "gem_heals", Sockets.procChance(grade), 10 * grade)
					: Messages.capitalize(Sockets.effectText(false, gem, grade, false)));
		}

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle(bundle);
			if (gem != null){
				bundle.put("gem", gem);
				bundle.put("gem_grade", grade);
			}
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle(bundle);
			if (bundle.contains("gem")) setGem(bundle.getEnum("gem", Gem.Kind.class), Math.max(1, bundle.getInt("gem_grade")));
		}
	}

	public static class Barding extends AllyGear {
		{ image = ForkItemSprites.FORK_ALLY_BARDING; }
		@Override public int slot(){ return 1; }
		@Override public String desc() { return Messages.get(this, "desc", 2 + 2 * buffedLvl()); }
	}

	public static class BondCharm extends AllyGear {
		{ image = ForkItemSprites.FORK_ALLY_CHARM; }
		@Override public int slot(){ return 2; }
		@Override public String desc() { return Messages.get(this, "desc", Math.max(2, 7 - buffedLvl())); }
	}

	//what this ally can do at its level, and what comes next
	public static String perks( Mob m ){
		AllyData d = data(m);
		String s = "";
		if (d.lvl >= FORAGE_LEVEL) s += Messages.get(AllyProgress.class, "perk_forage") + "\n";
		s += packSize(d.lvl) > 0 ? Messages.get(AllyProgress.class, "perk_pack", packSize(d.lvl))
				: Messages.get(AllyProgress.class, "perk_pack_locked", PACK_LEVEL);
		if (m instanceof com.shatteredpixel.shatteredpixeldungeon.fork.fate.Pet){
			s += "\n" + (d.lvl >= PetFlight.FLEE_LEVEL ? Messages.get(PetFlight.class, "perk")
					: Messages.get(PetFlight.class, "perk_locked", PetFlight.FLEE_LEVEL));
		}
		s += "\n" + (d.lvl >= AllySenses.VISION_LEVEL ? Messages.get(AllySenses.class, "perk_vision")
				: Messages.get(AllySenses.class, "perk_vision_locked", AllySenses.VISION_LEVEL));
		s += "\n" + (d.lvl >= MAX_LEVEL ? Messages.get(AllySenses.class, "perk_loot")
				: Messages.get(AllySenses.class, "perk_loot_locked", MAX_LEVEL));
		return s;
	}
}
