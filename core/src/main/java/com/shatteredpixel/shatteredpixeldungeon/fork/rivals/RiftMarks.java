package com.shatteredpixel.shatteredpixeldungeon.fork.rivals;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.route.RouteMap;
import com.shatteredpixel.shatteredpixeldungeon.fork.temple.TempleLevel;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkZones;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.TextureFilm;

/**
 * The rival's rift, drawn on its tile: a dark crack that glows red, so it reads as a way somewhere and not as one more
 * floor tile (players walked past the blood drops alone, Dec 2026). It closes to a scar once the rival is beaten.
 * Drawn from the floor's transitions, like the echo mirrors, so nothing is saved and runs in progress get it too.
 * Texture custom/rival_rift.png (tools/art/rival-rift): frames 0-7 the glow, frame 8 the scar.
 */
public class RiftMarks extends Group {

	private static final String TEXTURE = "custom/rival_rift.png";
	private static final int SIZE = 16, GLOW = 8;

	private int shown = -1;

	@Override
	public void update() {
		//the dev menu can open one while the floor is in play
		if (Dungeon.level != null && Dungeon.level.transitions.size() != shown) rebuild(Dungeon.level);
		super.update();
	}

	private void rebuild( Level level ){
		clear();
		shown = level.transitions.size();
		for (int i = 0; i < shown; i++){
			LevelTransition t = level.transitions.get(i);
			if (isRift(t)) add(new Rift(level, t));
		}
	}

	//the way into a rival's den (the temple's stairs share its branch, on floors that aren't a boss's)
	public static boolean isRift( LevelTransition t ){
		return t != null && t.type == LevelTransition.Type.BRANCH_EXIT && t.destBranch == TempleLevel.BRANCH
				&& t.destDepth % 5 == 0;
	}

	public static boolean beaten( int bossDepth ){
		return ForkQuests.get("rival_" + bossDepth) >= 2;
	}

	//the rift on this cell, or null
	private static LevelTransition at( int cell ){
		if (Dungeon.level == null) return null;
		LevelTransition t = Dungeon.level.getTransition(cell);
		return isRift(t) ? t : null;
	}

	//RivalBoss.open: which floor holds the rift, for the route map
	public static void remember( int bossDepth ){
		ForkQuests.set("rival_" + bossDepth + "_floor", RouteMap.code(Dungeon.depth, Dungeon.branch));
	}

	//RouteLog.unfinished: an open rift on this floor, by its rival's name
	public static String waitingOn( int floor ){
		for (int d : new int[]{ 5, 15, 20, 25 }){
			if (ForkQuests.get("rival_" + d) != 1 || floorOf(d) != floor) continue;
			RivalBoss boss = RivalBoss.of(d);
			if (boss != null) return Messages.get(RiftMarks.class, "todo", boss.name());
		}
		return null;
	}

	//the floor that holds a rival's rift. Runs that opened it before v2.7.19 didn't save it, but RivalBoss.place always
	//put it on the first floor made before that boss, on the main path or an alternate one
	private static int floorOf( int bossDepth ){
		int saved = ForkQuests.get("rival_" + bossDepth + "_floor");
		if (saved > 0) return saved;
		for (int code : Dungeon.generatedLevels){
			int branch = RouteMap.branch(code);
			if (RouteMap.depth(code) == bossDepth - 1 && (branch == 0 || ForkZones.ofBranch(branch) != null)) return code;
		}
		return -1;
	}

	// what the window for examining a cell shows; null where there is no rift

	public static Image icon( int cell ){
		LevelTransition t = at(cell);
		if (t == null) return null;
		Image icon = new Image(TEXTURE);
		icon.frame((beaten(t.destDepth) ? GLOW : 4) * SIZE, 0, SIZE, SIZE);
		return icon;
	}

	public static String name( int cell ){
		LevelTransition t = at(cell);
		return t == null ? null : Messages.get(RiftMarks.class, beaten(t.destDepth) ? "name_closed" : "name");
	}

	public static String desc( int cell ){
		LevelTransition t = at(cell);
		if (t == null) return null;
		RivalBoss boss = RivalBoss.of(t.destDepth);
		String who = boss == null ? "" : boss.name();
		return Messages.get(RiftMarks.class, beaten(t.destDepth) ? "desc_beaten" : "desc", who);
	}

	private static class Rift extends MovieClip {

		private final Level level;
		private final int cell;

		private Rift( Level level, LevelTransition t ){
			super(TEXTURE);
			this.level = level;
			cell = t.cell();
			TextureFilm film = new TextureFilm(texture, SIZE, SIZE);
			Animation look;
			if (beaten(t.destDepth)){
				look = new Animation(1, true);
				look.frames(film, GLOW);
			} else {
				look = new Animation(8, true);
				look.frames(film, 0, 1, 2, 3, 4, 5, 6, 7);
			}
			play(look);
			x = (cell % level.width()) * DungeonTilemap.SIZE;
			y = (cell / level.width()) * DungeonTilemap.SIZE;
			visible = false;
		}

		@Override
		public void update() {
			super.update();
			//shown once the tile is known, also after a scroll of magic mapping; the fog dims it out of sight
			visible = level.visited[cell] || level.mapped[cell] || level.heroFOV[cell];
		}
	}
}
