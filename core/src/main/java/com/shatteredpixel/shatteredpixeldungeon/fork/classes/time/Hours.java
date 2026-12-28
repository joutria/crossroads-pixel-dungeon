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

package com.shatteredpixel.shatteredpixeldungeon.fork.classes.time;

import com.shatteredpixel.shatteredpixeldungeon.fork.fx.ForkFx;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Regeneration;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods.ModClasses;
import com.shatteredpixel.shatteredpixeldungeon.fork.personal.Keepsake;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Everything the Time Shifter keeps track of: the hours their abilities cost, the sand crumbled weapons leave,
 * whether the Minute Hand is about to tick or tock, and the last few turns, for Rewind.
 * The rest of the class is in Decay (found weapons wear out), Leap (throwing a weapon), MinuteHand, TimeSkills
 * (Slow, Rewind and the pouch of sand), TimeGlass (the hourglass) and TimeAbilities.
 */
public class Hours extends Buff {

	public static final int MAX = 12;
	public static final int TURNS_PER_HOUR = 40;

	public static final float TICK_POWER = 0.75f, TOCK_POWER = 1.5f;

	//winding the Minute Hand with sand
	public static final int WINDING = 8, WINDING_MORE = 4, LEVELS_PER_WINDING = 8;

	public static final int PAST = 5; //turns that Rewind goes back

	{
		type = buffType.POSITIVE;
		announced = false;
		revivePersists = true;
	}

	private int hours = MAX;
	private float passed = 0; //turns towards the next hour
	private int sand = 0;
	private int windings = 0;

	private boolean tock = false;   //the next blow with the Minute Hand
	private int openers = 0;        //blows that are tocks no matter what, from Head Start
	private boolean stolen = false; //the blow being dealt takes no time
	private boolean quick = false;  //the next one takes half
	private int overwound = 0;      //blows left at a faster pace
	private boolean freeDraw = false;
	private int juggle = 0;         //turns until Juggler works again
	private int sinceCrumble = 1000;

	private Weapon.Enchantment heirloom;
	private int heirloomLeft = 0;

	private final ArrayList<Moment> past = new ArrayList<>();

	//one of the last turns
	static class Moment {
		final int cell, health;
		Moment( int cell, int health ){
			this.cell = cell;
			this.health = health;
		}
	}
	private int pastFloor = 0;
	private boolean pastLocked = false;

	public static boolean is( Char ch ){
		return ch instanceof Hero && ((Hero) ch).heroClass == HeroClass.TIME_SHIFTER;
	}

	//null for every other class
	public static Hours of( Char ch ){
		return is(ch) ? Buff.affect(ch, Hours.class) : null;
	}

	/**
	 * He leaves nothing to luck: no blow of his is ever critical, with any weapon. Surprise attacks and the tock are not luck.
	 * Anything that makes a hit stronger at random must ask here first.
	 */
	public static boolean canCrit( Char ch ){
		return !is(ch);
	}

	/** Added to the text of whatever gives critical hits. */
	public static String noCrit(){
		return canCrit(Dungeon.hero) ? "" : " " + Messages.get(Hours.class, "no_crit");
	}

	private Hero hero(){
		return (Hero) target;
	}

	// *** hours and sand ***

	public int max(){
		return MAX + 2*hero().pointsInTalent(Talent.TIME_THIRTEENTH);
	}

	public int hours(){
		return hours;
	}

	public int sand(){
		return sand;
	}

	public void gain( int amount ){
		if (amount <= 0 || hours >= max()) return;
		hours = Math.min(max(), hours + amount);
		refresh();
	}

	public boolean spendHours( int amount ){
		if (hours < amount) return false;
		hours -= amount;
		refresh();
		return true;
	}

	public void addSand( int amount ){
		if (amount <= 0) return;
		sand += amount;
		if (target.sprite != null) target.sprite.showStatus(CharSprite.NEUTRAL, Messages.get(this, "got_sand", amount));
		refresh();
	}

