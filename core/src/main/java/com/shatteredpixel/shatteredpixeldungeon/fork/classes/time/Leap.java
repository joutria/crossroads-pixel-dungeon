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
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.weapons.ThrownMelee;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.Dart;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;

import java.util.List;

/**
 * The Time Shifter throws a weapon, it goes through everyone in the line, and he is already standing where it falls,
 * with it in his hand. It never leaves him: a weapon that breaks still finishes the flight, and he lands with its sand.
 * It wears a found weapon a lot. The Minute Hand doesn't wear, so it costs hours.
 * The flight ends on the last safe free cell of the line: never in a chasm, a trap, fire or on top of someone.
 * Darts are too light, and "just throw" throws like everyone else.
 */
public class Leap {

	public static final int RANGE = 6;      //cells
	public static final int HOURS = 2;      //with the Minute Hand
	public static final int WEAR = 10;      //blows, a quarter of a new weapon
	public static final int THROWS = 2;     //of a thrown weapon

	public static final String AC_TOSS = "TIME_TOSS";

	//thrown without the leap, chosen with AC_TOSS
	private static Item tossed = null;

	public static boolean works( Hero hero, Item item ){
		return Hours.is(hero) && !(item instanceof Dart) && (item instanceof MinuteHand || Decay.wears(item));
	}

	static void execute( Hero hero, Item item, String action ){
		if (action.equals(Item.AC_THROW)) tossed = null;
		if (action.equals(AC_TOSS) && works(hero, item)){
			item.setCurrent(hero);
			tossed = item;
			item.doThrow(hero);
		}
	}

	/** Hook from EquipableItem.cast: true if the throw became a leap and there is nothing else to do. */
	public static boolean cast( final Hero hero, final Item item, int target ){
		if (!works(hero, item)) return false;
		if (tossed == item){
			tossed = null;
			return false;
		}
		if (target == hero.pos || Dungeon.level == null) return false;
		if (hero.rooted){
			PixelScene.shake(1, 1f);
			GLog.w(Messages.get(Leap.class, "rooted"));
			return true;
		}
		if (item instanceof MinuteHand && Hours.of(hero).hours() < HOURS){
			GLog.w(Messages.get(Leap.class, "no_hours", HOURS));
			return true;
		}

		Ballistica line = new Ballistica(hero.pos, target, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID);
		final List<Integer> flight = line.subPath(1, Math.min(line.dist, RANGE));
		if (flight.isEmpty()) return true; //a wall right in front

		int end = flight.get(flight.size() - 1);
		hero.busy();
		hero.sprite.zap(end);
		item.throwSound();
		final LeapFx fx = LeapFx.depart(hero, flight);
		((MissileSprite) hero.sprite.parent.recycle(MissileSprite.class)).reset(hero.sprite, end, item, new Callback() {
			@Override
			public void call(){
				land(hero, (Weapon) item, flight, fx);
			}
		});
		return true;
	}

	private static void land( Hero hero, Weapon wep, List<Integer> flight, LeapFx fx ){
		float time = wep.castDelay(hero, hero.pos);
		if (wep instanceof MinuteHand) Hours.of(hero).spendHours(HOURS);

		for (int cell : flight){
			Char ch = Actor.findChar(cell);
			if (ch instanceof Mob && ch.alignment == Char.Alignment.ENEMY && hero.isAlive()) pierce(hero, ch, wep);
		}
		Invisibility.dispel();
		if (!hero.isAlive()){
			fx.show();
			return;
		}

		//the fallen leave their cell free
		for (int i = flight.size() - 1; i >= 0; i--){
			if (!safe(flight.get(i))) continue;
			put(hero, flight.get(i));
			Dungeon.level.occupyCell(hero);
			Dungeon.observe();
			GameScene.updateFog();
			break;
		}
		fx.arrive();

		if (wep instanceof MissileWeapon){
			Decay.wearThrown(hero, (MissileWeapon) wep, THROWS);
		} else if (Decay.wears(wep)){
			Decay.wear(hero, wep, WEAR);
			if (Decay.spent(wep)) Decay.crumble(hero, wep, true);
		}
		Item.updateQuickslot();
		if (hero.isAlive()) hero.spendAndNext(time);
	}

	/** Moves him at once. How it looks is up to LeapFx. */
	static void put( Hero hero, int cell ){
		hero.sprite.interruptMotion();
		hero.move(cell, false);
		hero.sprite.interruptMotion();
		hero.sprite.place(hero.pos);
	}

	private static void pierce( Hero hero, Char enemy, Weapon wep ){
		if (wep instanceof MissileWeapon){
			KindOfWeapon before = hero.belongings.thrownWeapon;
			hero.belongings.thrownWeapon = wep;
			hero.attack(enemy);
			hero.belongings.thrownWeapon = before;
		} else {
			KindOfWeapon before = hero.belongings.abilityWeapon;
			hero.belongings.abilityWeapon = wep;
			hero.attack(enemy, ThrownMelee.factor((MeleeWeapon) wep), 0, 1f);
			hero.belongings.abilityWeapon = before;
		}
	}

	private static boolean safe( int cell ){
		return Dungeon.level.passable[cell] && !Dungeon.level.avoid[cell] && !Dungeon.level.pit[cell]
				&& Actor.findChar(cell) == null && Blob.volumeAt(cell, Fire.class) == 0;
	}

	public static String info( Item item ){
		if (!works(Dungeon.hero, item)) return "";
		String txt = " " + (item instanceof MinuteHand ? Messages.get(Leap.class, "info_hand", HOURS) : Messages.get(Leap.class, "info"));
		if (!(item instanceof MeleeWeapon)) return txt;
		//found weapons hit harder in these hands
		float power = item instanceof MinuteHand ? 1f : Decay.POWER;
		return txt + " " + Messages.get(Leap.class, "info_damage", Math.round(ThrownMelee.damage((MeleeWeapon) item, false)*power),
				Math.round(ThrownMelee.damage((MeleeWeapon) item, true)*power));
	}
}
