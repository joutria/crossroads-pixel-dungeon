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

package com.shatteredpixel.shatteredpixeldungeon.fork.items.relics;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.WeakHashMap;

/**
 * Relics: the rare drop enemies leave behind (about 2%). They do nothing on their own,
 * but can be spent to bless a weapon or armor: +1 that does not need a Scroll of Upgrade,
 * at most 3 times per item. The first blessing costs 1 relic, the second 2, the third 3.
 * This replaces Experienced PD's grind, as Jose asked.
 */
public class Relic extends Item {

	public static final String AC_BLESS = "BLESS";
	public static final int MAX_BLESSINGS = 3;
	public static final float DROP_CHANCE = 0.02f;

	{
		image = ForkItemSprites.FORK_RELIC;
		stackable = true;
		defaultAction = AC_THROW;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions(hero);
		//with Sister Ash around, blessings happen at her shrine instead
		if (!ashBlesses()) actions.add(AC_BLESS);
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute(hero, action);
		if (action.equals(AC_BLESS)){
			GameScene.selectItem(selector);
		}
	}

	public static int cost( Item item ){
		return blessings(item) + 1;
	}

	private final WndBag.ItemSelector selector = new WndBag.ItemSelector() {
		@Override
		public String textPrompt() {
			return Messages.get(Relic.class, "prompt");
		}

		@Override
		public Class<? extends com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag> preferredBag() {
			return com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings.Backpack.class;
		}

		@Override
		public boolean itemSelectable( Item item ) {
			return (item instanceof Weapon || item instanceof Armor) && item.isUpgradable()
					&& blessings(item) < MAX_BLESSINGS;
		}

		@Override
		public void onSelect( Item item ) {
			if (item == null) return;
			Hero hero = Dungeon.hero;
			int cost = cost(item);
			if (quantity() < cost){
				GLog.w( Messages.get(Relic.class, "not_enough", cost) );
				return;
			}
			if (cost >= quantity()) detachAll(hero.belongings.backpack);
			else quantity(quantity() - cost);
			bless(item);
			hero.sprite.operate(hero.pos);
			hero.spendAndNext(1f);
		}
	};

	public static boolean ashBlesses(){
		return ForkSettings.on(ForkSettings.Feature.QUESTS) && ForkSettings.on(ForkSettings.Feature.NPC_ASH);
	}

	//+1 level and one more blessing on the item
	public static void bless( Item item ){
		Hero hero = Dungeon.hero;
		//a blessing never takes away a good enchantment or glyph (a scroll of upgrade can)
		if (item instanceof Weapon && ((Weapon) item).hasGoodEnchant()){
			((Weapon) item).upgrade(true);
		} else if (item instanceof Armor && ((Armor) item).hasGoodGlyph()){
			((Armor) item).upgrade(true);
		} else {
			item.upgrade();
		}
		BLESSED.put(item, blessings(item) + 1);
		hero.sprite.emitter().start(Speck.factory(Speck.LIGHT), 0.1f, 6);
		Sample.INSTANCE.play(Assets.Sounds.READ);
		GLog.p( Messages.get(Relic.class, "blessed", item.name(), blessings(item), MAX_BLESSINGS) );
		if (blessings(item) >= MAX_BLESSINGS && item instanceof Weapon){
			GLog.p( Messages.get(Relic.class, "holy") );
		}
		Item.updateQuickslot();
	}

	//relics the hero carries
	public static int carried( Hero hero ){
		Relic r = hero.belongings.getItem(Relic.class);
		return r == null ? 0 : r.quantity();
	}

	//removes relics from the hero's pack; false if there are not enough
	public static boolean spend( Hero hero, int amount ){
		Relic r = hero.belongings.getItem(Relic.class);
		if (amount <= 0) return true;
		if (r == null || r.quantity() < amount) return false;
		if (r.quantity() == amount) r.detachAll(hero.belongings.backpack);
		else r.quantity(r.quantity() - amount);
		Item.updateQuickslot();
		return true;
	}

	//third blessing: weapons hit undead and demons harder
	public static int holyBonus( Hero hero, Char enemy, int damage ){
		Item w = hero.belongings.weapon();
		if (w != null && blessings(w) >= MAX_BLESSINGS
				&& (Char.hasProp(enemy, Char.Property.UNDEAD) || Char.hasProp(enemy, Char.Property.DEMONIC))){
			enemy.sprite.emitter().burst(com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShaftParticle.FACTORY, 3);
			return Math.round(damage * 1.25f);
		}
		return damage;
	}

	//blessing counts, kept per item and saved with it through ForkHooks
	private static final WeakHashMap<Item, Integer> BLESSED = new WeakHashMap<>();
	private static final String BLESS_KEY = "fork_blessings";

	public static int blessings( Item item ){
		Integer b = BLESSED.get(item);
		return b == null ? 0 : b;
	}

	public static void store( Item item, Bundle bundle ){
		int b = blessings(item);
		if (b > 0) bundle.put(BLESS_KEY, b);
	}

	public static void restore( Item item, Bundle bundle ){
		if (bundle.contains(BLESS_KEY)) BLESSED.put(item, bundle.getInt(BLESS_KEY));
	}

	//hook from mob death: small chance for a relic
	public static void onMobDeath( Mob mob, Object cause ){
		if (!ForkSettings.on(ForkSettings.Feature.RELICS_BLESSING)) return;
		if (mob.alignment != Char.Alignment.ENEMY || Char.hasProp(mob, Char.Property.STATIC)
				|| Char.hasProp(mob, Char.Property.OBJECT)) return;
		if (Dungeon.level == null || cause == com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm.class) return;
		if (mob.EXP <= 0 || Dungeon.hero.lvl > mob.maxLvl + 2) return;
		float chance = DROP_CHANCE * com.shatteredpixel.shatteredpixeldungeon.fork.oaths.Oaths.relicMulti();
		if (Char.hasProp(mob, Char.Property.MINIBOSS)) chance = 0.25f;
		if (Char.hasProp(mob, Char.Property.BOSS)) chance = 1f;
		if (Random.Float() < chance){
			Dungeon.level.drop(new Relic(), mob.pos).sprite.drop();
		}
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public int value() {
		return 30 * quantity;
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc", MAX_BLESSINGS);
	}
}
