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

package com.shatteredpixel.shatteredpixeldungeon.fork.nods;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.NpcSprites;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Placement;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.ForkRegions;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GuardSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SheepSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;

import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.watabou.noosa.Game;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/** The things and people of the challenges in Nods that stay put until the hero does something with them. */
public class NodProps {

	//frames of custom/nods.png
	static final int BLOCK = 0, BLOCK_USED = 1, CRACKS = 2, HOLE = 3, WORDS = 4, WORDS_READ = 5, VEIN = 6, VEIN_EMPTY = 7,
			FIRE = 8, FIRE_OUT = 10, SANDS = 11, SANDS_OUT = 12, STONE = 13, STONE_EMPTY = 14, CUBE = 15, PIECE = 16,
			PIECE_FIXED = 17, MACHINE = 18, CACAO = 19, SEAL = 20;

	/** Something you tap. It may be in a wall or part of a room, so Placement leaves it where it is unless it is loose. */
	public static abstract class Prop extends QuestNPC {

		@Override
		public boolean isObject(){
			return true;
		}

		protected int frame;

		{
			spriteClass = Sprite.class;
			properties.add(Property.INORGANIC);
		}

		//stands wherever there was space, so Placement.onSwitch may move it out of the way on floors of older versions
		public boolean loose(){
			return false;
		}

		//the hero touched it, on the actors' thread
		protected abstract void touch( Hero hero );

		@Override
		protected void talk(){}

		@Override
		public boolean interact( Char c ){
			if (c == Dungeon.hero) touch(Dungeon.hero);
			return true;
		}

		protected void window( final Runnable show ){
			Game.runOnRenderThread(show::run);
		}

		protected void show( int frame ){
			this.frame = frame;
			if (sprite instanceof Sprite) ((Sprite) sprite).show(frame);
		}

		int below(){
			return pos + Dungeon.level.width();
		}

		@Override
		public String description(){
			return Messages.get(this, "desc");
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("frame", frame);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			frame = bundle.getInt("frame");
		}
	}

	public static class Sprite extends MobSprite {

		private final TextureFilm frames;

		public Sprite(){
			this("custom/nods.png", 16, 16);
		}

		protected Sprite( String sheet, int width, int height ){
			texture(sheet);
			frames = new TextureFilm(texture, width, height);
			perspectiveRaise = 0f;
			renderShadow = false;
			show(0);
		}

		void show( int f ){
			boolean burning = f == FIRE;
			idle = new Animation(burning ? 6 : 1, true);
			if (burning) idle.frames(frames, f, f + 1);
			else idle.frames(frames, f);
			run = idle.clone();
			attack = idle.clone();
			zap = idle.clone();
			die = new Animation(1, false);
			die.frames(frames, f);
			play(idle, true);
		}

		@Override
		public void link( Char ch ){
			super.link(ch);
			renderShadow = false;
			if (ch instanceof Prop) show(((Prop) ch).frame);
			if (ch instanceof Cube) show(CUBE);
		}

		@Override
		public void turnTo( int from, int to ){}
	}

	//------------------------------------------------------------------
	// in the walls

	/** One holds the mushroom, one gold, and one somebody who was asleep in there. */
	public static class QuestionBlock extends Prop {

		static final int GOLD = 0, FOE = 1, PRIZE = 2;
		int holds = GOLD;

		{ frame = BLOCK; }

		@Override
		protected void touch( Hero hero ){
			if (frame == BLOCK_USED) return;
			show(BLOCK_USED);
			Sample.INSTANCE.play(Assets.Sounds.HIT_PARRY, 1f, 1.4f);
			if (holds == PRIZE) Nods.win(Nods.Nod.MUSHROOM, below());
			else {
				Dungeon.level.drop(new Gold(20 + 10 * Dungeon.scalingDepth()), below()).sprite.drop();
				if (holds == FOE) NodRooms.release(below(), "block");
			}
			hero.spendAndNext(1f);
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("holds", holds);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			holds = bundle.getInt("holds");
		}
	}