	boolean spendSand( int amount ){
		if (sand < amount) return false;
		sand -= amount;
		refresh();
		return true;
	}

	//1 grain, 1 hour, at any moment and without using a turn
	public int hoursFromSand(){
		return Math.min(sand, max() - hours);
	}

	public void turnSand( int amount ){
		amount = Math.min(amount, hoursFromSand());
		if (amount <= 0) return;
		sand -= amount;
		gain(amount);
		Sample.INSTANCE.play(Assets.Sounds.UNLOCK, 0.6f, 1.6f);
	}

	public int windings(){
		return windings;
	}

	public int windingCost(){
		return WINDING + WINDING_MORE*windings;
	}

	public int windingsAllowed(){
		return hero().lvl / LEVELS_PER_WINDING;
	}

	public boolean canWind(){
		return windings < windingsAllowed() && sand >= windingCost() && hero().belongings.getItem(MinuteHand.class) != null;
	}

	//hours can't pay for this, only sand: hours come back by waiting
	public void wind(){
		if (!canWind()) return;
		sand -= windingCost();
		windings++;
		MinuteHand hand = hero().belongings.getItem(MinuteHand.class);
		hand.wind();
		GLog.p(Messages.get(this, "wound", hand.title()));
		Sample.INSTANCE.play(Assets.Sounds.EVOKE);
		refresh();
	}

	private void refresh(){
		BuffIndicator.refreshHero();
		Item.updateQuickslot();
	}

	// *** blows ***

	public boolean nextIsTock(){
		return tock || openers > 0 || TimeGlass.frozen(target);
	}

	//for icons, which are drawn at any moment: only looks, never adds the buff
	public static boolean showsTock( Hero hero ){
		Hours h = is(hero) ? hero.buff(Hours.class) : null;
		return h != null && h.nextIsTock();
	}

	//Char.attack, before armor
	public static float attackDamage( Char attacker, float dmg ){
		//the Rat King can have this ability too
		TimeAbilities.Echoes echo = attacker.buff(TimeAbilities.Echoes.class);
		if (echo != null) dmg *= echo.power();
		Hours h = of(attacker);
		if (h == null) return dmg;
		KindOfWeapon wep = h.hero().belongings.attackingWeapon();
		if (wep instanceof MinuteHand) dmg *= h.nextIsTock() ? TOCK_POWER : TICK_POWER;
		else if (Decay.wears(wep))     dmg *= Decay.POWER;
		return dmg;
	}

	//Hero.attackSkill: Loud Tock
	public static float accuracyMulti( Hero hero, Char enemy, KindOfWeapon wep ){
		Hours h = hero.hasTalent(Talent.TIME_LOUD_TOCK) && wep instanceof MinuteHand && slowed(enemy) ? of(hero) : null;
		if (h == null || !h.nextIsTock()) return 1f;
		return hero.pointsInTalent(Talent.TIME_LOUD_TOCK) == 1 ? 1.5f : 100f;
	}

	//Hero.attackProc: only blows that landed
	public static int attackProc( Hero hero, Char enemy, int damage ){
		TimeAbilities.Echoes echo = hero.buff(TimeAbilities.Echoes.class);
		if (echo != null) echo.strike(enemy);
		Hours h = of(hero);
		if (h == null) return damage;
		KindOfWeapon wep = hero.belongings.attackingWeapon();

		if (enemy.buff(Stopped.class) != null) damage = Math.round(damage * (1f + 0.1f*hero.pointsInTalent(Talent.TIME_FROZEN)));

		if (wep instanceof MinuteHand){
			boolean was = h.nextIsTock();
			if (!TimeGlass.frozen(hero)){
				if (h.openers > 0) h.openers--;
				h.tock = !was;
			}
			if (was) h.tockLanded(enemy);
			ForkFx.tick(enemy.pos, was);
			if (h.heirloom != null){
				damage = h.heirloom.proc((MinuteHand) wep, hero, enemy, damage);
				if (--h.heirloomLeft <= 0) h.heirloom = null;
			}
			h.refresh();
		} else if (Decay.wears(wep)){
			Decay.blow(hero, (Weapon) wep);
		}
		return damage;
	}

