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

package com.shatteredpixel.shatteredpixeldungeon.fork.challenges;

import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobSpawner;
import com.shatteredpixel.shatteredpixeldungeon.fork.tutorial.Tutorial;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.AlarmTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.BurningTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ChillingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ConfusionTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.CorrosionTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.FlashingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GrippingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.OozeTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.PoisonDartTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.RockfallTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ShockingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.WeakeningTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.WornDartTrap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.GameSettings;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.EnumSet;

/**
 * Challenges beyond Shattered's nine. The ideas come from Too Cruel Pixel Dungeon Trials (juh9870, GPL-3.0), compared
 * with the nine challenges, the oaths and the boss rush we already had: only the ones that differ are here, and the code
 * is our own (Jose, Dec 29 2026: "the ones that differ add them along as additional challenges").
 *
 * They are chosen in the challenge window (button under Shattered's nine), kept like Shattered's for new runs, saved
 * with the run, and each one raises the score by 10% (Shattered's raise it by 25%). They don't count for Shattered's
 * badges for winning with challenges.
 */
public class MoreChallenges {

	public enum Group {
		ENEMIES, COMBAT, ITEMS, FLOORS;
		public String key(){ return "group_" + name().toLowerCase(); }
	}

	public enum Chal {
		//enemies
		HORDE            (Group.ENEMIES),  //twice as many enemies
		COLOSSEUM        (Group.ENEMIES),  //every enemy is a champion
		INVASION         (Group.ENEMIES),  //enemies of floors two deeper
		GREAT_MIGRATION  (Group.ENEMIES),  //enemies of the next region
		MUTAGEN          (Group.ENEMIES),  //rare kinds of enemies half the time
		HYDRA            (Group.ENEMIES),  //a kill brings two more somewhere on the floor
		INSOMNIA         (Group.ENEMIES),  //no enemy is asleep
		IN_YOUR_FACE     (Group.ENEMIES),  //enemies wait beside the stairs you arrive by
		REPOPULATION     (Group.ENEMIES),  //the emptier the floor, the faster it fills again
		//combat
		PREPARED_ENEMIES (Group.COMBAT),   //no surprise attacks
		REVENGE_FURY     (Group.COMBAT),   //enemies that see one of theirs die go berserk
		ROTTEN_LUCK      (Group.COMBAT),   //your weapon rolls twice and keeps the lower
		BLOODBAG         (Group.COMBAT),   //your wounds bleed instead of hurting at once
		ARROWHEAD        (Group.COMBAT),   //each kill: more damage dealt, much more taken
		CARDINAL         (Group.COMBAT),   //enemies are hurt only in a straight line from you
		//items
		UPGRADE_CAP      (Group.ITEMS),    //upgrade scrolls stop at +3
		CURSED_LOOT      (Group.ITEMS),    //the gear on the floors is cursed
		MIMIC_CHESTS     (Group.ITEMS),    //every plain chest is a mimic
		//floors
		DROUGHT          (Group.FLOORS),   //a tenth of the water and grass
		MORE_TRAPS       (Group.FLOORS),   //four times the traps
		REPEATER         (Group.FLOORS),   //traps go off every time
		BODY_TRAPS       (Group.FLOORS),   //the dead leave a trap
		BOMBERMOB        (Group.FLOORS);   //the dead leave a lit bomb

		public final Group group;
		Chal( Group group ){ this.group = group; }
		public String key(){ return name().toLowerCase(); }
	}

	public static final float SCORE_PER_CHALLENGE = 1.1f;
	static final String SETTING = "fork_more_challenges";
	private static final String RUN = "more_challenges";

	//of the run being played
	private static final EnumSet<Chal> active = EnumSet.noneOf(Chal.class);

	// ---- what is chosen for new runs ----

	public static EnumSet<Chal> chosen(){
		return parse(GameSettings.getString(SETTING, ""));
	}

