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

package com.shatteredpixel.shatteredpixeldungeon.fork.fx;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Effects;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.PoisonParticle;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.PointF;

import java.util.List;

/**
 * The fork's own animations, for what had none: some weapons' extra effects, a few abilities and interactions.
 * Each one only asks FxQueue for its turn and is drawn there, on the screen's thread; call them from anywhere.
 * They read where things are when they start and change nothing in the run.
 */
public final class ForkFx {

	private ForkFx(){}

	//every one starts only where there is a floor on screen to draw on
	private static void play( int cell, String key, float length, Runnable start ){
		FxQueue.play(cell, key, length, () -> {
			if (effects() != null && Dungeon.level != null) start.run();
		});
	}

	private static PointF at( int cell ){
		return DungeonTilemap.tileCenterToWorld(cell);
	}

	private static float angle( int from, int to ){
		PointF a = at(from), b = at(to);
		return (float) Math.toDegrees(Math.atan2(b.y - a.y, b.x - a.x));
	}

	private static boolean shown( CharSprite s ){
		return s != null && s.parent != null && s.visible;
	}

	// ---------------------------------------------------------------- weapons

	/** Guandao: the blade's wide swing crosses each enemy beside the one hit. */
	public static void sweep( int from, int cell ){
		play(cell, "sweep", 0.36f, () -> {
			float a = angle(from, cell);
			Strip.at(Strip.CRESCENT, 4, 0.36f, at(cell), a, 1.5f);
			Splash.at(at(cell), (float) Math.toRadians(a), (float) Math.PI / 3, 0xFFFFFF, 3);
		});
	}

	/** Falx: its hook bites past the armor, and chips of it fly off. */
	public static void hook( int from, int cell ){
		play(cell, "hook", 0.25f, () -> {
			float dir = (float) Math.toRadians(angle(from, cell));
			Splash.at(at(cell), dir, (float) Math.PI / 4, 0x8C96A0, 5);
			Splash.at(at(cell), dir, (float) Math.PI / 6, 0xC8D0D8, 2);
		});
	}

	/** Salt: a cloud of white grains; on the undead and demons it also flashes holy. */
	public static void salt( int cell, boolean holy ){
		play(cell, "salt", holy ? 0.5f : 0.25f, () -> {
			Splash.at(cell, 0xF2F0E6, 8);
			if (holy){
				CellEmitter.center(cell).burst(Speck.factory(Speck.LIGHT), 4);
				if (effects() != null) new Flare(6, 14).color(0xFFF4C0, true).show(effects(), at(cell), 0.5f);
			}
		});
	}

	/** The sorceress's staff when its poison takes. */
	public static void venom( int cell ){
		play(cell, "venom", 0.3f, () -> CellEmitter.center(cell).burst(PoisonParticle.SPLASH, 6));
	}

	/** The bone saw opens a wound that keeps bleeding. */
	public static void gash( int from, int cell ){
		play(cell, "gash", 0.35f, () -> {
			float a = angle(from, cell);
			Slash.at(at(cell), a + 60, 0xB01818, 0.6f);
			Splash.at(at(cell), (float) Math.toRadians(a), (float) Math.PI / 3, 0x900000, 6);
		});
	}

	/** The minute hand: a small tick, and on the strong tock a clock face sweeps round the target. */
	public static void tick( int cell, boolean tock ){
		play(cell, tock ? "tock" : "tick", tock ? 0.5f : 0.2f, () -> {
			if (tock){
				Strip.at(Strip.CLOCK, 5, 0.5f, at(cell), 0);
				CellEmitter.center(cell).burst(Speck.factory(Speck.LIGHT), 3);
			} else {
				CellEmitter.center(cell).burst(Speck.factory(Speck.LIGHT), 1);
			}
		});
	}

	// ---------------------------------------------------------------- abilities

	/** The Elf's wind step: the wind runs along the way the hero went. */
	public static void windTrail( List<Integer> path ){
		trail(path, "wind", Speck.factory(Speck.JET), 2);
	}

	/** The lance charge: dust kicked up along the line of the charge. */
	public static void dustTrail( List<Integer> path ){
		trail(path, "dust", Speck.factory(Speck.DUST), 2);
	}

	private static void trail( List<Integer> path, String key, Emitter.Factory factory, int n ){
		if (path == null) return;
		//one step after the other, as if the hero passed by
		for (int i = 0; i < path.size(); i++){
			final int cell = path.get(i);
			final float delay = i * 0.04f;
			play(cell, key, 0.2f, () -> {
				Emitter e = CellEmitter.get(cell);
				if (delay > 0) e.start(factory, delay / n, n); else e.burst(factory, n);
			});
		}
	}