	private void tockLanded( Char enemy ){
		Hero hero = hero();
		if (enemy.sprite != null) enemy.sprite.showStatus(CharSprite.WARNING, Messages.get(this, "tock"));
		if (hero.subClass == HeroSubClass.TIMEBINDER && slowed(enemy) && !ModClasses.big(enemy)){
			Stopped.stop(enemy, 1f, false);
		}
		if (hero.subClass == HeroSubClass.SWIFTHAND) quick = true;
		if (Random.Int(10) < hero.pointsInTalent(Talent.TIME_DOUBLE_TOCK)) tock = true;
	}

	//CombatStyle: Stolen Second
	public void stealSecond(){
		stolen = true;
	}

	//Hero.onAttackComplete, around a melee blow. Meanwhile frozen time doesn't start again (Invisibility.dispel)
	private static boolean striking = false;

	public static void blowStarted( Hero hero ){
		striking = is(hero);
	}

	public static boolean keepsFreeze( Char ch ){
		return striking && is(ch);
	}

	//Hero.onAttackComplete: how long a melee blow takes. Also the moment to break the weapon that dealt it
	public static float blowTime( Hero hero, float time ){
		striking = false;
		Hours h = of(hero);
		if (h == null) return time;
		TimeGlass.struck(hero);
		if (h.stolen){
			h.stolen = false;
			time = 0;
		} else {
			//quick is set by the tock that has just landed, and is for the blow after it
			if (h.quickNow) time *= 0.5f;
			if (h.overwound > 0){
				h.overwound--;
				time *= 0.67f;
			}
			TimeAbilities.Haste haste = hero.buff(TimeAbilities.Haste.class);
			if (haste != null) time *= 0.5f;
		}
		h.quickNow = h.quick;
		h.quick = false;
		Decay.settle(hero);
		return time;
	}
	private boolean quickNow = false;

	//KindOfWeapon.timeToEquip
	public static float equipTime( Hero hero, float time ){
		Hours h = of(hero);
		if (h == null || time <= 0) return time;
		if (h.freeDraw){
			h.freeDraw = false;
			return 0;
		}
		if (h.juggle <= 0 && hero.hasTalent(Talent.TIME_JUGGLER)){
			h.juggle = 40 - 10*hero.pointsInTalent(Talent.TIME_JUGGLER);
			return 0;
		}
		return time;
	}

	//Decay: a found weapon crumbled
	void crumbled( Weapon wep ){
		Hero hero = hero();
		sinceCrumble = 0;
		if (hero.subClass == HeroSubClass.SWIFTHAND) freeDraw = true;
		if (hero.hasTalent(Talent.TIME_OVERWOUND)) overwound = 1 + hero.pointsInTalent(Talent.TIME_OVERWOUND);
		if (hero.hasTalent(Talent.TIME_HEIRLOOM) && wep.enchantment != null && !wep.enchantment.curse()){
			heirloom = wep.enchantment;
			heirloomLeft = 10*hero.pointsInTalent(Talent.TIME_HEIRLOOM);
			GLog.p(Messages.get(this, "heirloom", heirloom.name(), heirloomLeft));
		}
	}

	//armor abilities are cheaper right after a weapon crumbles
	public boolean justCrumbled(){
		return sinceCrumble <= 15;
	}

	// *** other hooks ***

	public static boolean slowed( Char ch ){
		return ch != null && (ch.buff(Slow.class) != null || ch.buff(Stopped.class) != null);
	}

	public static int incomingDamage( Hero hero, int dmg, Object src ){
		if (is(hero) && src instanceof Char && slowed((Char) src)){
			dmg = Math.round(dmg * (1f - 0.1f*hero.pointsInTalent(Talent.TIME_HEAVY)));
		}
		return dmg;
	}

