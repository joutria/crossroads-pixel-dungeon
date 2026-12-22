package com.shatteredpixel.shatteredpixeldungeon.fork.fate;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkFloor;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;

import java.io.IOException;

/**
 * Heirlooms (an idea from FATE): when a hero dies, their best piece of gear is kept, and the
 * next hero finds it on the first floor, worn down to +1 at most and free of curses.
 * Stored in its own file, separate from SPD's bones.
 */
public class Heirloom {

	private static final String FILE = "fork_heirloom.dat";
	private static final String ITEM = "item";
	private static final String DEPTH = "depth";
	public static final int MAX_LEVEL = 1;

	//Hero.reallyDie, after the bones are left
	public static void heroDied( Hero hero ){
		if (!ForkSettings.on(ForkSettings.Feature.HEIRLOOM) || hero == null) return;
		Item best = null;
		for (Item i : new Item[]{ hero.belongings.weapon(), hero.belongings.armor(),
				hero.belongings.ring(), hero.belongings.artifact(), hero.belongings.misc() }){
			if (i == null || i instanceof MagesStaff || i.unique) continue;
			if (!(i instanceof KindOfWeapon || i instanceof Armor || i instanceof Ring || i instanceof Artifact)) continue;
			if (best == null || i.level() > best.level() || (i.level() == best.level() && i.value() > best.value())){
				best = i;
			}
		}
		if (best == null) return;
		Bundle b = new Bundle();
		b.put(ITEM, best);
		b.put(DEPTH, com.shatteredpixel.shatteredpixeldungeon.fork.regions.ForkRegions.displayDepth());
		try {
			FileUtils.bundleToFile(FILE, b);
		} catch (IOException e){
			//no heirloom this time
		}
	}

	//ForkFloor.decorate on the first floor of a new run: leaves the heirloom near the stairs
	public static void place( Level level ){
		if (!ForkSettings.on(ForkSettings.Feature.HEIRLOOM) || !FileUtils.fileExists(FILE)) return;
		Item item;
		int depth;
		try {
			Bundle b = FileUtils.bundleFromFile(FILE);
			item = (Item) b.get(ITEM);
			depth = b.getInt(DEPTH);
		} catch (Exception e){
			FileUtils.deleteFile(FILE);
			return;
		}
		FileUtils.deleteFile(FILE);
		if (item == null) return;
		if (item.level() > MAX_LEVEL) item.level(MAX_LEVEL);
		item.cursed = false;
		if (item instanceof Armor) ((Armor) item).glyph = ((Armor) item).glyph != null && ((Armor) item).glyph.curse() ? null : ((Armor) item).glyph;
		if (item instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon){
			com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon w = (com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon) item;
			if (w.enchantment != null && w.enchantment.curse()) w.enchantment = null;
		}
		HEIR_DEPTH = depth;
		ForkFloor.dropSomewhere(level, item);
		pending = item.name();
	}

	private static String pending = null;
	private static int HEIR_DEPTH = 0;

	//first time the hero looks around floor 1
	public static void announce(){
		if (pending != null){
			GLog.p(Messages.get(Heirloom.class, "found", pending, HEIR_DEPTH));
			pending = null;
		}
	}
}
