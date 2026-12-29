package com.shatteredpixel.shatteredpixeldungeon.fork.route;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkHooks;
import com.shatteredpixel.shatteredpixeldungeon.fork.abyss.Abyss;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.ForkRegions;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkZones;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.UnstableSpellbook;
import com.shatteredpixel.shatteredpixeldungeon.items.Amulet;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfPassage;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.BeaconOfReturning;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.MiningLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.VaultLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.watabou.noosa.Game;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Travel from the route map to a floor the hero has already been to, using up one teleport item:
 * a scroll of teleportation, a scroll of passage or a beacon of returning.
 */
public class MapTravel {

	private static final Class<?>[] ITEMS = {
			ScrollOfTeleportation.class, ScrollOfPassage.class, BeaconOfReturning.class };

	//what the hero carries that can pay for a trip. Unknown scrolls are left out: listing them would identify them
	public static ArrayList<Item> items(){
		ArrayList<Item> list = new ArrayList<>();
		if (Dungeon.hero == null) return list;
		for (Class<?> cls : ITEMS){
			for (Item i : Dungeon.hero.belongings.backpack){
				if (i.getClass() == cls && (!(i instanceof Scroll) || ((Scroll) i).isKnown())){
					list.add(i);
					break;
				}
			}
		}
		return list;
	}

	//quest areas and echoes have their own ways in and out
	public static boolean canArrive( int floor ){
		int b = RouteMap.branch(floor);
		return floor != RouteMap.here() && RouteMap.visited(floor)
				&& (b == 0 || ForkRegions.isRegionBranch(b) || Abyss.is(b) || ForkZones.ofBranch(b) != null);
	}

	//why the hero can't leave right now, or null. The same places as SPD's own teleports between floors, except that
	//the new regions and the Abyss are fine to leave: only floors already visited can be reached, so none is skipped
	public static String blocked(){
		Hero hero = Dungeon.hero;
		if (hero == null || !hero.isAlive() || !hero.ready) return Messages.get(RouteMap.class, "busy");
		if (Dungeon.level.locked || Dungeon.level instanceof MiningLevel || Dungeon.level instanceof VaultLevel
				|| hero.belongings.getItem(Amulet.class) != null){
			return Messages.get(BeaconOfReturning.class, "preventing");
		}
		return null;
	}

	//why this item can't be used right now, or null: the same checks as reading or casting it
	public static String blocked( Item item ){
		Hero hero = Dungeon.hero;
		if (hero.buff(MagicImmune.class) != null) return Messages.get(item, "no_magic");
		if (item instanceof Scroll){
			if (hero.buff(Blindness.class) != null) return Messages.get(item, "blinded");
			UnstableSpellbook.bookRecharge book = hero.buff(UnstableSpellbook.bookRecharge.class);
			if (book != null && book.isCursed()) return Messages.get(item, "cursed");
		}
		return null;
	}

	public static boolean go( int floor, Item item ){
		Hero hero = Dungeon.hero;
		if (!canArrive(floor) || blocked() != null || blocked(item) != null
				|| !hero.belongings.backpack.contains(item)) return false;

		if (item instanceof Scroll) ForkHooks.scrollRead(item);
		BeaconOfReturning.BeaconTracker mark = hero.buff(BeaconOfReturning.BeaconTracker.class);
		if (item instanceof BeaconOfReturning && item.quantity() == 1 && mark != null){
			//the last beacon takes its mark with it, as when returning to it
			Notes.remove(Notes.Landmark.BEACON_LOCATION, mark.returnDepth);
			mark.detach();
		}
		item.detach(hero.belongings.backpack);
		Catalog.countUse(item.getClass());
		//beacons are brewed five from one scroll
		if (item instanceof Scroll || Random.Int(5) == 0) Talent.onScrollUsed(hero, hero.pos, 1f, item.getClass());

		Level.beforeTransition();
		Invisibility.dispel();
		InterlevelScene.mode = InterlevelScene.Mode.RETURN;
		InterlevelScene.returnDepth = RouteMap.depth(floor);
		InterlevelScene.returnBranch = RouteMap.branch(floor);
		InterlevelScene.returnPos = -1;
		Game.switchScene(InterlevelScene.class);
		return true;
	}
}
