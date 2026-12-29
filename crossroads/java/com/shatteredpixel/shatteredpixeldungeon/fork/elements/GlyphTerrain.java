package com.shatteredpixel.shatteredpixeldungeon.fork.elements;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Brimstone;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Entanglement;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Flow;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Potential;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Stone;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

/**
 * What protects the hero from the floor itself: some armor glyphs shrug off the terrain that matches
 * them, and allies share those glyphs and the hero's immunity to fire, cold, gas and electricity.
 * Hooks: Char.isImmune, Armor.Glyph.desc and the terrains themselves.
 */
public class GlyphTerrain {

	public static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.GLYPH_TERRAIN);
	}

	//pets, summons, mercenaries and anything else on the hero's side
	private static boolean ally( Char ch ){
		return ch instanceof Mob && ch.alignment == Char.Alignment.ALLY && Dungeon.hero != null;
	}

	private static boolean has( Char ch, Class<? extends Armor.Glyph> glyph ){
		return on() && (ch.glyphLevel(glyph) >= 0 || ally(ch) && Dungeon.hero.glyphLevel(glyph) >= 0);
	}

	//Flow: no slipping on ice, and currents don't slow you
	public static boolean sureFooted( Char ch ){
		return has(ch, Flow.class);
	}

	//Stone: too heavy for a bat's wings or a gust of wind
	public static boolean anchored( Char ch ){
		return has(ch, Stone.class);
	}

	//Entanglement: earth doesn't hold back who wears it
	public static boolean wadesMud( Char ch ){
		return has(ch, Entanglement.class);
	}

	//Char.isImmune, once the char's own immunities have said no
	public static boolean immune( Char ch, Class<?> effect ){
		if (effect == null) return false;
		//Potential: soaks up the charge of electrified water
		if (effect == Electricity.class && has(ch, Potential.class)) return true;
		return environmental(effect) && ally(ch) && on() && Dungeon.hero.isImmune(effect);
	}

	private static boolean environmental( Class<?> effect ){
		return effect == Burning.class || effect == Frost.class || effect == Chill.class || effect == Corrosion.class
				|| Blob.class.isAssignableFrom(effect);
	}

	//Armor.Glyph.desc: a line on what the glyph does against the terrain, or nothing
	public static String note( Armor.Glyph glyph ){
		if (!on()) return "";
		String key;
		if (glyph instanceof Flow)              key = "flow";
		else if (glyph instanceof Stone)        key = "stone";
		else if (glyph instanceof Entanglement) key = "entanglement";
		else if (glyph instanceof Potential)    key = "potential";
		else if (glyph instanceof Brimstone)    key = "brimstone";
		else return "";
		return " " + Messages.get(GlyphTerrain.class, key);
	}
}