	public static void mobDied( Hero hero, Mob mob ){
		if (is(hero) && hero.subClass == HeroSubClass.TIMEBINDER && mob.alignment == Char.Alignment.ENEMY && slowed(mob)) of(hero).gain(1);
	}

	public static void ate( Hero hero ){
		Hours h = of(hero);
		if (h == null) return;
		h.gain(2*hero.pointsInTalent(Talent.TIME_BITE));
		if (hero.hasTalent(Talent.TIME_LONG_LUNCH)){
			for (Char ch : ModClasses.enemiesNear(hero.pos, 4)) slow(ch, 1f + 3f*hero.pointsInTalent(Talent.TIME_LONG_LUNCH));
		}
	}

	public static void floorEntered( Hero hero ){
		Hours h = of(hero);
		if (h == null) return;
		h.openers = hero.pointsInTalent(Talent.TIME_HEAD_START);
		h.refresh();
	}

	//half as long on bosses
	public static void slow( Char ch, float turns ){
		Buff.prolong(ch, Slow.class, ModClasses.big(ch) ? (float) Math.ceil(turns/2f) : turns);
	}

	// *** the last few turns ***

	private static int here(){
		return Dungeon.branch*1000 + Dungeon.depth;
	}

	//where the hero was 5 turns ago (or as far back as this floor goes), null if there is nothing to go back to
	Moment oldest(){
		return past.size() < 2 || pastFloor != here() || pastLocked != Dungeon.level.locked ? null : past.get(0);
	}

	/** The cells between here and the oldest moment, newest first, without either end. */
	public ArrayList<Integer> wayBack(){
		ArrayList<Integer> cells = new ArrayList<>();
		int before = target.pos;
		for (int i = past.size() - 1; i > 0; i--){
			int cell = past.get(i).cell;
			if (cell != before && cell != past.get(0).cell) cells.add(cell);
			before = cell;
		}
		return cells;
	}

	void forget(){
		past.clear();
	}

	private void remember(){
		//a boss room that has just closed counts as another place: nobody rewinds out of it
		if (pastFloor != here() || pastLocked != Dungeon.level.locked){
			past.clear();
			pastFloor = here();
			pastLocked = Dungeon.level.locked;
		}
		past.add(new Moment(target.pos, target.HP));
		while (past.size() > PAST + 1) past.remove(0);
	}

	@Override
	public boolean act(){
		if (target.isAlive() && Dungeon.level != null){
			remember();
			if (juggle > 0) juggle--;
			if (sinceCrumble < 1000) sinceCrumble++;
			if (hours >= max()){
				passed = 0;
			} else if (Regeneration.regenOn()){
				passed += Keepsake.hourSpeed();
				if (passed >= TURNS_PER_HOUR){
					passed -= TURNS_PER_HOUR;
					gain(1);
				}
			}
			Decay.settle(hero());
			Timekeeper.check(hero());
		}
		spend(TICK);
		return true;
	}

	// *** icon ***

	@Override
	public int icon(){
		return BuffIndicator.TIME;
	}

	//gold before a tock, pale before a tick
	@Override
	public void tintIcon( Image icon ){
		if (nextIsTock()) icon.hardlight(1f, 0.8f, 0.2f);
		else icon.hardlight(0.6f, 0.75f, 0.9f);
	}

	@Override
	public float iconFadePercent(){
		return Math.max(0f, (max() - hours) / (float) max());
	}

	@Override
	public String iconTextDisplay(){
		return Integer.toString(hours);
	}

	//the small icons on phones have no room for numbers, but the hours are what this clock is for
	public static String smallIconText( Buff buff ){
		return buff instanceof Hours ? buff.iconTextDisplay() : "";
	}

