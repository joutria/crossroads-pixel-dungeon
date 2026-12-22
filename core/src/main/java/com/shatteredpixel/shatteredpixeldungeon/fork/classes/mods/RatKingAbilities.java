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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barkskin;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.staffs.Summon;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import java.util.ArrayList;

/** Armor abilities of the Rat King. His third one is SPD's own Ratmogrify. */
public class RatKingAbilities {

	/** RKPD2's omni-ability: every use is another class's armor ability, and the next one is picked at random. */
	public static class RoyalWhim extends ArmorAbility {

		//what the armor had when the current ability was started; -1 when none was
		private float startedWith = -1;

		private ArmorAbility current;

		{
			baseChargeUse = 35f;
		}

		public ArmorAbility current(){
			if (current == null) pick();
			return current;
		}

		private void pick(){
			ArrayList<ArmorAbility> pool = new ArrayList<>();
			for (HeroClass cls : HeroClass.values()){
				if (cls == HeroClass.RAT_KING || !cls.isAvailable()) continue;
				for (ArmorAbility a : cls.armorAbilities()){
					if (RatKing.worksAlone(a) && (current == null || a.getClass() != current.getClass())) pool.add(a);
				}
			}
			current = Random.element(pool);
			Item.updateQuickslot();
		}

		//ClassArmor.execute goes through here when the button is pressed
		@Override
		public void use( ClassArmor armor, Hero hero ){
			startedWith = armor.charge;
			current().use(armor, hero);
		}

		//ClassArmor's charger, every turn: once the current ability was paid for, time for another
		public static void check( Hero hero, float charge ){
			if (!(hero.armorAbility instanceof RoyalWhim)) return;
			RoyalWhim whim = (RoyalWhim) hero.armorAbility;
			if (whim.startedWith < 0 || charge >= whim.startedWith) return;
			whim.startedWith = -1;
			whim.pick();
			GLog.i(Messages.get(RoyalWhim.class, "next", whim.current.name()));
		}

		@Override
		public boolean useTargeting(){
			return current().useTargeting();
		}

		@Override
		public int targetedPos( Char user, int dst ){
			return current().targetedPos(user, dst);
		}

		@Override
		public float chargeUse( Hero hero ){
			return current().chargeUse(hero);
		}

		@Override
		protected void activate( ClassArmor armor, Hero hero, Integer target ){
			//never reached, the current ability acts for it
		}

		@Override
		public String desc(){
			String txt = Messages.get(this, "desc");
			if (Dungeon.hero != null && Dungeon.hero.armorAbility == this) txt += "\n\n" + Messages.get(this, "current") + "\n_" + Messages.titleCase(current().name()) + ":_ " + current().desc();
			return txt;
		}

		@Override
		public int icon(){
			return HeroIcon.CUST + 45;
		}

		@Override
		public Talent[] talents(){
			return new Talent[]{ Talent.WHIM_FIRST, Talent.WHIM_SECOND, Talent.WHIM_THIRD, Talent.HEROIC_ENERGY };
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			if (current != null) bundle.put("current", current);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			if (bundle.contains("current")) current = (ArmorAbility) bundle.get("current");
		}
	}

	/** Loyal rats, with a trick that depends on which class's crown the king is wearing. */
	public static class RoyalGuard extends ArmorAbility {
		{
			baseChargeUse = 50f;
		}

		@Override
		protected void activate( ClassArmor armor, Hero hero, Integer target ){
			int come = ModClasses.callAllies(hero, Summon.RAT, 3 + hero.pointsInTalent(Talent.COURT_NUMBERS)/2,
					25 + 5*hero.pointsInTalent(Talent.COURT_TIME), 2 + 2*hero.pointsInTalent(Talent.COURT_TEETH));
			if (come == 0){
				GLog.w(Messages.get(this, "no_room"));
				return;
			}
			armor.charge -= chargeUse(hero);
			armor.updateQuickslot();
			HeroClass crown = RatKing.crownClass(hero);
			for (Char ch : ModClasses.alliesNear(hero.pos, 3)){
				if (crown == null) break;
				switch (crown){
					case WARRIOR:  ModClasses.shield(ch, ch.HT/2); break;
					case MAGE:     Buff.prolong(ch, Bless.class, 25f); break;
					case ROGUE:    Buff.affect(ch, Invisibility.class, 8f); break;
					case HUNTRESS: Buff.affect(ch, Barkskin.class).set(2 + hero.lvl/3, 2); break;
					case DUELIST:  Buff.prolong(ch, Adrenaline.class, 15f); break;
					case CLERIC:   ModClasses.heal(hero, hero.HT/10); break;
					default:
				}
			}
			hero.sprite.operate(hero.pos);
			Sample.INSTANCE.play(Assets.Sounds.CHALLENGE);
			Invisibility.dispel();
			hero.spendAndNext(Actor.TICK);
		}

		@Override
		public int icon(){
			return HeroIcon.CUST + 32;
		}

		@Override
		public Talent[] talents(){
			return new Talent[]{ Talent.COURT_NUMBERS, Talent.COURT_TEETH, Talent.COURT_TIME, Talent.HEROIC_ENERGY };
		}
	}
}
