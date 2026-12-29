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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods.ModClasses;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.Sockets;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.UniqueGrowth;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.Dart;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Every weapon that isn't unique ages in the Time Shifter's hands: it hits harder, crumbles after a number of blows
 * and can't be repaired. What is left of it is sand, more of it if it had upgrades.
 * The wear is kept in Weapon.forkWear, from 0 to 1, so it survives being dropped, sold or transmuted.
 * Thrown weapons use the durability they already have, which goes down faster.
 */
public class Decay {

	public static final float POWER = 1.25f;
	public static final int BLOWS = 40, BLOWS_PER_LEVEL = 5;
	public static final int SAND_PER_LEVEL = 6, THROWN_SAND_PER_LEVEL = 2;
	public static final int DART_THROWS = 12;
	private static final float WORN = 0.9999f; //adding fractions falls a little short of 1

	public static final String AC_BREAK = "TIME_BREAK";

	public static boolean wears( Object item ){
		if (!(item instanceof Weapon) || ((Item) item).unique || UniqueGrowth.grows(item)) return false;
		return item instanceof MeleeWeapon
				|| (item instanceof MissileWeapon && !(item instanceof SpiritBow.SpiritArrow));
	}

	private static float lasting( Hero hero ){
		float multi = 1f + 0.15f*hero.pointsInTalent(Talent.TIME_GOOD_STEEL);
		return hero.subClass == HeroSubClass.SWIFTHAND ? multi/1.5f : multi;
	}

	//blows that a melee weapon lasts from new
	public static float life( Hero hero, Weapon wep ){
		return (BLOWS + BLOWS_PER_LEVEL*Math.max(0, wep.trueLevel())) * lasting(hero);
	}

	//MissileWeapon.durabilityPerUse: how many throws one lasts
	public static float thrownUses( MissileWeapon wep, float uses ){
		Hero hero = Dungeon.hero;
		if (!Hours.is(hero) || !wears(wep)) return uses;
		//tipped darts are already used up by one or two throws
		if (wep instanceof Dart) return wep.getClass() == Dart.class ? DART_THROWS * lasting(hero) : uses;
		return Math.max(1f, uses/2f * lasting(hero));
	}

	//what it leaves when it crumbles
	public static int sand( Hero hero, Weapon wep ){
		if (wep instanceof Dart) return 0;
		int lvl = Math.max(0, wep.trueLevel());
		int sand = wep instanceof MissileWeapon ? 1 + THROWN_SAND_PER_LEVEL*lvl : ((MeleeWeapon) wep).tier + 1 + SAND_PER_LEVEL*lvl;
		return hero.subClass == HeroSubClass.SWIFTHAND ? sand + 1 : sand;
	}

	//Hours.attackProc
	static void blow( Hero hero, Weapon wep ){
		if (!(wep instanceof MeleeWeapon)) return;
		if (!wep.levelKnown && hero.hasTalent(Talent.TIME_APPRAISER)
				&& ++wep.forkBlows >= (hero.pointsInTalent(Talent.TIME_APPRAISER) == 1 ? 8 : 4)){
			wep.identify();
			GLog.p(Messages.get(Weapon.class, "identify"));
		}
		wear(hero, wep, 1);
	}

	static void wear( Hero hero, Weapon wep, float blows ){
		float before = wep.forkWear;
		wep.forkWear += blows / life(hero, wep);
		if (wep.forkWear >= WORN) return; //settle() breaks it once the blow is over
		if (before < 0.9f && wep.forkWear >= 0.9f) GLog.n(Messages.get(Decay.class, "warn_10", wep.name()));
		else if (before < 0.5f && wep.forkWear >= 0.5f) GLog.w(Messages.get(Decay.class, "warn_50", wep.name()));
	}

	//MeleeWeapon.onThrow: a plain throw can be its last blow, and then nothing falls to the floor
	public static boolean brokeInFlight( Hero hero, MeleeWeapon wep ){
		if (!Hours.is(hero) || !wears(wep) || !spent(wep)) return false;
		crumble(hero, wep, true);
		return true;
	}

	static boolean spent( Item wep ){
		return wep instanceof MeleeWeapon && ((Weapon) wep).forkWear >= WORN;
	}

	//after each blow, never in the middle of one: breaks what has no blows left
	static void settle( Hero hero ){
		if (!Hours.is(hero)) return;
		if (spent(hero.belongings.weapon) && wears(hero.belongings.weapon)) crumble(hero, (Weapon) hero.belongings.weapon, true);
	}

