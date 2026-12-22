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

package com.shatteredpixel.shatteredpixeldungeon.fork.items.gear;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkFloor;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.AntiMagic;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.GameMath;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;
import java.util.ArrayList;
import java.util.Arrays;

/**
 * Helmets and shields: two equipment slots of their own (ideas from Darkest PD's helmets and Remixed PD's shields).
 * Each kind has a special effect that grows with its level, and its armor grows with tier and level without a cap.
 * All of their effects are read through the static hooks at the bottom.
 */
public abstract class Gear extends EquipableItem {

	public int tier = 1;

	public static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.GEAR_SLOTS);
	}

	//------------------------------------------------------------------
	// numbers

	public abstract int DRMax( int lvl );

	//the special effect's strength, in percent: grows fast at first and never passes base + growth
	protected float effect( float base, float growth, int lvl ){
		lvl = Math.max(0, lvl);
		return base + growth * lvl / (lvl + 10f);
	}

	//percent shown in the description; 0 means there is nothing to show
	public abstract float effect( int lvl );

	public int STRReq(){
		return STRReq(level());
	}

	public int STRReq( int lvl ){
		lvl = Math.max(0, lvl);
		//one less than armor of the same tier, and like it each upgrade asks for less than the last
		return 7 + tier * 2 - (int) (Math.sqrt(8 * lvl + 1) - 1) / 2;
	}

	private int penalty( Hero hero ){
		return Math.max(0, STRReq() - hero.STR());
	}

	public int armorRoll( Hero hero ){
		return Math.max(0, Random.NormalIntRange(0, DRMax(buffedLvl())) - 2 * penalty(hero));
	}

	//------------------------------------------------------------------
	// slot

	protected abstract Gear worn( Hero hero );
	protected abstract void wear( Hero hero, Gear gear );

	@Override
	public boolean isEquipped( Hero hero ){
		return hero != null && worn(hero) == this;
	}

	@Override
	protected float timeToEquip( Hero hero ){
		return 2f;
	}

	@Override
	public boolean doEquip( Hero hero ){
		detachAll(hero.belongings.backpack);
		Gear old = worn(hero);
		if (old == null || old.doUnequip(hero, true, false)){
			wear(hero, this);
			identify();
			if (cursed){
				equipCursed(hero);
				GLog.n(Messages.get(Gear.class, "equip_cursed", name()));
			}
			activate(hero);
			Talent.onItemEquipped(hero, this);
			updateQuickslot();
			hero.spendAndNext(timeToEquip(hero));
			return true;
		}
		collect(hero.belongings.backpack);
		return false;
	}

	@Override
	public boolean doUnequip( Hero hero, boolean collect, boolean single ){
		if (!super.doUnequip(hero, collect, single)) return false;
		wear(hero, null);
		return true;
	}

	//------------------------------------------------------------------
	// item

	@Override
	public Item random(){
		int depth = Dungeon.scalingDepth();
		//tier 1 on the first floors, tier 5 from floor 21 on, give or take one
		tier = 1 + depth / 5;
		if (Random.Int(4) == 0) tier += Random.Int(2) == 0 ? 1 : -1;
		tier = (int) GameMath.gate(1, tier, 5);

		//deep floors keep handing out pieces worth a look
		int lvl = Math.max(0, depth - 20) / 8;
		if (Random.Int(4) == 0){
			lvl++;
			if (Random.Int(5) == 0) lvl++;
		}
		level(lvl);
		cursed = Random.Float() < 0.25f;
		return this;
	}

	@Override
	public Item upgrade(){
		cursed = false;
		return super.upgrade();
	}

	@Override
	public boolean isIdentified(){
		return levelKnown && cursedKnown;
	}

	@Override
	public int value(){
		int price = 20 * tier;
		if (cursedKnown && cursed) price /= 2;
		if (levelKnown && level() > 0) price *= level() + 1;
		return Math.max(1, price);
	}

	@Override
	public String info(){
		StringBuilder s = new StringBuilder(desc());
		int lvl = levelKnown ? buffedLvl() : 0;
		s.append("\n\n").append(Messages.get(Gear.class, levelKnown ? "stats" : "stats_unknown",
				tier, DRMax(lvl), STRReq(levelKnown ? level() : 0)));
		if (Dungeon.hero != null && STRReq(levelKnown ? level() : 0) > Dungeon.hero.STR()){
			s.append(" ").append(Messages.get(Gear.class, "too_heavy"));
		}
		s.append("\n\n").append(effectText(lvl));
		if (cursedKnown && cursed) s.append("\n\n").append(Messages.get(Gear.class, "cursed"));
		else if (!isIdentified() && cursedKnown) s.append("\n\n").append(Messages.get(Gear.class, "not_cursed"));
		s.append(GearSet.info(this));
		return s.toString();
	}

	protected String effectText( int lvl ){
		return Messages.get(this, "effect", Math.round(effect(lvl)));
	}

	//WndUpgrade: the special effect before and after
	public String effectStat( int lvl ){
		return Math.round(effect(lvl)) + "%";
	}

	private static final String TIER = "tier";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle(bundle);
		bundle.put(TIER, tier);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle(bundle);
		tier = Math.max(1, bundle.getInt(TIER));
	}

	//------------------------------------------------------------------
	// loot

	public static final Class<?>[] HELMETS = {
			GuardHelm.class, HornedHelm.class, HolyCoif.class, HunterHood.class,
			SageHat.class, FeatherHeaddress.class, EmeraldCirclet.class, DwarvenCrown.class };

	public static final Class<?>[] SHIELDS = {
			Buckler.class, BracedShield.class, RoyalShield.class, RuneShield.class, ChaosShield.class };

	//from Cursed Pixel Dungeon, with the switch for parrying
	public static final Class<?>[] CURSED_SHIELDS = {
			ThornShield.class, MidasShield.class, MirrorShield.class, PlagueShield.class,
			SorcererShield.class, PanicShield.class, TitanShield.class, ParryingDagger.class };

	private static Class<?>[] shields(){
		return Parry.on() ? join(SHIELDS, CURSED_SHIELDS) : SHIELDS;
	}

	private static Class<?>[] join( Class<?>[] a, Class<?>[] b ){
		Class<?>[] all = Arrays.copyOf(a, a.length + b.length);
		System.arraycopy(b, 0, all, a.length, b.length);
		return all;
	}

	public static Class<?>[] all(){
		return join(HELMETS, join(SHIELDS, CURSED_SHIELDS));
	}

	public static Gear randomGear(){
		return (Gear) randomOf(Random.Int(2) == 0 ? HELMETS : shields()).random();
	}

	private static Gear randomOf( Class<?>[] pool ){
		return (Gear) Reflection.newInstance(Random.element(pool));
	}

	//ForkFloor.decorate: every kind of floor with rooms can hide a piece
	public static void place( Level level ){
		if (!on()) return;
		//the third floor always has one, so that every run gets to use the slots early
		boolean sure = Dungeon.depth == 3 && Dungeon.branch == 0;
		if (sure || Random.Float() < 0.3f) ForkFloor.dropSomewhere(level, randomGear());
	}

	//ShopRoom.generateItems
	public static void stock( ArrayList<Item> items ){
		if (!on()) return;
		Gear g = randomGear();
		g.level(0);
		g.cursed = false;
		g.identify(false);
		items.add(g);
	}

	//ScrollOfTransmutation: another piece for the same slot
	public static Gear transmute( Gear from ){
		Class<?>[] pool = from instanceof Helmet ? HELMETS : shields();
		Gear to;
		do {
			to = randomOf(pool);
		} while (to.getClass() == from.getClass());
		to.tier = from.tier;
		to.level(from.trueLevel());
		to.levelKnown = from.levelKnown;
		to.cursed = from.cursed;
		to.cursedKnown = from.cursedKnown;
		return to;
	}

	//------------------------------------------------------------------
	// hooks: every one is a couple of field reads when nothing is worn

	private static Helmet helmet( Hero hero ){
		return hero == null || !on() ? null : hero.belongings.helmet();
	}

	private static Shield shield( Hero hero ){
		return hero == null || !on() ? null : hero.belongings.shield();
	}

	//percent granted by the worn helmet or shield if it is of this kind; curses switch it off
	private static float effectOf( Gear worn, Class<? extends Gear> cls ){
		return worn == null || worn.cursed || worn.getClass() != cls ? 0 : worn.effect(worn.buffedLvl());
	}

	private static boolean holyFoe( Object ch ){
		return ch instanceof Char && (Char.hasProp((Char) ch, Char.Property.UNDEAD) || Char.hasProp((Char) ch, Char.Property.DEMONIC));
	}

	//Hero.drRoll
	public static int armorBonus( Hero hero, int dr ){
		Helmet h = helmet(hero);
		Shield s = shield(hero);
		if (h != null) dr += h.armorRoll(hero);
		if (s != null) dr += s.armorRoll(hero);
		if (GearSet.pieces(hero, GearSet.SENTINEL) >= 2) dr = Math.round(dr * 1.15f);
		return dr;
	}

	//Hero.attackProc
	public static int attackProc( Hero hero, Char enemy, int damage ){
		if (!on()) return damage;
		float multi = 1f;
		Helmet h = helmet(hero);
		boolean ranged = hero.belongings.attackingWeapon() instanceof MissileWeapon;
		if (hero.HP * 2 < hero.HT) multi += effectOf(h, HornedHelm.class) / 100f;
		if (ranged) multi += effectOf(h, HunterHood.class) / 100f;

		if (ranged){
			if (GearSet.pieces(hero, GearSet.HUNTER) >= 3) multi += 0.1f;
		} else {
			int war = GearSet.pieces(hero, GearSet.WARLORD);
			if (war >= 2) multi += war == 2 ? 0.06f : war == 3 ? 0.12f : 0.2f;
		}
		if (holyFoe(enemy)){
			int holy = GearSet.pieces(hero, GearSet.CRUSADER);
			if (holy >= 2) multi += holy == 2 ? 0.1f : holy == 3 ? 0.2f : 0.3f;
		}
		return multi == 1f ? damage : Math.round(damage * multi);
	}

	//Hero.damage, before it is applied
	public static int incomingDamage( Hero hero, int dmg, Object src ){
		if (dmg <= 0 || !on()) return dmg;
		Helmet h = helmet(hero);
		Shield s = shield(hero);
		float multi = 1f;
		boolean magic = src != null && AntiMagic.RESISTS.contains(src.getClass());

		if (holyFoe(src)) multi *= 1f - effectOf(h, HolyCoif.class) / 100f;
		if (magic){
			multi *= 1f - effectOf(h, EmeraldCirclet.class) / 100f;
			if (GearSet.pieces(hero, GearSet.ARCHMAGE) >= 3) multi *= 0.85f;
		}
		if (GearSet.pieces(hero, GearSet.SENTINEL) >= 4) multi *= 0.9f;
		dmg = Math.round(dmg * multi);

		if (s != null && dmg > 0 && src != hero) dmg = s.block(hero, dmg, src, magic);
		return dmg;
	}

	//Mob.die
	public static void mobDied( Mob mob, Object cause ){
		Hero hero = Dungeon.hero;
		if (hero == null || !hero.isAlive() || mob.alignment != Char.Alignment.ENEMY || cause != hero || !on()) return;
		MidasShield.killed(mob, effectOf(shield(hero), MidasShield.class));
		if (GearSet.pieces(hero, GearSet.WARLORD) >= 4
				|| (holyFoe(mob) && GearSet.pieces(hero, GearSet.CRUSADER) >= 4)){
			heal(hero, Math.max(1, Math.round(hero.HT * 0.04f)));
		}
	}

	static void heal( Hero hero, int amount ){
		amount = Math.min(amount, hero.HT - hero.HP);
		if (amount <= 0) return;
		hero.HP += amount;
		if (hero.sprite != null) hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(amount), FloatingText.HEALING);
	}

	//Wand.Charger: how much faster wands recharge
	public static float wandRecharge( Char target ){
		if (!(target instanceof Hero) || !on()) return 1f;
		Hero hero = (Hero) target;
		float multi = 1f + effectOf(helmet(hero), SageHat.class) / 100f;
		int mage = GearSet.pieces(hero, GearSet.ARCHMAGE);
		if (mage >= 2) multi += mage >= 4 ? 0.35f : 0.15f;
		return multi;
	}

	//Hero.defenseSkill
	public static float evasionMulti( Hero hero ){
		if (!on()) return 1f;
		float multi = 1f + effectOf(shield(hero), Buckler.class) / 100f;
		if (GearSet.pieces(hero, GearSet.HUNTER) >= 2) multi += 0.1f;
		return multi;
	}

	//Hero.speed
	public static float speedMulti( Hero hero ){
		if (!on()) return 1f;
		float multi = GearSet.pieces(hero, GearSet.HUNTER) >= 4 ? 1.1f : 1f;
		return hero.belongings.shield() instanceof TitanShield ? multi * (1f - TitanShield.SLOWER / 100f) : multi;
	}

	//AllyProgress.damageMulti
	public static float allyDamage(){
		if (Dungeon.hero == null || !on()) return 1f;
		float multi = 1f + effectOf(helmet(Dungeon.hero), DwarvenCrown.class) / 100f;
		if (GearSet.pieces(Dungeon.hero, GearSet.SUMMONER) >= 2) multi += 0.1f;
		return multi;
	}

	//Char.damage, for the hero's allies
	public static int allyIncoming( Char ch, int dmg ){
		if (ch.alignment != Char.Alignment.ALLY || !(ch instanceof Mob) || Dungeon.hero == null) return dmg;
		dmg = com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods.ModClasses.allyIncoming(ch, dmg);
		if (!on()) return dmg;
		return GearSet.pieces(Dungeon.hero, GearSet.SUMMONER) >= 3 ? Math.round(dmg * 0.85f) : dmg;
	}

	//HeroDetails: armor from both slots
	public static int armorMax( Hero hero ){
		Helmet h = helmet(hero);
		Shield s = shield(hero);
		return (h == null ? 0 : h.DRMax(h.buffedLvl())) + (s == null ? 0 : s.DRMax(s.buffedLvl()));
	}
}