	/** The lantern lit (a warm flare and a few flames) or put out (a curl of smoke). */
	public static void lantern( CharSprite hero, boolean lit ){
		if (hero == null) return;
		play(FxQueue.NO_TILE, "lantern", 0, () -> {
			if (!shown(hero)) return;
			if (lit){
				PointF c = hero.center();
				Strip.at(Strip.LANTERN, 4, 0.9f, new PointF(c.x, c.y - 13), 0);
				new Flare(8, 20).color(0xFFC860, true).show(hero, 0.7f);
				hero.centerEmitter().burst(FlameParticle.FACTORY, 3);
			} else {
				hero.emitter().burst(Speck.factory(Speck.SMOKE), 3);
			}
		});
	}

	// ---------------------------------------------------------------- interactions

	/** The hero whistles orders: a few notes. */
	public static void whistle( CharSprite hero ){
		if (hero == null) return;
		play(FxQueue.NO_TILE, "whistle", 0, () -> {
			if (shown(hero)) hero.emitter().burst(Speck.factory(Speck.NOTE), 3);
		});
	}

	/** An ally that heard an order: one note over it. */
	public static void heard( CharSprite ally ){
		if (ally == null) return;
		play(FxQueue.NO_TILE, "heard", 0, () -> {
			if (shown(ally)) ally.emitter().burst(Speck.factory(Speck.NOTE), 1);
		});
	}

	/** A new ability learnt: a golden burst around the hero. */
	public static void learnt( CharSprite hero ){
		if (hero == null) return;
		play(FxQueue.NO_TILE, "learnt", 0, () -> {
			if (!shown(hero)) return;
			new Flare(6, 24).color(0xFFE070, true).show(hero, 0.9f);
			hero.centerEmitter().burst(Speck.factory(Speck.STAR), 6);
		});
	}

	// ---------------------------------------------------------------- pieces

	private static com.watabou.noosa.Group effects(){
		return Dungeon.hero != null && Dungeon.hero.sprite != null ? Dungeon.hero.sprite.parent : null;
	}

	/** A drawn animation of square frames side by side in one picture (custom/fx), played once over a point. */
	public static class Strip extends Image {

		public static final String CRESCENT = "custom/fx/crescent.png";
		public static final String CLOCK = "custom/fx/clock.png";
		public static final String LANTERN = "custom/fx/lantern.png";

		private float time, life;
		private int frames, size;

		public Strip(){
			super(CRESCENT);
		}

		static void at( String sheet, int frames, float life, PointF p, float angle ){
			at(sheet, frames, life, p, angle, 1);
		}

		static void at( String sheet, int frames, float life, PointF p, float angle, float scale ){
			com.watabou.noosa.Group parent = effects();
			if (parent == null) return;
			Strip s = (Strip) parent.recycle(Strip.class);
			parent.bringToFront(s);
			s.revive();
			s.texture(sheet);
			s.size = s.texture.height;
			s.frames = frames;
			s.life = life;
			s.time = 0;
			s.frame(0, 0, s.size, s.size);
			s.origin.set(s.size / 2f, s.size / 2f);
			s.x = p.x - s.size / 2f;
			s.y = p.y - s.size / 2f;
			s.angle = angle;
			s.scale.set(scale);
			s.alpha(1);
		}

		@Override
		public void update(){
			super.update();
			time += Game.elapsed;
			if (time >= life){
				kill();
				return;
			}
			int f = Math.min(frames - 1, (int) (time / life * frames));
			frame(f * size, 0, size, size);
		}
	}

	/** A cut drawn over a tile, which widens and fades: SPD's wound in any colour, at any angle. */
	public static class Slash extends Image {

		private float time, life;

		public Slash(){
			super(Effects.get(Effects.Type.WOUND));
			origin.set(width / 2, height / 2);
		}

		static void at( PointF p, float angle, int color, float life ){
			com.watabou.noosa.Group parent = effects();
			if (parent == null) return;
			Slash s = (Slash) parent.recycle(Slash.class);
			parent.bringToFront(s);
			s.revive();
			s.hardlight(color);
			s.x = p.x - s.width / 2;
			s.y = p.y - s.height / 2;
			s.angle = angle;
			s.time = s.life = life;
		}

		@Override
		public void update(){
			super.update();
			if ((time -= Game.elapsed) <= 0){
				kill();
			} else {
				float p = time / life;
				alpha((float) Math.sqrt(p));
				scale.x = 1 + (1 - p);
			}
		}
	}
}
