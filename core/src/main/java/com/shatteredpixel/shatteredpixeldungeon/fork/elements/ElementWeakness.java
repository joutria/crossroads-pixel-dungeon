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

package com.shatteredpixel.shatteredpixeldungeon.fork.elements;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Inferno;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Crab;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CrystalMimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM100;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM200;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM300;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Elemental;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.FungalCore;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.FungalSentry;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.FungalSpinner;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Golem;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Goo;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GreatCrab;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Guard;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.HermitCrab;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Piranha;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RotHeart;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RotLasher;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Scorpio;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Slime;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Snake;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Spinner;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Statue;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Swarm;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Potential;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFireblast;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLightning;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Blazing;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Shocking;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.ShockingDart;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;

import java.util.ArrayList;
import java.util.LinkedHashMap;

/**
 * Per-enemy elemental weaknesses on top of SPD's immunity/resistance sets.
 * A weak enemy takes +50% damage from that element. Anything standing in water
 * (and not flying) also takes +50% from shock, hero included.
 */
public class ElementWeakness {

	public enum Element {
		FIRE  ( Burning.class, Fire.class, Inferno.class, Steam.class, WandOfFireblast.class, Blazing.class,
				Elemental.FireElemental.class ),
		FROST ( WandOfFrost.class, Elemental.FrostElemental.class ),
		SHOCK ( Electricity.class, WandOfLightning.class, Shocking.class, Potential.class, ShockingDart.class,
				Elemental.ShockElemental.class ),
		GAS   ( com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CorrosiveGas.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion.class );

		private final Class<?>[] sources;

		Element( Class<?>... sources ){
			this.sources = sources;
		}

		public boolean matches( Object src ){
			if (src == null) return false;
			Class<?> c = src instanceof Class ? (Class<?>) src : src.getClass();
			for (Class<?> s : sources){
				if (s.isAssignableFrom(c)) return true;
			}
			return false;
		}

		public static Element of( Object src ){
			for (Element e : values()){
				if (e.matches(src)) return e;
			}
			return null;
		}
	}

	public static final float WEAK_BONUS = 0.5f;
	public static final float WET_SHOCK_BONUS = 0.5f;

