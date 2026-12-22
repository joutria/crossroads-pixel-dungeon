package com.shatteredpixel.shatteredpixeldungeon.fork.nods;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.utils.PointF;

import java.util.ArrayList;

/** The goal of a race and the way to it, drawn over the fog: a floating emerald and a trail of green dots from the hero. */
public class RaceMark extends Group {

	//how long the camera stays on the goal when the race starts
	private static final float LOOK = 1.2f;

	private static RaceMark shown;
	private static boolean look = false;

	private final NodRelics.Race race;
	private final Image goal;
	private final ArrayList<Image> dots = new ArrayList<>();
	private int[] drawn;
	private float time = 0, looking = 0;
	private int from = -1;

	private RaceMark( NodRelics.Race race ){
		this.race = race;
		goal = new Image("custom/nods.png");
		int columns = goal.texture.width / 16;
		int x = NodProps.CACAO % columns * 16, y = NodProps.CACAO / columns * 16;
		goal.frame(goal.texture.uvRect(x, y, x + 16, y + 16));
		goal.origin.set(8, 8);
		add(goal);
	}

	/** The next mark shown starts with a glance at the goal. */
	static void look(){
		look = true;
		if (shown != null) shown.glance();
	}

	//any thread, also while the scene is still being built
	static void show( final NodRelics.Race race ){
		Game.runOnRenderThread(() -> {
			if (race.target == null || shown != null && shown.race == race && shown.alive && shown.parent != null) return;
			if (shown != null) shown.killAndErase();
			shown = new RaceMark(race);
			GameScene.overFog(shown);
			if (look) shown.glance();
		});
	}

	private void glance(){
		look = false;
		looking = LOOK;
		from = Dungeon.hero.pos;
	}

	@Override
	public void update(){
		super.update();
		if (race.target == null || race.target != Dungeon.hero || race.floor != NodRelics.Race.here()){
			killAndErase();
			if (shown == this) shown = null;
			return;
		}
		time += Game.elapsed;

		PointF p = DungeonTilemap.tileToWorld(race.goal);
		goal.x = p.x;
		goal.y = p.y - 5 + 2 * (float) Math.sin(time * 4);
		goal.scale.set(1.15f + 0.15f * (float) Math.sin(time * 4));

		int[] way = race.way;
		if (way != drawn) lay(way);
		//a wave runs along the dots towards the goal
		for (int i = 0; i < dots.size(); i++){
			dots.get(i).am = 0.55f + 0.45f * (float) Math.sin(time * 6 - i * 0.8f);
		}

		if (looking > 0){
			looking -= Game.elapsed;
			if (Dungeon.hero.pos != from) looking = 0;
			if (looking > 0) Camera.main.panTo(DungeonTilemap.tileCenterToWorld(race.goal), 5f);
			else if (Dungeon.hero.sprite != null) Camera.main.panFollow(Dungeon.hero.sprite, 5f);
		}
	}

	private void lay( int[] way ){
		drawn = way;
		int n = Math.max(0, way.length - 1); //the last cell has the emerald
		while (dots.size() > n) dots.remove(dots.size() - 1).killAndErase();
		while (dots.size() < n){
			Image dot = new Image(TextureCache.createSolid(0xFF66FF77));
			dot.scale.set(4);
			dots.add(dot);
			add(dot);
		}
		for (int i = 0; i < n; i++){
			PointF p = DungeonTilemap.tileCenterToWorld(way[i]);
			dots.get(i).x = p.x - 2;
			dots.get(i).y = p.y - 2;
		}
	}
}
