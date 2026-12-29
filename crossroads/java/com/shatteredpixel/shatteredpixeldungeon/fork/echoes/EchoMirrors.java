package com.shatteredpixel.shatteredpixeldungeon.fork.echoes;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.TextureFilm;

/**
 * The ways into the Echoes of the past: a standing mirror with the old boss inside, broken once it's beaten.
 * They are drawn from the floor's transitions, so nothing is saved and runs already in progress get them too.
 * Texture: one row per boss (Goo, Tengu, DM-300, King, Yog), columns still, shine x9, broken.
 */
public class EchoMirrors extends Group {

	private static final String TEXTURE = "custom/echo_mirrors.png";
	private static final int WIDTH = 16, HEIGHT = 24, COLS = 11;

	private int shown = 0;

	@Override
	public void update() {
		//a mirror can open while the floor is in play
		if (Dungeon.level != null && Dungeon.level.transitions.size() != shown) rebuild(Dungeon.level);
		super.update();
	}

	private void rebuild( Level level ){
		clear();
		shown = level.transitions.size();
		for (int i = 0; i < shown; i++){
			LevelTransition t = level.transitions.get(i);
			if (leadsToEcho(t)) add(new Mirror(level, t));
		}
	}

	private static boolean leadsToEcho( LevelTransition t ){
		return t.type == LevelTransition.Type.BRANCH_EXIT && t.destBranch == EchoLevel.BRANCH;
	}

	//the way into an echo on this cell, or null
	private static LevelTransition at( int cell ){
		LevelTransition t = Dungeon.level.getTransition(cell);
		return t != null && leadsToEcho(t) ? t : null;
	}

	private static boolean beaten( LevelTransition t ){
		return ForkQuests.get("echo_" + t.destDepth) >= 2;
	}

	private static int row( LevelTransition t ){
		return Math.max(0, Math.min(4, t.destDepth / 5 - 1));
	}

	private static Class<? extends Mob> boss( LevelTransition t ){
		switch (row(t)){
			case 0: default: return EchoGoo.class;
			case 1: return EchoTengu.class;
			case 2: return EchoDM300.class;
			case 3: return EchoKing.class;
			case 4: return EchoYog.class;
		}
	}

	//what the window for examining a cell shows; null where there is no mirror

	public static Image icon( int cell ){
		LevelTransition t = at(cell);
		if (t == null) return null;
		Image icon = new Image(TEXTURE);
		icon.frame((beaten(t) ? COLS - 1 : 0) * WIDTH, row(t) * HEIGHT, WIDTH, HEIGHT);
		return icon;
	}

	public static String name( int cell ){
		return at(cell) == null ? null : Messages.get(EchoMirrors.class, "name");
	}

	public static String desc( int cell ){
		LevelTransition t = at(cell);
		if (t == null) return null;
		return Messages.get(EchoMirrors.class, beaten(t) ? "desc_broken" : "desc", Messages.get(boss(t), "name"));
	}

	private static class Mirror extends MovieClip {

		private final Level level;
		private final int cell;

		private Mirror( Level level, LevelTransition t ){
			super(TEXTURE);
			this.level = level;
			cell = t.cell();

			TextureFilm film = new TextureFilm(texture, WIDTH, HEIGHT);
			int first = row(t) * COLS;
			Animation look;
			if (beaten(t)){
				look = new Animation(1, true);
				look.frames(film, first + COLS - 1);
			} else {
				//still for three seconds, then a glint crosses the glass
				look = new Animation(15, true);
				Object[] frames = new Object[45 + 9];
				for (int i = 0; i < frames.length; i++) frames[i] = first + (i < 45 ? 0 : i - 44);
				look.frames(film, frames);
			}
			play(look);

			x = (cell % level.width()) * DungeonTilemap.SIZE;
			y = (cell / level.width() + 1) * DungeonTilemap.SIZE - HEIGHT;
			visible = false;
		}

		@Override
		public void update() {
			super.update();
			//its top reaches into the cell above, which may be explored before the mirror's own
			visible = level.visited[cell] || level.mapped[cell] || level.heroFOV[cell];
		}
	}
}
