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
package com.shatteredpixel.shatteredpixeldungeon.fork.classes.time;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;
import com.watabou.utils.RectF;

import java.util.List;

/**
 * How the Time Shifter's leap and Rewind look: he crumbles into golden sand from the head down, leaves faded copies of himself
 * where the weapon passes, and the sand piles up into him again where it falls, with the tock of a clock.
 * Rewind is the same film run backwards, over the cells he walked in those turns.
 * Only looks: Leap and Rewind decide everything, and the game never waits for this.
 * It hides his sprite while a cropped copy of it is drawn in its place, so any armor or disguise works.
 */
public class LeapFx extends Group {

	private static final float CRUMBLE = 0.22f; //seconds
	private static final float FORM = 0.35f;
	private static final float LOST = 2f;       //if the landing never comes, he forms where he was
	private static final float SPEED = 240f;    //of the thrown weapon, as in MissileSprite

	private static final int GOLD = 0xFFC840;
	private static final int[] SAND = { 0xFFE28A, 0xF2BE4A, 0xD9982E, 0xB87A24 };

	private static final float STEP = 0.07f;    //for each cell walked back

	private static final float LEAD = 0.25f;    //backwards, the sand leaves the floor before he takes shape

	private enum Phase { CRUMBLING, FORMING, SETTLING }

	private static LeapFx last = null;

	private Hero hero;
	private CharSprite sprite;
	private final Image body = new Image();
	private Phase phase;
	private boolean back;
	private float time;
	private int rows;
	private PointF wind;

	private List<Integer> flight;
	private PointF from;
	private float flown;
	private int passed;

	public LeapFx(){
		add(body);
	}

	/** The weapon leaves his hand and flies over these cells. */
	static LeapFx depart( Hero hero, List<Integer> flight ){
		LeapFx fx = start(hero, flight, false);
		Sample.INSTANCE.play(Assets.Sounds.CLICK, 0.8f, 1.5f);
		return fx;
	}

	/** Called before he moves: from where he is, over the cells he walked, newest first, to the one he goes back to. */
	static void rewind( Hero hero, List<Integer> path ){
		start(hero, path, true);
		Sample.INSTANCE.play(Assets.Sounds.CLICK, 0.8f, 1f);
	}

	private static LeapFx start( Hero hero, List<Integer> path, boolean back ){
		if (last != null && last.alive && last.sprite == hero.sprite) last.show();

		LeapFx fx = (LeapFx) hero.sprite.parent.recycle(LeapFx.class);
		fx.revive();
		fx.body.revive();
		fx.hero = hero;
		fx.sprite = hero.sprite;
		fx.back = back;
		fx.flight = path;
		fx.from = hero.sprite.point();
		fx.wind = PointF.diff(hero.sprite.worldToCamera(path.get(path.size() - 1)), fx.from).normalize();
		if (back) fx.wind.negate();
		fx.flown = 0;
		fx.passed = 0;
		fx.begin(Phase.CRUMBLING);
		last = fx;
		return fx;
	}

	/** He is already in his new cell, or in the old one if there was nowhere to stand. */
	void arrive(){
		if (phase != Phase.CRUMBLING || !alive) return;
		passCells(Integer.MAX_VALUE);
		begin(Phase.FORMING);
		if (!back) Sample.INSTANCE.play(Assets.Sounds.TELEPORT, 0.4f, 1.2f);
		Sample.INSTANCE.playDelayed(Assets.Sounds.CLICK, formed(), 1f, back ? 1.5f : 1f);
	}

	/** Shows him whole at once, for when he dies on the way. */
	void show(){
		if (phase == Phase.SETTLING) return;
		phase = Phase.SETTLING;
		body.visible = false;
		sprite.alpha(hero.invisible > 0 ? 0.4f : 1f);
	}

	private float formed(){
		return back ? LEAD + FORM : FORM;
	}

	private void begin( Phase next ){
		phase = next;
		time = 0;
		rows = 0;
		place();
	}

	@Override
	public synchronized void update(){
		super.update();
		time += Game.elapsed;

		if (phase == Phase.CRUMBLING){
			if (back){
				passCells((int) (time / STEP));
				if (time >= Math.max(CRUMBLE, STEP * flight.size())) arrive();
			} else {
				flown += SPEED * Game.elapsed;
				passCells((int) (flown / PointF.distance(from, sprite.worldToCamera(flight.get(0)))));
				if (time > LOST) arrive();
			}
		} else if (phase == Phase.FORMING && time >= formed()){
			show();
		}

		if (phase != Phase.SETTLING) place();
		else if (countLiving() <= 1){ //only the hidden body is left
			if (last == this) last = null;
			kill();
		}
	}

