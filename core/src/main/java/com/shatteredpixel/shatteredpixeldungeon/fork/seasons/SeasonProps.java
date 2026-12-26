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

package com.shatteredpixel.shatteredpixeldungeon.fork.seasons;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Wraith;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.DirectableAlly;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.staffs.SummonSprites;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.Shade;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.VeilStalker;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.Arrays;

/** The people, the board, the doll, the chick and the candles of the holidays. */
public class SeasonProps {

	//columns of custom/seasons.png, which has two rows: standing and breathing
	static final int DOLL = 0, DOLL_FIRE = 1, BOARD = 2, KING = 4, TEJO = 7, DANCER = 8;
	private static final int COLUMNS = 10;

	/** One column of the sheet for those who only stand there. */
	public static abstract class Looks extends MobSprite {

		Looks( int first, int second, int fps ){
			texture("custom/seasons.png");
			pose(first, second, fps);
		}

		void pose( int first, int second, int fps ){
			TextureFilm frames = new TextureFilm(texture, 16, 16);
			idle = new Animation(fps, true);
			idle.frames(frames, first, second);
			run = idle.clone();
			attack = idle.clone();
			zap = idle.clone();
			die = new Animation(1, false);
			die.frames(frames, first);
			play(idle, true);
		}
	}

	//------------------------------------------------------------------
	// Three Kings: you accept one gift

	public static class King extends QuestNPC {

		static final int GOLD = 0, INCENSE = 1, MYRRH = 2;
		private static final String[] NAMES = { "gold", "incense", "myrrh" };

		int who = GOLD;

		{ spriteClass = Crowned.class; }

		public King who( int who ){
			this.who = who;
			return this;
		}

		@Override
		public String name(){
			return Messages.get(this, "name_" + NAMES[who]);
		}

		@Override
		protected void talk(){
			ask(txt("offer_" + NAMES[who]), index -> {
				if (index == 0) accept();
			}, txt("opt_yes"), txt("opt_no"));
		}

		Item gift(){
			switch (who){
				case GOLD:    return new Gold(100 + 25 * Dungeon.scalingDepth());
				case INCENSE: return Generator.randomUsingDefaults(Generator.Category.SCROLL).quantity(2).identify();
				default:      return new PotionOfHealing().identify();
			}
		}

		void accept(){
			if (!isAlive() || !Dungeon.level.mobs.contains(this)) return;
			give(gift());
			GLog.p(txt("farewell"));
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) if (m instanceof King) ((King) m).leave();
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("who", who);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			who = bundle.getInt("who");
		}

		public static class Crowned extends Looks {

			public Crowned(){
				super(KING, KING + COLUMNS, 2);
			}

