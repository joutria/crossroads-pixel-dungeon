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

package com.shatteredpixel.shatteredpixeldungeon.fork.items.staffs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Recharging;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Regeneration;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods.ModClasses;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.gear.Gear;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.gear.GearSet;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEnergy;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import java.util.ArrayList;

/**
 * A weak weapon that calls a creature to fight beside the hero. The creature stays as long as the staff is carried and
 * hits harder while a summoning staff is in hand. How many can stay at once depends on the hero's level.
 */
public abstract class SummonStaff extends MeleeWeapon {

	public static final String AC_SUMMON = "SUMMON";

	//turns to call again
	private static final float RECHARGE = 150;

	//1 when ready
	private float charge = 1;

	{
		hitSound = Assets.Sounds.HIT;
		hitSoundPitch = 1.1f;
	}

	public abstract Summon kind();

	//pact sap raises a staff up to this level; as real upgrades come in, they take the place of the sap
	public static final int MAX_SAP = 3;
	private int sap = 0;

	public int sapLevels(){
		return Math.min(sap, Math.max(0, MAX_SAP - level()));
	}

	public void addSap(){
		sap = sapLevels() + 1;
	}

	//transmuting keeps it
	public void copySap( SummonStaff from ){
		sap = from.sap;
	}

	@Override
	public int buffedLvl(){
		return super.buffedLvl() + sapLevels();
	}

	@Override
	public int min( int lvl ){
		return tier + lvl/2;
	}

	@Override
	public int max( int lvl ){
		return 3*(tier+1) + lvl*(tier+1)/2;
	}

	//------------------------------------------------------------------
	// summoning

	//how much the summons around the hero take up
	public static float used(){
		float n = 0;
		if (Dungeon.level != null) for (Mob m : Dungeon.level.mobs){
			if (m instanceof SummonedMinion && m.isAlive()) n += ((SummonedMinion) m).room();
		}
		return n;
	}

	//how much there is room for: 2 at first, one more every 15 levels, at most 6
	public static float capacity( Hero hero ){
		int n = Math.min(6, 2 + hero.lvl / 15);
		if (GearSet.pieces(hero, GearSet.SUMMONER) >= 4) n++;
		return n + ModClasses.extraRoom(hero);
	}

	public void recharge( float amount ){
		charge = Math.min(1, charge + amount);
		updateQuickslot();
	}

	//conjurers handle them with less strength
	@Override
	public int STRReq( int lvl ){
		return super.STRReq(lvl) - (ModClasses.callsFromBag(Dungeon.hero) ? 2 : 0);
	}

	public boolean ready(){
		return charge >= 1;
	}

	@Override
	public String defaultAction(){
		return AC_SUMMON;
	}

