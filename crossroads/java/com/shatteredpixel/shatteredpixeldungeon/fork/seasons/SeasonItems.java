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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.SpellSprite;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.Living;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/** The things the holidays leave in the dungeon. Small effects, like the candy cane's: a festive run isn't an easy one. */
public class SeasonItems {

	/** Plain, stackable, with one button. */
	static abstract class Festive extends Item {

		public static final String AC_USE = "USE";

		{
			stackable = true;
			bones = false;
			defaultAction = AC_USE;
		}

		//what its button does; whoever spends the item and the turn is this
		protected abstract void use( Hero hero );

		@Override
		public ArrayList<String> actions( Hero hero ){
			ArrayList<String> actions = super.actions(hero);
			actions.add(AC_USE);
			return actions;
		}

		@Override
		public String actionName( String action, Hero hero ){
			return action.equals(AC_USE) ? Messages.get(this, "ac_use") : super.actionName(action, hero);
		}

		@Override
		public void execute( Hero hero, String action ){
			super.execute(hero, action);
			if (!action.equals(AC_USE)) return;
			curUser = hero;
			curItem = this;
			use(hero);
		}

		protected void spent( Hero hero ){
			detach(hero.belongings.backpack);
			hero.sprite.operate(hero.pos);
			hero.busy();
			hero.spend(1f);
		}

		@Override
		public boolean isUpgradable(){
			return false;
		}

		@Override
		public boolean isIdentified(){
			return true;
		}

		@Override
		public int value(){
			return 20 * quantity;
		}
	}

	//------------------------------------------------------------------

	/** Better if it is kept closed until the boss of its region has fallen. */
	public static class WrappedPresent extends Festive {

		private int region = 0;

		{ image = ForkItemSprites.SEASON_PRESENT; }

		public WrappedPresent from( int region ){
			this.region = region;
			return this;
		}

		public boolean ripe(){
			return Dungeon.hero != null && Seasons.bossBeaten(region);
		}

		@Override
		public boolean isSimilar( Item item ){
			return super.isSimilar(item) && ((WrappedPresent) item).region == region;
		}

		@Override
		protected void use( final Hero hero ){
			if (ripe()){
				open(hero);
				return;
			}
			GameScene.show(new WndOptions(new ItemSprite(this), Messages.titleCase(name()), Messages.get(this, "early"),
					Messages.get(this, "early_yes"), Messages.get(this, "early_no")){
				@Override
				protected void onSelect( int index ){
					if (index == 0 && hero.belongings.contains(WrappedPresent.this)) open(hero);
				}
			});
		}

		void open( Hero hero ){
			boolean good = ripe();
			spent(hero);
			Sample.INSTANCE.play(Assets.Sounds.UNLOCK, 1f, 1.3f);
			hero.sprite.emitter().burst(Speck.factory(Speck.STAR), 6);
			for (Item i : contents(good)){
				GLog.p(Messages.get(this, "inside", i.quantity() > 1 ? i.quantity() + " " + i.name() : i.name()));
				if (!i.collect(hero.belongings.backpack)) Dungeon.level.drop(i, hero.pos).sprite.drop();
			}
		}

		static ArrayList<Item> contents( boolean good ){
			ArrayList<Item> in = new ArrayList<>();
			if (ForkQuests.get("season_naughty") != 0){
				ForkQuests.set("season_naughty", 0);
				in.add(new Coal());
			} else if (!good){
				in.add(Generator.randomUsingDefaults(Random.oneOf(Generator.Category.SEED, Generator.Category.STONE, Generator.Category.FOOD, Generator.Category.POTION)));
			} else if (Random.Int(10) == 0){
				in.add(Generator.randomUsingDefaults(Random.oneOf(Generator.Category.WAND, Generator.Category.RING)));
			} else {
				in.add(Generator.randomUsingDefaults(Generator.Category.POTION));
				in.add(Generator.randomUsingDefaults(Generator.Category.SCROLL));
			}
			return in;
		}

		@Override
		public String desc(){
			return super.desc() + "\n\n" + Messages.get(this, ripe() ? "ripe" : "unripe");
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("region", region);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			region = bundle.getInt("region");
		}
	}

	/** For whoever robbed a shop: warmth, light and alchemy energy. */
	public static class Coal extends Festive {

		static final float LIGHT = 100f;

		{ image = ForkItemSprites.SEASON_COAL; }

		@Override
		protected void use( Hero hero ){
			spent(hero);
			Buff.detach(hero, Chill.class);
			Buff.detach(hero, Frost.class);
			Buff.prolong(hero, Light.class, LIGHT);
			hero.sprite.centerEmitter().start(FlameParticle.FACTORY, 0.2f, 3);
			Sample.INSTANCE.play(Assets.Sounds.BURNING);
		}

		@Override
		public int energyVal(){
			return 5 * quantity;
		}
	}

	/** Left on the floor it lights what is around it, and shadows keep away. */
	public static class Candle extends Festive {

		{ image = ForkItemSprites.SEASON_CANDLE; }

