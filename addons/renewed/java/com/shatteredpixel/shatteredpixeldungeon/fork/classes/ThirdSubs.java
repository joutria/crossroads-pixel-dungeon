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

package com.shatteredpixel.shatteredpixeldungeon.fork.classes;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Drowsy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicalSleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTransmutation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ExoticScroll;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;
import java.util.Arrays;

/**
 * A third subclass for each of the first four SPD classes, from Renewed PD:
 * Knight (Warrior), Scribe (Mage), Crawler (Rogue) and Chaser (Huntress).
 */
public class ThirdSubs {

	public static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.THIRD_SUBCLASSES);
	}

	//HeroClass.subClasses: the third one is only offered while the switch is on
	public static HeroSubClass[] offered( HeroClass cls, HeroSubClass[] all ){
		return all.length <= 2 || on() ? all : Arrays.copyOf(all, 2);
	}

	private static boolean is( Char ch, HeroSubClass sub ){
		return ch instanceof Hero && ((Hero) ch).subClass == sub;
	}

	//Hero.attackProc (through ForkHooks)
	public static int attackProc( Hero hero, Char enemy, int damage ){
		boolean ranged = hero.belongings.attackingWeapon() instanceof MissileWeapon;
		switch (hero.subClass){
			case KNIGHT: {
				int foes = hero.visibleEnemies();
				if (foes <= 1){
					damage = Math.round(damage * (1.2f + 0.05f*hero.pointsInTalent(Talent.KNIGHT_DUEL)));
				} else if (foes >= 4){
					damage = Math.round(damage * 0.9f);
				}
				Riposte riposte = hero.buff(Riposte.class);
				if (riposte != null && !ranged){
					damage = Math.round(damage * (1f + 0.15f*hero.pointsInTalent(Talent.KNIGHT_RIPOSTE)));
					riposte.detach();
				}
				break;
			}
			case CRAWLER:
				if (hero.invisible > 0){
					damage = Math.round(damage * (1f + 0.15f*hero.pointsInTalent(Talent.CRAWLER_AMBUSH)));
				}
				break;
			case CHASER:
				if (hero.buff(Chase.class) != null){
					damage = Math.round(damage * (1.15f + 0.05f*hero.pointsInTalent(Talent.CHASER_SCENT)));
				}
				//the hit itself also counts, so a first strong hit starts the chase
				if (enemy.HP - damage < enemy.HT/2f){
					Buff.prolong(hero, Chase.class, (ranged ? 6f : 4f) + hero.pointsInTalent(Talent.CHASER_SECOND_WIND));
				}
				break;
		}
		return damage;
	}

	//Hero.damage before anything is applied (through ForkHooks)
	public static int incomingDamage( Hero hero, int dmg ){
		if (dmg <= 0 || hero.subClass != HeroSubClass.KNIGHT) return dmg;
		float size = dmg / (float) hero.HT;
		if (size < 0.1f) return dmg;
		//hits of 10% of max health lose 10%, hits of 30% or more lose 25%
		float cut = 0.1f + 0.15f*Math.min(1f, (size - 0.1f) / 0.2f);
		cut += 0.05f*hero.pointsInTalent(Talent.KNIGHT_BULWARK);
		if (hero.hasTalent(Talent.KNIGHT_RIPOSTE)) Buff.prolong(hero, Riposte.class, 5f);
		return Math.max(1, Math.round(dmg * (1f - cut)));
	}

	//ForkClasses.speedMulti
	public static float speedMulti( Hero hero ){
		if (hero.subClass == HeroSubClass.CHASER && hero.buff(Chase.class) != null) return 1.25f;
		if (hero.subClass == HeroSubClass.CRAWLER && hero.invisible > 0){
			return 1f + 0.15f*hero.pointsInTalent(Talent.CRAWLER_SLIP);
		}
		return 1f;
	}

	//Weapon.Enchantment and Armor.Glyph proc chance
	public static float procMulti( Char ch ){
		if (!is(ch, HeroSubClass.SCRIBE)) return 1f;
		return 1.25f + 0.15f*((Hero) ch).pointsInTalent(Talent.SCRIBE_RUNES);
	}

	//Weapon.upgrade and Armor.upgrade: a scribe never loses an enchantment or glyph
	public static boolean keepsRunes(){
		return is(Dungeon.hero, HeroSubClass.SCRIBE);
	}

	//ForkHooks.scrollRead
	public static void scrollRead( Item item ){
		Hero hero = Dungeon.hero;
		if (!is(hero, HeroSubClass.SCRIBE) || !(item instanceof Scroll)) return;
		Buff.affect(hero, SteadyMind.class, 3f);
		if (hero.hasTalent(Talent.SCRIBE_WARD)){
			int shield = hero.pointsInTalent(Talent.SCRIBE_WARD) * (3 + hero.lvl/4);
			Buff.affect(hero, Barrier.class).setShield(shield);
			hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(shield), FloatingText.SHIELDING);
		}
		if (common((Scroll) item) && Random.Float() < 0.08f*hero.pointsInTalent(Talent.SCRIBE_INK)){
			Scroll copy = (Scroll) Reflection.newInstance(item.getClass());
			if (!copy.collect()) Dungeon.level.drop(copy, hero.pos);
			GLog.p(Messages.get(ThirdSubs.class, "copied"));
		}
	}

	//scrolls worth a lot can't be copied for free
	private static boolean common( Scroll scroll ){
		return !(scroll instanceof ExoticScroll) && !(scroll instanceof ScrollOfUpgrade)
				&& !(scroll instanceof ScrollOfTransmutation) && !scroll.unique
				&& Generator.Category.SCROLL.classes != null
				&& Arrays.asList(Generator.Category.SCROLL.classes).contains(scroll.getClass());
	}

	//Door.enter and ForkHooks.levelSwitched
	public static void slippedIn( Hero hero, boolean newFloor ){
		if (hero == null || hero.subClass != HeroSubClass.CRAWLER || hero.buff(CrawlCooldown.class) != null) return;
		if (!newFloor && hero.visibleEnemies() > 0) return;
		Buff.affect(hero, Invisibility.class, 5f + 2f*hero.pointsInTalent(Talent.CRAWLER_LONG));
		Buff.affect(hero, CrawlCooldown.class, CrawlCooldown.DURATION);
	}

	//Mob.die (through ForkHooks)
	public static void mobDied( Mob mob, Object cause ){
		Hero hero = Dungeon.hero;
		if (hero == null || !hero.isAlive() || cause != hero || mob.alignment != Char.Alignment.ENEMY) return;
		if (hero.subClass == HeroSubClass.CHASER && hero.hasTalent(Talent.CHASER_TROPHY) && hero.buff(Chase.class) != null){
			int shield = hero.pointsInTalent(Talent.CHASER_TROPHY) * (2 + hero.lvl/5);
			Buff.affect(hero, Barrier.class).setShield(shield);
			hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(shield), FloatingText.SHIELDING);
		}
	}

	public static float stealthBonus( Hero hero ){
		return hero.subClass == HeroSubClass.CRAWLER ? 2 : 0;
	}

	public static class Riposte extends FlavourBuff {
		{ type = buffType.POSITIVE; }
		@Override public int icon(){ return BuffIndicator.WEAPON; }
		@Override public void tintIcon( Image icon ){ icon.hardlight(1f, 0.5f, 0.3f); }
		@Override public float iconFadePercent(){ return Math.max(0, (5f - visualcooldown()) / 5f); }
	}

	public static class Chase extends FlavourBuff {
		{ type = buffType.POSITIVE; }
		@Override public int icon(){ return BuffIndicator.HASTE; }
		@Override public void tintIcon( Image icon ){ icon.hardlight(1f, 0.6f, 0.2f); }
		@Override public float iconFadePercent(){ return Math.max(0, (6f - visualcooldown()) / 6f); }
	}

	//the scroll's own drawbacks don't reach the scribe
	public static class SteadyMind extends FlavourBuff {
		{
			type = buffType.POSITIVE;
			immunities.add(Blindness.class);
			immunities.add(Weakness.class);
			immunities.add(Drowsy.class);
			immunities.add(MagicalSleep.class);
			immunities.add(Amok.class);
			immunities.add(Vertigo.class);
		}
	}

	public static class CrawlCooldown extends FlavourBuff {
		public static final float DURATION = 30f;
		@Override public int icon(){ return BuffIndicator.TIME; }
		@Override public void tintIcon( Image icon ){ icon.hardlight(0.3f, 0.3f, 0.4f); }
		@Override public float iconFadePercent(){ return Math.max(0, visualcooldown() / DURATION); }
	}
}