	@Override
	public ArrayList<String> actions( Hero hero ){
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_SUMMON);
		return actions;
	}

	@Override
	public String actionName( String action, Hero hero ){
		return action.equals(AC_SUMMON) ? Messages.upperCase(Messages.get(SummonStaff.class, "ac_summon")) : super.actionName(action, hero);
	}

	@Override
	public void execute( Hero hero, String action ){
		super.execute(hero, action);
		if (action.equals(AC_SUMMON)) summon(hero);
	}

	public boolean summon( Hero hero ){
		String no = null;
		if (!isEquipped(hero) && !ModClasses.callsFromBag(hero)) no = "need_equip";
		else if (cursed) no = "cursed_staff";
		else if (!ready()) no = "not_ready";
		else if (used() + kind().cost > capacity(hero)) no = "no_capacity";
		if (no != null){
			GLog.w(Messages.get(SummonStaff.class, no));
			return false;
		}
		int come = 0;
		for (int i = 0; i < kind().number(); i++){
			int cell = QuestNPC.freeNeighbour(Dungeon.level, hero.pos);
			if (cell < 0) break;
			ModClasses.summoned(hero, SummonedMinion.appear(kind(), buffedLvl(), cell));
			come++;
		}
		if (come == 0){
			GLog.w(Messages.get(SummonStaff.class, "no_room"));
			return false;
		}
		charge = 0;
		Recharge.on(hero);
		Sample.INSTANCE.play(Assets.Sounds.MELD);
		if (hero.sprite != null) hero.sprite.operate(hero.pos);
		Invisibility.dispel(hero);
		updateQuickslot();
		hero.spendAndNext(1f);
		return true;
	}

	//the staff of this kind that the hero carries, the best one if there are several
	public static SummonStaff carried( Hero hero, Summon kind ){
		SummonStaff best = null;
		for (Item i : hero.belongings){
			if (i instanceof SummonStaff && ((SummonStaff) i).kind() == kind
					&& (best == null || i.buffedLvl() > best.buffedLvl())) best = (SummonStaff) i;
		}
		return best;
	}

	/** One clock for all carried staffs; it stops when they are all ready. */
	public static class Recharge extends Buff {

		private static final int STEP = 5;

		{
			revivePersists = true;
		}

		static void on( Hero hero ){
			if (hero.buff(Recharge.class) == null) Buff.affect(hero, Recharge.class).spend(STEP);
		}

		@Override
		public boolean act(){
			boolean waiting = false;
			if (target instanceof Hero){
				float gain = 0;
				if (Regeneration.regenOn()) gain = STEP / RECHARGE * RingOfEnergy.rechargeSpeedMultiplier(target) * Gear.wandRecharge(target) * ModClasses.staffRecharge((Hero) target);
				if (target.buff(Recharging.class) != null) gain += STEP / 60f;
				for (Item i : ((Hero) target).belongings){
					if (!(i instanceof SummonStaff) || ((SummonStaff) i).ready()) continue;
					SummonStaff s = (SummonStaff) i;
					s.charge = Math.min(1, s.charge + gain);
					if (!s.ready()) waiting = true;
					updateQuickslot();
				}
			}
			if (waiting) spend(STEP);
			else detach();
			return true;
		}
	}

	@Override
	public void activate( Char ch ){
		super.activate(ch);
		//one that was found half charged, or loaded from a save
		if (!ready() && ch instanceof Hero) Recharge.on((Hero) ch);
	}

	//------------------------------------------------------------------
	// the Duelist's ability: every ally attacks faster for a while

	@Override
	protected void duelistAbility( Hero hero, Integer target ){
		beforeAbilityUsed(hero, null);
		for (Mob m : Dungeon.level.mobs){
			if (m.alignment == Char.Alignment.ALLY && Dungeon.level.distance(m.pos, hero.pos) <= 8) Buff.prolong(m, Adrenaline.class, 4 + buffedLvl());
		}
		hero.sprite.operate(hero.pos);
		hero.next();
		afterAbilityUsed(hero);
	}

	@Override
	public String abilityInfo(){
		return Messages.get(SummonStaff.class, "ability_desc", 4 + (levelKnown ? buffedLvl() : 0));
	}

	@Override
	public String upgradeAbilityStat( int level ){
		return Integer.toString(4 + level);
	}

	//------------------------------------------------------------------
	// texts

	@Override
	public String desc(){
		return Messages.get(this, "desc");
	}

	@Override
	public String statsInfo(){
		Summon k = kind();
		int lvl = levelKnown ? buffedLvl() : 0;
		int heroLvl = Dungeon.hero == null ? 1 : Dungeon.hero.lvl;
		StringBuilder s = new StringBuilder(Messages.get(SummonedMinion.class, k.key() + "_desc"));
		s.append("\n\n").append(k.damage == 0
				? Messages.get(SummonStaff.class, "stats_peaceful", k.maxHP(lvl, heroLvl))
				: Messages.get(SummonStaff.class, "stats", k.maxHP(lvl, heroLvl), k.damageMin(lvl, heroLvl), k.damageMax(lvl, heroLvl)));
		s.append(" ").append(Messages.get(SummonStaff.class, k.planted() ? "stays_planted" : "stays", k.lifetime()));
		if (Dungeon.hero != null) s.append("\n\n").append(Messages.get(SummonStaff.class, "room",
				Messages.decimalFormat("#.#", k.cost), Messages.decimalFormat("#.#", used()), Messages.decimalFormat("#.#", capacity(Dungeon.hero))));
		if (sapLevels() > 0) s.append("\n\n").append(Messages.get(SummonStaff.class, "sap", sapLevels()));
		return s.toString();
	}

	//WndUpgrade
	public String minionHP( int lvl ){
		return Integer.toString(kind().maxHP(lvl, Dungeon.hero.lvl));
	}

	public String minionDamage( int lvl ){
		return kind().damageMin(lvl, Dungeon.hero.lvl) + "-" + kind().damageMax(lvl, Dungeon.hero.lvl);
	}

	@Override
	public String status(){
		return ready() ? null : (int) (charge * 100) + "%";
	}

	private static final String CHARGE = "summon_charge";
	private static final String SAP = "pact_sap";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle(bundle);
		bundle.put(CHARGE, charge);
		bundle.put(SAP, sap);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle(bundle);
		charge = bundle.getFloat(CHARGE);
		sap = bundle.getInt(SAP);
	}
}
