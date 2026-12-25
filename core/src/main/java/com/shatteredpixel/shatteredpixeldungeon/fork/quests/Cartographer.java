package com.shatteredpixel.shatteredpixeldungeon.fork.quests;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.relics.IlsaCompass;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkZones;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

/**
 * The Cartographer sells a map of the floor she is on, Scrolls of Magic Mapping to take
 * along, and for free tells you where this region's hidden zone opens.
 */
public class Cartographer extends QuestNPC {

	{
		spriteClass = NpcSprites.Cartographer.class;
	}

	public static int mapPrice(){
		return 50 + 8 * Dungeon.depth;
	}

	public static int scrollPrice(){
		return 110 + 12 * Dungeon.depth;
	}

	@Override
	protected void talk() {
		if (ForkQuests.get("cartographer") == 0){
			ForkQuests.set("cartographer", 1);
			ForkQuests.log("cartographer", Dungeon.depth);
		}
		//she knows that compass from her great-grandfather's drawings, and where it leads
		if (IlsaCompass.carried(Dungeon.hero)){
			say("ilsa_compass");
			return;
		}
		onlyIf(Dungeon.gold >= mapPrice(), Dungeon.gold >= scrollPrice());
		ask(txt("hello") + "\n\n" + txt("gold", Dungeon.gold), new OptionHandler() {
			@Override
			public void onPick( int index ) {
				if (index == 0) sellMap();
				else if (index == 1) sellScroll();
				else if (index == 2) rumour();
			}
		}, txt("opt_map", mapPrice()), txt("opt_scroll", scrollPrice()), txt("opt_zone"), txt("opt_bye"));
	}

	private void sellMap(){
		int price = mapPrice();
		if (Dungeon.gold < price){
			GLog.w(Messages.get(Cartographer.class, "no_gold"));
			return;
		}
		Dungeon.gold -= price;
		revealFloor();
		say("mapped");
	}

	//the whole layout of this floor, like a Scroll of Magic Mapping
	public static void revealFloor(){
		int length = Dungeon.level.length();
		for (int i = 0; i < length; i++){
			if (Dungeon.level.discoverable[i]){
				Dungeon.level.mapped[i] = true;
				int terr = Dungeon.level.map[i];
				if ((Terrain.flags[terr] & Terrain.SECRET) != 0){
					Dungeon.level.discover(i);
				}
			}
		}
		GameScene.updateMap();
		GameScene.updateFog();
		Sample.INSTANCE.play(Assets.Sounds.READ);
	}

	private void sellScroll(){
		int price = scrollPrice();
		if (Dungeon.gold < price){
			GLog.w(Messages.get(Cartographer.class, "no_gold"));
			return;
		}
		Dungeon.gold -= price;
		ScrollOfMagicMapping s = new ScrollOfMagicMapping();
		s.identify();
		give(s);
	}

	//where the zone of this region opens, if it is switched on
	private void rumour(){
		int depth = Dungeon.depth;
		ForkZones.Zone z = null;
		for (ForkZones.Zone zone : ForkZones.Zone.values()){
			if (zone.on() && depth <= zone.doorDepth && (z == null || zone.doorDepth < z.doorDepth)){
				z = zone;
			}
		}
		if (z == null){
			say("no_zone");
			return;
		}
		String zoneName = Messages.get(ForkZones.class, "name_" + z.id);
		say("zone_at", zoneName, com.shatteredpixel.shatteredpixeldungeon.fork.regions.ForkRegions.displayDepth(z.doorDepth, 0), Messages.get(ForkZones.class, "hint_" + z.lock.name().toLowerCase(java.util.Locale.ROOT)));
	}
}
