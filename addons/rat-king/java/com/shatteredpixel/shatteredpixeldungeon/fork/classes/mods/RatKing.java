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

package com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Berserk;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Combo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Momentum;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MonkEnergy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Preparation;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SnipersMark;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.cleric.AscendedForm;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.cleric.PowerOfMany;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.cleric.Trinity;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.ThirdSubs;
import com.shatteredpixel.shatteredpixeldungeon.items.BrokenSeal;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CloakOfShadows;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HolyTome;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfMagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * RKPD2's Rat King: an easier way to play, with the gear and the talents of SPD's six classes at once. His subclass is a
 * crown: he wears the power of one subclass at a time and changes it whenever he likes.
 * HeroClass.is makes him count as each of the six wherever SPD asks for a class.
 */
public class RatKing {

	//his own talents, in the order of the classes' talents they stand for
	private static final Talent[][] ROYAL = {
			{ Talent.ROYAL_MEAL, Talent.ROYAL_INTUITION, Talent.ROYAL_TEMPER, Talent.ROYAL_BARRIER },
			{ Talent.ROYAL_BANQUET, Talent.ROYAL_BREW, Talent.ROYAL_TREASURE, Talent.ROYAL_SENSES, Talent.ROYAL_ARMS },
			{ Talent.ROYAL_MIGHT, Talent.ROYAL_REACH } };
	private static final Talent[] CROWN = { Talent.CROWN_FIRST, Talent.CROWN_SECOND, Talent.CROWN_THIRD };
	private static final Talent[] WHIM = { Talent.WHIM_FIRST, Talent.WHIM_SECOND, Talent.WHIM_THIRD };

	private static final HeroClass[] CLASSES = { HeroClass.WARRIOR, HeroClass.MAGE, HeroClass.ROGUE, HeroClass.HUNTRESS, HeroClass.DUELIST, HeroClass.CLERIC };

	//class or subclass talent -> the royal one that gives points in it; built once
	private static HashMap<Talent, Talent> stands;

	private static HashMap<Talent, Talent> stands(){
		if (stands != null) return stands;
		HashMap<Talent, Talent> map = new HashMap<>();
		for (HeroClass cls : CLASSES){
			ArrayList<LinkedHashMap<Talent, Integer>> lists = new ArrayList<>();
			Talent.initClassTalents(cls, lists);
			for (int tier = 0; tier < ROYAL.length; tier++) link(map, lists.get(tier), ROYAL[tier]);
		}
		for (HeroSubClass sub : HeroSubClass.values()){
			if (sub == HeroSubClass.NONE || sub == HeroSubClass.KING) continue;
			ArrayList<LinkedHashMap<Talent, Integer>> lists = new ArrayList<>();
			Talent.initSubclassTalents(sub, lists);
			link(map, lists.get(2), CROWN);
		}
		return stands = map;
	}

	private static void link( HashMap<Talent, Talent> map, LinkedHashMap<Talent, Integer> from, Talent[] to ){
		int i = 0;
		for (Talent t : from.keySet()) if (i < to.length) map.put(t, to[i++]);
	}

	//Hero.pointsInTalent, for a talent the hero doesn't have himself
	public static int points( Hero hero, Talent t ){
		if (hero.heroClass != HeroClass.RAT_KING) return 0;
		Talent royal = stands().get(t);
		if (royal == null && hero.armorAbility instanceof RatKingAbilities.RoyalWhim){
			Talent[] now = ((RatKingAbilities.RoyalWhim) hero.armorAbility).current().talents();
			for (int i = 0; i < WHIM.length && i < now.length; i++) if (now[i] == t) royal = WHIM[i];
		}
		return royal == null ? 0 : own(hero, royal);
	}

	private static int own( Hero hero, Talent t ){
		for (LinkedHashMap<Talent, Integer> tier : hero.talents){
			Integer n = tier.get(t);
			if (n != null) return n;
		}
		return 0;
	}

