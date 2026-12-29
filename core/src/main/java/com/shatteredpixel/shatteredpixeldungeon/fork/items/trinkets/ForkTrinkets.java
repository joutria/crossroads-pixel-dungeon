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

package com.shatteredpixel.shatteredpixeldungeon.fork.items.trinkets;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.fork.story.AmuletVoice;
import com.shatteredpixel.shatteredpixeldungeon.fork.hero.Pressure;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TalismanOfForesight;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.relics.IlsaCompass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.spells.XRay;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfWealth;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Trinkets from ARranged Pixel Dungeon and props from Magic Ling Pixel Dungeon, turned into SPD trinkets
 * (four levels, raised with alchemical energy). Every effect is read through the static hooks at the bottom.
 */
public class ForkTrinkets {

	public static final Class<?>[] ALL = {
			MagicalCompass.class, CrystalBall.class, BrokenGlass.class, SuspiciousKey.class, PinkGem.class, GemNecklace.class, Grindstone.class,
			LuckyGlove.class, KillerEye.class, NewStem.class, Monocular.class, SharedSorrow.class, FateDie.class, FineRecipe.class, StabbingSword.class };

	public static abstract class ForkTrinket extends Trinket {
		int energy = 6, energyStep = 2;

		//what it does at a level, in the order of its text; level -1 is not having it
		protected abstract float[] effect( int lvl );

		@Override
		protected int upgradeEnergyCost(){
			return energy + energyStep * level();
		}

		@Override
		public String statsDesc(){
			return Messages.get(this, "stats_desc", numbers());
		}

		//the numbers of its text
		public Object[] numbers(){
			float[] e = effect(buffedLvl());
			Object[] args = new Object[e.length];
			for (int i = 0; i < e.length; i++) args[i] = Messages.decimalFormat("#.#", e[i]);
			return args;
		}
	}

	//asked many times a turn: no reflection, no lookups beyond the backpack's own
	private static int level( Class<? extends Trinket> cls ){
		if (Dungeon.hero == null || Dungeon.hero.belongings == null || !ForkSettings.on(ForkSettings.Feature.MOD_TRINKETS)) return -1;
		Trinket t = TrinketSkill.working(cls);
		return t == null ? -1 : t.buffedLvl();
	}

	//the trinket forge took its drawback away; only asked once it is known that the hero has it
	private static boolean reforged( Class<? extends Trinket> cls ){
		return TrinketSkill.working(cls).reforged;
	}

	private static boolean roll( float percent ){
		return percent > 0 && Random.Float(100) < percent;
	}

	//------------------------------------------------------------------
	// from ARranged

	public static class MagicalCompass extends ForkTrinket {
		{ image = ForkItemSprites.FORK_COMPASS; energy = 4; }
		static float chance( int lvl ){ return 25 + 25 * lvl; }
		@Override protected float[] effect( int lvl ){ return new float[]{ chance(lvl) }; }
	}

	public static class CrystalBall extends ForkTrinket {
		{ image = ForkItemSprites.FORK_CRYSTAL_BALL; energy = 8; energyStep = 3; }
		static float items( int lvl ){ return 15 + 15 * lvl; }
		static float floor( int lvl ){ return 3 + 3 * lvl; }
		@Override protected float[] effect( int lvl ){ return new float[]{ items(lvl), floor(lvl) }; }
		@Override
		public String statsDesc(){
			boolean on = Dungeon.hero != null && Dungeon.hero.belongings != null && glimpses(Dungeon.hero);
			return super.statsDesc() + "\n\n" + Messages.get(CrystalBall.class, on ? "glimpse_on" : "glimpse_hint", GLIMPSE_RADIUS);
		}
	}

	public static class BrokenGlass extends ForkTrinket {
		{ image = ForkItemSprites.FORK_BROKEN_GLASS; }
		static float doors( int lvl ){ return 25 + 15 * lvl; }
		static float traps( int lvl ){ return 20 - 5 * lvl; }
		@Override protected float[] effect( int lvl ){ return new float[]{ doors(lvl), traps(lvl) }; }
	}