	@Override
	public String desc(){
		String txt = Messages.get(this, "desc", hours, max(), TURNS_PER_HOUR, sand);
		txt += "\n\n" + Messages.get(this, nextIsTock() ? "next_tock" : "next_tick");
		if (heirloom != null) txt += "\n\n" + Messages.get(this, "heirloom", heirloom.name(), heirloomLeft);
		if (freeDraw) txt += "\n\n" + Messages.get(this, "free_draw");
		return txt;
	}

	// *** saving ***

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle(bundle);
		bundle.put("hours", hours);
		bundle.put("passed", passed);
		bundle.put("sand", sand);
		bundle.put("windings", windings);
		bundle.put("tock", tock);
		bundle.put("openers", openers);
		bundle.put("quick", quickNow);
		bundle.put("overwound", overwound);
		bundle.put("free_draw", freeDraw);
		bundle.put("juggle", juggle);
		bundle.put("since_crumble", sinceCrumble);
		if (heirloom != null){
			bundle.put("heirloom", heirloom);
			bundle.put("heirloom_left", heirloomLeft);
		}
		int[] cells = new int[past.size()], health = new int[past.size()];
		for (int i = 0; i < cells.length; i++){
			cells[i] = past.get(i).cell;
			health[i] = past.get(i).health;
		}
		bundle.put("past_cells", cells);
		bundle.put("past_health", health);
		bundle.put("past_floor", pastFloor);
		bundle.put("past_locked", pastLocked);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle(bundle);
		hours = bundle.getInt("hours");
		passed = bundle.getFloat("passed");
		sand = bundle.getInt("sand");
		windings = bundle.getInt("windings");
		tock = bundle.getBoolean("tock");
		openers = bundle.getInt("openers");
		quickNow = bundle.getBoolean("quick");
		overwound = bundle.getInt("overwound");
		freeDraw = bundle.getBoolean("free_draw");
		juggle = bundle.getInt("juggle");
		sinceCrumble = bundle.getInt("since_crumble");
		if (bundle.contains("heirloom")){
			heirloom = (Weapon.Enchantment) bundle.get("heirloom");
			heirloomLeft = bundle.getInt("heirloom_left");
		}
		past.clear();
		int[] cells = bundle.getIntArray("past_cells"), health = bundle.getIntArray("past_health");
		for (int i = 0; i < cells.length; i++) past.add(new Moment(cells[i], health[i]));
		pastFloor = bundle.getInt("past_floor");
		pastLocked = bundle.getBoolean("past_locked");
	}

	/** An enemy out of time: it does nothing at all. If it is light, the first blow brings it back. */
	public static class Stopped extends FlavourBuff {

		{
			type = buffType.NEGATIVE;
			announced = true;
		}

		private boolean light = false;

		//light is only for new ones: a firm stop stays firm
		public static void stop( Char ch, float turns, boolean light ){
			Stopped s = ch.buff(Stopped.class);
			if (s == null){
				s = Buff.affect(ch, Stopped.class, turns);
				s.light = light;
			} else {
				Buff.prolong(ch, Stopped.class, turns);
				s.light &= light;
			}
		}

		//Char.damage
		public static void struck( Char ch, int dmg ){
			Stopped s = dmg > 0 ? ch.buff(Stopped.class) : null;
			if (s != null && s.light) s.detach();
		}

		@Override
		public boolean attachTo( Char target ){
			if (!super.attachTo(target)) return false;
			target.paralysed++;
			return true;
		}

		@Override
		public void detach(){
			if (target != null && target.paralysed > 0) target.paralysed--;
			super.detach();
		}

		@Override
		public int icon(){
			return BuffIndicator.TIME;
		}

		@Override
		public void tintIcon( Image icon ){
			icon.hardlight(0.4f, 0.6f, 1f);
		}

		@Override
		public float iconFadePercent(){
			return 0;
		}

		@Override
		public void fx( boolean on ){
			if (on) target.sprite.add(CharSprite.State.PARALYSED);
			else if (target.paralysed <= 1) target.sprite.remove(CharSprite.State.PARALYSED);
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("light", light);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			light = bundle.getBoolean("light");
		}
	}
}