	public static void choose( Chal c, boolean on ){
		EnumSet<Chal> set = chosen();
		if (on) set.add(c); else set.remove(c);
		GameSettings.put(SETTING, join(set));
	}

	public static void clearChosen(){
		GameSettings.put(SETTING, "");
	}

	static EnumSet<Chal> parse( String text ){
		EnumSet<Chal> set = EnumSet.noneOf(Chal.class);
		if (text == null) return set;
		for (String s : text.split(",")){
			for (Chal c : Chal.values()) if (c.name().equals(s.trim())) set.add(c);
		}
		return set;
	}

	static String join( EnumSet<Chal> set ){
		StringBuilder b = new StringBuilder();
		for (Chal c : set){
			if (b.length() > 0) b.append(',');
			b.append(c.name());
		}
		return b.toString();
	}

	// ---- the run ----

	//ForkHooks.runStarted: Shattered takes its challenges from the settings at the same moment
	public static void newRun(){
		active.clear();
		if (Tutorial.in()) return;
		active.addAll(chosen());
	}

	public static void reset(){
		active.clear();
		shifting = false;
	}

	public static void store( Bundle bundle ){
		String[] names = new String[active.size()];
		int i = 0;
		for (Chal c : active) names[i++] = c.name();
		bundle.put(RUN, names);
	}

	public static void restore( Bundle bundle ){
		active.clear();
		shifting = false;
		if (!bundle.contains(RUN)) return;
		for (String s : bundle.getStringArray(RUN)){
			for (Chal c : Chal.values()) if (c.name().equals(s)) active.add(c);
		}
	}

	public static boolean on( Chal c ){
		return active.contains(c);
	}

	public static EnumSet<Chal> active(){
		return EnumSet.copyOf(active.isEmpty() ? EnumSet.noneOf(Chal.class) : active);
	}

	public static int count(){
		return active.size();
	}

	//the in-game challenge button and its number: Shattered's and ours
	public static int totalCount(){
		return Challenges.activeChallenges() + count();
	}

	public static float scoreMulti(){
		return (float)Math.pow(SCORE_PER_CHALLENGE, count());
	}

	public static String names(){
		StringBuilder b = new StringBuilder();
		for (Chal c : active){
			if (b.length() > 0) b.append(", ");
			b.append(c.key());
		}
		return b.toString();
	}

	// ---- enemies ----

	//RegularLevel.mobLimit
	public static int mobLimit( int limit ){
		return on(Chal.HORDE) ? limit * 2 : limit;
	}

	private static boolean shifting = false;

	//MobSpawner.getMobRotation: enemies from deeper down, and rare kinds more often
	public static void rotation( ArrayList<Class<? extends Mob>> rotation, int depth ){
		if (shifting) return;
		int shift = on(Chal.GREAT_MIGRATION) ? 5 : on(Chal.INVASION) ? 2 : 0;
		//never past the last regular floors of the halls, where the rotation of Shattered ends
		int to = Math.min(depth + shift, 24);
		if (shift > 0 && to > depth){
			shifting = true;
			try {
				ArrayList<Class<? extends Mob>> deeper = MobSpawner.getMobRotation(to);
				rotation.clear();
				rotation.addAll(deeper);
			} finally {
				shifting = false;
			}
		}
		if (on(Chal.MUTAGEN)){
			for (int i = 0; i < rotation.size(); i++){
				Class<? extends Mob> alt = MobSpawner.RARE_ALTS.get(rotation.get(i));
				if (alt != null && Random.Int(2) == 0) rotation.set(i, alt);
			}
		}
	}

