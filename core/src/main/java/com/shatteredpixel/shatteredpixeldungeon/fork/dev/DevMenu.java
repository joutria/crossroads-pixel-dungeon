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


package com.shatteredpixel.shatteredpixeldungeon.fork.dev;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blizzard;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ConfusionGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Freezing;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Inferno;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.StormCloud;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Web;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.elements.ExplosiveBarrel;
import com.shatteredpixel.shatteredpixeldungeon.fork.elements.Ice;
import com.shatteredpixel.shatteredpixeldungeon.fork.elements.Oil;
import com.shatteredpixel.shatteredpixeldungeon.fork.elements.Steam;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Reflection;

/**
 * The fork's dev menu: cheats and spawners for testing.
 * Shown in the in-game menu only when ForkSettings.devMenu() is on
 * (default on in debug builds, off in release builds).
 * Everything here is fork code; SPD files only carry one-line hooks.
 */
public class DevMenu {

	public static boolean enabled(){
		return ForkSettings.devMenu();
	}

	/**
	 * Hook from WndGame: the button that opens the dev menu.
	 */
	public static RedButton button( final Window menu ){
		RedButton btn = new RedButton( Messages.get(DevMenu.class, "title") ){
			@Override
			protected void onClick() {
				menu.hide();
				GameScene.show(new WndDevMenu());
			}
		};
		btn.icon(Icons.get(Icons.WARNING));
		return btn;
	}

	/**
	 * Hook from Hero.damage: god mode ignores all damage.
	 */
	public static boolean godMode( Char ch ){
		return ch.buff(DevGodMode.class) != null;
	}

	public static void toggleGodMode(){
		Hero hero = Dungeon.hero;
		if (godMode(hero)){
			Buff.detach(hero, DevGodMode.class);
			GLog.w(Messages.get(DevMenu.class, "god_off"));
		} else {
			Buff.affect(hero, DevGodMode.class);
			GLog.p(Messages.get(DevMenu.class, "god_on"));
		}
	}

	// ---- items ----

	public static void giveItem( Class<? extends Item> cls ){
		Item item = Reflection.newInstance(cls);
		if (item != null) giveItem(item);
	}

	public static void giveItem( Item item ){
		item.identify();
		Hero hero = Dungeon.hero;
		if (item instanceof Gold){
			Dungeon.gold += 1000;
			GLog.i(Messages.get(DevMenu.class, "got_gold", 1000));
		} else if (item.collect()){
			GLog.i(Messages.get(DevMenu.class, "got_item", item.name()));
		} else {
			Dungeon.level.drop(item, hero.pos).sprite.drop();
			GLog.i(Messages.get(DevMenu.class, "dropped_item", item.name()));
		}
	}

	// ---- enemies ----

	public static boolean canPlaceChar( int cell ){
		return cell >= 0 && cell < Dungeon.level.length()
				&& !Dungeon.level.solid[cell]
				&& (Dungeon.level.passable[cell] || Dungeon.level.avoid[cell])
				&& Actor.findChar(cell) == null;
	}

	public static void spawnMob( Class<? extends Mob> cls, int cell, boolean cunning ){
		if (!canPlaceChar(cell)){
			GLog.w(Messages.get(DevMenu.class, "bad_cell"));
			return;
		}
		Mob mob = Reflection.newInstance(cls);
		if (mob == null) return;
		mob.pos = cell;
		GameScene.add(mob);
		if (!(mob instanceof ExplosiveBarrel)) {
			//awake and heading for the hero (needs the sprite, so after GameScene.add)
			mob.beckon(Dungeon.hero.pos);
			if (cunning) Buff.affect(mob, DevCunning.class);
		}
		Dungeon.level.occupyCell(mob);
		Dungeon.observe();
		GameScene.updateFog();
	}