	//his sprite cut at the line of sand: it goes down as he crumbles, and up as he forms
	private void place(){
		sprite.alpha(0);
		body.visible = sprite.visible;
		body.flipHorizontal = sprite.flipHorizontal;
		body.copy(sprite);

		//in Rewind he is already back, but the sand still falls where he was
		PointF at = phase == Phase.CRUMBLING ? from : sprite.point();

		int tall = Math.round(body.height);
		int line = phase == Phase.CRUMBLING ? (int) (tall * time / CRUMBLE) : tall - (int) (tall * (time - formed() + FORM) / FORM);
		line = Math.max(0, Math.min(tall, line));

		RectF part = body.frame();
		part.top += (part.bottom - part.top) * line / tall;
		body.frame(part);
		body.x = at.x;
		body.y = at.y + line * sprite.scale.y;
		if (line == tall) body.visible = false;

		float left = 1f - line / (float) tall;
		body.tint(GOLD, 0.6f * (1f - left));
		body.alpha(hero.invisible > 0 ? 0.4f : 1f);

		//a few grains for each row that crossed the line since the last frame
		int done = phase == Phase.CRUMBLING ? line : Math.min(tall, (int) (tall * time / FORM));
		for (; rows < done; rows++){
			int row = phase == Phase.CRUMBLING ? rows : tall - 1 - rows;
			if (!sprite.visible) continue;
			for (int i = 0; i < 4; i++){
				float x = at.x + Random.Float(0.15f, 0.85f) * sprite.width();
				float y = at.y + row * sprite.scale.y;
				grain().start(x, y, wind, (phase == Phase.CRUMBLING) != back, back);
			}
		}
	}

	private void passCells( int upTo ){
		//the last cell is where he forms, it needs no copy
		for (; passed < Math.min(upTo, flight.size() - 1); passed++){
			int cell = flight.get(passed);
			if (!Dungeon.level.heroFOV[cell]) continue;
			PointF p = sprite.worldToCamera(cell);
			//over an enemy it would only blur both
			if (Actor.findChar(cell) == null) ((Copy) recycle(Copy.class)).reset(sprite, p, back);
			for (int i = 0; i < 5; i++){
				grain().start(p.x + Random.Float(sprite.width()), p.y + Random.Float(0.3f, 0.9f) * sprite.height(), wind, true, back);
			}
		}
	}

	private Grain grain(){
		return (Grain) recycle(Grain.class);
	}

	/** Him an instant ago: fading, or clearer and clearer when time runs backwards. */
	public static class Copy extends Image {

		private static final float LIFE = 0.5f;
		private float left;
		private boolean back;

		void reset( CharSprite of, PointF at, boolean back ){
			revive();
			this.back = back;
			flipHorizontal = of.flipHorizontal;
			copy(of);
			point(at);
			left = LIFE;
			fade();
		}

		@Override
		public void update(){
			super.update();
			left -= Game.elapsed;
			if (left <= 0) kill();
			else fade();
		}

		private void fade(){
			float p = back ? 1f - left / LIFE : left / LIFE;
			tint(GOLD, 0.55f - 0.35f * p);
			alpha(0.8f * p);
		}
	}

	/** A grain of golden sand: blown after the weapon, or drawn into his body. Backwards, each does the opposite. */
	public static class Grain extends PixelParticle {

		private boolean back;

		void start( float x, float y, PointF wind, boolean blown, boolean back ){
			this.back = back;
			float life, vx, vy, fall;
			if (blown){
				life = back ? Random.Float(LEAD, 0.4f) : Random.Float(0.35f, 0.7f);
				float force = Random.Float(15, 55);
				vx = wind.x * force + Random.Float(-8, 8);
				vy = wind.y * force + Random.Float(-12, 4);
				fall = 60;
			} else {
				life = Random.Float(0.12f, 0.25f);
				vx = Random.Float(-12, 12) / life;
				vy = Random.Float(-10, 2) / life;
				fall = 0;
				x -= vx * life;
				y -= vy * life;
			}
			//the same path from its end
			if (back){
				x += vx * life;
				y += vy * life + fall * life * life / 2;
				vx = -vx;
				vy = -(vy + fall * life);
			}
			reset(x, y, SAND[Random.Int(SAND.length)], Random.Int(2) == 0 ? 1f : 1.5f, life);
			speed.set(vx, vy);
			acc.set(0, fall);
		}

		@Override
		public void update(){
			super.update();
			am = Math.min(1f, 3f * (back ? lifespan - left : left) / lifespan);
		}
	}
}