	//Level.rollForChampion: every enemy that the floor makes, at its start or later (and floorMade for the ones
	//that rooms and our own systems place without rolling)
	public static void mobSpawned( Mob m ){
		if (on(Chal.COLOSSEUM) && m.alignment == Char.Alignment.ENEMY && m.buffs(ChampionEnemy.class).isEmpty() && !isBoss(m)){
			Class<? extends ChampionEnemy> cls;
			switch (Random.Int(6)){
				case 0: default: cls = ChampionEnemy.Blazing.class; break;
				case 1: cls = ChampionEnemy.Projecting.class; break;
				case 2: cls = ChampionEnemy.AntiMagic.class; break;
				case 3: cls = ChampionEnemy.Giant.class; break;
				case 4: cls = ChampionEnemy.Blessed.class; break;
				case 5: cls = ChampionEnemy.Growing.class; break;
			}
			Buff.affect(m, cls);
		}
	}

	//Level.respawnCooldown
	public static float respawnCooldown( Level level, float cooldown ){
		if (!on(Chal.REPOPULATION) || level == null) return cooldown;
		int limit = Math.max(1, level.mobLimit());
		float full = Math.min(1f, level.mobCount() / (float)limit);
		//from the usual wait with a full floor to at once with a tenth of it or less
		float f = Math.max(0f, (full - 0.1f) / 0.9f);
		return Math.max(1f, cooldown * f);
	}

	static boolean isBoss( Char ch ){
		return ch.properties().contains(Char.Property.BOSS)
				|| ch.properties().contains(Char.Property.MINIBOSS)
				|| ch.properties().contains(Char.Property.BOSS_MINION);
	}

	private static boolean regular( Level level ){
		return level instanceof RegularLevel && !Dungeon.bossLevel();
	}

	//Dungeon.newLevel, once the floor is made (Dungeon.level is still the floor before it)
	public static void floorMade( Level level ){
		if (active.isEmpty() || !regular(level)) return;

		if (on(Chal.COLOSSEUM)){
			for (Mob m : level.mobs) mobSpawned(m);
		}

		if (on(Chal.INSOMNIA)){
			for (Mob m : level.mobs){
				if (m.alignment == Char.Alignment.ENEMY && m.state == m.SLEEPING) m.state = m.WANDERING;
			}
		}

		if (on(Chal.CURSED_LOOT) || on(Chal.MIMIC_CHESTS)){
			for (Heap heap : level.heaps.valueList()){
				if (heap.type == Heap.Type.FOR_SALE) continue;
				if (on(Chal.CURSED_LOOT)) for (Item item : heap.items) curse(item);
				if (on(Chal.MIMIC_CHESTS) && heap.type == Heap.Type.CHEST && level.findMob(heap.pos) == null){
					Mimic m = Mimic.spawnAt(heap.pos, heap.items.toArray(new Item[0]));
					level.heaps.remove(heap.pos);
					level.mobs.add(m);
				}
			}
		}

		if (on(Chal.IN_YOUR_FACE)){
			int entrance = level.entrance();
			if (entrance >= 0){
				int n = Random.IntRange(1, 3);
				ArrayList<Integer> cells = new ArrayList<>();
				for (int o : PathFinder.NEIGHBOURS8){
					int c = entrance + o;
					if (c >= 0 && c < level.length() && level.passable[c] && !level.pit[c]
							&& level.findMob(c) == null && level.heaps.get(c) == null) cells.add(c);
				}
				Random.shuffle(cells);
				for (int i = 0; i < n && i < cells.size(); i++){
					Mob m = level.createMob();
					if (m == null) break;
					m.pos = cells.get(i);
					m.state = m.WANDERING;
					level.mobs.add(m);
				}
			}
		}
	}

	static void curse( Item item ){
		if (item == null || item.unique) return;
		if (item instanceof Weapon){
			Weapon w = (Weapon)item;
			if (!w.hasCurseEnchant()) w.enchant(Weapon.Enchantment.randomCurse());
			w.cursed = true;
		} else if (item instanceof Armor){
			Armor a = (Armor)item;
			if (!a.hasCurseGlyph()) a.inscribe(Armor.Glyph.randomCurse());
			a.cursed = true;
		} else if (item instanceof Ring || item instanceof Wand || item instanceof Artifact){
			item.cursed = true;
		}
	}

