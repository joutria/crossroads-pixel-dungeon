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


package com.shatteredpixel.shatteredpixeldungeon.fork.dev;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.fork.hero.CeremonialDagger;
import com.shatteredpixel.shatteredpixeldungeon.fork.hero.Lantern;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.EyesOfElder;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.relics.Relic;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.restored.PotionOfMight;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.restored.ScrollOfMagicalInfusion;
import com.shatteredpixel.shatteredpixeldungeon.items.Ankh;
import com.shatteredpixel.shatteredpixeldungeon.items.ArcaneResin;
import com.shatteredpixel.shatteredpixeldungeon.items.EnergyCrystal;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Honeypot;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KingsCrown;
import com.shatteredpixel.shatteredpixeldungeon.items.LiquidMetal;
import com.shatteredpixel.shatteredpixeldungeon.items.Stylus;
import com.shatteredpixel.shatteredpixeldungeon.items.TengusMask;
import com.shatteredpixel.shatteredpixeldungeon.items.Torch;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.ArcaneBomb;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Firebomb;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.FlashBangBomb;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.FrostBomb;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.HolyBomb;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Noisemaker;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.RegrowthBomb;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.ShrapnelBomb;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.SmokeBomb;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.WoollyBomb;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ExoticScroll;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Alchemize;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.BeaconOfReturning;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.CurseInfusion;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.MagicalInfusion;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.PhaseShift;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.ReclaimTrap;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Recycle;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.SummonElemental;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.TelekineticGrab;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.UnstableSpell;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.WildEnergy;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollingGridPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * Dev menu: every item in the game, grouped by type. Tap an item to get it, identified.
 * Reads SPD's own loot tables, so new items from SPD updates and the fork's
 * restored items show up here on their own.
 */
public class WndDevItems extends Window {

	private static final int WIDTH = 125; //7 columns of 17px items