	//checked in order; subclasses inherit (e.g. DM-201 from DM-200)
	private static final LinkedHashMap<Class<? extends Char>, Element> WEAKNESSES = new LinkedHashMap<>();
	static {
		//fire: slimes, plants, fungi, insects, wooden mimics, frost elementals
		WEAKNESSES.put(Slime.class,                     Element.FIRE); //also Caustic Slime
		WEAKNESSES.put(Goo.class,                       Element.FIRE);
		WEAKNESSES.put(RotLasher.class,                 Element.FIRE);
		WEAKNESSES.put(RotHeart.class,                  Element.FIRE);
		WEAKNESSES.put(FungalSentry.class,              Element.FIRE);
		WEAKNESSES.put(FungalSpinner.class,             Element.FIRE);
		WEAKNESSES.put(FungalCore.class,                Element.FIRE);
		WEAKNESSES.put(Spinner.class,                   Element.FIRE);
		WEAKNESSES.put(Swarm.class,                     Element.FIRE);
		WEAKNESSES.put(Elemental.FrostElemental.class,  Element.FIRE);

		//shock: machines, metal, sea creatures
		WEAKNESSES.put(Golem.class,                     Element.SHOCK);
		WEAKNESSES.put(DM100.class,                     Element.SHOCK);
		WEAKNESSES.put(DM200.class,                     Element.SHOCK); //also DM-201
		WEAKNESSES.put(DM300.class,                     Element.SHOCK);
		WEAKNESSES.put(Statue.class,                    Element.SHOCK); //also Armored Statue
		WEAKNESSES.put(Guard.class,                     Element.SHOCK);
		WEAKNESSES.put(Crab.class,                      Element.SHOCK);
		WEAKNESSES.put(GreatCrab.class,                 Element.SHOCK);
		WEAKNESSES.put(HermitCrab.class,                Element.SHOCK);
		WEAKNESSES.put(Piranha.class,                   Element.SHOCK); //also Phantom Piranha

		//frost: cold-blooded creatures and fire elementals
		WEAKNESSES.put(Snake.class,                     Element.FROST);
		WEAKNESSES.put(Scorpio.class,                   Element.FROST); //also Acidic Scorpio
		WEAKNESSES.put(Elemental.FireElemental.class,   Element.FROST);
		WEAKNESSES.put(com.shatteredpixel.shatteredpixeldungeon.fork.zones.Salamander.class,    Element.FROST);
		WEAKNESSES.put(com.shatteredpixel.shatteredpixeldungeon.fork.zones.AshBat.class,        Element.FROST);
		WEAKNESSES.put(com.shatteredpixel.shatteredpixeldungeon.fork.zones.MagmaColossus.class, Element.FROST);

		//the fork's newer enemies, as in the zones design
		WEAKNESSES.put(com.shatteredpixel.shatteredpixeldungeon.fork.mobs.MudSlug.class,        Element.FIRE);
		WEAKNESSES.put(com.shatteredpixel.shatteredpixeldungeon.fork.mobs.Leech.class,          Element.SHOCK);
		WEAKNESSES.put(com.shatteredpixel.shatteredpixeldungeon.fork.zones.ElectricEel.class,   Element.FROST);
		WEAKNESSES.put(com.shatteredpixel.shatteredpixeldungeon.fork.zones.EelMother.class,     Element.FROST);
		WEAKNESSES.put(com.shatteredpixel.shatteredpixeldungeon.fork.mobs.MadAlchemist.class,   Element.FIRE);
		WEAKNESSES.put(com.shatteredpixel.shatteredpixeldungeon.fork.mobs.GuardDog.class,       Element.GAS);
		WEAKNESSES.put(com.shatteredpixel.shatteredpixeldungeon.fork.zones.InfectedPatient.class, Element.FIRE);
		WEAKNESSES.put(com.shatteredpixel.shatteredpixeldungeon.fork.zones.PlagueDoctor.class,  Element.FIRE);
		WEAKNESSES.put(com.shatteredpixel.shatteredpixeldungeon.fork.zones.GasKeeper.class,     Element.SHOCK);
		WEAKNESSES.put(com.shatteredpixel.shatteredpixeldungeon.fork.mobs.MinerMole.class,      Element.GAS);
		WEAKNESSES.put(com.shatteredpixel.shatteredpixeldungeon.fork.mobs.Gargoyle.class,       Element.SHOCK);
		WEAKNESSES.put(com.shatteredpixel.shatteredpixeldungeon.fork.zones.FrostWraith.class,   Element.FIRE);
		WEAKNESSES.put(com.shatteredpixel.shatteredpixeldungeon.fork.zones.FrostGuardian.class, Element.FIRE);
		WEAKNESSES.put(com.shatteredpixel.shatteredpixeldungeon.fork.mobs.Shade.class,          Element.FIRE);
	}

	private static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.ELEMENT_WEAKNESS);
	}

	public static Element weaknessOf( Char ch ){
		if (ch instanceof CrystalMimic) return null; //crystal, not wood
		if (ch instanceof Mimic) return Element.FIRE;
		for (Class<? extends Char> c : WEAKNESSES.keySet()){
			if (c.isInstance(ch)) return WEAKNESSES.get(c);
		}
		return null;
	}

	private static boolean wet( Char ch ){
		return Dungeon.level != null && !ch.flying && Dungeon.level.water[ch.pos];
	}

	/**
	 * Hook from Char.damage, after resistances: damage multiplier for elemental weakness.
	 */
	public static float multiplier( Char ch, Object src ){
		if (!on() || ch == null || src == null) return 1f;
		Element e = Element.of(src);
		if (e == null) return 1f;

		float multi = 1f;
		boolean weak = weaknessOf(ch) == e;
		if (weak){
			multi += WEAK_BONUS;
			if (!(src instanceof Buff) && ch.alignment == Char.Alignment.ENEMY){
				com.shatteredpixel.shatteredpixeldungeon.fork.oaths.Oaths.weakHit();
			}
		}
		if (e == Element.SHOCK && wet(ch)) multi += WET_SHOCK_BONUS;

		//visible feedback for direct hits (not every tick of burning)
		if (multi > 1f && !(src instanceof Buff) && ch.sprite != null
				&& Dungeon.level != null && Dungeon.level.heroFOV[ch.pos]){
			ch.sprite.showStatus(CharSprite.WARNING, Messages.get(ElementWeakness.class, weak ? "weak" : "wet"));
		}
		return multi;
	}

	//extra description lines for an enemy
	public static ArrayList<String> notes( Char ch ){
		ArrayList<String> notes = new ArrayList<>();
		if (!on()) return notes;
		Element e = weaknessOf(ch);
		if (e != null){
			notes.add(Messages.get(ElementWeakness.class, "weak_" + e.name().toLowerCase()));
		}
		return notes;
	}
}