			@Override
			public void link( Char ch ){
				super.link(ch);
				if (ch instanceof King) pose(KING + ((King) ch).who, KING + ((King) ch).who + COLUMNS, 2);
			}
		}
	}

	//------------------------------------------------------------------
	// the parade: they dance from one end of the floor to the other

	public static class Dancer extends NPC {

		int dress = 0, goal = -1;
		boolean gave = false;

		{ spriteClass = Dressed.class; }

		public Dancer dressed( int dress ){
			this.dress = dress;
			return this;
		}

		@Override
		protected boolean act(){
			throwItems();
			//in single file: each goes after the one before, and the first chooses the way
			Dancer before = null;
			int behind = 0;
			for (Mob m : Dungeon.level.mobs){
				if (!(m instanceof Dancer) || m == this) continue;
				if (m.id() < id() && (before == null || m.id() > before.id())) before = (Dancer) m;
				behind = Math.max(behind, Dungeon.level.distance(pos, m.pos));
			}
			if (before != null){
				goal = before.pos;
				if (Dungeon.level.adjacent(pos, goal)){
					spend(TICK);
					return true;
				}
			} else {
				if (goal == -1 || Dungeon.level.distance(pos, goal) <= 2) goal = Dungeon.level.randomDestination(this);
				if (behind > 4 && Random.Int(4) != 0){
					spend(TICK);
					return true;
				}
			}
			int step = way(true);
			//back through a corridor the others fill
			if (step == -1 && before == null) step = way(false);
			Char there = step == -1 ? null : Actor.findChar(step);
			if (step != -1 && !Dungeon.level.avoid[step] && (there == null || there instanceof Dancer)){
				int from = pos;
				if (there != null){
					there.sprite.move(step, from);
					there.move(from, false);
				}
				move(step);
				spend(1 / speed());
				return moveSprite(from, pos);
			}
			if (step == -1) goal = -1;
			spend(TICK);
			return true;
		}

		//around whoever is standing there, seen or not, or through them
		private int way( boolean around ){
			if (goal == -1) return -1;
			boolean[] seen = new boolean[Dungeon.level.length()];
			Arrays.fill(seen, around);
			return Dungeon.findStep(this, goal, Dungeon.level.passable, seen, true);
		}

		@Override
		public boolean interact( Char c ){
			if (c != Dungeon.hero) return true;
			for (Mob m : Dungeon.level.mobs) if (m instanceof Dancer && ((Dancer) m).gave) return super.interact(c);
			gave = true;
			SeasonItems.Cornstarch gift = new SeasonItems.Cornstarch();
			GLog.p(Messages.get(this, "gift"));
			if (!gift.collect(Dungeon.hero.belongings.backpack)) Dungeon.level.drop(gift, Dungeon.hero.pos).sprite.drop();
			Sample.INSTANCE.play(Assets.Sounds.ITEM);
			return true;
		}

		@Override
		public int defenseSkill( Char enemy ){
			return INFINITE_EVASION;
		}

		@Override
		public void damage( int dmg, Object src ){}

		@Override
		public boolean add( Buff buff ){
			return false;
		}

		@Override
		public boolean reset(){
			return true;
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("dress", dress);
			bundle.put("gave", gave);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			dress = bundle.getInt("dress");
			gave = bundle.getBoolean("gave");
		}

		public static class Dressed extends Looks {

			public Dressed(){
				super(DANCER, DANCER + COLUMNS, 6);
			}

			@Override
			public void link( Char ch ){
				super.link(ch);
				if (ch instanceof Dancer) pose(DANCER + ((Dancer) ch).dress, DANCER + ((Dancer) ch).dress + COLUMNS, 6);
			}
		}
	}

	//------------------------------------------------------------------
	// tejo

	/** On the wall. It remembers the throws, so that leaving the window loses nothing. */
	public static class Board extends QuestNPC {

		public static final int THROWS = 3;

		int left = THROWS, points = 0;

		{
			spriteClass = OnWall.class;
			properties.add(Property.INORGANIC);
			properties.add(Property.IMMOVABLE);
		}

		@Override
		public boolean isObject(){
			return true;
		}

		@Override
		protected void talk(){
			if (left > 0) GameScene.show(new WndTejo(this));
			else GLog.i(txt("over"));
		}

		//a throw, by how far from the middle of the board it landed (0 to 1)
		static int score( float off ){
			return off < 0.12f ? 3 : off < 0.35f ? 2 : off < 0.65f ? 1 : 0;
		}

		int thrown( float off ){
			int p = score(off);
			left--;
			points += p;
			if (p == 3){
				Sample.INSTANCE.play(Assets.Sounds.BLAST, 0.6f, 1.4f);
				CellEmitter.center(pos).burst(BlastParticle.FACTORY, 10);
				PixelScene.shake(1, 0.2f);
			} else Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG, 0.7f, 1.2f);
			if (left == 0) pay();
			return p;
		}

		void pay(){
			int cell = pos + Dungeon.level.width();
			if (points == 0){
				GLog.w(txt("lost"));
				return;
			}
			if (points < 4) drop(new Gold(20 + 10 * Dungeon.scalingDepth()), cell);
			else {
				drop(Generator.randomUsingDefaults(Generator.Category.POTION), cell);
				if (points >= 7) drop(Generator.randomUsingDefaults(Generator.Category.SCROLL), cell);
				if (points == 3 * THROWS) drop(Generator.randomUsingDefaults(Generator.Category.STONE), cell);
			}
			GLog.p(txt("won", points));
		}

		private static void drop( Item item, int cell ){
			Heap h = Dungeon.level.drop(item, cell);
			if (h.sprite != null) h.sprite.drop();
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("left", left);
			bundle.put("points", points);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			left = bundle.getInt("left");
			points = bundle.getInt("points");
		}

		public static class OnWall extends Looks {

			public OnWall(){
				super(BOARD, BOARD, 1);
				perspectiveRaise = 0f;
				renderShadow = false;
			}

			@Override
			public void link( Char ch ){
				super.link(ch);
				renderShadow = false;
			}

			@Override
			public void turnTo( int from, int to ){}
		}
	}

	/** He keeps the board company and explains the game. */
	public static class TejoPlayer extends QuestNPC {

		{ spriteClass = Hatted.class; }

		@Override
		protected void talk(){
			Board board = null;
			for (Mob m : Dungeon.level.mobs) if (m instanceof Board) board = (Board) m;
			final Board b = board;
			if (b == null || b.left == 0) say("after");
			else ask(txt("intro", Board.THROWS), index -> {
				if (index == 0) b.talk();
			}, txt("opt_yes"), txt("opt_no"));
		}

		public static class Hatted extends Looks {
			public Hatted(){
				super(TEJO, TEJO + COLUMNS, 2);
			}
		}
	}

	//------------------------------------------------------------------
	// the old year, burning

	public static class BurningDoll extends QuestNPC {

		static final int FUSE = 5;

		int turns = FUSE;
		float power = 1f;

		{
			spriteClass = Burning.class;
			properties.add(Property.INORGANIC);
			properties.add(Property.IMMOVABLE);
		}

		@Override
		public boolean isObject(){
			return true;
		}

		@Override
		protected void talk(){}

		@Override
		protected boolean act(){
			if (--turns <= 0){
				explode();
				return true;
			}
			Seasons.noise(pos, 12);
			spend(TICK);
			return true;
		}

		void explode(){
			int at = pos;
			destroy();
			if (sprite != null) sprite.killAndErase();
			Sample.INSTANCE.play(Assets.Sounds.BLAST);
			PixelScene.shake(2, 0.3f);
			for (int i : PathFinder.NEIGHBOURS9){
				int c = at + i;
				if (!Dungeon.level.insideMap(c)) continue;
				if (Dungeon.level.heroFOV[c]){
					CellEmitter.center(c).burst(BlastParticle.FACTORY, 6);
					CellEmitter.get(c).burst(SmokeParticle.FACTORY, 3);
				}
				Char ch = Actor.findChar(c);
				if (ch == null || !ch.isAlive()) continue;
				//half a bomb when stuffed with nothing of value, a whole one at best
				int dmg = Math.round(power / 2f * Random.NormalIntRange(4 + Dungeon.scalingDepth(), 12 + 3 * Dungeon.scalingDepth()));
				dmg -= ch.drRoll();
				if (dmg > 0) ch.damage(dmg, this);
				if (ch == Dungeon.hero && !ch.isAlive()){
					Dungeon.fail(this);
					GLog.n(Messages.get(this, "ondeath"));
				}
			}
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("fuse", turns);
			bundle.put("power", power);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			turns = bundle.getInt("fuse");
			power = bundle.getFloat("power");
		}

		public static class Burning extends Looks {
			public Burning(){
				super(DOLL, DOLL_FIRE, 6);
			}
		}
	}

	//------------------------------------------------------------------
	// the chick

	/** Weak, but it brings you the seeds it sees. */
	public static class Chick extends DirectableAlly {

		static final int SIGHT = 8;

		{
			spriteClass = Small.class;
			grow();
			HP = HT;
		}

		//keeps up with the hero, with the same share of health
		void grow(){
			int lvl = Dungeon.hero == null ? 1 : Dungeon.hero.lvl, ht = 8 + 3 * lvl;
			if (ht != HT){
				HP = Math.max(1, Math.round(ht * (HT > 0 ? HP / (float) HT : 1f)));
				HT = ht;
			}
			defenseSkill = 6 + lvl;
		}

		@Override
		protected boolean act(){
			grow();
			if (!rooted && paralysed == 0 && fieldOfView != null && fieldOfView.length == Dungeon.level.length()){
				Heap here = Dungeon.level.heaps.get(pos);
				if (seeds(here)) take(here);
				int to = nearestSeed();
				if (to != -1){
					int from = pos;
					if (getCloser(to)){
						spend(1 / speed());
						return moveSprite(from, pos);
					}
				}
			}
			return super.act();
		}

		private static boolean seeds( Heap h ){
			if (h == null || h.type != Heap.Type.HEAP || h.hidden || h.forkLeft || h.isEmpty()) return false;
			for (Item i : h.items) if (!(i instanceof Plant.Seed)) return false;
			return true;
		}

		private int nearestSeed(){
			int best = -1;
			//not in a fight, and never far from the hero
			for (Mob m : Dungeon.level.mobs) if (m.alignment == Alignment.ENEMY && m.state == m.HUNTING && fieldOfView[m.pos]) return -1;
			for (Heap h : Dungeon.level.heaps.valueList()){
				if (!seeds(h) || !fieldOfView[h.pos] && !Dungeon.level.heroFOV[h.pos] || h.pos == Dungeon.hero.pos || Dungeon.level.distance(h.pos, Dungeon.hero.pos) > SIGHT) continue;
				if (best == -1 || Dungeon.level.distance(pos, h.pos) < Dungeon.level.distance(pos, best)) best = h.pos;
			}
			return best;
		}

		private void take( Heap h ){
			while (!h.isEmpty()){
				Item seed = h.pickUp();
				if (seed.collect(Dungeon.hero.belongings.backpack)) GLog.i(Messages.get(this, "found", seed.name()));
				else {
					Heap left = Dungeon.level.drop(seed, Dungeon.hero.pos);
					left.forkLeft = true; //no room: not to be fetched again
					if (left.sprite != null) left.sprite.drop();
				}
			}
		}

		@Override
		public int attackSkill( Char target ){
			return 8 + (Dungeon.hero == null ? 1 : Dungeon.hero.lvl);
		}

		@Override
		public int damageRoll(){
			return Random.NormalIntRange(1, 2 + (Dungeon.hero == null ? 1 : Dungeon.hero.lvl) / 3);
		}

		public static class Small extends SummonSprites.Chicken {
			public Small(){
				super();
				scale.set(0.7f);
			}
		}
	}

	//------------------------------------------------------------------
	// candles

	/** The number in each cell is how many turns its candle has left. */
	public static class CandleLight extends Blob {

		public static final int LASTS = 300, RADIUS = 2;

		@Override
		protected void evolve(){
			Level level = Dungeon.level;
			for (int i = area.left; i < area.right; i++) for (int j = area.top; j < area.bottom; j++){
				int cell = i + j * level.width();
				if (cur[cell] <= 0) continue;
				off[cell] = cur[cell] - 1;
				volume += off[cell];
				if (off[cell] <= 0) continue;
				if (level.distance(cell, Dungeon.hero.pos) <= RADIUS) Buff.prolong(Dungeon.hero, Light.class, 2f);
				for (Mob m : level.mobs){
					if (shadow(m) && level.distance(cell, m.pos) <= RADIUS) Buff.prolong(m, Terror.class, 2f).object = Dungeon.hero.id();
				}
			}
		}

		//Veil stalkers already run from any light
		static boolean shadow( Mob m ){
			return m.alignment == Char.Alignment.ENEMY && (m instanceof Shade || m instanceof Wraith)
					&& !(m instanceof VeilStalker) && !Char.hasProp(m, Char.Property.BOSS) && !Char.hasProp(m, Char.Property.MINIBOSS);
		}

		boolean burnsAt( int cell ){
			return volume > 0 && cur != null && cur[cell] > 0;
		}

		boolean reaches( Level level, int cell ){
			if (volume <= 0 || cur == null) return false;
			int w = level.width();
			for (int dy = -RADIUS; dy <= RADIUS; dy++) for (int dx = -RADIUS; dx <= RADIUS; dx++){
				int c = cell + dx + dy * w;
				if (c >= 0 && c < cur.length && cur[c] > 0 && level.distance(c, cell) <= RADIUS) return true;
			}
			return false;
		}

		@Override
		public void use( BlobEmitter emitter ){
			super.use(emitter);
			emitter.bound.set(0.4f, 0.3f, 0.6f, 0.6f);
			emitter.pour(FlameParticle.FACTORY, 0.15f);
		}

		@Override
		public String tileDesc(){
			return Messages.get(this, "desc");
		}
	}
}