	public WndDevItems(){
		super();

		int height = (int)Math.min(200, PixelScene.uiCamera.height * 0.8f);
		resize(WIDTH, height);

		ScrollingGridPane grid = new ScrollingGridPane();
		add(grid);

		grid.addHeader("_" + Messages.get(DevMenu.class, "items_title") + "_", 9, true);
		grid.addHeader(Messages.get(DevMenu.class, "items_hint"), 6, true);

		addGroup(grid, "cat_weapons", join(Generator.Category.WEP_T1, Generator.Category.WEP_T2,
				Generator.Category.WEP_T3, Generator.Category.WEP_T4, Generator.Category.WEP_T5));
		addGroup(grid, "cat_armor", join(Generator.Category.ARMOR));
		addGroup(grid, "cat_missiles", join(Generator.Category.MIS_T1, Generator.Category.MIS_T2,
				Generator.Category.MIS_T3, Generator.Category.MIS_T4, Generator.Category.MIS_T5));
		addGroup(grid, "cat_wands", join(Generator.Category.WAND));
		addGroup(grid, "cat_rings", join(Generator.Category.RING));
		addGroup(grid, "cat_artifacts", join(Generator.Category.ARTIFACT));
		addGroup(grid, "cat_trinkets", join(Generator.Category.TRINKET));

		ArrayList<Class<?>> potions = join(Generator.Category.POTION);
		potions.addAll(ExoticPotion.regToExo.values());
		addGroup(grid, "cat_potions", potions);

		ArrayList<Class<?>> scrolls = join(Generator.Category.SCROLL);
		scrolls.addAll(ExoticScroll.regToExo.values());
		addGroup(grid, "cat_scrolls", scrolls);

		addGroup(grid, "cat_stones", join(Generator.Category.STONE));
		addGroup(grid, "cat_seeds", join(Generator.Category.SEED));
		addGroup(grid, "cat_food", join(Generator.Category.FOOD));

		addGroup(grid, "cat_bombs", new ArrayList<Class<?>>(Arrays.asList(
				Bomb.class, Firebomb.class, FrostBomb.class, FlashBangBomb.class, HolyBomb.class,
				Noisemaker.class, RegrowthBomb.class, ShrapnelBomb.class, SmokeBomb.class,
				WoollyBomb.class, ArcaneBomb.class)));

		addGroup(grid, "cat_spells", new ArrayList<Class<?>>(Arrays.asList(
				PhaseShift.class, TelekineticGrab.class, WildEnergy.class, BeaconOfReturning.class,
				SummonElemental.class, MagicalInfusion.class, CurseInfusion.class, Alchemize.class,
				Recycle.class, ReclaimTrap.class, UnstableSpell.class)));

		addGroup(grid, "cat_misc", new ArrayList<Class<?>>(Arrays.asList(
				Ankh.class, Honeypot.class, TengusMask.class, KingsCrown.class, Torch.class,
				Stylus.class, ArcaneResin.class, LiquidMetal.class, EnergyCrystal.class)));

		addGroup(grid, "cat_staffs", new ArrayList<Class<?>>(Arrays.asList(com.shatteredpixel.shatteredpixeldungeon.fork.items.staffs.Staffs.ALL)));

		addGroup(grid, "cat_gear", new ArrayList<Class<?>>(Arrays.asList(com.shatteredpixel.shatteredpixeldungeon.fork.items.gear.Gear.all())));

		ArrayList<Class<?>> books = new ArrayList<Class<?>>(Arrays.asList(com.shatteredpixel.shatteredpixeldungeon.fork.items.books.Books.ALL));
		books.add(com.shatteredpixel.shatteredpixeldungeon.fork.items.VineRope.class);
		books.add(com.shatteredpixel.shatteredpixeldungeon.fork.items.spells.Barricade.class);
		books.add(com.shatteredpixel.shatteredpixeldungeon.fork.items.spells.XRay.class);
		books.add(com.shatteredpixel.shatteredpixeldungeon.fork.items.spells.WeaponEvolution.class);
		addGroup(grid, "cat_books", books);

		addGroup(grid, "cat_nods", com.shatteredpixel.shatteredpixeldungeon.fork.nods.Nods.all());

		ArrayList<Class<?>> pendants = new ArrayList<Class<?>>(Arrays.asList(com.shatteredpixel.shatteredpixeldungeon.fork.items.DragonPendant.ALL));
		pendants.add(com.shatteredpixel.shatteredpixeldungeon.fork.items.DragonPendant.Five.class);
		addGroup(grid, "cat_pendants", pendants);

		addGroup(grid, "cat_mod_bombs", new ArrayList<Class<?>>(Arrays.asList(
				com.shatteredpixel.shatteredpixeldungeon.fork.items.bombs.WebBomb.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.items.bombs.DizzyBomb.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.items.bombs.ShockBomb.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.items.bombs.DemolitionBomb.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.items.bombs.GateCharge.class)));

		addGroup(grid, "cat_alchemy", new ArrayList<Class<?>>(Arrays.asList(
				com.shatteredpixel.shatteredpixeldungeon.fork.alchemy.ForkFoods.FisherStew.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.alchemy.ForkFoods.CampFeast.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.alchemy.ForkFoods.CalmTea.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.alchemy.SpeciesTreat.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.alchemy.PoisonedBait.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.alchemy.OilFlask.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.alchemy.PortableBarrel.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.alchemy.PactSap.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.alchemy.BladeOil.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.alchemy.HolyWater.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.alchemy.WeatherBottle.class)));

		addGroup(grid, "cat_fork", new ArrayList<Class<?>>(Arrays.asList(
				EyesOfElder.class, PotionOfMight.class, ScrollOfMagicalInfusion.class, Relic.class,
				Lantern.class, CeremonialDagger.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.echoes.EchoShard.class)));

		addGroup(grid, "cat_fate", new ArrayList<Class<?>>(Arrays.asList(
				com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem.Ruby.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem.Sapphire.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem.Emerald.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem.Topaz.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem.Amethyst.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.fate.FishingRod.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.allies.CommandWhistle.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.allies.AllyProgress.Collar.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.allies.AllyProgress.Barding.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.allies.AllyProgress.BondCharm.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.fate.Fish.River.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.fate.Fish.Armored.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.fate.Fish.Night.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.fate.Fish.Lava.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.fate.Fish.Cave.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.fate.Fish.Golden.class)));

		addGroup(grid, "cat_uniques", new ArrayList<Class<?>>(Arrays.asList(
				com.shatteredpixel.shatteredpixeldungeon.fork.fate.Uniques.ALL)));

		//fork: items of the borrowed classes, plus Tengu's mask and the crown to pick subclasses and abilities
		addGroup(grid, "cat_classes", new ArrayList<Class<?>>(Arrays.asList(
				com.shatteredpixel.shatteredpixeldungeon.items.TengusMask.class,
				com.shatteredpixel.shatteredpixeldungeon.items.KingsCrown.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods.WarHorn.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods.DoctorKit.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods.Reliquary.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods.ConjurerBook.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods.RoyalCrown.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods.Tomahawk.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods.BoneSaw.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods.PilgrimStaff.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods.ModRemains.BrokenHorn.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods.ModRemains.EmptyVial.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods.ModRemains.DimRelic.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods.ModRemains.TornPages.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods.ModRemains.ChippedCrown.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.classes.CrackedFlask.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.classes.CrackedGourd.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.classes.GrimoirePage.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.classes.ElvenBowShard.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.classes.ExtractionFlask.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.classes.SorceressStaff.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.classes.Salt.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.classes.Gourd.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.classes.ShortSpear.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.classes.FlyCutter.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.classes.Grimoire.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.classes.ElvenBow.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.classes.ElvenDagger.class)));

		grid.setRect(0, 0, width, height);
	}

	private static ArrayList<Class<?>> join( Generator.Category... cats ){
		ArrayList<Class<?>> out = new ArrayList<>();
		for (Generator.Category c : cats){
			for (Class<?> cls : c.classes){
				if (!out.contains(cls)) out.add(cls);
			}
		}
		return out;
	}

	@SuppressWarnings("unchecked")
	private void addGroup( ScrollingGridPane grid, String key, ArrayList<Class<?>> classes ){
		grid.addHeader("_" + Messages.get(DevMenu.class, key) + ":_");
		for (final Class<?> cls : classes){
			if (!Item.class.isAssignableFrom(cls)) continue;
			Item sample = (Item) Reflection.newInstance(cls);
			if (sample == null) continue;
			final Item shown = sample;
			//unknown potions, scrolls and rings show their real name here without being identified
			final String name = shown.isIdentified() ? shown.name() : Messages.get(cls, "name");
			final String info = shown.isIdentified() ? shown.info() : Messages.get(cls, "desc");
			grid.addItem(new ScrollingGridPane.GridItem(new ItemSprite(sample)){
				private final DevHover hover = new DevHover(Messages.titleCase(name));
				{ add(hover); }

				@Override
				protected void layout() {
					super.layout();
					hover.setRect(x, y, width, height);
				}

				@Override
				public boolean onClick( float x, float y ) {
					if (inside(x, y)) {
						//say what it is first; taking it is a separate tap
						WndDevPick.show(new ItemSprite(shown), name, info,
								Messages.get(DevMenu.class, "take"), new Runnable() {
									@Override
									public void run() {
										Sample.INSTANCE.play(Assets.Sounds.ITEM);
										DevMenu.giveItem((Class<? extends Item>) cls);
									}
								}, null);
						return true;
					}
					return false;
				}
			});
		}
	}
}
