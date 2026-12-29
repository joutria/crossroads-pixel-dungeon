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

package com.shatteredpixel.shatteredpixeldungeon.fork.classes;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ArcaneArmor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barkskin;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.plants.Rotberry;
import com.shatteredpixel.shatteredpixeldungeon.plants.Starflower;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

/**
 * Darkest PD's Extraction Flask, rebuilt for SPD: the Sorceress distills one seed into the
 * potion that seed brews. Rotberry and Starflower are too potent for it.
 * Astrologer: each distillation also grants a short random blessing of the stars.
 * Witch: distilled potions sometimes come out exotic, and the flask recharges faster.
 */
public class ExtractionFlask extends ClassArtifact {

	public static final String AC_DISTILL = "DISTILL";

	{
		image = ForkItemSprites.FORK_FLASK;
		defaultAction = AC_DISTILL;
	}

	@Override
	protected int capFor( int lvl ) {
		return 2 + lvl/4;
	}

	@Override
	protected float turnsPerCharge( int lvl ) {
		return 150f * (1f - 0.04f*lvl);
	}

	@Override
	protected float rechargeBonus( Hero hero ) {
		float bonus = hero.subClass == HeroSubClass.WITCH ? 1.25f : 1f;
		return bonus * (1f + 0.15f*hero.pointsInTalent(Talent.SORC_QUICK_BREW));
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions(hero);
		if (isEquipped(hero) && !cursed) actions.add(AC_DISTILL);
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute(hero, action);
		if (action.equals(AC_DISTILL) && canUse(hero)){
			GameScene.selectItem(selector);
		}
	}

	public static boolean distillable( Item item ){
		return item instanceof Plant.Seed
				&& !(item instanceof Rotberry.Seed)
				&& !(item instanceof Starflower.Seed)
				&& Potion.SeedToPotion.types.containsKey(item.getClass());
	}

	private void distill( Hero hero, Item seed ){
		Class<? extends Potion> cls = Potion.SeedToPotion.types.get(seed.getClass());
		seed.detach(hero.belongings.backpack);

		Potion potion = Reflection.newInstance(cls);
		float exoticChance = 0;
		if (hero.subClass == HeroSubClass.WITCH){
			exoticChance = 0.25f + 0.15f*hero.pointsInTalent(Talent.WITCH_HEX_BREW);
		}
		Item result = potion;
		if (Random.Float() < exoticChance && ExoticPotion.regToExo.containsKey(cls)){
			result = Reflection.newInstance(ExoticPotion.regToExo.get(cls));
		}
		int amount = 1;
		if (Random.Float() < 0.1f*hero.pointsInTalent(Talent.WITCH_DOUBLE_DISTILL)) amount = 2;
		result.quantity(amount);
		result.identify();
		if (!result.collect()){
			Dungeon.level.drop(result, hero.pos).sprite.drop();
		}

		if (hero.subClass == HeroSubClass.ASTROLOGER){
			starBlessing(hero);
			if (Random.Float() < 0.2f*hero.pointsInTalent(Talent.ASTRO_CONSTELLATION)){
				starBlessing(hero);
			}
		}
		if (hero.hasTalent(Talent.SORC_FUME_BURST)){
			//the sorceress resists her own fumes
			com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.add(com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob.seed(
					hero.pos, 60*hero.pointsInTalent(Talent.SORC_FUME_BURST),
					com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas.class));
		}

		if (Random.Float() < 0.15f*hero.pointsInTalent(Talent.ASTRO_OMEN)){
			GLog.p( Messages.get(this, "omen") );
		} else {
			spendCharge(1);
		}

		GLog.i( Messages.get(this, "distilled", result.name()) );
		hero.sprite.operate(hero.pos);
		hero.sprite.emitter().burst(Speck.factory(Speck.BUBBLE), 8);
		Sample.INSTANCE.play(Assets.Sounds.DRINK);
		hero.spendAndNext(1f);
		updateQuickslot();
	}

	private static void starBlessing( Hero hero ){
		float dur = 1f + 0.5f*hero.pointsInTalent(Talent.ASTRO_STARLIGHT);
		switch (Random.Int(5)){
			case 0: default:
				Buff.prolong(hero, Bless.class, 10f*dur); break;
			case 1:
				Buff.prolong(hero, Haste.class, 5f*dur); break;
			case 2:
				Buff.affect(hero, ArcaneArmor.class).set(2 + hero.lvl/3, Math.round(15*dur)); break;
			case 3:
				Barkskin.conditionallyAppend(hero, 2 + hero.lvl/3, Math.round(8*dur)); break;
			case 4:
				Buff.prolong(hero, MindVision.class, 5f*dur);
				Buff.prolong(hero, Light.class, 30f*dur);
				Dungeon.observe();
				break;
		}
		hero.sprite.emitter().burst(Speck.factory(Speck.STAR), 6);
		GLog.p( Messages.get(ExtractionFlask.class, "stars") );
	}

	private final WndBag.ItemSelector selector = new WndBag.ItemSelector() {
		@Override
		public String textPrompt() {
			return Messages.get(ExtractionFlask.class, "prompt");
		}

		@Override
		public Class<? extends com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag> preferredBag() {
			return com.shatteredpixel.shatteredpixeldungeon.items.bags.VelvetPouch.class;
		}

		@Override
		public boolean itemSelectable( Item item ) {
			return distillable(item);
		}

		@Override
		public void onSelect( Item item ) {
			if (item != null && distillable(item) && charge > 0){
				distill(Dungeon.hero, item);
			}
		}
	};
}