	//Mob.die
	public static void mobDied( Mob mob, Object cause ){
		if (active.isEmpty() || mob.alignment != Char.Alignment.ENEMY || isBoss(mob)) return;
		Level level = Dungeon.level;
		if (level == null || !regular(level)) return;

		if (on(Chal.REVENGE_FURY)){
			for (Mob m : level.mobs.toArray(new Mob[0])){
				if (m != mob && m.isAlive() && m.alignment == Char.Alignment.ENEMY
						&& m.fieldOfView != null && m.fieldOfView.length == level.length() && m.fieldOfView[mob.pos]){
					Buff.prolong(m, RevengeFury.class, RevengeFury.DURATION);
				}
			}
		}

		if (on(Chal.ARROWHEAD) && Dungeon.hero != null && (cause == Dungeon.hero || cause instanceof Item)){
			Buff.affect(Dungeon.hero, Arrowhead.class).gain();
		}

		int cell = mob.pos;
		//the bomb first: a heap dropped on a trap would be moved off it
		if (on(Chal.BOMBERMOB) && !level.pit[cell] && level.passable[cell]){
			Bomb bomb = new Bomb();
			Heap h = level.drop(bomb, cell);
			if (h.sprite != null) h.sprite.drop();
			Actor.addDelayed(bomb.fuse = new Bomb.Fuse().ignite(bomb), 2);
		}

		if (on(Chal.BODY_TRAPS) && level.traps.get(cell) == null && plainFloor(level, cell)){
			Trap trap = Reflection.newInstance(bodyTrap());
			Level.set(cell, Terrain.TRAP, level);
			level.setTrap(trap.reveal(), cell);
			GameScene.updateMap(cell);
		}

		//last, as the floor may now be full
		if (on(Chal.HYDRA) && level.mobCount() < 3 * level.mobLimit()){
			level.spawnMob(4);
			level.spawnMob(4);
		}
	}

	private static boolean plainFloor( Level level, int cell ){
		int t = level.map[cell];
		return t == Terrain.EMPTY || t == Terrain.EMPTY_DECO || t == Terrain.GRASS || t == Terrain.EMBERS
				|| t == Terrain.EMPTY_SP;
	}

	private static Class<? extends Trap> bodyTrap(){
		int region = Math.min(4, (Dungeon.scalingDepth() - 1) / 5);
		ArrayList<Class<? extends Trap>> traps = new ArrayList<>();
		traps.add(WornDartTrap.class);
		traps.add(AlarmTrap.class);
		traps.add(OozeTrap.class);
		if (region >= 1){ traps.add(PoisonDartTrap.class); traps.add(ShockingTrap.class); traps.add(BurningTrap.class); traps.add(ChillingTrap.class); }
		if (region >= 2){ traps.add(ConfusionTrap.class); traps.add(GrippingTrap.class); traps.add(FlashingTrap.class); }
		if (region >= 3){ traps.add(CorrosionTrap.class); traps.add(WeakeningTrap.class); traps.add(RockfallTrap.class); }
		return Random.element(traps);
	}

	// ---- combat ----

	//Mob.surprisedBy
	public static boolean surpriseAllowed(){
		return !on(Chal.PREPARED_ENEMIES);
	}

	//Hero.damageRoll, right after the weapon's roll
	public static int weaponRolled( Hero hero, KindOfWeapon wep, int dmg ){
		if (!on(Chal.ROTTEN_LUCK) || wep == null) return dmg;
		return Math.min(dmg, wep.damageRoll(hero));
	}

	//Char.attackProc's damage: what an attacker deals
	public static float attackDamage( Char attacker, float dmg ){
		if (active.isEmpty()) return dmg;
		if (attacker.buff(RevengeFury.class) != null) dmg *= 2f;
		if (attacker instanceof Hero){
			Arrowhead a = attacker.buff(Arrowhead.class);
			if (a != null) dmg *= 1f + 0.1f * a.stacks;
		}
		return dmg;
	}

