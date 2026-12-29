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

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.SpellSprite;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.LeafParticle;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TalismanOfForesight;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRemoveCurse;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/** The things of the holidays from around the world. Their descriptions tell the real tradition before what they do. */
public class WorldItems {

	static ArrayList<Mob> near( Hero hero, int radius, Char.Alignment side ){
		ArrayList<Mob> found = new ArrayList<>();
		for (Mob m : Dungeon.level.mobs){
			if (m.alignment == side && m.isAlive() && Dungeon.level.heroFOV[m.pos] && Dungeon.level.distance(m.pos, hero.pos) <= radius) found.add(m);
		}
		return found;
	}

	static void heal( Char ch, int percent ){
		int heal = Math.min(ch.HT - ch.HP, Math.max(1, ch.HT * percent / 100));
		if (heal <= 0) return;
		ch.HP += heal;
		if (ch.sprite != null) ch.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal), FloatingText.HEALING);
	}

	static void give( Hero hero, Item item ){
		if (item.collect(hero.belongings.backpack)) return;
		Dungeon.level.drop(item, hero.pos).sprite.drop();
	}

	//------------------------------------------------------------------

	/** Setsubun: beans that drive demons out. */
	public static class Beans extends SeasonItems.Festive {

		static final int RADIUS = 1;
		static final float FEAR = 8f;

		{
			image = ForkItemSprites.SEASON_BEANS;
			usesTargeting = true;
		}

		@Override
		protected void use( Hero hero ){
			doThrow(hero);
		}

		@Override
		protected void onThrow( int cell ){
			if (Dungeon.level.pit[cell]){
				super.onThrow(cell);
				return;
			}
			Sample.INSTANCE.play(Assets.Sounds.ROCKS, 0.4f, 1.8f);
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
				if (m.alignment == Char.Alignment.ENEMY && Dungeon.level.distance(m.pos, cell) <= RADIUS){
					Buff.affect(m, Terror.class, FEAR).object = Dungeon.hero.id();
				}
			}
			if (Dungeon.level.heroFOV[cell]) CellEmitter.get(cell).burst(Speck.factory(Speck.ROCK), 5);
		}
	}

	/** Eid al-Fitr: the fast is over, and the sweets are for everybody. */
	public static class Cookies extends SeasonItems.Festive {

		static final float FOOD = 75f, BLESSED = 20f;

		{ image = ForkItemSprites.SEASON_COOKIES; }

		@Override
		protected void use( Hero hero ){
			spent(hero);
			Hunger hunger = Buff.affect(hero, Hunger.class);
			hunger.satisfy(hunger.hunger() >= Hunger.HUNGRY ? 2 * FOOD : FOOD);
			SpellSprite.show(hero, SpellSprite.FOOD);
			Sample.INSTANCE.play(Assets.Sounds.EAT);
			for (Mob m : near(hero, 8, Char.Alignment.ALLY)) Buff.prolong(m, Bless.class, BLESSED);
		}
	}

	/** Nowruz: let go in the water, they take bad luck with them. */
	public static class Sprouts extends SeasonItems.Festive {

		static final float BLESSED = 30f;

		{ image = ForkItemSprites.SEASON_SPROUTS; }

		static int water( int pos ){
			for (int i : PathFinder.NEIGHBOURS9) if (Dungeon.level.insideMap(pos + i) && Dungeon.level.water[pos + i]) return pos + i;
			return -1;
		}

		@Override
		protected void use( Hero hero ){
			int water = water(hero.pos);
			if (water < 0){
				GLog.w(Messages.get(this, "no_water"));
				return;
			}
			spent(hero);
			GameScene.ripple(water);
			CellEmitter.get(water).burst(LeafParticle.GENERAL, 8);
			Sample.INSTANCE.play(Assets.Sounds.WATER);
			Item cursed = null;
			//the backpack goes after what is worn
			for (Item i : hero.belongings) if (cursed == null && cursed(i)) cursed = i;
			if (cursed != null){
				ScrollOfRemoveCurse.uncurse(hero, cursed);
				Item.updateQuickslot();
				GLog.p(Messages.get(this, "lifted", cursed.name()));
			} else {
				Buff.prolong(hero, Bless.class, BLESSED);
				GLog.p(Messages.get(this, "nothing"));
			}
		}

		private static boolean cursed( Item i ){
			return i.cursed && ScrollOfRemoveCurse.uncursable(i);
		}
	}

	/** Holi: whoever is covered in colour can't hide. */
	public static class Powder extends SeasonItems.Festive {

		static final int RADIUS = 1;
		static final float DYED = 50f;
		private static final int[] COLORS = { 0xE67FAE, 0xF2C94C, 0x39B7B0, 0x8E44AD, 0x6CC070 };

		{
			image = ForkItemSprites.SEASON_POWDER;
			usesTargeting = true;
		}

		@Override
		protected void use( Hero hero ){
			doThrow(hero);
		}

		@Override
		protected void onThrow( int cell ){
			if (Dungeon.level.pit[cell]){
				super.onThrow(cell);
				return;
			}
			Sample.INSTANCE.play(Assets.Sounds.PUFF);
			for (int i : PathFinder.NEIGHBOURS9){
				int c = cell + i;
				if (Dungeon.level.insideMap(c) && !Dungeon.level.solid[c] && Dungeon.level.heroFOV[c]) Splash.at(c, COLORS[Random.Int(COLORS.length)], 6);
			}
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
				if (m.alignment != Char.Alignment.ENEMY || Dungeon.level.distance(m.pos, cell) > RADIUS) continue;
				Buff.detach(m, Invisibility.class);
				Buff.append(Dungeon.hero, TalismanOfForesight.CharAwareness.class, DYED).charID = m.id();
			}
			Dungeon.observe();
		}
	}

	/** Songkran: water that washes the old year away. */
	public static class Water extends SeasonItems.Festive {

		static final int RADIUS = 2;

		{ image = ForkItemSprites.SEASON_WATER; }

		@Override
		protected void use( Hero hero ){
			spent(hero);
			Sample.INSTANCE.play(Assets.Sounds.WATER);
			Blob fire = Dungeon.level.blobs.get(Fire.class);
			for (int c = 0; c < Dungeon.level.length(); c++){
				if (Dungeon.level.distance(c, hero.pos) > RADIUS || Dungeon.level.solid[c]) continue;
				if (fire != null && fire.volume > 0) fire.clear(c);
				if (Dungeon.level.heroFOV[c] && Random.Int(2) == 0) Splash.at(c, 0x8FE3DC, 4);
			}
			wash(hero);
			for (Mob m : near(hero, RADIUS, Char.Alignment.ALLY)) wash(m);
		}

		private static void wash( Char ch ){
			for (Buff b : ch.buffs()) if (b.type == Buff.buffType.NEGATIVE && washes(b)) b.detach();
		}

		//what sticks to the skin; what is in the blood or the head stays
		private static boolean washes( Buff b ){
			return b instanceof Burning
					|| b instanceof Ooze
					|| b instanceof Corrosion
					|| b instanceof Poison
					|| b instanceof Blindness;
		}
	}

	/** Midsummer: seven flowers under the pillow, and you dream of who is to come. */
	public static class Flowers extends SeasonItems.Festive {

		static final int SLEEP = 5;
		static final float VISION = 40f;

		{ image = ForkItemSprites.SEASON_FLOWERS; }

		@Override
		protected void use( Hero hero ){
			if (hero.visibleEnemies() > 0){
				GLog.w(Messages.get(this, "enemies"));
				return;
			}
			spent(hero);
			hero.spend(SLEEP - 1);
			Sample.INSTANCE.play(Assets.Sounds.LULLABY);
			hero.sprite.centerEmitter().start(Speck.factory(Speck.NOTE), 0.3f, 5);
			heal(hero, 10);
			Buff.prolong(hero, MindVision.class, VISION);
			Dungeon.observe();
			GLog.p(Messages.get(this, "dream"));
		}
	}

	/** Matariki: a kite up there sees what you can't. */
	public static class Kite extends SeasonItems.Festive {

		static final int RADIUS = 14;

		{ image = ForkItemSprites.SEASON_KITE; }

		@Override
		protected void use( Hero hero ){
			spent(hero);
			Level l = Dungeon.level;
			for (int c = 0; c < l.length(); c++) if (l.discoverable[c] && l.distance(c, hero.pos) <= RADIUS) l.mapped[c] = true;
			GameScene.updateFog();
			SpellSprite.show(hero, SpellSprite.MAP);
			Sample.INSTANCE.play(Assets.Sounds.MISS, 1f, 0.7f);
			GLog.i(Messages.get(this, "seen"));
		}
	}

	/** Enkutatash: flowers for a friend, who gives something back. */
	public static class Daisies extends SeasonItems.Festive {

		static final float BLESSED = 30f;

		{ image = ForkItemSprites.SEASON_DAISIES; }

		@Override
		protected void use( Hero hero ){
			GameScene.selectCell(friend);
		}

		private final CellSelector.Listener friend = new CellSelector.Listener(){
			@Override
			public void onSelect( Integer cell ){
				if (cell == null) return;
				Char ch = Actor.findChar(cell);
				if (!likes(ch) || !Dungeon.level.adjacent(cell, Dungeon.hero.pos)) GLog.w(Messages.get(Daisies.class, "nobody"));
				else offer(Dungeon.hero, (Mob) ch);
			}

			@Override
			public String prompt(){
				return Messages.get(Daisies.class, "prompt");
			}
		};

		static boolean likes( Char ch ){
			if (!(ch instanceof Mob) || ch.alignment == Char.Alignment.ENEMY) return false;
			if (ch instanceof QuestNPC && ((QuestNPC) ch).isObject()) return false;
			return ch.alignment == Char.Alignment.ALLY || ch instanceof NPC;
		}

		void offer( Hero hero, Mob to ){
			spent(hero);
			if (to.sprite != null) to.sprite.centerEmitter().start(Speck.factory(Speck.HEART), 0.2f, 5);
			if (to.alignment == Char.Alignment.ALLY){
				heal(to, 50);
				Buff.prolong(hero, Bless.class, BLESSED);
				GLog.p(Messages.get(this, "ally", to.name()));
			} else {
				Item gift = Generator.randomUsingDefaults(Random.oneOf(Generator.Category.SEED, Generator.Category.STONE));
				give(hero, gift);
				GLog.p(Messages.get(this, "gift", to.name(), gift.name()));
			}
			Sample.INSTANCE.play(Assets.Sounds.CHARMS);
		}
	}

	/** Mid-Autumn: cut in as many pieces as there are people. */
	public static class Mooncake extends SeasonItems.Festive {

		{ image = ForkItemSprites.SEASON_MOONCAKE; }

		@Override
		protected void use( Hero hero ){
			spent(hero);
			Buff.affect(hero, Hunger.class).satisfy(100);
			SpellSprite.show(hero, SpellSprite.FOOD);
			Sample.INSTANCE.play(Assets.Sounds.EAT);
			heal(hero, 15);
			for (Mob m : near(hero, 8, Char.Alignment.ALLY)) heal(m, 40);
		}
	}

	/** Diwali: a small flame against the dark. */
	public static class Lamp extends SeasonItems.Festive {

		static final int RADIUS = 8;
		static final float LIGHT = 60f;

		{ image = ForkItemSprites.SEASON_LAMP; }

		@Override
		protected void use( Hero hero ){
			spent(hero);
			Buff.prolong(hero, Light.class, LIGHT);
			Sample.INSTANCE.play(Assets.Sounds.BURNING, 0.6f, 1.4f);
			Level l = Dungeon.level;
			boolean found = false;
			for (int c = 0; c < l.length(); c++){
				int t = l.map[c];
				if (!l.discoverable[c] || l.distance(c, hero.pos) > RADIUS || (Terrain.flags[t] & Terrain.SECRET) == 0) continue;
				l.discover(c);
				l.mapped[c] = true;
				GameScene.discoverTile(c, t);
				ScrollOfMagicMapping.discover(c);
				found = true;
			}
			if (found) Sample.INSTANCE.play(Assets.Sounds.SECRET);
			GameScene.updateFog();
			GLog.i(Messages.get(this, found ? "found" : "nothing"));
		}
	}

	/** Day of the Dead: a path of petals so that nobody gets lost. */
	public static class Petals extends SeasonItems.Festive {

		{ image = ForkItemSprites.SEASON_PETALS; }

		//cells from the hero to the stairs down, through closed and hidden doors; null if there are none
		static ArrayList<Integer> path( Level l, int from ){
			int to = l.exit();
			if (to == 0) return null;
			boolean[] open = new boolean[l.length()];
			for (int c = 0; c < open.length; c++){
				int t = l.map[c];
				open[c] = l.insideMap(c) && !l.pit[c] && (l.passable[c] || l.avoid[c] || t == Terrain.SECRET_DOOR || t == Terrain.LOCKED_DOOR || t == Terrain.CRYSTAL_DOOR) || c == to;
			}
			PathFinder.buildDistanceMap(to, open);
			int[] left = PathFinder.distance.clone();
			if (left[from] == Integer.MAX_VALUE) return null;
			ArrayList<Integer> path = new ArrayList<>();
			for (int at = from; at != to; ){
				int next = -1;
				for (int i : PathFinder.NEIGHBOURS8){
					int c = at + i;
					if (c >= 0 && c < left.length && left[c] < left[at] && (next == -1 || left[c] < left[next])) next = c;
				}
				if (next == -1) return null;
				path.add(at = next);
			}
			return path;
		}

		@Override
		protected void use( Hero hero ){
			Level l = Dungeon.level;
			ArrayList<Integer> path = path(l, hero.pos);
			if (path == null){
				GLog.w(Messages.get(this, "no_path"));
				return;
			}
			spent(hero);
			for (int c : path){
				int t = l.map[c];
				if ((Terrain.flags[t] & Terrain.SECRET) != 0){
					l.discover(c);
					GameScene.discoverTile(c, t);
				}
				for (int i : PathFinder.NEIGHBOURS9) if (l.insideMap(c + i) && l.discoverable[c + i]) l.mapped[c + i] = true;
				if (l.heroFOV[c]) Splash.at(c, 0xF2A02C, 5);
			}
			GameScene.updateFog();
			Sample.INSTANCE.play(Assets.Sounds.GRASS);
			GLog.p(Messages.get(this, "path"));
		}
	}

	/** Hanukkah: a dreidel. The four letters say what each one gets from the pot. */
	public static class Top extends SeasonItems.Festive {

		static final int NUN = 0, GIMEL = 1, HEI = 2, SHIN = 3;
		private static final String[] LETTERS = { "nun", "gimel", "hei", "shin" };

		{ image = ForkItemSprites.SEASON_TOP; }

		static int pot(){
			return 40 + 20 * Dungeon.scalingDepth();
		}

		@Override
		protected void use( Hero hero ){
			spent(hero);
			Sample.INSTANCE.play(Assets.Sounds.MISS, 1f, 1.4f);
			spun(hero, Random.Int(4));
		}

		void spun( Hero hero, int letter ){
			int gold = letter == GIMEL ? pot() : letter == HEI ? pot() / 2 : letter == SHIN ? Math.min(Dungeon.gold, pot() / 5) : 0;
			if (letter == SHIN) Dungeon.gold -= gold;
			else if (gold > 0){
				Dungeon.gold += gold;
				hero.sprite.showStatusWithIcon(CharSprite.NEUTRAL, Integer.toString(gold), FloatingText.GOLD);
				Sample.INSTANCE.play(Assets.Sounds.GOLD);
			}
			Item.updateQuickslot();
			String text = Messages.get(this, LETTERS[letter], gold);
			if (letter == GIMEL || letter == HEI) GLog.p(text);
			else GLog.i(text);
		}
	}
}
