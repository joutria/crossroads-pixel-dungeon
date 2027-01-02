package bot;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.graphics.GraphicsSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.LightSpots;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Scene;

/**
 * mode=lights: the same place of each region with the graphics setting off and on (fork/graphics, docs/fork/GRAPHICS.md).
 * floors=3,7,12,17,22 picks them, again=1 adds a second picture with it off (to tell an animation from the light),
 * props=1 puts a chest and a sleeping rat beside the hero (fire=1 adds a fire), water=1 stands the hero at the edge of water. It stands the hero near the region's lights and takes shots/NNN-FLOOR-off and -on.
 */
class LightShots {

	static String st = "start";
	static int wait = 0, at = 0;
	static int[] floors;

	static void tick(Bot bot, Scene s) throws Exception {
		if (floors == null){
			String[] f = Bot.arg.getOrDefault("floors", "3,7,12,17,22").split(",");
			floors = new int[f.length];
			for (int i = 0; i < f.length; i++) floors[i] = Integer.parseInt(f[i].trim());
		}
		if (wait > 0){ wait--; return; }
		Window w = bot.topWindow(s);
		if (w != null){ w.hide(); wait = 5; return; }
		switch (st){
			case "start":
				bot.newGame();
				st = "go";
				return;
			case "go":
				if (!(s instanceof GameScene) || Dungeon.hero == null || !Dungeon.hero.ready) return;
				if (at >= floors.length){ bot.finish("lights: done"); return; }
				Dungeon.hero.HT = Dungeon.hero.HP = 999; //a fall must not end the pictures
				Dungeon.depth = floors[at] - 1;
				Dungeon.branch = 0;
				//falls to the floor picked: going down by the stairs needs the stairs' transition
				InterlevelScene.mode = InterlevelScene.Mode.FALL;
				Game.switchScene(InterlevelScene.class);
				st = "arrive";
				wait = 20;
				return;
			case "arrive":
				if (!(s instanceof GameScene) || Dungeon.hero == null || !Dungeon.hero.ready) return;
				place();
				st = "off";
				wait = 40;
				return;
			case "off":
				hideLog(s); //the same pictures with either setting, and no messages over the floor
				Camera.main.snapTo(Dungeon.hero.sprite.center());
				GraphicsSettings.quality(GraphicsSettings.Quality.OFF);
				st = "shootOff";
				wait = 6;
				return;
			case "shootOff":
				Bot.shot(Dungeon.depth + "-off");
				GraphicsSettings.quality(GraphicsSettings.Quality.HIGH);
				st = "shootOn";
				wait = 12;
				return;
			case "shootOn":
				Bot.shot(Dungeon.depth + "-on");
				if (Bot.arg.containsKey("again")){
					//off once more: what changes between the two pictures by itself (an animation) and not by the light
					GraphicsSettings.quality(GraphicsSettings.Quality.OFF);
					st = "shootAgain";
					wait = 12;
					return;
				}
				at++;
				st = "go";
				return;
			case "shootAgain":
				Bot.shot(Dungeon.depth + "-off-again");
				at++;
				st = "go";
				return;
		}
	}

	static void hideLog( Scene s ){
		try {
			java.lang.reflect.Field f = GameScene.class.getDeclaredField("log");
			f.setAccessible(true);
			((com.watabou.noosa.Gizmo) f.get(s)).visible = false;
		} catch (Exception e){ Bot.say("lights: log stays: " + e); }
	}

	static boolean light( int t ){
		String tiles = Dungeon.level.tilesTex();
		if (tiles.contains("prison") || tiles.contains("caves")) return t == Terrain.WALL_DECO;
		if (tiles.contains("city")) return t == Terrain.REGION_DECO || t == Terrain.REGION_DECO_ALT;
		if (tiles.contains("halls")) return t == Terrain.WATER;
		return false;
	}

