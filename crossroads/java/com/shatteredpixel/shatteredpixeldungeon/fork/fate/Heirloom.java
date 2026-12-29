package com.shatteredpixel.shatteredpixeldungeon.fork.fate;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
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

	public static final String FILE = "fork_heirloom.dat"; //also in the local backup (ForkBackup)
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
		addOwner(best, hero);
		Bundle b = new Bundle();
		b.put(ITEM, best);
		b.put(DEPTH, com.shatteredpixel.shatteredpixeldungeon.fork.regions.ForkRegions.displayDepth());
		try {
			FileUtils.bundleToFile(FILE, b);
			placed = false; //this one is for the next run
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
		if (item == null){
			FileUtils.deleteFile(FILE);
			return;
		}
		if (item.level() > MAX_LEVEL) item.level(MAX_LEVEL);
		item.cursed = false;
		if (item instanceof Armor) ((Armor) item).glyph = ((Armor) item).glyph != null && ((Armor) item).glyph.curse() ? null : ((Armor) item).glyph;
		if (item instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon){
			com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon w = (com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon) item;
			if (w.enchantment != null && w.enchantment.curse()) w.enchantment = null;
		}
		//no room this time: the file stays for the next run
		if (!ForkFloor.dropSomewhere(level, item)) return;
		HEIR_DEPTH = depth;
		pending = item.name();
		placed = true;
	}

	//The heirloom lies on a floor that isn't saved yet. Its file stays until it is: if the game closes before,
	//the next run finds it
	private static boolean placed = false;

	//ForkQuests.reset: another run, or another save
	public static void reset(){
		placed = false;
	}

	//Dungeon.saveAll, once the run and its floor are written
	public static void saved(){
		if (!placed || !FileUtils.fileExists(GamesInProgress.gameFile(GamesInProgress.curSlot))) return;
		placed = false;
		FileUtils.deleteFile(FILE);
	}

	//---- the item's story: one line per hero who carried it, oldest first ----

	private static final java.util.WeakHashMap<Item, String[]> OWNERS = new java.util.WeakHashMap<>();
	private static final String STORY = "fork_heirloom_owners";
	private static final int MAX_OWNERS = 6;
	private static final int NAMES = 8;

	//kept as data, not as text, so it reads well in any language
	private static void addOwner( Item item, Hero hero ){
		int floor = com.shatteredpixel.shatteredpixeldungeon.fork.regions.ForkRegions.displayDepth();
		String line = hero.heroClass.name() + "|" + floor + "|" + (floor - 1) / 5;
		String[] old = OWNERS.get(item);
		int keep = old == null ? 0 : Math.min(old.length, MAX_OWNERS - 1);
		String[] all = new String[keep + 1];
		if (keep > 0) System.arraycopy(old, old.length - keep, all, 0, keep);
		all[keep] = line;
		OWNERS.put(item, all);
	}

	public static void store( Item item, Bundle bundle ){
		String[] owners = OWNERS.get(item);
		if (owners != null) bundle.put(STORY, owners);
	}

	public static void restore( Item item, Bundle bundle ){
		if (bundle.contains(STORY)) OWNERS.put(item, bundle.getStringArray(STORY));
	}

	//WndInfoItem
	public static String story( Item item ){
		String[] owners = OWNERS.get(item);
		if (owners == null || owners.length == 0) return "";
		StringBuilder s = new StringBuilder("\n\n");
		s.append(Messages.get(Heirloom.class, "story",
				Messages.get(Heirloom.class, "name_" + Math.abs(owners[0].hashCode() % NAMES))));
		for (String o : owners){
			String[] d = o.split("\\|");
			if (d.length < 3) continue;
			String hero;
			try {
				hero = Messages.titleCase(com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass.valueOf(d[0]).title());
			} catch (IllegalArgumentException e){
				hero = "?"; //a class this version doesn't know
			}
			s.append("\n").append(Messages.get(Heirloom.class, d[2].equals("0") ? "owner" : "owner_bosses", hero, d[1], d[2]));
		}
		return s.toString();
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