	//all: the whole of its sand, half if broken on purpose
	static void crumble( Hero hero, Weapon wep, boolean all ){
		int amount = sand(hero, wep) * (wep instanceof MissileWeapon ? wep.quantity() : 1);
		if (!all) amount = (amount + 1) / 2;

		Dungeon.quickslot.clearItem(wep);
		if (hero.belongings.weapon == wep) hero.belongings.weapon = null;
		else if (hero.belongings.contains(wep)) wep.detachAll(hero.belongings.backpack);
		Sockets.giveBack(Sockets.removeAll(wep));

		GLog.n(Messages.get(Decay.class, all ? "crumbled" : "broken", wep.name()));
		Hours h = Hours.of(hero);
		h.addSand(amount);
		h.crumbled(wep);
		if (hero.sprite != null) hero.sprite.centerEmitter().burst(Speck.factory(Speck.DUST), 8);
		Sample.INSTANCE.play(Assets.Sounds.SHATTER, 0.8f, 1.3f);

		int shrapnel = hero.pointsInTalent(Talent.TIME_SHRAPNEL);
		if (shrapnel > 0){
			for (Char ch : ModClasses.enemiesNear(hero.pos, 1)){
				ch.damage(Random.NormalIntRange(3, 6)*shrapnel + hero.lvl/3, hero);
			}
		}
		ModClasses.shield(hero, hero.pointsInTalent(Talent.TIME_SECOND_WIND) * (3 + hero.lvl/3));
		Item.updateQuickslot();
	}

	//MissileWeapon.rangedHit: one more throw
	public static void thrownWorn( MissileWeapon wep ){
		if (!Hours.is(Dungeon.hero) || !wears(wep) || wep.durabilityLeft() > 0) return;
		Hours.of(Dungeon.hero).addSand(sand(Dungeon.hero, wep));
	}

	//a leap wears the one on top of the pile, without it leaving the hand
	static void wearThrown( Hero hero, MissileWeapon wep, int uses ){
		float left = wep.durabilityLeft() - uses*wep.durabilityPerUse();
		if (left > 0){
			wep.damage(uses*wep.durabilityPerUse());
			return;
		}
		int sand = sand(hero, wep);
		GLog.n(Messages.get(Decay.class, "crumbled", wep.name()));
		if (wep.quantity() <= 1){
			Dungeon.quickslot.clearItem(wep);
			wep.detachAll(hero.belongings.backpack);
		} else {
			wep.quantity(wep.quantity() - 1);
			wep.repair(MissileWeapon.MAX_DURABILITY);
		}
		Hours.of(hero).addSand(sand);
		Item.updateQuickslot();
	}

	//ForkHooks.transmuted: a new shape doesn't make it young again
	public static void copyWear( Item from, Item to ){
		if (from instanceof MeleeWeapon && to instanceof MeleeWeapon) ((Weapon) to).forkWear = ((Weapon) from).forkWear;
	}

	// *** buttons and description ***

	//a cursed weapon can't be broken to get rid of it, but it crumbles like the rest
	private static boolean canBreak( Hero hero, Item item ){
		return Hours.is(hero) && wears(item) && !(item instanceof Dart) && hero.belongings.contains(item)
				&& !(item.cursed && item.isEquipped(hero));
	}

	public static void actions( Hero hero, Item item, ArrayList<String> actions ){
		if (canBreak(hero, item)) actions.add(AC_BREAK);
		if (Leap.works(hero, item)) actions.add(Leap.AC_TOSS);
	}

	public static void execute( Hero hero, Item item, String action ){
		if (action.equals(AC_BREAK) && canBreak(hero, item)) askBreak(hero, (Weapon) item);
		Leap.execute(hero, item, action);
	}

	private static void askBreak( final Hero hero, final Weapon wep ){
		int sand = (sand(hero, wep)*(wep instanceof MissileWeapon ? wep.quantity() : 1) + 1)/2;
		//its level would be given away by the amount
		String desc = wep.levelKnown ? Messages.get(Decay.class, "ask", sand) : Messages.get(Decay.class, "ask_unknown");
		GameScene.show(new WndOptions(new ItemSprite(wep), Messages.titleCase(wep.title()), desc,
				Messages.get(Decay.class, "yes"), Messages.get(Decay.class, "no")){
			@Override
			protected void onSelect( int index ){
				if (index != 0 || !canBreak(hero, wep)) return;
				crumble(hero, wep, false);
				hero.sprite.operate(hero.pos);
				hero.spendAndNext(Actor.TICK);
			}
		});
	}

	public static String info( Item item ){
		Hero hero = Dungeon.hero;
		if (!Hours.is(hero) || !wears(item)) return "";
		Weapon wep = (Weapon) item;
		if (wep instanceof Dart) return "\n\n" + Messages.get(Decay.class, "info_dart");
		String txt = "\n\n";
		if (wep instanceof MeleeWeapon){
			int left = Math.max(1, Math.round((1f - wep.forkWear) * (wep.levelKnown ? life(hero, wep) : BLOWS*lasting(hero))));
			txt += Messages.get(Decay.class, "info", left);
		} else {
			txt += Messages.get(Decay.class, "info_thrown");
		}
		return txt + " " + (wep.levelKnown ? Messages.get(Decay.class, "info_sand", sand(hero, wep)) : Messages.get(Decay.class, "info_sand_unknown"));
	}
}