	public static void killAllEnemies(){
		int killed = 0;
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if (m.alignment == Char.Alignment.ENEMY && m.isAlive()){
				m.die(null);
				killed++;
			}
		}
		GLog.i(Messages.get(DevMenu.class, "killed", killed));
	}

	// ---- elements and terrain ----

	public enum Element {
		FIRE        ( "fire" ),
		INFERNO     ( "inferno" ),
		TOXIC       ( "toxic" ),
		CONFUSION   ( "confusion" ),
		PARALYTIC   ( "paralytic" ),
		CORROSIVE   ( "corrosive" ),
		FREEZING    ( "freezing" ),
		BLIZZARD    ( "blizzard" ),
		ELECTRICITY ( "electricity" ),
		STORM       ( "storm" ),
		WEB         ( "web" ),
		OIL         ( "oil" ),
		STEAM       ( "steam" ),
		ICE         ( "ice" ),
		WATER       ( "water" ),
		GRASS       ( "grass" ),
		BARREL      ( "barrel" ),
		CLEAR       ( "clear" );

		public final String key;

		Element( String key ){
			this.key = key;
		}

		public String title(){
			return Messages.get(DevMenu.class, "el_" + key);
		}
	}

	public static void place( Element e, int cell ){
		Level level = Dungeon.level;
		if (cell < 0 || cell >= level.length() || level.solid[cell]){
			GLog.w(Messages.get(DevMenu.class, "bad_cell"));
			return;
		}
		switch (e){
			case FIRE:        seedAround(cell, 4, Fire.class); break;
			case INFERNO:     GameScene.add(Blob.seed(cell, 300, Inferno.class)); break;
			case TOXIC:       GameScene.add(Blob.seed(cell, 300, ToxicGas.class)); break;
			case CONFUSION:   GameScene.add(Blob.seed(cell, 300, ConfusionGas.class)); break;
			case PARALYTIC:   GameScene.add(Blob.seed(cell, 300, ParalyticGas.class)); break;
			case CORROSIVE:
				GameScene.add(Blob.seed(cell, 300, CorrosiveGas.class).setStrength(2 + Dungeon.scalingDepth()/5));
				break;
			case FREEZING:    seedAround(cell, 10, Freezing.class); break;
			case BLIZZARD:    GameScene.add(Blob.seed(cell, 300, Blizzard.class)); break;
			case ELECTRICITY: seedAround(cell, 10, Electricity.class); break;
			case STORM:       GameScene.add(Blob.seed(cell, 300, StormCloud.class)); break;
			case WEB:         seedAround(cell, 20, Web.class); break;
			case OIL:         seedAround(cell, 1, Oil.class); break;
			case STEAM:       seedAround(cell, 10, Steam.class); break;
			case ICE:         seedAround(cell, 40, Ice.class); break;
			case WATER:       setTerrainAround(cell, Terrain.WATER); break;
			case GRASS:       setTerrainAround(cell, Terrain.HIGH_GRASS); break;
			case BARREL:      spawnMob(ExplosiveBarrel.class, cell, false); break;
			case CLEAR:
				for (int n : PathFinder.NEIGHBOURS9){
					int c = cell + n;
					if (!level.insideMap(c)) continue;
					for (Blob b : level.blobs.values()){
						b.clear(c);
					}
				}
				break;
		}
	}

	private static void seedAround( int cell, int amount, Class<? extends Blob> type ){
		for (int n : PathFinder.NEIGHBOURS9){
			int c = cell + n;
			if (Dungeon.level.insideMap(c) && !Dungeon.level.solid[c]){
				GameScene.add(Blob.seed(c, amount, type));
			}
		}
	}

	private static void setTerrainAround( int cell, int terrain ){
		Level level = Dungeon.level;
		for (int n : PathFinder.NEIGHBOURS9){
			int c = cell + n;
			if (!level.insideMap(c) || level.solid[c]) continue;
			int t = level.map[c];
			//only plain floor-like tiles, so stairs, doors and traps stay intact
			if (t == Terrain.EMPTY || t == Terrain.EMPTY_DECO || t == Terrain.EMPTY_SP
					|| t == Terrain.GRASS || t == Terrain.HIGH_GRASS || t == Terrain.FURROWED_GRASS
					|| t == Terrain.WATER || t == Terrain.EMBERS){
				Level.set(c, terrain);
				GameScene.updateMap(c);
			}
		}
		Dungeon.observe();
	}

	// ---- hero ----

	public static void heal(){
		Hero hero = Dungeon.hero;
		hero.HP = hero.HT;
		Hunger hunger = hero.buff(Hunger.class);
		if (hunger != null) hunger.satisfy(Hunger.STARVING);
		hero.sprite.showStatus(CharSprite.POSITIVE, Messages.get(DevMenu.class, "healed"));
	}

	public static void levelUp( int times ){
		Hero hero = Dungeon.hero;
		for (int i = 0; i < times && hero.lvl < Hero.MAX_LEVEL; i++){
			hero.earnExp(hero.maxExp() - hero.exp, DevMenu.class);
		}
	}

	public static void addStrength(){
		Dungeon.hero.STR++;
		Dungeon.hero.sprite.showStatus(CharSprite.POSITIVE, Messages.get(DevMenu.class, "str_up"));
	}

	public static void identifyAll(){
		//a copy: identifying a fire potion can put the ones owed to an older run in the backpack (FireRefund)
		java.util.ArrayList<Item> all = new java.util.ArrayList<>();
		for (Item item : Dungeon.hero.belongings) all.add(item);
		for (Item item : all){
			item.identify();
		}
		GLog.i(Messages.get(DevMenu.class, "identified"));
	}

	public static void revealMap(){
		Level level = Dungeon.level;
		for (int i = 0; i < level.length(); i++){
			if (level.discoverable[i]){
				level.mapped[i] = true;
				if ((Terrain.flags[level.map[i]] & Terrain.SECRET) != 0){
					level.discover(i);
				}
			}
		}
		Buff.affect(Dungeon.hero, MindVision.class, 50f);
		Dungeon.observe();
		GameScene.updateMap();
		GameScene.updateFog();
		GLog.i(Messages.get(DevMenu.class, "revealed"));
	}

	public static void teleportHero( int cell ){
		if (!canPlaceChar(cell) || !Dungeon.level.passable[cell]){
			GLog.w(Messages.get(DevMenu.class, "bad_cell"));
			return;
		}
		ScrollOfTeleportation.appear(Dungeon.hero, cell);
		Dungeon.level.occupyCell(Dungeon.hero);
		Dungeon.observe();
		GameScene.updateFog();
	}

	public static void goToDepth( int depth ){
		goToDepth(depth, 0);
	}

	public static void goToDepth( int depth, int branch ){
		Level.beforeTransition();
		Invisibility.dispel();
		InterlevelScene.mode = InterlevelScene.Mode.RETURN;
		InterlevelScene.returnDepth = depth;
		InterlevelScene.returnBranch = branch;
		InterlevelScene.returnPos = -1;
		Game.switchScene(InterlevelScene.class);
	}

	//jumps the clock to the next night (or day), for testing the day and night cycle
	public static void skipTo( boolean night ){
		float t = com.shatteredpixel.shatteredpixeldungeon.Statistics.duration;
		int len = com.shatteredpixel.shatteredpixeldungeon.fork.hero.DayNight.DAY_LENGTH;
		float dayStart = (float)Math.floor(t / len) * len;
		float target = dayStart + (night ? 900 : 0);
		if (target <= t) target += len;
		com.shatteredpixel.shatteredpixeldungeon.Statistics.duration = target;
		com.shatteredpixel.shatteredpixeldungeon.utils.GLog.i(Messages.get(DevMenu.class, night ? "now_night" : "now_day"));
	}

	//enters a zone from wherever you are (its first floor at this depth); you come back here when you leave
	public static void goToZone( com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkZones.Zone zone ){
		if (Dungeon.branch != 0){
			com.shatteredpixel.shatteredpixeldungeon.utils.GLog.w(Messages.get(DevMenu.class, "main_path_only"));
			return;
		}
		com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests.set(zone.id + "_depth", Dungeon.depth);
		com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests.set(zone.id + "_door", 0); //a dev trip, so the way back stays open
		com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests.returnDepth = Dungeon.depth;
		com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests.returnBranch = 0;
		com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests.returnPos = Dungeon.hero.pos;
		if (com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests.get(zone.id) == 0){
			com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests.set(zone.id, 1);
			com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests.log(zone.id, Dungeon.depth);
		}
		com.shatteredpixel.shatteredpixeldungeon.fork.ForkWorld.enter(Dungeon.depth, zone.branch);
	}

	//puts this region's locked way into its alternate path on the current floor, to try its lock
	public static void altDoorHere(){
		if (Dungeon.branch != 0){
			com.shatteredpixel.shatteredpixeldungeon.utils.GLog.w(Messages.get(DevMenu.class, "main_path_only"));
			return;
		}
		com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkZones.Zone z
				= com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkZones.forRegion(Dungeon.depth);
		if (z == null) z = com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkZones.Zone.CISTERNS;
		for (String k : new String[]{"", "_blasts", "_paid"}){
			com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests.set(z.id + k, 0);
		}
		if (!com.shatteredpixel.shatteredpixeldungeon.fork.zones.ZoneGates.place(Dungeon.level, z, true)){
			com.shatteredpixel.shatteredpixeldungeon.utils.GLog.w(Messages.get(DevMenu.class, "alt_door_none"));
			return;
		}
		com.shatteredpixel.shatteredpixeldungeon.utils.GLog.p(Messages.get(DevMenu.class, "alt_door_placed",
				Messages.get(com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkZones.class, "name_" + z.id)));
	}

	//opens a portal to this region's echo next to the hero
	public static void openEchoHere(){
		if (Dungeon.branch != 0){
			com.shatteredpixel.shatteredpixeldungeon.utils.GLog.w(Messages.get(DevMenu.class, "main_path_only"));
			return;
		}
		int bossDepth = Math.min(25, ((Dungeon.depth - 1) / 5 + 1) * 5);
		int cell = com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC.freeNeighbour(Dungeon.level, Dungeon.hero.pos);
		com.shatteredpixel.shatteredpixeldungeon.fork.ForkWorld.openEchoPortal(Dungeon.level, cell, bossDepth, true);
	}

	//stairs to a puzzle temple on this floor
	public static void openTempleHere(){
		if (Dungeon.branch != 0 || Dungeon.depth % 5 == 0){
			com.shatteredpixel.shatteredpixeldungeon.utils.GLog.w(Messages.get(DevMenu.class, "main_path_only"));
			return;
		}
		com.shatteredpixel.shatteredpixeldungeon.levels.Level level = Dungeon.level;
		int cell = com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC.freeNeighbour(level, Dungeon.hero.pos);
		if (cell < 0) return;
		com.shatteredpixel.shatteredpixeldungeon.fork.temple.Temple.openAt(level, cell);
		com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.updateMap(cell);
		com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.add(
				level.blobs.get(com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkPortal.Temple.class));
	}

	//the way into the den of this region's rival, or the next one that has a rival
	public static void openRivalHere(){
		if (Dungeon.branch != 0){
			com.shatteredpixel.shatteredpixeldungeon.utils.GLog.w(Messages.get(DevMenu.class, "main_path_only"));
			return;
		}
		com.shatteredpixel.shatteredpixeldungeon.levels.Level level = Dungeon.level;
		int boss = Math.min(25, ((Dungeon.depth - 1) / 5 + 1) * 5);
		if (boss == 10) boss = 15;
		int cell = com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC.freeNeighbour(level, Dungeon.hero.pos);
		if (!com.shatteredpixel.shatteredpixeldungeon.fork.rivals.RivalBoss.open(level, cell, boss)) return;
		com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.updateMap(cell);
		com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.add(
				level.blobs.get(com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkPortal.Rival.class));
	}

	public static void offerPerk(){
		com.shatteredpixel.shatteredpixeldungeon.fork.oaths.Oaths.offerPerks();
	}

	public static void addPressure( float amount ){
		com.shatteredpixel.shatteredpixeldungeon.fork.hero.Pressure p =
				com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.affect(Dungeon.hero,
						com.shatteredpixel.shatteredpixeldungeon.fork.hero.Pressure.class);
		p.set(p.value() + amount);
	}
}