	/** A blast or a heavy weapon opens it at once; otherwise every blow is heard all around. */
	public static class CrackedWall extends Prop {

		int blows = 4;

		{ frame = CRACKS; }

		static boolean heavy( Hero hero ){
			KindOfWeapon w = hero.belongings.weapon();
			return w instanceof MeleeWeapon && ((MeleeWeapon) w).tier >= 4 || hero.STR() >= 16;
		}

		@Override
		protected void touch( Hero hero ){
			if (frame == HOLE) return;
			blows -= heavy(hero) ? blows : 1;
			Sample.INSTANCE.play(Assets.Sounds.ROCKS, 1f, 1.2f);
			PixelScene.shake(1, 0.2f);
			CellEmitter.get(below()).burst(Speck.factory(Speck.ROCK), 2);
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) if (m.alignment == Alignment.ENEMY && Dungeon.level.distance(m.pos, pos) <= 12) m.beckon(hero.pos);
			if (blows <= 0) open();
			else GLog.i(txt("noise"));
			hero.spendAndNext(1f);
		}

		void open(){
			if (frame == HOLE) return;
			show(HOLE);
			Nods.win(Nods.Nod.CHICKEN, below());
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("blows", blows);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			blows = bundle.getInt("blows");
		}
	}

	/** One word of the war cry, and someone who sleeps in front of it. */
	public static class WordWall extends Prop {

		{ frame = WORDS; }

		@Override
		protected void touch( Hero hero ){
			if (frame == WORDS_READ) return;
			for (Mob m : Dungeon.level.mobs){
				if (!(m instanceof NodMobs.Sleeper) || !m.isAlive()) continue;
				GLog.w(txt("guarded"));
				m.notice();
				m.beckon(hero.pos);
				return;
			}
			show(WORDS_READ);
			ForkQuests.add("nodn_shout", 1);
			int words = ForkQuests.get("nodn_shout");
			GameScene.flash(0x4066AAFF);
			Sample.INSTANCE.play(Assets.Sounds.CHALLENGE, 1f, 0.8f);
			GLog.p(txt("word_" + Math.min(3, words)));
			if (words >= 3) Nods.win(Nods.Nod.SHOUT, hero.pos);
			else Nods.Nod.SHOUT.again();
			hero.spendAndNext(1f);
		}
	}

	/** Blue stones that take a while to get out, and something that comes when it hears you. */
	public static class Vein extends Prop {

		public static final int NEEDED = 3;

		{ frame = VEIN; }

		@Override
		protected void touch( Hero hero ){
			if (frame == VEIN_EMPTY) return;
			show(VEIN_EMPTY);
			Sample.INSTANCE.play(Assets.Sounds.MINE);
			CellEmitter.get(below()).burst(Speck.factory(Speck.ROCK), 3);
			NodMobs.Fizzler f = new NodMobs.Fizzler();
			NodRooms.appear(f, NodRooms.around(hero.pos, 4, 8));
			f.beckon(hero.pos);
			int left = 0;
			for (Mob m : Dungeon.level.mobs) if (m instanceof Vein && ((Vein) m).frame == VEIN) left++;
			if (left == 0) Nods.win(Nods.Nod.PICK, hero.pos);
			else GLog.i(txt("got", NEEDED - left, NEEDED));
			hero.spendAndNext(5f);
		}
	}

	//------------------------------------------------------------------
	// on the floor

	/** Takes three caps for a bottle. */
	public static class ColaMachine extends Prop {

		public static final int PRICE = 3;

		{ frame = MACHINE; }

		@Override
		public boolean loose(){
			return true;
		}

		@Override
		protected void touch( Hero hero ){
			final NodItems.Cap caps = hero.belongings.getItem(NodItems.Cap.class);
			final int has = caps == null ? 0 : caps.quantity();
			lockIf(com.shatteredpixel.shatteredpixeldungeon.fork.ui.Locks.need(has, PRICE, Messages.get(com.shatteredpixel.shatteredpixeldungeon.fork.ui.Locks.class, "caps")));
			window(() -> ask(txt("intro", PRICE, has), index -> {
				if (index != 0) return;
				if (has == PRICE) caps.detachAll(hero.belongings.backpack);
				else caps.quantity(has - PRICE);
				Sample.INSTANCE.play(Assets.Sounds.UNLOCK);
				give(new NodItems.Cola());
				ForkQuests.log(Nods.Nod.COLA.key(), ForkRegions.noteDepth());
				ForkQuests.finish(Nods.Nod.COLA.key());
				Item.updateQuickslot();
			}, txt("opt_buy"), txt("opt_leave")));
		}
	}

	/** Fills the flask, but whoever died on the floor is back. Dark while its knight stands. */
	public static class Bonfire extends Prop {

		{ frame = FIRE_OUT; }

		@Override
		public boolean loose(){
			return true;
		}

		@Override
		protected void touch( Hero hero ){
			for (Mob m : Dungeon.level.mobs){
				if (m instanceof NodMobs.HollowKnight && m.isAlive()){
					GLog.w(txt("guarded"));
					return;
				}
			}
			if (frame == FIRE_OUT){
				show(FIRE);
				Sample.INSTANCE.play(Assets.Sounds.BURNING);
				GLog.p(txt("lit"));
				hero.spendAndNext(1f);
				return;
			}
			if (hero.visibleEnemies() > 0){
				GLog.w(txt("danger"));
				return;
			}
			window(() -> ask(txt("intro"), index -> { if (index == 0) rest(); }, txt("opt_rest"), txt("opt_leave")));
		}

		void rest(){
			Hero hero = Dungeon.hero;
			NodItems.Flask flask = com.shatteredpixel.shatteredpixeldungeon.fork.skills.Skills.get(hero, NodItems.Flask.class);
			if (flask == null || !flask.refill()){
				GLog.w(txt("full"));
				return;
			}
			Sample.INSTANCE.play(Assets.Sounds.BURNING);
			GLog.p(txt("rested"));
			NodRooms.repopulate();
			hero.spendAndNext(5f);
		}
	}

	/** Tap it and run: somewhere on the floor there is a piece of cacao until the sand runs out. */
	public static class Hourglass extends Prop {

		//a lost race can be run again, so only a won one empties it for good
		private boolean won = false;

		{ frame = SANDS; }

		//a race under way remembers where its hourglass is
		@Override
		public boolean loose(){
			return Dungeon.hero.buff(NodRelics.Race.class) == null;
		}

		void turned( boolean won ){
			this.won = won;
			show(won ? SANDS_OUT : SANDS);
		}

		@Override
		protected void touch( Hero hero ){
			if (won || NodRelics.Cacao.due() <= 0){
				GLog.i(txt("spent"));
				return;
			}
			if (hero.buff(NodRelics.Race.class) != null) return;
			window(() -> ask(txt("intro"), index -> { if (index == 0) start(); }, txt("opt_run"), txt("opt_leave")));
		}

		void start(){
			Hero hero = Dungeon.hero;
			boolean[] passable = NodRelics.Race.ways();
			PathFinder.buildDistanceMap(hero.pos, passable);
			ArrayList<Integer> far = new ArrayList<>();
			int best = 0;
			for (int pass = 0; pass < 2; pass++){
				for (int c = 0; c < passable.length; c++){
					int d = PathFinder.distance[c];
					if (!passable[c] || d == Integer.MAX_VALUE || d > 45 || Dungeon.level.map[c] == Terrain.DOOR
							|| Actor.findChar(c) != null || QuestNPC.onTransition(Dungeon.level, c)
							|| Dungeon.level.heaps.get(c) != null || Dungeon.level.traps.get(c) != null) continue;
					if (pass == 0) best = Math.max(best, d);
					else if (d >= best * 3/4 && Placement.leavesWayOpen(Dungeon.level, c)) far.add(c);
				}
			}
			if (far.isEmpty() || best < 8){
				GLog.w(txt("no_room"));
				return;
			}
			int goal = Random.element(far), steps = PathFinder.distance[goal];
			Prize prize = new Prize();
			prize.pos = goal;
			GameScene.add(prize);
			//a goal nobody has seen yet would be luck: the way is shown
			mapWay(hero.pos, goal, passable);
			NodRelics.Race race = new NodRelics.Race();
			race.goal = goal;
			race.glass = pos;
			race.floor = NodRelics.Race.here();
			race.total = race.left = Math.round(steps * 1.25f) + 6;
			race.attachTo(hero);
			RaceMark.look();
			show(SANDS_OUT);
			GameScene.updateFog();
			Sample.INSTANCE.play(Assets.Sounds.ALERT);
			GLog.w(txt("go", race.left));
		}

		private static void mapWay( int from, int to, boolean[] passable ){
			PathFinder.Path path = PathFinder.find(from, to, passable);
			if (path == null) return;
			for (int c : path) for (int n : PathFinder.NEIGHBOURS9){
				if (!Dungeon.level.discoverable[c + n]) continue;
				Dungeon.level.mapped[c + n] = true;
				//a trap ends the race, so none may hide along the way
				Trap t = Dungeon.level.traps.get(c + n);
				if (t != null && !t.visible) Dungeon.level.discover(c + n);
			}
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("won", won);
		}

		//glasses lost before they could be turned again come back full too: Cacao.due keeps the count
		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			won = bundle.getBoolean("won");
			frame = won ? SANDS_OUT : SANDS;
		}
	}

	/** The piece of cacao at the end of the race. */
	public static class Prize extends Prop {

		{ frame = CACAO; }

		@Override
		protected void touch( Hero hero ){
			NodRelics.Race race = hero.buff(NodRelics.Race.class);
			if (race != null) race.win();
			else leave();
			hero.spendAndNext(1f);
		}
	}

	/** The almost masterful sword. It takes half of your health to pull it out, and its guards don't sleep that well. */
	public static class SwordStone extends Prop {

		{
			frame = STONE;
			spriteClass = Looks.class;
		}

		//on a sheet of its own, a bit taller than a cell: with the sword and without it
		public static class Looks extends Sprite {

			public Looks(){
				super("custom/sword_stone.png", 15, 18);
				perspectiveRaise = 4/16f; //stands on the floor like the hero does
			}

			@Override
			void show( int f ){
				super.show(f == STONE_EMPTY ? 1 : 0);
			}
		}

		@Override
		protected void touch( Hero hero ){
			if (frame == STONE_EMPTY) return;
			final int cost = hero.HP / 2;
			window(() -> ask(txt("intro", cost), index -> { if (index == 0) pull(); }, txt("opt_pull"), txt("opt_leave")));
		}

		void pull(){
			if (frame == STONE_EMPTY) return;
			Hero hero = Dungeon.hero;
			show(STONE_EMPTY);
			//never more than half of what is left, so it can't kill
			int cost = hero.HP / 2;
			hero.HP -= cost;
			hero.sprite.showStatusWithIcon(CharSprite.NEGATIVE, Integer.toString(cost), FloatingText.PHYS_DMG);
			PixelScene.shake(3, 0.7f);
			Nods.win(Nods.Nod.SWORD, hero.pos);
			for (Mob m : Dungeon.level.mobs){
				if (!(m instanceof NodMobs.StoneGuard)) continue;
				m.notice();
				m.beckon(hero.pos);
			}
			hero.spendAndNext(1f);
		}
	}

	/** Three calls, three crowds. Leave the floor and it starts over. */
	public static class Seal extends Prop {

		private int wave = 0;

		{ frame = SEAL; }

		@Override
		public boolean loose(){
			return true;
		}

		@Override
		protected void touch( Hero hero ){
			if (Nods.Nod.GFB.state() == Nods.WON) GLog.i(txt("done"));
			else if (wave > 0) GLog.w(txt("fighting", wave));
			else window(() -> ask(txt("intro"), index -> { if (index == 0) nextWave(); }, txt("opt_call"), txt("opt_leave")));
		}

		private static int alive(){
			int n = 0;
			for (Mob m : Dungeon.level.mobs) if (m.isAlive() && m.alignment == Alignment.ENEMY && m.buff(NodMobs.Called.class) != null) n++;
			return n;
		}

		private void nextWave(){
			wave++;
			ForkQuests.set("gfb_floor", NodRelics.Race.here());
			GLog.w(txt("wave", wave));
			Sample.INSTANCE.play(Assets.Sounds.CHALLENGE);
			for (int i = 0; i < 2 + wave; i++){
				Mob m = Dungeon.level.createMob();
				if (NodRooms.appear(m, NodRooms.around(pos, 3, 8))){
					Buff.affect(m, NodMobs.Called.class);
					m.beckon(Dungeon.hero.pos);
				}
			}
		}

		@Override
		protected boolean act(){
			if (wave > 0 && Nods.Nod.GFB.state() != Nods.WON){
				if (ForkQuests.get("gfb_floor") != NodRelics.Race.here()){
					//the hero went away and came back
					for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) if (m.buff(NodMobs.Called.class) != null) NodRooms.remove(m);
					wave = 0;
					GLog.w(txt("reset"));
				} else if (alive() == 0){
					if (wave < 3) nextWave();
					else Nods.win(Nods.Nod.GFB, Dungeon.hero.pos);
				}
			}
			return super.act();
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("wave", wave);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			wave = bundle.getInt("wave");
		}
	}

	//------------------------------------------------------------------
	// the row of blocks

	/** Fill the gaps of the last row and it vanishes, leaving the stubborn piece. Tap a fixed one to start over. */
	public static class PieceBlock extends Prop {

		int home = -1;
		boolean fixed = false;
		int[] gaps = new int[0], room = new int[0];

		{ frame = PIECE; }

		private static ArrayList<PieceBlock> blocks(){
			ArrayList<PieceBlock> all = new ArrayList<>();
			for (Mob m : Dungeon.level.mobs) if (m instanceof PieceBlock) all.add((PieceBlock) m);
			return all;
		}

		private boolean isGap( int cell ){
			for (int g : gaps) if (g == cell) return true;
			return false;
		}

		@Override
		protected void touch( Hero hero ){
			int dir = pos - hero.pos, to = pos + dir, from = pos;
			boolean straight = Math.abs(dir) == 1 || Math.abs(dir) == Dungeon.level.width();
			if (fixed){
				if (isGap(pos)) return;
				for (PieceBlock b : blocks()) if (!b.fixed && Actor.findChar(b.home) == null){
					b.pos = b.home;
					if (b.sprite != null) b.sprite.place(b.pos);
				}
				GLog.i(txt("back"));
				hero.spendAndNext(1f);
				return;
			}
			if (!straight || !Dig.inside(room, to) || Actor.findChar(to) != null || hero.rooted){
				GLog.i(txt(straight ? "stuck" : "diagonal"));
				return;
			}
			Sample.INSTANCE.play(Assets.Sounds.ROCKS, 0.4f, 1.4f);
			sprite.move(from, to);
			pos = to;
			hero.sprite.move(hero.pos, from);
			hero.move(from);
			if (isGap(pos)){
				fixed = true;
				show(PIECE_FIXED);
			}
			row();
			hero.spendAndNext(1/hero.speed());
		}

		private void row(){
			for (int g : gaps){
				Mob m = Dungeon.level.findMob(g);
				if (!(m instanceof PieceBlock) || !((PieceBlock) m).fixed) return;
			}
			Sample.INSTANCE.play(Assets.Sounds.LEVELUP);
			int middle = pos;
			for (PieceBlock b : blocks()){
				if (b.home < 0 && !b.isGap(b.pos)) middle = b.pos;
				b.leave();
			}
			Nods.win(Nods.Nod.PIECE, middle);
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("home", home);
			bundle.put("fixed", fixed);
			bundle.put("gaps", gaps);
			bundle.put("room", room);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			home = bundle.getInt("home");
			fixed = bundle.getBoolean("fixed");
			gaps = bundle.getIntArray("gaps");
			room = bundle.getIntArray("room");
		}
	}

	//------------------------------------------------------------------

	/** The cube once it is on the floor: enemies hit it, you push it or take it with you. */
	public static class Cube extends NPC {

		{
			spriteClass = Sprite.class;
			alignment = Alignment.ALLY;
			state = PASSIVE;
			HP = HT = 30 + 10 * Dungeon.scalingDepth();
			properties.add(Property.IMMOVABLE);
			properties.add(Property.INORGANIC);
		}

		@Override
		protected boolean act(){
			throwItems();
			spend(TICK);
			return true;
		}

		@Override
		public int defenseSkill( Char enemy ){
			return 0;
		}

		@Override
		public boolean reset(){
			return true;
		}

		@Override
		public boolean interact( Char c ){
			if (c != Dungeon.hero) return true;
			Game.runOnRenderThread(() -> GameScene.show(new WndOptions(sprite(), Messages.titleCase(name()),
					Messages.get(Cube.this, "ask"), Messages.get(Cube.this, "opt_push"), Messages.get(Cube.this, "opt_take")){
				@Override
				protected void onSelect( int index ){
					if (index == 0) push(Dungeon.hero);
					else if (index == 1) take(Dungeon.hero);
				}
			}));
			return true;
		}

		void push( Hero hero ){
			int dir = pos - hero.pos, to = pos + dir, from = pos;
			if (!Dungeon.level.insideMap(to) || !Dungeon.level.passable[to] || Actor.findChar(to) != null || hero.rooted
					|| Dungeon.level.distance(from, to) != 1){
				GLog.i(Messages.get(this, "stuck"));
				return;
			}
			Sample.INSTANCE.play(Assets.Sounds.ROCKS, 0.4f, 1.4f);
			sprite.move(from, to);
			move(to);
			hero.sprite.move(hero.pos, from);
			hero.move(from);
			hero.spendAndNext(1/hero.speed());
		}

		void take( Hero hero ){
			NodItems.CompanionCube item = new NodItems.CompanionCube();
			item.health = HP / (float) HT;
			if (!item.collect(hero.belongings.backpack)){
				GLog.w(Messages.get(this, "pack_full"));
				return;
			}
			destroy();
			sprite.killAndErase();
			Sample.INSTANCE.play(Assets.Sounds.ITEM);
			hero.spendAndNext(1f);
		}

		@Override
		public String description(){
			return Messages.get(this, "desc");
		}
	}

	//------------------------------------------------------------------
	// people

	/** He was an adventurer once. Gives his arrows for something to eat. */
	public static class RetiredGuard extends QuestNPC {

		{ spriteClass = GuardSprite.class; }

		@Override
		protected void talk(){
			if (Nods.Nod.ARROW.state() == Nods.WON){
				say("after");
				return;
			}
			final Food food = Dungeon.hero.belongings.getItem(Food.class);
			lockIf(com.shatteredpixel.shatteredpixeldungeon.fork.ui.Locks.unless(food != null, Messages.get(com.shatteredpixel.shatteredpixeldungeon.fork.ui.Locks.class, "food")));
			ask(txt("intro"), index -> {
				if (index != 0) return;
				food.detach(Dungeon.hero.belongings.backpack);
				Sample.INSTANCE.play(Assets.Sounds.EAT);
				Item arrows = new NodItems.KneeArrow().quantity(3);
				arrows.identify();
				give(arrows);
				Nods.won(Nods.Nod.ARROW);
				say("thanks");
			}, food == null ? txt("opt_food") : txt("opt_give", food.name()), txt("opt_leave"));
		}
	}

	/** Leave everybody on this floor alive while you explore it, and she bakes for you. */
	public static class GoatLady extends QuestNPC {

		public static final float EXPLORE = 0.8f;

		{ spriteClass = SheepSprite.class; }

		static void failed(){
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) if (m instanceof GoatLady) ((GoatLady) m).leave();
			ForkQuests.set("cake_floor", 0);
			Nods.Nod.CAKE.again();
			GLog.n(Messages.get(GoatLady.class, "failed"));
		}

		static float explored( Level level ){
			boolean[] reach = Placement.reachable(level);
			int all = 0, seen = 0;
			for (int c = 0; c < reach.length; c++){
				if (!reach[c] || !level.passable[c]) continue;
				all++;
				if (level.visited[c]) seen++;
			}
			return all == 0 ? 0 : seen / (float) all;
		}

		@Override
		protected void talk(){
			if (Nods.Nod.CAKE.state() == Nods.WON) say("after");
			else if (ForkQuests.get("cake_floor") == NodRelics.Race.here()){
				float seen = explored(Dungeon.level);
				if (seen < EXPLORE) say("progress", Math.round(100 * seen), Math.round(100 * EXPLORE));
				else {
					ForkQuests.set("cake_floor", 0);
					say("thanks");
					Nods.win(Nods.Nod.CAKE, Dungeon.hero.pos);
				}
			} else ask(txt("intro", Math.round(100 * EXPLORE)), index -> {
				if (index != 0) return;
				ForkQuests.set("cake_floor", NodRelics.Race.here());
				GLog.w(txt("begins"));
			}, txt("opt_yes"), txt("opt_leave"));
		}
	}

	/** Three travellers, and one of them isn't one. Exactly one lies. */
	public static class Suspect extends QuestNPC {

		static final int[] COLOURS = { 0xFF7777, 0x77AAFF, 0x88FF88 };

		int who, liar, about;
		//what this one says about another: that it is the impostor, or that it isn't
		boolean blames;

		{ spriteClass = Looks.class; }

		@Override
		public String name(){
			return Messages.get(this, "name_" + who);
		}

		//the liar's word is false and everyone else's is true. True if that points at one person only
		static boolean solvable( int[] about, boolean[] blames ){
			int fits = 0;
			for (int liar = 0; liar < 3; liar++) if (fits(about, blames, liar)) fits++;
			return fits == 1;
		}

		static boolean fits( int[] about, boolean[] blames, int liar ){
			for (int i = 0; i < 3; i++){
				boolean truth = blames[i] == (about[i] == liar);
				if (truth == (i == liar)) return false;
			}
			return true;
		}

		private static ArrayList<Suspect> suspects(){
			ArrayList<Suspect> all = new ArrayList<>();
			for (Mob m : Dungeon.level.mobs) if (m instanceof Suspect) all.add((Suspect) m);
			return all;
		}

		@Override
		protected void talk(){
			ask(txt("intro") + "\n\n" + txt(blames ? "blames" : "clears", Messages.get(this, "name_" + about)), index -> {
				if (index == 0) accuse();
			}, txt("opt_accuse"), txt("opt_leave"));
		}

		void accuse(){
			boolean right = who == liar;
			GLog.w(txt(right ? "right" : "wrong"));
			for (Suspect s : suspects()){
				if (right && s != this){
					Dungeon.level.drop(new Gold(15 + 8 * Dungeon.scalingDepth()), s.pos).sprite.drop();
					s.leave();
					continue;
				}
				NodMobs.Impostor foe = new NodMobs.Impostor();
				foe.pos = s.pos;
				foe.real = s.who == liar;
				foe.colour = s.who;
				s.destroy();
				s.sprite.killAndErase();
				foe.state = foe.HUNTING;
				GameScene.add(foe);
				CellEmitter.get(foe.pos).burst(Speck.factory(Speck.WOOL), 6);
			}
			Sample.INSTANCE.play(Assets.Sounds.PUFF);
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("who", who);
			bundle.put("liar", liar);
			bundle.put("about", about);
			bundle.put("blames", blames);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			who = bundle.getInt("who");
			liar = bundle.getInt("liar");
			about = bundle.getInt("about");
			blames = bundle.getBoolean("blames");
		}

		public static class Looks extends NpcSprites.Adventurer {

			private int colour = 0xFFFFFF;

			@Override
			public void link( Char ch ){
				super.link(ch);
				if (ch instanceof Suspect) colour = COLOURS[((Suspect) ch).who];
				resetColor();
			}

			@Override
			public void resetColor(){
				super.resetColor();
				if (colour != 0xFFFFFF) tint(colour, 0.35f);
			}
		}
	}

}