		@Override
		protected void use( Hero hero ){
			SeasonProps.CandleLight light = (SeasonProps.CandleLight) Dungeon.level.blobs.get(SeasonProps.CandleLight.class);
			if (Dungeon.level.water[hero.pos] || light != null && light.burnsAt(hero.pos)){
				GLog.w(Messages.get(this, "not_here"));
				return;
			}
			spent(hero);
			GameScene.add(Blob.seed(hero.pos, SeasonProps.CandleLight.LASTS, SeasonProps.CandleLight.class));
			Sample.INSTANCE.play(Assets.Sounds.BURNING, 0.6f, 1.4f);
		}

		@Override
		public int value(){
			return 6 * quantity;
		}
	}

	/** The old year: stuffed with something you don't want and burnt. The more it was worth, the bigger the blast. */
	public static class OldYearDoll extends Festive {

		public static final int FULL = 200; //the value that doubles its blast

		int stuffed = 0;

		{
			image = ForkItemSprites.SEASON_DOLL;
			stackable = false;
			usesTargeting = true;
		}

		@Override
		protected void use( Hero hero ){
			if (stuffed == 0) GameScene.selectItem(stuffing);
			else doThrow(hero);
		}

		@Override
		public String actionName( String action, Hero hero ){
			return action.equals(AC_USE) ? Messages.get(this, stuffed == 0 ? "ac_use" : "ac_burn") : super.actionName(action, hero);
		}

		private final WndBag.ItemSelector stuffing = new WndBag.ItemSelector(){
			@Override
			public String textPrompt(){
				return Messages.get(OldYearDoll.class, "prompt");
			}

			@Override
			public Class<? extends Bag> preferredBag(){
				return Belongings.Backpack.class;
			}

			@Override
			public boolean itemSelectable( Item item ){
				return item != OldYearDoll.this && !item.unique && item.value() > 0 && !(item instanceof Bag)
						&& !item.isEquipped(Dungeon.hero);
			}

			@Override
			public void onSelect( Item item ){
				if (item != null && itemSelectable(item)) stuff(Dungeon.hero, item);
			}
		};

		void stuff( Hero hero, Item item ){
			Item one = item.detach(hero.belongings.backpack);
			if (one == null) return;
			stuffed = Math.max(1, one.value());
			GLog.i(Messages.get(this, "stuffed", one.name()));
			hero.sprite.operate(hero.pos);
			hero.spendAndNext(1f);
			updateQuickslot();
		}

		@Override
		protected void onThrow( int cell ){
			int at = Actor.findChar(cell) == null && Dungeon.level.passable[cell] ? cell : QuestNPC.freeNeighbour(Dungeon.level, cell);
			if (stuffed == 0 || at < 0 || Dungeon.level.pit[cell]){
				super.onThrow(cell);
				return;
			}
			SeasonProps.BurningDoll doll = new SeasonProps.BurningDoll();
			doll.power = power();
			doll.pos = at;
			GameScene.add(doll);
			Dungeon.level.occupyCell(doll);
			Sample.INSTANCE.play(Assets.Sounds.BURNING);
			Seasons.noise(at, 12);
		}

		float power(){
			return 1f + Math.min(1f, stuffed / (float) FULL);
		}

		@Override
		public String desc(){
			return super.desc() + "\n\n" + (stuffed == 0 ? Messages.get(this, "empty") : Messages.get(this, "full", Math.round(100 * power())));
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("stuffed", stuffed);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			stuffed = bundle.getInt("stuffed");
		}
	}

	/** Noise and flashes somewhere else. */
	public static class Firecrackers extends Festive {

		static final int RADIUS = 2;
		static final float DAZZLE = 5f;

		{
			image = ForkItemSprites.SEASON_FIRECRACKERS;
			usesTargeting = true;
		}

		@Override
		protected void use( Hero hero ){
			doThrow(hero);
		}

		@Override
		protected void onThrow( int cell ){
			if (Dungeon.level.pit[cell] || Dungeon.level.water[cell]){
				super.onThrow(cell);
				return;
			}
			Sample.INSTANCE.play(Assets.Sounds.BLAST, 0.5f, 1.6f);
			for (int c = 0; c < Dungeon.level.length(); c++){
				if (Dungeon.level.solid[c] || Dungeon.level.trueDistance(c, cell) > RADIUS + 0.5f) continue;
				if (Dungeon.level.heroFOV[c] && Random.Int(3) == 0) CellEmitter.center(c).burst(BlastParticle.FACTORY, 3);
			}
			Seasons.noise(cell, 16);
			dazzle(cell, RADIUS, DAZZLE);
			com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternNight.bang(cell); //Nian and its cubs fear the noise
		}
	}