	public static class SuspiciousKey extends ForkTrinket {
		{ image = ForkItemSprites.FORK_SUSPICIOUS_KEY; }
		static float rooms( int lvl ){ return 15 + 15 * lvl; }
		static float hidden( int lvl ){ return 10 + 10 * lvl; }
		@Override protected float[] effect( int lvl ){ return new float[]{ rooms(lvl), hidden(lvl) }; }
	}

	public static class PinkGem extends ForkTrinket {
		{ image = ForkItemSprites.FORK_PINK_GEM; energy = 12; energyStep = 4; }
		static float drops( int lvl ){ return 4 + 3 * lvl; }
		static float usual( int lvl ){ return 80 - 20 * lvl; }
		@Override protected float[] effect( int lvl ){ return new float[]{ drops(lvl), usual(lvl) }; }
	}

	public static class Grindstone extends ForkTrinket {
		{ image = ForkItemSprites.FORK_GRINDSTONE; energy = 4; }
		//percent of every armor roll that is ignored, so that it matters as much on floor 60 as on floor 5
		static float cut( int lvl ){ return 15 + 10 * lvl; }
		@Override protected float[] effect( int lvl ){ return new float[]{ cut(lvl) }; }
	}

	/** Holds one ring and gives its effect, at the necklace's level. */
	public static class GemNecklace extends ForkTrinket {
		public static final String AC_INSERT = "INSERT";
		private Ring ring;

		{ image = ForkItemSprites.FORK_NECKLACE; energy = 12; energyStep = 6; }

		@Override protected float[] effect( int lvl ){ return new float[]{ lvl + 1 }; }

		public Ring ring(){
			return ring;
		}

		@Override
		public String statsDesc(){
			return ring == null ? Messages.get(this, "stats_empty", buffedLvl() + 1)
					: Messages.get(this, "stats_desc", buffedLvl() + 1, ring.name());
		}

		@Override
		public ArrayList<String> actions( Hero hero ){
			ArrayList<String> actions = super.actions(hero);
			actions.add(AC_INSERT);
			return actions;
		}

		@Override
		public String actionName( String action, Hero hero ){
			return action.equals(AC_INSERT) ? Messages.get(this, ring == null ? "ac_insert" : "ac_swap") : super.actionName(action, hero);
		}

		@Override
		public void execute( Hero hero, String action ){
			super.execute(hero, action);
			if (action.equals(AC_INSERT)) GameScene.selectItem(picker);
		}

		//the ring that was inside comes back to the backpack
		public void insert( Hero hero, Ring in ){
			in.detach(hero.belongings.backpack);
			Ring out = ring;
			ring = in;
			if (out != null && !out.collect()) Dungeon.level.drop(out, hero.pos);
			hero.updateHT(false);
			Sample.INSTANCE.play(Assets.Sounds.EVOKE);
			if (hero.sprite != null) hero.sprite.operate(hero.pos);
			hero.spendAndNext(1f);
		}

		//learnt twice: the ring of the other one isn't lost
		void takeRing( Hero hero, GemNecklace other ){
			if (other.ring == null) return;
			if (ring == null) ring = other.ring;
			else if (!other.ring.collect() && Dungeon.level != null) Dungeon.level.drop(other.ring, hero.pos);
			other.ring = null;
		}

		private final WndBag.ItemSelector picker = new WndBag.ItemSelector(){
			@Override public String textPrompt(){
				return Messages.get(GemNecklace.class, "prompt");
			}
			@Override public boolean itemSelectable( Item item ){
				return item instanceof Ring && item.isIdentified() && !item.cursed && !item.isEquipped(Dungeon.hero);
			}
			@Override public void onSelect( Item item ){
				if (item instanceof Ring) insert(Dungeon.hero, (Ring) item);
			}
		};