	//Talent.onTalentUpgraded: what the stood-for talents do when they are bought
	public static void talentUpgraded( Hero hero, Talent royal ){
		if (hero.heroClass != HeroClass.RAT_KING) return;
		for (Map.Entry<Talent, Talent> e : stands().entrySet()){
			if (e.getValue() == royal && (royal.maxPoints() < 3 || tierOf(royal) < 0 || active(hero, e.getKey()))) Talent.onTalentUpgraded(hero, e.getKey());
		}
	}

	private static int tierOf( Talent t ){
		for (int i = 0; i < CROWN.length; i++) if (CROWN[i] == t) return i;
		return -1;
	}

	private static boolean active( Hero hero, Talent t ){
		ArrayList<LinkedHashMap<Talent, Integer>> lists = new ArrayList<>();
		Talent.initSubclassTalents(hero.subClass, lists);
		return lists.get(2).containsKey(t);
	}

	//Talent.initSubclassTalents: the king keeps his own whichever crown he wears
	public static HeroSubClass talentSub( Hero hero ){
		return hero.heroClass == HeroClass.RAT_KING && hero.subClass != HeroSubClass.NONE ? HeroSubClass.KING : hero.subClass;
	}

	//------------------------------------------------------------------

	public static void initHero( Hero hero ){
		MagesStaff staff = new MagesStaff(new WandOfMagicMissile());
		(hero.belongings.weapon = staff).identify();
		staff.activate(hero);
		if (hero.belongings.armor != null) hero.belongings.armor.affixSeal(new BrokenSeal());
		CloakOfShadows cloak = new CloakOfShadows();
		(hero.belongings.artifact = cloak).identify();
		cloak.activate(hero);
		HolyTome tome = new HolyTome();
		(hero.belongings.misc = tome).identify();
		tome.activate(hero);
		SpiritBow bow = new SpiritBow();
		bow.identify().collect();
		new RoyalCrown().collect();
		Dungeon.quickslot.setSlot(0, bow);
		Dungeon.quickslot.setSlot(1, cloak);
		Dungeon.quickslot.setSlot(2, staff);
		Dungeon.quickslot.setSlot(3, tome);
		new ScrollOfUpgrade().identify();
		new PotionOfHealing().identify();
	}

	//the class whose subclass power is worn now
	public static HeroClass crownClass( Hero hero ){
		for (HeroClass cls : CLASSES) for (HeroSubClass s : cls.subClasses()) if (s == hero.subClass) return cls;
		return null;
	}

	public static HeroClass[] classes(){
		return CLASSES;
	}

	//TengusMask.choose
	public static HeroSubClass firstCrown( HeroSubClass way ){
		return way == HeroSubClass.KING ? HeroSubClass.BERSERKER : way;
	}

	public static void wear( Hero hero, HeroSubClass sub ){
		//nothing of the old power stays behind
		Buff.detach(hero, Berserk.class);
		Buff.detach(hero, Combo.class);
		Buff.detach(hero, Preparation.class);
		Buff.detach(hero, Momentum.class);
		Buff.detach(hero, SnipersMark.class);
		Buff.detach(hero, MonkEnergy.class);
		Buff.detach(hero, ThirdSubs.Chase.class);
		KindOfWeapon second = hero.belongings.secondWep;
		if (second != null && sub != HeroSubClass.CHAMPION){
			hero.belongings.secondWep = null;
			if (!second.collect()) Dungeon.level.drop(second, hero.pos);
		}
		ActionIndicator.clearAction();
		hero.subClass = sub;
		if (sub == HeroSubClass.ASSASSIN && hero.invisible > 0) Buff.affect(hero, Preparation.class);
		Item.updateQuickslot();
		Dungeon.observe();
	}

	//armor abilities that need nothing but the armor
	public static boolean worksAlone( ArmorAbility a ){
		return !(a instanceof ConjurerAbilities.Sacrifice) && !(a instanceof ConjurerAbilities.SoulSwap)
				&& !(a instanceof Trinity) && !(a instanceof PowerOfMany) && !(a instanceof AscendedForm);
	}
}