	//enemies near a cell stop seeing for a while; those behind a wall don't notice
	static int dazzle( int cell, int radius, float turns ){
		int n = 0;
		PathFinder.buildDistanceMap(cell, Dungeon.level.passable, radius);
		int[] near = PathFinder.distance.clone();
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if (m.alignment != Char.Alignment.ENEMY || near[m.pos] == Integer.MAX_VALUE && m.pos != cell) continue;
			Buff.prolong(m, Blindness.class, turns);
			n++;
		}
		return n;
	}

	/** A handful in the face, as in Barranquilla. */
	public static class Cornstarch extends Festive {

		static final float BLIND = 6f;

		{ image = ForkItemSprites.SEASON_CORNSTARCH; }

		@Override
		protected void use( Hero hero ){
			spent(hero);
			Sample.INSTANCE.play(Assets.Sounds.PUFF);
			for (int i : PathFinder.NEIGHBOURS8){
				int c = hero.pos + i;
				if (Dungeon.level.insideMap(c) && !Dungeon.level.solid[c]) CellEmitter.get(c).burst(Speck.factory(Speck.WOOL), 4);
			}
			dazzle(hero.pos, 1, BLIND);
		}
	}

	/** Three of them hatch. */
	public static class PaintedEgg extends Festive {

		{ image = ForkItemSprites.SEASON_EGG; }

		@Override
		protected void use( Hero hero ){
			if (quantity < Seasons.EGGS){
				GLog.w(Messages.get(this, "more", Seasons.EGGS - quantity));
				return;
			}
			int cell = QuestNPC.freeNeighbour(Dungeon.level, hero.pos);
			if (cell < 0){
				GLog.w(Messages.get(this, "no_room"));
				return;
			}
			for (int i = 1; i < Seasons.EGGS; i++) detach(hero.belongings.backpack);
			spent(hero);
			SeasonProps.Chick chick = new SeasonProps.Chick();
			chick.pos = cell;
			chick.grow();
			chick.HP = chick.HT;
			GameScene.add(chick);
			Dungeon.level.occupyCell(chick);
			CellEmitter.get(cell).burst(Speck.factory(Speck.STAR), 6);
			Sample.INSTANCE.play(Assets.Sounds.UNLOCK, 0.7f, 1.6f);
			GLog.p(Messages.get(this, "hatched"));
		}

		@Override
		public int value(){
			return 10 * quantity;
		}
	}

	/** From somebody who won't say who they are until the region is behind. */
	public static class Sweet extends Festive {

		{ image = ForkItemSprites.SEASON_SWEET; }

		@Override
		protected void use( Hero hero ){
			spent(hero);
			Buff.affect(hero, Hunger.class).satisfy(40);
			SpellSprite.show(hero, SpellSprite.FOOD);
			int heal = Math.min(hero.HT - hero.HP, Math.max(3, hero.HT / 20));
			if (heal > 0){
				hero.HP += heal;
				hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal), FloatingText.HEALING);
			}
			Sample.INSTANCE.play(Assets.Sounds.EAT);
		}

		@Override
		public int value(){
			return 5 * quantity;
		}
	}

	/** One kind of enemy takes you for one of theirs, until you attack them. */
	public static class Mask extends Festive {

		{ image = ForkItemSprites.SEASON_MASK; }

		@Override
		protected void use( Hero hero ){
			GameScene.selectCell(kind);
		}

		private final CellSelector.Listener kind = new CellSelector.Listener(){
			@Override
			public void onSelect( Integer cell ){
				if (cell == null) return;
				Char ch = Dungeon.level.heroFOV[cell] ? Actor.findChar(cell) : null;
				if (!(ch instanceof Mob) || ch.alignment != Char.Alignment.ENEMY) GLog.w(Messages.get(Mask.class, "nobody"));
				else if (Char.hasProp(ch, Char.Property.BOSS) || Char.hasProp(ch, Char.Property.MINIBOSS)) GLog.w(Messages.get(Mask.class, "boss"));
				else wear(Dungeon.hero, (Mob) ch);
			}

			@Override
			public String prompt(){
				return Messages.get(Mask.class, "prompt");
			}
		};

		void wear( Hero hero, Mob like ){
			spent(hero);
			Buff.detach(hero, Masked.class);
			Buff.affect(hero, Masked.class, Masked.LENGTH).as(like);
			Sample.INSTANCE.play(Assets.Sounds.MELD);
		}
	}

	public static class Masked extends FlavourBuff {

		static final float LENGTH = 60f;

		private Class<?> kind = null;
		private String kindName = "";

		{
			type = buffType.POSITIVE;
			announced = true;
		}

		void as( Mob mob ){
			kind = mob.getClass();
			kindName = mob.name();
		}

		boolean fools( Char ch ){
			return kind != null && ch != null && ch.getClass() == kind;
		}

		void drop(){
			detach();
			GLog.w(Messages.get(this, "found_out"));
		}

		@Override
		public int icon(){
			return BuffIndicator.INVISIBLE;
		}

		@Override
		public void tintIcon( Image icon ){
			icon.hardlight(0xFF9933);
		}

		@Override
		public float iconFadePercent(){
			return Math.max(0, (LENGTH - visualcooldown()) / LENGTH);
		}

		@Override
		public String desc(){
			return Messages.get(this, "desc", kindName, dispTurns());
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			if (kind != null) bundle.put("kind", kind);
			bundle.put("kind_name", kindName);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			if (bundle.contains("kind")) kind = bundle.getClass("kind");
			kindName = bundle.getString("kind_name");
		}
	}
}
