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
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.HollowRose;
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
import com.shatteredpixel.shatteredpixeldungeon.items.food.Berry;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Blandfruit;
import com.shatteredpixel.shatteredpixeldungeon.items.food.ChargrilledMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.food.FrozenCarpaccio;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MeatPie;
import com.shatteredpixel.shatteredpixeldungeon.items.food.PhantomMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.food.SmallRation;
import com.shatteredpixel.shatteredpixeldungeon.items.food.StewedMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.AquaBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.BlizzardBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.CausticBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.InfernalBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.ShockingBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.UnstableBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfAquaticRejuvenation;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfArcaneArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfDragonsBlood;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfFeatherFall;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfHoneyedHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfIcyTouch;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfMight;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfToxicEssence;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.CeremonialCandle;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.CorpseDust;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.DarkGold;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.DwarfToken;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.Embers;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.GooBlob;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.MetalShard;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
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
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.AdrenalineDart;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.BlindingDart;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.ChillingDart;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.CleansingDart;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.DisplacingDart;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.HealingDart;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.HolyDart;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.IncendiaryDart;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.ParalyticDart;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.PoisonDart;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.RotDart;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.ShockingDart;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollingGridPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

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

		for (Map.Entry<String, ArrayList<Class<?>>> group : groups().entrySet()){
			addGroup(grid, group.getKey(), group.getValue());
		}

		grid.setRect(0, 0, width, height);
	}

	/** Every item the dev menu can give, by category (message key), in display order. */
	static LinkedHashMap<String, ArrayList<Class<?>>> groups(){
		LinkedHashMap<String, ArrayList<Class<?>>> out = new LinkedHashMap<>();

		add(out, "cat_weapons", join(Generator.Category.WEP_T1, Generator.Category.WEP_T2,
				Generator.Category.WEP_T3, Generator.Category.WEP_T4, Generator.Category.WEP_T5));
		add(out, "cat_armor", join(Generator.Category.ARMOR));
		add(out, "cat_missiles", join(Generator.Category.MIS_T1, Generator.Category.MIS_T2,
				Generator.Category.MIS_T3, Generator.Category.MIS_T4, Generator.Category.MIS_T5));
		add(out, "cat_darts", new ArrayList<Class<?>>(Arrays.asList(
				AdrenalineDart.class, BlindingDart.class, ChillingDart.class, CleansingDart.class,
				DisplacingDart.class, HealingDart.class, HolyDart.class, IncendiaryDart.class,
				ParalyticDart.class, PoisonDart.class, RotDart.class, ShockingDart.class)));
		add(out, "cat_wands", join(Generator.Category.WAND));
		add(out, "cat_rings", join(Generator.Category.RING));
		add(out, "cat_artifacts", join(Generator.Category.ARTIFACT));
		add(out, "cat_trinkets", join(Generator.Category.TRINKET));

		ArrayList<Class<?>> potions = join(Generator.Category.POTION);
		potions.addAll(ExoticPotion.regToExo.values());
		add(out, "cat_potions", potions);

		add(out, "cat_elixirs", new ArrayList<Class<?>>(Arrays.asList(
				ElixirOfHoneyedHealing.class, ElixirOfAquaticRejuvenation.class, ElixirOfArcaneArmor.class,
				ElixirOfDragonsBlood.class, ElixirOfIcyTouch.class, ElixirOfToxicEssence.class,
				ElixirOfFeatherFall.class, ElixirOfMight.class, UnstableBrew.class, CausticBrew.class,
				BlizzardBrew.class, ShockingBrew.class, InfernalBrew.class, AquaBrew.class)));

		ArrayList<Class<?>> scrolls = join(Generator.Category.SCROLL);
		scrolls.addAll(ExoticScroll.regToExo.values());
		add(out, "cat_scrolls", scrolls);

		add(out, "cat_stones", join(Generator.Category.STONE));
		add(out, "cat_seeds", join(Generator.Category.SEED));
		ArrayList<Class<?>> food = join(Generator.Category.FOOD);
		food.addAll(Arrays.<Class<?>>asList(SmallRation.class, MeatPie.class, StewedMeat.class, ChargrilledMeat.class,
				FrozenCarpaccio.class, PhantomMeat.class, Berry.class, Blandfruit.class));
		add(out, "cat_food", food);

		add(out, "cat_quest", new ArrayList<Class<?>>(Arrays.asList(
				CorpseDust.class, Embers.class, CeremonialCandle.class, DarkGold.class, MetalShard.class,
				DwarfToken.class, GooBlob.class)));

		add(out, "cat_bombs", new ArrayList<Class<?>>(Arrays.asList(
				Bomb.class, Firebomb.class, FrostBomb.class, FlashBangBomb.class, HolyBomb.class,
				Noisemaker.class, RegrowthBomb.class, ShrapnelBomb.class, SmokeBomb.class,
				WoollyBomb.class, ArcaneBomb.class)));

		add(out, "cat_spells", new ArrayList<Class<?>>(Arrays.asList(
				PhaseShift.class, TelekineticGrab.class, WildEnergy.class, BeaconOfReturning.class,
				SummonElemental.class, MagicalInfusion.class, CurseInfusion.class, Alchemize.class,
				Recycle.class, ReclaimTrap.class, UnstableSpell.class)));

		add(out, "cat_misc", new ArrayList<Class<?>>(Arrays.asList(
				Ankh.class, Honeypot.class, TengusMask.class, KingsCrown.class, Torch.class,
				Stylus.class, ArcaneResin.class, LiquidMetal.class, EnergyCrystal.class)));

		add(out, "cat_staffs", new ArrayList<Class<?>>(Arrays.asList(com.shatteredpixel.shatteredpixeldungeon.fork.items.staffs.Staffs.ALL)));

		add(out, "cat_gear", new ArrayList<Class<?>>(Arrays.asList(com.shatteredpixel.shatteredpixeldungeon.fork.items.gear.Gear.all())));

		ArrayList<Class<?>> books = new ArrayList<Class<?>>(Arrays.asList(com.shatteredpixel.shatteredpixeldungeon.fork.items.books.Books.ALL));
		books.add(com.shatteredpixel.shatteredpixeldungeon.fork.items.VineRope.class);
		books.add(com.shatteredpixel.shatteredpixeldungeon.fork.items.spells.Barricade.class);
		books.add(com.shatteredpixel.shatteredpixeldungeon.fork.items.spells.XRay.class);
		books.add(com.shatteredpixel.shatteredpixeldungeon.fork.items.spells.WeaponEvolution.class);
		add(out, "cat_books", books);

		add(out, "cat_nods", com.shatteredpixel.shatteredpixeldungeon.fork.nods.Nods.all());
		add(out, "cat_seasons", com.shatteredpixel.shatteredpixeldungeon.fork.seasons.Seasons.all());

		ArrayList<Class<?>> pendants = new ArrayList<Class<?>>(Arrays.asList(com.shatteredpixel.shatteredpixeldungeon.fork.items.DragonPendant.ALL));
		pendants.add(com.shatteredpixel.shatteredpixeldungeon.fork.items.DragonPendant.Five.class);
		add(out, "cat_pendants", pendants);

		add(out, "cat_mod_bombs", new ArrayList<Class<?>>(Arrays.asList(
				com.shatteredpixel.shatteredpixeldungeon.fork.items.bombs.WebBomb.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.items.bombs.DizzyBomb.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.items.bombs.ShockBomb.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.items.bombs.DemolitionBomb.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.items.bombs.GateCharge.class)));

		add(out, "cat_alchemy", new ArrayList<Class<?>>(Arrays.asList(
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
				com.shatteredpixel.shatteredpixeldungeon.fork.alchemy.RadiantAnkh.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.alchemy.WeatherBottle.class)));

		add(out, "cat_fork", new ArrayList<Class<?>>(Arrays.asList(
				EyesOfElder.class, HollowRose.class, PotionOfMight.class, ScrollOfMagicalInfusion.class, Relic.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.items.relics.IlsaCompass.class,
				Lantern.class, CeremonialDagger.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.echoes.EchoShard.class)));

		add(out, "cat_fate", new ArrayList<Class<?>>(Arrays.asList(
				com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem.Ruby.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem.Sapphire.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem.Emerald.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem.Topaz.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem.Amethyst.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gauntlet.class,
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

		add(out, "cat_uniques", new ArrayList<Class<?>>(Arrays.asList(
				com.shatteredpixel.shatteredpixeldungeon.fork.fate.Uniques.ALL)));

		//fork: items of the borrowed classes, plus Tengu's mask and the crown to pick subclasses and abilities
		add(out, "cat_classes", new ArrayList<Class<?>>(Arrays.asList(
				com.shatteredpixel.shatteredpixeldungeon.items.TengusMask.class,
				com.shatteredpixel.shatteredpixeldungeon.items.KingsCrown.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods.WarHorn.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods.DoctorKit.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods.Reliquary.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods.ConjurerBook.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.classes.time.MinuteHand.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods.ModRemains.StoppedWatch.class,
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

		return out;
	}

	private static void add( LinkedHashMap<String, ArrayList<Class<?>>> out, String key, ArrayList<Class<?>> classes ){
		out.put(key, classes);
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

	//unknown potions, scrolls and rings show their real name here without being identified
	static String name( Item item ){
		return item.isIdentified() ? item.name() : Messages.get(item, "name");
	}

	static String info( Item item ){
		if (item.isIdentified()) return item.info();
		//these hide what they are until identified. The rest describe themselves, some with numbers or by level
		if (item instanceof Potion || item instanceof Scroll || item instanceof Ring) return Messages.get(item, "desc");
		return item.desc();
	}

	//says what it is first; taking it is a separate tap
	@SuppressWarnings("unchecked")
	static void pick( final Class<?> cls ){
		Item shown = (Item) Reflection.newInstance(cls);
		WndDevPick.show(new ItemSprite(shown), name(shown), info(shown),
				Messages.get(DevMenu.class, "take"), new Runnable() {
					@Override
					public void run() {
						Sample.INSTANCE.play(Assets.Sounds.ITEM);
						DevMenu.giveItem((Class<? extends Item>) cls);
					}
				}, null);
	}

	private void addGroup( ScrollingGridPane grid, String key, ArrayList<Class<?>> classes ){
		grid.addHeader("_" + Messages.get(DevMenu.class, key) + ":_");
		for (final Class<?> cls : classes){
			if (!Item.class.isAssignableFrom(cls)) continue;
			Item sample = (Item) Reflection.newInstance(cls);
			if (sample == null) continue;
			grid.addItem(new ScrollingGridPane.GridItem(new ItemSprite(sample)){
				private final DevHover hover = new DevHover(Messages.titleCase(name(sample)));
				{ add(hover); }

				@Override
				protected void layout() {
					super.layout();
					hover.setRect(x, y, width, height);
				}

				@Override
				public boolean onClick( float x, float y ) {
					if (inside(x, y)) {
						pick(cls);
						return true;
					}
					return false;
				}
			});
		}
	}
}