	//the hero where the most of the region's lights are close; enemies sent to sleep so the pictures are the same place
	static void place(){
		boolean water = Bot.arg.containsKey("water");
		int w = Dungeon.level.width();
		int best = -1, most = 0;
		for (int c = 0; c < Dungeon.level.length(); c++){
			if (!Dungeon.level.passable[c] || Dungeon.level.map[c] == Terrain.WATER || Dungeon.level.findMob(c) != null) continue;
			int n = 0;
			for (int y = -3; y <= 3; y++) for (int x = -3; x <= 3; x++){
				int c2 = c + x + y * w;
				if (c2 >= 0 && c2 < Dungeon.level.length() && Math.abs(c2 % w - c % w) <= 3){
					if (light(Dungeon.level.map[c2])) n += 2;
					//water=1: water close by, under the hero, for its reflection
					if (water && Dungeon.level.water[c2] && Math.abs(y) <= 2) n += (c2 == c + w ? 6 : 1);
					//grass=1: tall grass around the hero, to show it sway
					if (Bot.arg.containsKey("grass") && Dungeon.level.map[c2] == Terrain.HIGH_GRASS) n += 2;
				}
			}
			if (n > most){ most = n; best = c; }
		}
		boolean ownLight = best < 0;
		if (ownLight) best = Dungeon.hero.pos;
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) if (m.alignment == com.shatteredpixel.shatteredpixeldungeon.actors.Char.Alignment.ENEMY) m.state = m.SLEEPING;
		ScrollOfTeleportation.appear(Dungeon.hero, best);
		if (ownLight){
			//sewers and floors without lights of their own: one of the fork's torches, on the nearest wall, as the floor places them
			for (int n : new int[]{2, -2, 2 * w, -2 * w, 1, -1}){
				int c = best + n;
				if (c > 0 && c < Dungeon.level.length() && Dungeon.level.passable[c]){
					GameScene.add(Blob.seed(LightSpots.onWall(Dungeon.level, c), 1, LightSpots.Torch.class));
					break;
				}
			}
		}
		if (Bot.arg.containsKey("sun")) sun(best);
		if (Bot.arg.containsKey("props")) props(best);
		Dungeon.observe();
		GameScene.updateFog();
		if (Bot.arg.containsKey("prints")) prints(best);
		if (Bot.arg.containsKey("grass")) grass(best);
		float zoom = Float.parseFloat(Bot.arg.getOrDefault("zoom", "0"));
		if (zoom > 0) Camera.main.zoom(zoom);
		Camera.main.snapTo(Dungeon.hero.sprite.center());
		Bot.say("lights: floor " + Dungeon.depth + " hero at " + best + " " + Dungeon.level.getClass().getSimpleName());
	}

	//sun=1: a sunbeam on the hero's right and a garden on the left, to show the sunlight
	static void sun( int hero ){
		int w = Dungeon.level.width();
		for (int y = -3; y <= 3; y++) for (int x = -7; x <= 7; x++){
			int c = hero + x + y * w;
			if (c < 0 || c >= Dungeon.level.length() || Math.abs(c % w - hero % w) != Math.abs(x) || !Dungeon.level.passable[c]) continue;
			if (x >= 2 && x <= 4 && Math.abs(y) <= 1) GameScene.add(Blob.seed(c, 1, LightSpots.Sunbeam.class));
			else if (x <= -1) GameScene.add(Blob.seed(c, 1, com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Foliage.class));
		}
	}

	//props=1: things that cast shadows around the hero, to show them: a chest and a sleeping rat
	static void props( int hero ){
		int w = Dungeon.level.width();
		int[] around = {2, -2, 2 * w, 2 * w + 2, 2 * w - 2, w + 2, w - 2};
		boolean chest = false, rat = false;
		for (int n : around){
			int c = hero + n;
			if (c < 0 || c >= Dungeon.level.length() || !Dungeon.level.passable[c] || Dungeon.level.findMob(c) != null
					|| Dungeon.level.heaps.get(c) != null) continue;
			if (!chest){
				Dungeon.level.drop(new com.shatteredpixel.shatteredpixeldungeon.items.Gold(20), c).type
						= com.shatteredpixel.shatteredpixeldungeon.items.Heap.Type.CHEST;
				chest = true;
			} else if (!rat){
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat r = new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat();
				r.pos = c;
				r.state = r.SLEEPING;
				GameScene.add(r);
				rat = true;
			}
		}
		for (com.shatteredpixel.shatteredpixeldungeon.items.Heap h : Dungeon.level.heaps.valueList()) if (h.sprite != null) h.sprite.view(h);
		//fire=1: a fire two cells away, for its light, glow and shadows
		if (Bot.arg.containsKey("fire")) for (int n : new int[]{-2, 2, -2 * w, 2 * w}){
			int c = hero + n;
			if (c > 0 && c < Dungeon.level.length() && Dungeon.level.passable[c] && !Dungeon.level.water[c]){
				GameScene.add(Blob.seed(c, 8, com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire.class));
				break;
			}
		}
	}

	//prints=1 (with water=1): wet footprints out of the nearest water that has 3 dry cells in a row beside it, in sight,
	//as if the hero had just walked out that way
	static void prints( int hero ){
		com.shatteredpixel.shatteredpixeldungeon.fork.graphics.Footprints f = com.shatteredpixel.shatteredpixeldungeon.fork.graphics.Footprints.current;
		if (f == null) return;
		Level l = Dungeon.level;
		int w = l.width(), steps = com.shatteredpixel.shatteredpixeldungeon.fork.graphics.Footprints.STEPS;
		int best = -1, dir = 0, near = 99;
		for (int c = 0; c < l.length(); c++){
			if (!l.water[c] || l.distance(c, hero) >= near) continue;
			for (int d : new int[]{1, -1, w, -w}){
				boolean ok = true;
				for (int k = 1; k <= 3 && ok; k++){
					int q = c + d * k;
					ok = q >= 0 && q < l.length() && Math.abs(q % w - c % w) <= 3 && !l.water[q] && l.passable[q] && l.heroFOV[q] && q != hero;
				}
				if (ok){ best = c; dir = d; near = l.distance(c, hero); break; }
			}
		}
		if (best < 0){ Bot.say("lights: no water with dry floor beside it for prints"); return; }
		f.moved(Dungeon.hero, best + dir, best);
		for (int k = 1; k <= steps; k++){
			int c = best + dir * k;
			if (c < 0 || c >= l.length() || !l.passable[c] || l.water[c]) break;
			f.moved(Dungeon.hero, c - dir, c);
		}
		Bot.say("lights: prints from water at " + best + " going " + dir);
	}

	//grass=1: the tall grass beside the hero pushed as by a step just now, so the picture shows it bent
	static void grass( int hero ){
		com.shatteredpixel.shatteredpixeldungeon.fork.graphics.Grass g = com.shatteredpixel.shatteredpixeldungeon.fork.graphics.Grass.current;
		if (g == null) return;
		int w = Dungeon.level.width(), pushed = 0;
		for (int c = 0; c < Dungeon.level.length(); c++){
			if (Dungeon.level.map[c] != Terrain.HIGH_GRASS || Dungeon.level.distance(c, hero) > 2) continue;
			g.moved(Dungeon.hero, c - 1, c);
			pushed++;
		}
		Bot.say("lights: grass pushed on " + pushed + " cells");
	}
}