		private static final String RING = "ring";

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			if (ring != null) bundle.put(RING, ring);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			ring = (Ring) bundle.get(RING);
		}
	}

	//------------------------------------------------------------------
	// from Magic Ling

	public static class LuckyGlove extends ForkTrinket {
		{ image = ForkItemSprites.FORK_LUCKY_GLOVE; }
		static float free( int lvl ){ return 8 + 4 * lvl; }
		@Override protected float[] effect( int lvl ){ return new float[]{ free(lvl) }; }
	}

	public static class KillerEye extends ForkTrinket {
		{ image = ForkItemSprites.FORK_KILLER_EYE; energy = 10; energyStep = 4; }
		static int wait( int lvl ){ return 25 - 4 * lvl; }
		@Override protected float[] effect( int lvl ){ return new float[]{ wait(lvl) }; }
	}

	public static class NewStem extends ForkTrinket {
		{ image = ForkItemSprites.FORK_NEW_STEM; energy = 8; }
		static int turns( int lvl ){ return 20 - 3 * lvl; }
		@Override protected float[] effect( int lvl ){ return new float[]{ heal(), turns(lvl) }; }
	}

	private static int heal(){
		return Dungeon.hero == null ? 1 : Math.max(1, Dungeon.hero.HT / 60);
	}

	public static class Monocular extends ForkTrinket {
		{ image = ForkItemSprites.FORK_MONOCULAR; }
		static float perTile( int lvl ){ return 2 + lvl; }
		@Override protected float[] effect( int lvl ){ return new float[]{ perTile(lvl), 8 * perTile(lvl) }; }
	}

	public static class SharedSorrow extends ForkTrinket {
		{ image = ForkItemSprites.FORK_SHARED_SORROW; energy = 10; energyStep = 4; }
		static float ignore( int lvl ){ return 4 + 2 * lvl; }
		@Override protected float[] effect( int lvl ){ return new float[]{ ignore(lvl) }; }
	}

	public static class FateDie extends ForkTrinket {
		{ image = ForkItemSprites.FORK_FATE_DIE; }
		static float more( int lvl ){ return 10 + 5 * lvl; }
		@Override protected float[] effect( int lvl ){ return new float[]{ more(lvl) }; }
	}

	public static class FineRecipe extends ForkTrinket {
		{ image = ForkItemSprites.FORK_FINE_RECIPE; energy = 8; energyStep = 4; }
		static int saved( int lvl ){ return 1 + lvl; }
		@Override protected float[] effect( int lvl ){ return new float[]{ saved(lvl) }; }
	}

	public static class StabbingSword extends ForkTrinket {
		{ image = ForkItemSprites.FORK_STABBING_SWORD; energy = 8; energyStep = 3; }
		static float chance( int lvl ){ return 25 + 10 * lvl; }
		@Override protected float[] effect( int lvl ){ return new float[]{ chance(lvl) }; }
	}

	//------------------------------------------------------------------
	// hooks

	//Extras.floorEntered: the first time on a floor
	public static void newFloor( Hero hero ){
		int c = level(MagicalCompass.class);
		//Ilsa's compass steadies the needle: the exit is always shown
		if (c >= 0 && (IlsaCompass.carried(hero) || roll(MagicalCompass.chance(c)))) showExit(hero);
		IlsaCompass.point(hero);
		int b = level(CrystalBall.class);
		if (b < 0) return;
		glimpse(hero);
		if (roll(CrystalBall.items(b))){
			GLog.p(Messages.get(CrystalBall.class, "items"));
			XRay.reveal(hero);
		}
		if (roll(CrystalBall.floor(b))){
			GLog.p(Messages.get(CrystalBall.class, "floor"));
			Level level = Dungeon.level;
			for (int i = 0; i < level.length(); i++){
				if (!level.discoverable[i]) continue;
				level.mapped[i] = true;
				if (level.secret[i]) level.discover(i);
			}
			GameScene.updateFog();
		}
	}

	//------------------------------------------------------------------
	// seeing and being seen: the Crystal Ball and the Talisman of Foresight carried together

	public static final int GLIMPSE_RADIUS = 4, GLIMPSE_TURNS = 10;
	public static final float GLIMPSE_PRESSURE = 4f;

	public static boolean glimpses( Hero hero ){
		if (level(CrystalBall.class) < 0) return false;
		TalismanOfForesight t = hero.belongings.getItem(TalismanOfForesight.class);
		return t != null && !t.cursed;
	}

	//the first time on a floor: a glimpse of what waits around the stairs down, creatures included. What you look at
	//looks back: Pressure rises and the Amulet's voice comes nearer
	private static void glimpse( Hero hero ){
		if (!glimpses(hero)) return;
		LevelTransition exit = Dungeon.level.getTransition(LevelTransition.Type.REGULAR_EXIT);
		if (exit == null) return;
		Level level = Dungeon.level;
		int stairs = exit.cell();
		for (int i = 0; i < level.length(); i++){
			if (level.discoverable[i] && level.distance(i, stairs) <= GLIMPSE_RADIUS) level.mapped[i] = true;
		}
		for (Mob m : level.mobs){
			if (m.alignment == Char.Alignment.ENEMY && level.distance(m.pos, stairs) <= GLIMPSE_RADIUS){
				Buff.append(hero, TalismanOfForesight.CharAwareness.class, GLIMPSE_TURNS).charID = m.id();
			}
		}
		Pressure p = Pressure.get(hero);
		if (p != null) p.add(GLIMPSE_PRESSURE);
		AmuletVoice.drawNearer();
		Dungeon.observe();
		GameScene.updateFog();
		GLog.w(Messages.get(CrystalBall.class, "glimpse"));
	}

	private static void showExit( Hero hero ){
		LevelTransition exit = Dungeon.level.getTransition(LevelTransition.Type.REGULAR_EXIT);
		if (exit == null) return;
		boolean[] walk = BArray.or(Dungeon.level.passable, Dungeon.level.avoid, null);
		for (int i = 0; i < walk.length; i++) if (Dungeon.level.map[i] == Terrain.SECRET_DOOR || Dungeon.level.map[i] == Terrain.LOCKED_DOOR) walk[i] = true;
		PathFinder.Path path = PathFinder.find(hero.pos, exit.cell(), walk);
		if (path == null) return;
		for (int cell : path){
			for (int n : PathFinder.NEIGHBOURS9){
				if (Dungeon.level.discoverable[cell + n]) Dungeon.level.mapped[cell + n] = true;
			}
			if (Dungeon.level.map[cell] == Terrain.SECRET_DOOR) Dungeon.level.discover(cell);
		}
		GameScene.updateFog();
		GLog.p(Messages.get(MagicalCompass.class, "found"));
	}

	//Hero.search, when just walking
	public static float findChance( float chance, boolean door ){
		int l = level(BrokenGlass.class);
		if (l < 0) return chance;
		if (!door && reforged(BrokenGlass.class)) return chance;
		return door ? Math.max(chance, BrokenGlass.doors(l) / 100f) : Math.min(chance, BrokenGlass.traps(l) / 100f);
	}

	//DwarfVault: the suspicious key opens the dwarves' sealed vaults
	public static boolean hasSuspiciousKey(){
		return level(SuspiciousKey.class) >= 0;
	}

	//SecretRoom.secretsForFloor
	public static int extraSecrets(){
		int l = level(SuspiciousKey.class);
		return l >= 0 && roll(SuspiciousKey.rooms(l)) ? 1 : 0;
	}

	//RegularPainter.paintDoors: a normal door that becomes a hidden one
	public static boolean hideDoor(){
		int l = level(SuspiciousKey.class);
		return l >= 0 && !reforged(SuspiciousKey.class) && roll(SuspiciousKey.hidden(l));
	}

	//Mob.lootChance
	public static float lootMulti(){
		int l = level(PinkGem.class);
		return l < 0 || reforged(PinkGem.class) ? 1f : PinkGem.usual(l) / 100f;
	}

	//Extras.mobDied
	public static void mobDied( Mob mob ){
		int l = level(PinkGem.class);
		if (l < 0 || !roll(PinkGem.drops(l))) return;
		Item drop = RingOfWealth.genConsumableDrop(2 * l);
		if (drop == null) return;
		Heap heap = Dungeon.level.drop(drop, mob.pos);
		if (heap.sprite != null) heap.sprite.drop();
		if (mob.sprite != null && mob.sprite.parent != null) new Flare(8, 24).color(0xFF66FF, true).show(mob.sprite, 3f);
	}

	//Ring.getBonus and getBuffedBonus
	public static int ringBonus( Char target, Class<?> type ){
		if (target != Dungeon.hero || level(GemNecklace.class) < 0) return 0;
		GemNecklace n = TrinketSkill.working(GemNecklace.class);
		return n.ring != null && type.getEnclosingClass() == n.ring.getClass() ? n.buffedLvl() + 1 : 0;
	}

	//Char.attack
	public static int armorLeft( int dr ){
		int l = level(Grindstone.class);
		return l < 0 ? dr : Math.round(dr * (1f - Grindstone.cut(l) / 100f));
	}

	//WndTradeItem.buy
	public static int price( int price ){
		int l = level(LuckyGlove.class);
		if (l < 0 || !roll(LuckyGlove.free(l))) return price;
		GLog.p(Messages.get(LuckyGlove.class, "free"));
		return 0;
	}

	//Mob.surprisedBy
	public static boolean surprise(){
		return level(KillerEye.class) >= 0 && Dungeon.hero.buff(EyeCooldown.class) == null;
	}

	//Char.attack, once the enemy has been hit or missed
	public static void attacked( Char attacker ){
		if (attacker != Dungeon.hero) return;
		int l = level(KillerEye.class);
		if (l >= 0 && Dungeon.hero.buff(EyeCooldown.class) == null) Buff.affect(Dungeon.hero, EyeCooldown.class, KillerEye.wait(l));
	}

	public static class EyeCooldown extends FlavourBuff {
		{ type = buffType.NEUTRAL; }
		@Override public int icon(){ return BuffIndicator.TIME; }
		@Override public void tintIcon( Image icon ){ icon.hardlight(0xE02020); }
	}

	//ForkHooks.heroAttackProc
	public static int attackProc( Hero hero, Char enemy, int damage ){
		int l = level(Monocular.class);
		if (l >= 0 && enemy != null && hero.belongings.attackingWeapon() instanceof MissileWeapon){
			damage = Math.round(damage * (1f + Monocular.perTile(l) / 100f * Math.min(8, Dungeon.level.distance(hero.pos, enemy.pos))));
		}
		l = level(FateDie.class);
		return l < 0 ? damage : Math.round(damage * (1f + FateDie.more(l) / 100f));
	}

	//ForkHooks.heroIncomingDamage
	public static int incomingDamage( Hero hero, int dmg, Object src ){
		if (dmg <= 0) return dmg;
		int l = level(FateDie.class);
		if (l >= 0 && !reforged(FateDie.class)) dmg = Math.round(dmg * (1f + FateDie.more(l) / 100f));
		l = level(SharedSorrow.class);
		if (l >= 0 && src instanceof Char && roll(SharedSorrow.ignore(l))){
			if (hero.sprite != null) hero.sprite.showStatus(CharSprite.POSITIVE, Messages.get(SharedSorrow.class, "ignored"));
			return 0;
		}
		return dmg;
	}

	//AlchemyScene: energy given back after brewing, never more than half of what it cost
	public static int savedEnergy( int cost ){
		int l = level(FineRecipe.class);
		return l < 0 || cost <= 0 ? 0 : Math.min((cost + 1) / 2, FineRecipe.saved(l));
	}

	//Char.attack, when an attack on the hero misses
	public static void dodged( Char attacker, Char defender ){
		if (defender != Dungeon.hero || attacker == null || !attacker.isAlive() || Dungeon.hero.paralysed > 0) return;
		int l = level(StabbingSword.class);
		if (l < 0 || !Dungeon.level.adjacent(attacker.pos, defender.pos) || !roll(StabbingSword.chance(l))) return;
		int dmg = Dungeon.hero.damageRoll() - attacker.drRoll();
		if (dmg <= 0) return;
		if (Dungeon.hero.sprite != null) Dungeon.hero.sprite.showStatus(CharSprite.POSITIVE, Messages.get(StabbingSword.class, "stab"));
		Sample.INSTANCE.play(Assets.Sounds.HIT_STAB);
		attacker.damage(dmg, Dungeon.hero);
	}

	//Extras.Ticker, every turn
	static int stem;

	//ForkQuests.reset: another run, or another save
	public static void reset(){
		stem = 0;
	}

	public static void turn( Hero hero ){
		int l = level(NewStem.class);
		if (l < 0 || ++stem < NewStem.turns(l)) return;
		stem = 0;
		if (hero.HP < hero.HT && !hero.isStarving()) hero.HP = Math.min(hero.HT, hero.HP + heal());
	}
}