	//Char.damage: what a creature takes (the hero's own is in heroDamaged)
	public static int charDamaged( Char ch, int dmg ){
		if (active.isEmpty() || ch instanceof Hero || dmg <= 0) return dmg;
		if (ch.buff(RevengeFury.class) != null) dmg = Math.round(dmg * 1.2f);
		if (on(Chal.CARDINAL) && ch instanceof Mob && ch.alignment == Char.Alignment.ENEMY && Dungeon.hero != null
				&& Dungeon.level != null && !inLine(Dungeon.hero.pos, ch.pos)){
			return 0;
		}
		return dmg;
	}

	public static boolean inLine( int from, int to ){
		Level level = Dungeon.level;
		int w = level.width();
		return from % w == to % w || from / w == to / w;
	}

	//Hero.damage
	public static int heroDamaged( Hero hero, int dmg, Object src ){
		if (active.isEmpty() || dmg <= 0) return dmg;
		Arrowhead a = hero.buff(Arrowhead.class);
		if (a != null) dmg = Math.round(dmg * (1f + 0.3f * a.stacks));
		if (on(Chal.BLOODBAG) && !(src instanceof Bleeding)){
			Bleeding b = Buff.affect(hero, Bleeding.class);
			b.set(b.level() + dmg / 2f);
			return 0;
		}
		return dmg;
	}

	// ---- items ----

	//ScrollOfUpgrade and MagicalInfusion: what can be upgraded
	public static boolean canUpgrade( Item item ){
		return !on(Chal.UPGRADE_CAP) || item.level() < 3;
	}

	// ---- floors ----

	//RegularPainter.setWater and setGrass
	public static float fill( float fill ){
		return on(Chal.DROUGHT) ? fill * 0.1f : fill;
	}

	//RegularLevel.nTraps
	public static int traps( int n ){
		return on(Chal.MORE_TRAPS) ? n * 4 : n;
	}

	//Trap.trigger
	public static boolean trapsRepeat(){
		return on(Chal.REPEATER);
	}

	// ---- buffs ----

	public static class RevengeFury extends FlavourBuff {
		public static final float DURATION = 10f;
		{ type = buffType.NEGATIVE; announced = true; }

		@Override
		public int icon(){ return BuffIndicator.FURY; }

		@Override
		public void tintIcon( Image icon ){ icon.hardlight(1f, 0.2f, 0.2f); }

		@Override
		public float iconFadePercent(){ return Math.max(0, (DURATION - visualcooldown()) / DURATION); }

		@Override
		public String desc(){ return Messages.get(this, "desc", dispTurns()); }
	}

	public static class Arrowhead extends Buff {
		{ type = buffType.NEUTRAL; }

		public int stacks = 0;
		private float idle = 0;
		static final float DECAY = 20f;

		void gain(){
			stacks++;
			idle = 0;
		}

		@Override
		public boolean act(){
			boolean fighting = false;
			if (Dungeon.level != null){
				for (Mob m : Dungeon.level.mobs){
					if (m.alignment == Char.Alignment.ENEMY && Dungeon.level.heroFOV[m.pos]){ fighting = true; break; }
				}
			}
			if (fighting) idle = 0;
			else if ((idle += TICK) >= DECAY){
				idle = 0;
				if (--stacks <= 0){ detach(); return true; }
			}
			spend(TICK);
			return true;
		}

		@Override
		public int icon(){ return BuffIndicator.WEAPON; }

		@Override
		public void tintIcon( Image icon ){ icon.hardlight(0.9f, 0.3f, 1f); }

		@Override
		public String iconTextDisplay(){ return Integer.toString(stacks); }

		@Override
		public String desc(){ return Messages.get(this, "desc", stacks, 10 * stacks, 30 * stacks); }

		private static final String STACKS = "stacks";
		private static final String IDLE = "idle";

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put(STACKS, stacks);
			bundle.put(IDLE, idle);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			stacks = bundle.getInt(STACKS);
			idle = bundle.getFloat(IDLE);
		}
	}
}
