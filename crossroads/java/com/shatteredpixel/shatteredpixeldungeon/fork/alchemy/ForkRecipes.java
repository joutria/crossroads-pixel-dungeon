package com.shatteredpixel.shatteredpixeldungeon.fork.alchemy;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.allies.AllyProgress;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.Fish;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gauntlet;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.Sockets;
import com.shatteredpixel.shatteredpixeldungeon.fork.nods.NodGear;
import com.shatteredpixel.shatteredpixeldungeon.fork.nods.Nods;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.books.Books;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.gear.Gear;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.spells.Barricade;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.spells.WeaponEvolution;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.spells.XRay;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfMindVision;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTransmutation;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.Runestone;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfMagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.plants.Earthroot;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.relics.Relic;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.staffs.SummonStaff;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.FloorWeather;
import com.shatteredpixel.shatteredpixeldungeon.items.Ankh;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.LiquidMetal;
import com.shatteredpixel.shatteredpixeldungeon.items.Recipe;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.food.ChargrilledMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.food.FrozenCarpaccio;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.food.StewedMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfPurity;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfStormClouds;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.GooBlob;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Blindweed;
import com.shatteredpixel.shatteredpixeldungeon.plants.Firebloom;
import com.shatteredpixel.shatteredpixeldungeon.plants.Icecap;
import com.shatteredpixel.shatteredpixeldungeon.plants.Mageroyal;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.plants.Sorrowmoss;
import com.shatteredpixel.shatteredpixeldungeon.plants.Sungrass;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickRecipe;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;

/**
 * The fork's own alchemy recipes, and their page in the alchemy guide. SPD's Recipe asks here after its own lists.
 * To add one: a class below and a line in ALL; for the guide, a line in guide().
 */
public class ForkRecipes {

	//page of WndJournal.AlchemyTab, right after SPD's own nine
	public static final int PAGE = 9;

	public static final int OIL_QUANTITY = 3, HOLY_QUANTITY = 3, BAIT_QUANTITY = 2, BLADE_OIL_QUANTITY = 2;

	//the alchemy screen has room for this many results at once
	private static final int MAX_RESULTS = 4;

	public static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.ALCHEMY);
	}

	private static final ForkRecipe[] ALL = {
			new FisherStewRecipe(), new CampFeastRecipe(), new CalmTeaRecipe(), new TreatRecipe(), new BaitRecipe(),
			new OilRecipe(), new BarrelRecipe(), new RecastGems(), new MeltStaff(), new BladeOilRecipe(),
			new HolyWaterRecipe(), new RadiantAnkhRecipe(), new WeatherRecipe(), new GemCollar(), new MeltGear(), new MeltPiece(),
			new BookRecipe(), new BarricadeRecipe(), new XRayRecipe(), new EvolutionRecipe(),
			new ZenithRecipe(), new GauntletRecipe()
	};

	//Recipe.findRecipes
	public static void find( ArrayList<Item> ingredients, ArrayList<Recipe> result ){
		if (!on() || ingredients.isEmpty()) return;
		for (ForkRecipe r : ALL){
			if (result.size() >= MAX_RESULTS) return;
			if (r.enabled() && r.testIngredients(ingredients)) result.add(r);
		}
	}

	//Recipe.usableInRecipe: equipment that SPD keeps out of the pot; never what you are wearing
	public static boolean usable( Item item ){
		return on() && equipment(item) && meltable(item);
	}

	private static boolean equipment( Item item ){
		return item instanceof SummonStaff || item instanceof Gear || MeltPiece.piece(item) || ZenithRecipe.part(item) || GauntletRecipe.ring(item);
	}

	private static boolean meltable( Item item ){
		return item.cursedKnown && !item.cursed && !item.isEquipped(Dungeon.hero);
	}

	//AlchemyScene.populate: "repeat" looks for similar items and must not take what you are wearing
	public static void skipWorn( ArrayList<Item> found ){
		for (int i = found.size() - 1; i >= 0; i--){
			Item item = found.get(i);
			if (equipment(item) && item.isEquipped(Dungeon.hero)) found.remove(i);
		}
	}

	//AlchemyScene.fill: what may go in the pot for one ingredient of a recipe in the guide, the least upgraded first
	public static void choose( Item wanted, ArrayList<Item> found ){
		for (int i = found.size() - 1; i >= 0; i--){
			Item item = found.get(i);
			//as in QuickRecipe: a specific item must be identified, or this would give away what it is
			if (!Recipe.usableInRecipe(item) || item.getClass() == wanted.getClass() && !item.isIdentified()) found.remove(i);
		}
		Collections.sort(found, (a, b) -> Integer.compare(known(a), known(b)));
	}

	private static int known( Item item ){
		return item.levelKnown ? item.trueLevel() : 0;
	}

	//------------------------------------------------------------------
	// kinds of recipe

	private static abstract class ForkRecipe extends Recipe {

		//the switches of the systems it belongs to
		ForkSettings.Feature[] features = {};

		boolean enabled(){
			for (ForkSettings.Feature f : features) if (!ForkSettings.on(f)) return false;
			return true;
		}
	}

	/** So many of each part, nothing else in the pot. The parts must not overlap. */
	private static abstract class Parts extends ForkRecipe {

		int[] need;
		int cost;

		abstract boolean is( int part, Item item );

		@Override
		public boolean testIngredients( ArrayList<Item> ingredients ){
			int[] left = need.clone();
			for (Item i : ingredients){
				int p = i.isIdentified() ? part(i, left) : -1;
				if (p < 0) return false;
				left[p] -= i.quantity();
			}
			for (int l : left) if (l > 0) return false;
			return true;
		}

		private int part( Item item, int[] left ){
			for (int p = 0; p < left.length; p++) if (left[p] > 0 && is(p, item)) return p;
			return -1;
		}

		@Override
		public int cost( ArrayList<Item> ingredients ){
			return cost;
		}

		@Override
		public final Item brew( ArrayList<Item> ingredients ){
			if (!testIngredients(ingredients)) return null;
			Item result = make(ingredients);
			int[] left = need.clone();
			for (Item i : ingredients){
				int p = part(i, left);
				int used = Math.min(left[p], i.quantity());
				left[p] -= used;
				i.quantity(i.quantity() - used);
			}
			return result;
		}

		//what you really get, for recipes with an uncertain result
		Item make( ArrayList<Item> ingredients ){
			return sampleOutput(ingredients);
		}
	}

	/** Three named melee weapons, melted into the one that remembers them all. */
	private static class ZenithRecipe extends Parts {
		{ need = new int[]{ NodGear.Zenith.SWORDS }; cost = 20; features = new ForkSettings.Feature[]{ ForkSettings.Feature.NODS }; }

		static boolean part( Item i ){
			return ForkSettings.on(ForkSettings.Feature.NODS) && NodGear.Zenith.fits(i);
		}

		@Override boolean is( int part, Item i ){
			return part(i) && meltable(i);
		}

		@Override Item make( ArrayList<Item> ingredients ){
			Nods.zenithForged();
			return NodGear.Zenith.of(ingredients);
		}

		@Override public Item sampleOutput( ArrayList<Item> ingredients ){
			return NodGear.Zenith.of(ingredients);
		}
	}

	//------------------------------------------------------------------
	// food and pets

	private static boolean commonFish( Item i ){
		return i instanceof Fish && !(i instanceof Fish.Golden) && !(i instanceof SpeciesTreat);
	}

	private static class FisherStewRecipe extends Parts {
		{ need = new int[]{ 2, 1 }; cost = 2; }

		@Override boolean is( int part, Item i ){
			return part == 0 ? commonFish(i) : i instanceof Plant.Seed;
		}

		@Override public Item sampleOutput( ArrayList<Item> ingredients ){
			return new ForkFoods.FisherStew();
		}
	}

	private static class CampFeastRecipe extends Parts {
		{ need = new int[]{ 1, 1, 1 }; cost = 4; }

		@Override boolean is( int part, Item i ){
			if (part == 0) return i.getClass() == Food.class;
			if (part == 1) return commonFish(i);
			return i instanceof MysteryMeat || i instanceof StewedMeat || i instanceof ChargrilledMeat || i instanceof FrozenCarpaccio;
		}

		@Override public Item sampleOutput( ArrayList<Item> ingredients ){
			return new ForkFoods.CampFeast();
		}
	}

	private static class CalmTeaRecipe extends Parts {
		{ need = new int[]{ 1, 1 }; cost = 2; features = new ForkSettings.Feature[]{ ForkSettings.Feature.PRESSURE }; }

		@Override boolean is( int part, Item i ){
			return part == 0 ? i instanceof Mageroyal.Seed : i instanceof Sungrass.Seed;
		}

		@Override public Item sampleOutput( ArrayList<Item> ingredients ){
			return new ForkFoods.CalmTea();
		}
	}

	private static class TreatRecipe extends Parts {
		{ need = new int[]{ 3 }; cost = 6; features = new ForkSettings.Feature[]{ ForkSettings.Feature.PET_FISH }; }

		@Override boolean is( int part, Item i ){
			return SpeciesTreat.shapeOf(i) != null;
		}

		@Override public boolean testIngredients( ArrayList<Item> ingredients ){
			for (Item i : ingredients) if (i.getClass() != ingredients.get(0).getClass()) return false;
			return super.testIngredients(ingredients);
		}

		@Override public Item sampleOutput( ArrayList<Item> ingredients ){
			return SpeciesTreat.of(SpeciesTreat.shapeOf(ingredients.get(0)));
		}
	}

	private static class BaitRecipe extends Parts {
		{ need = new int[]{ 1, 1 }; cost = 1; features = new ForkSettings.Feature[]{ ForkSettings.Feature.BEAST_BAIT }; }

		@Override boolean is( int part, Item i ){
			return part == 0 ? i instanceof MysteryMeat : i instanceof Sorrowmoss.Seed;
		}

		@Override public Item sampleOutput( ArrayList<Item> ingredients ){
			return new PoisonedBait().quantity(BAIT_QUANTITY);
		}
	}

	//------------------------------------------------------------------
	// oil, holy water and weather

	private static class OilRecipe extends Parts {
		{ need = new int[]{ 1, 1 }; cost = 2; features = new ForkSettings.Feature[]{ ForkSettings.Feature.ELEMENT_COMBOS }; }

		@Override boolean is( int part, Item i ){
			return part == 0 ? i instanceof MysteryMeat : i instanceof Firebloom.Seed;
		}

		@Override public Item sampleOutput( ArrayList<Item> ingredients ){
			return new OilFlask().quantity(OIL_QUANTITY);
		}
	}

	private static class BarrelRecipe extends Parts {
		{ need = new int[]{ 1, 1 }; cost = 2; features = new ForkSettings.Feature[]{ ForkSettings.Feature.ELEMENT_COMBOS }; }

		@Override boolean is( int part, Item i ){
			return part == 0 ? i.getClass() == Bomb.class : i instanceof OilFlask;
		}

		@Override public Item sampleOutput( ArrayList<Item> ingredients ){
			return new PortableBarrel();
		}
	}

	private static class HolyWaterRecipe extends Parts {
		{ need = new int[]{ 1, 1 }; cost = 6; }

		@Override boolean is( int part, Item i ){
			return part == 0 ? i instanceof Relic : i.getClass() == PotionOfPurity.class;
		}

		@Override public Item sampleOutput( ArrayList<Item> ingredients ){
			return new HolyWater().quantity(HOLY_QUANTITY);
		}
	}

	private static boolean plainAnkh( Item i ){
		return i.getClass() == Ankh.class;
	}

	//blessed or not; it always costs one more life than it gives back
	private static class RadiantAnkhRecipe extends Parts {
		{ need = new int[]{ 2, 1 }; cost = 8; }

		@Override boolean is( int part, Item i ){
			return part == 0 ? plainAnkh(i) : i instanceof Sungrass.Seed;
		}

		@Override public Item sampleOutput( ArrayList<Item> ingredients ){
			return new RadiantAnkh();
		}
	}

	private static class WeatherRecipe extends Parts {
		{ need = new int[]{ 1, 1 }; cost = 6; features = new ForkSettings.Feature[]{ ForkSettings.Feature.FLOOR_WEATHER }; }

		@Override boolean is( int part, Item i ){
			return part == 0 ? i instanceof PotionOfStormClouds : WeatherBottle.from(i) != null;
		}

		@Override public Item sampleOutput( ArrayList<Item> ingredients ){
			for (Item i : ingredients){
				FloorWeather.Weather w = WeatherBottle.from(i);
				if (w != null) return WeatherBottle.of(w);
			}
			return null;
		}
	}

	//------------------------------------------------------------------
	// from ARranged Pixel Dungeon

	private static class BookRecipe extends Parts {
		{ need = new int[]{ 1 }; cost = 5; features = new ForkSettings.Feature[]{ ForkSettings.Feature.SPELL_BOOKS }; }
		@Override boolean is( int part, Item i ){
			return i instanceof Wand && Books.from(i) != null && !i.cursed;
		}
		@Override public Item sampleOutput( ArrayList<Item> ingredients ){
			return Books.from(ingredients.get(0));
		}
	}

	private static class BarricadeRecipe extends Parts {
		{ need = new int[]{ 1, 1 }; cost = 2; features = new ForkSettings.Feature[]{ ForkSettings.Feature.MOD_SPELLS }; }
		@Override boolean is( int part, Item i ){
			return part == 0 ? i instanceof Earthroot.Seed : i instanceof Runestone;
		}
		@Override public Item sampleOutput( ArrayList<Item> ingredients ){
			return new Barricade().quantity(3);
		}
	}

	private static class XRayRecipe extends Parts {
		{ need = new int[]{ 1, 1 }; cost = 3; features = new ForkSettings.Feature[]{ ForkSettings.Feature.MOD_SPELLS }; }
		@Override boolean is( int part, Item i ){
			return part == 0 ? i instanceof ScrollOfMagicMapping : i instanceof PotionOfMindVision;
		}
		@Override public Item sampleOutput( ArrayList<Item> ingredients ){
			return new XRay().quantity(4);
		}
	}

	private static class EvolutionRecipe extends Parts {
		{ need = new int[]{ 1, 10 }; cost = 8; features = new ForkSettings.Feature[]{ ForkSettings.Feature.MOD_SPELLS }; }
		@Override boolean is( int part, Item i ){
			return part == 0 ? i instanceof ScrollOfTransmutation : i instanceof LiquidMetal;
		}
		@Override public Item sampleOutput( ArrayList<Item> ingredients ){
			return new WeaponEvolution();
		}
	}

	//------------------------------------------------------------------
	// gems

	private static class RecastGems extends Parts {
		{ need = new int[]{ 3 }; cost = 5; features = new ForkSettings.Feature[]{ ForkSettings.Feature.GEMS }; }

		@Override boolean is( int part, Item i ){
			return i instanceof Gem && ((Gem) i).grade < Gem.MAX_GRADE;
		}

		//three different kinds of the same grade; equal ones already fuse for free
		@Override public boolean testIngredients( ArrayList<Item> ingredients ){
			if (ingredients.size() != 3 || !super.testIngredients(ingredients)) return false;
			for (int a = 0; a < 3; a++) for (int b = 0; b < a; b++){
				Gem x = (Gem) ingredients.get(a), y = (Gem) ingredients.get(b);
				if (x.kind() == y.kind() || x.grade != y.grade) return false;
			}
			return true;
		}

		@Override public Item sampleOutput( ArrayList<Item> ingredients ){
			return new RandomGem(((Gem) ingredients.get(0)).grade + 1);
		}

		@Override Item make( ArrayList<Item> ingredients ){
			return Gem.randomGem(((Gem) ingredients.get(0)).grade + 1);
		}
	}

	private static class BladeOilRecipe extends Parts {
		{ need = new int[]{ 1, 1 }; cost = 4; features = new ForkSettings.Feature[]{ ForkSettings.Feature.GEMS }; }

		@Override boolean is( int part, Item i ){
			return part == 0 ? i instanceof Gem && ((Gem) i).grade == 1 : i instanceof GooBlob;
		}

		@Override public Item sampleOutput( ArrayList<Item> ingredients ){
			for (Item i : ingredients) if (i instanceof Gem) return BladeOil.of(((Gem) i).kind()).quantity(BLADE_OIL_QUANTITY);
			return null;
		}
	}

	private static class GemCollar extends Parts {
		{ need = new int[]{ 1, 1 }; cost = 6; features = new ForkSettings.Feature[]{ ForkSettings.Feature.GEMS, ForkSettings.Feature.ALLY_PROGRESS }; }

		@Override boolean is( int part, Item i ){
			return part == 0 ? i instanceof AllyProgress.Collar : i instanceof Gem;
		}

		//the same collar with the new gem; an old one in it is lost
		@Override public Item sampleOutput( ArrayList<Item> ingredients ){
			AllyProgress.Collar collar = new AllyProgress.Collar();
			for (Item i : ingredients){
				if (i instanceof Gem) collar.setGem(((Gem) i).kind(), ((Gem) i).grade);
				else collar.level(i.level());
			}
			return collar;
		}
	}

	/** Five rings make a gauntlet. */
	private static class GauntletRecipe extends Parts {
		{ need = new int[]{ Gauntlet.RINGS }; cost = 25; features = new ForkSettings.Feature[]{ ForkSettings.Feature.GEMS }; }

		static boolean ring( Item i ){
			return Gem.on() && Gauntlet.accepts(i);
		}

		@Override boolean is( int part, Item i ){
			return ring(i) && meltable(i);
		}

		@Override public Item sampleOutput( ArrayList<Item> ingredients ){
			//the guide shows what goes in, not real rings
			return ingredients.get(0) instanceof AnyRing ? new Gauntlet.Shown() : Gauntlet.of(ingredients);
		}
	}

	/** Stands for the gem you will get in the alchemy screen, it never reaches your bag. */
	public static class RandomGem extends Item {

		private final int grade;

		{ image = ForkItemSprites.FORK_RANDOM_GEM; }

		public RandomGem(){
			this(2);
		}

		public RandomGem( int grade ){
			this.grade = grade;
		}

		@Override public String name(){
			return Messages.get(this, "name", Messages.get(Gem.class, "grade_" + grade));
		}

		@Override public boolean isIdentified(){
			return true;
		}

		@Override public boolean isUpgradable(){
			return false;
		}
	}

	//------------------------------------------------------------------
	// melting equipment you don't use

	private static abstract class Melt extends ForkRecipe {

		abstract boolean is( Item i );
		abstract int amount( Item i );
		abstract Item product();

		void melted( Item i ){}

		@Override public boolean testIngredients( ArrayList<Item> ingredients ){
			return ingredients.size() == 1 && is(ingredients.get(0)) && meltable(ingredients.get(0));
		}

		//of an item of unknown level only the kind of result is shown
		@Override public Item sampleOutput( ArrayList<Item> ingredients ){
			Item i = ingredients.get(0);
			return i.levelKnown ? product().quantity(amount(i)) : product();
		}

		@Override public Item brew( ArrayList<Item> ingredients ){
			if (!testIngredients(ingredients)) return null;
			Item i = ingredients.get(0);
			Item result = product().quantity(amount(i));
			melted(i);
			i.quantity(0);
			return result;
		}
	}

	private static class MeltStaff extends Melt {
		@Override public int cost( ArrayList<Item> ingredients ){ return 5; }
		@Override boolean is( Item i ){ return i instanceof SummonStaff; }
		@Override Item product(){ return new PactSap(); }

		//like arcane resin from a wand; levels that came from sap don't count
		@Override int amount( Item i ){ return 2 * (Math.max(0, i.level()) + 1); }

		//its gems come back to you
		@Override void melted( Item i ){ Sockets.giveBack(Sockets.removeAll(i)); }
	}

	private static class MeltGear extends Melt {
		@Override public int cost( ArrayList<Item> ingredients ){ return 3; }
		@Override boolean is( Item i ){ return i instanceof Gear; }
		@Override Item product(){ return new LiquidMetal(); }

		//as much as two thrown weapons of its tier, a set of them has three
		@Override int amount( Item i ){
			return (int) Math.round(10 * (((Gear) i).tier + 1) * Math.pow(1.35, Math.max(0, Math.min(5, i.level()))));
		}
	}

	/**
	 * Recycling a weapon or armor: its gems come back intact, a good enchantment or glyph is kept
	 * as a rune to put on another piece, and the metal is liquid metal (as for helmets and shields).
	 * Upgrades and blessings are lost. Class armor and unique items can't be melted.
	 */
	private static class MeltPiece extends Melt {
		@Override public int cost( ArrayList<Item> ingredients ){ return 4; }

		static boolean piece( Item i ){
			return (i instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon
					|| i instanceof com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor)
					&& !(i instanceof com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor)
					&& !(i instanceof com.shatteredpixel.shatteredpixeldungeon.fork.fate.Uniques.Unique)
					&& !(i instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff)
					&& !(i instanceof SummonStaff);
		}

		@Override boolean is( Item i ){ return piece(i); }
		@Override Item product(){ return new LiquidMetal(); }

		static int tier( Item i ){
			if (i instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon)
				return ((com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon) i).tier;
			return ((com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor) i).tier;
		}

		//like the helmets and shields: as much as two thrown weapons of its tier
		@Override int amount( Item i ){
			return (int) Math.round(10 * (tier(i) + 1) * Math.pow(1.35, Math.max(0, Math.min(5, i.level()))));
		}

		@Override void melted( Item i ){
			Sockets.giveBack(Sockets.removeAll(i));
			com.shatteredpixel.shatteredpixeldungeon.fork.fate.EnchantEssence rune =
					com.shatteredpixel.shatteredpixeldungeon.fork.fate.EnchantEssence.of(i);
			if (rune != null){
				if (!rune.collect()) Dungeon.level.drop(rune, Dungeon.hero.pos).sprite.drop();
				com.shatteredpixel.shatteredpixeldungeon.utils.GLog.p(Messages.get(ForkRecipes.class, "rune_kept", rune.name()));
			}
			if (i instanceof com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor){
				com.shatteredpixel.shatteredpixeldungeon.items.BrokenSeal seal =
						((com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor) i).checkSeal() != null
						? ((com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor) i).detachSeal() : null;
				if (seal != null && !seal.collect()) Dungeon.level.drop(seal, Dungeon.hero.pos).sprite.drop();
			}
		}
	}

	public static class AnyPiece extends Item {
		{ image = ItemSpriteSheet.WEAPON_HOLDER; }
		@Override public boolean isSimilar( Item item ){ return MeltPiece.piece(item) && usable(item); }
		@Override public String info(){ return ""; }
	}

	//------------------------------------------------------------------
	// the guide

	//WndJournal.AlchemyTab
	public static int pages(){
		return on() ? 1 : 0;
	}

	public static boolean found( int page ){
		return page == PAGE ? on() : Document.ALCHEMY_GUIDE.isPageFound(page);
	}

	public static String title(){
		return Messages.get(ForkRecipes.class, "title");
	}

	public static String body(){
		return Messages.get(ForkRecipes.class, "body");
	}

	//QuickRecipe.getRecipes; null starts a new section
	public static ArrayList<QuickRecipe> guide(){
		ArrayList<QuickRecipe> list = new ArrayList<>();
		show(list, new FisherStewRecipe(), new AnyFish().quantity(2), new Plant.Seed.PlaceHolder());
		show(list, new CampFeastRecipe(), new Food(), new AnyFish(), new MysteryMeat.PlaceHolder());
		show(list, new CalmTeaRecipe(), new Mageroyal.Seed(), new Sungrass.Seed());
		list.add(null);
		show(list, new TreatRecipe(), new Fish.Armored().quantity(3));
		show(list, new TreatRecipe(), new Fish.Night().quantity(3));
		show(list, new TreatRecipe(), new Fish.Lava().quantity(3));
		show(list, new TreatRecipe(), new Fish.Cave().quantity(3));
		show(list, new BaitRecipe(), new MysteryMeat(), new Sorrowmoss.Seed());
		list.add(null);
		show(list, new OilRecipe(), new MysteryMeat(), new Firebloom.Seed());
		show(list, new BarrelRecipe(), new Bomb(), new OilFlask());
		show(list, new HolyWaterRecipe(), new Relic(), new PotionOfPurity());
		show(list, new RadiantAnkhRecipe(), new AnyAnkh().quantity(2), new Sungrass.Seed());
		show(list, new WeatherRecipe(), new PotionOfStormClouds(), new Icecap.Seed());
		show(list, new WeatherRecipe(), new PotionOfStormClouds(), new Firebloom.Seed());
		show(list, new WeatherRecipe(), new PotionOfStormClouds(), new Blindweed.Seed());
		list.add(null);
		show(list, new BookRecipe(), new WandOfMagicMissile());
		show(list, new BarricadeRecipe(), new Earthroot.Seed(), new Runestone.PlaceHolder());
		show(list, new XRayRecipe(), new ScrollOfMagicMapping(), new PotionOfMindVision());
		show(list, new EvolutionRecipe(), new ScrollOfTransmutation(), new LiquidMetal().quantity(10));
		list.add(null);
		show(list, new RecastGems(), differentGems());
		show(list, new BladeOilRecipe(), carriedGem(true), new GooBlob());
		show(list, new GemCollar(), new AllyProgress.Collar(), carriedGem(false));
		show(list, new GauntletRecipe(), new AnyRing().quantity(Gauntlet.RINGS));
		list.add(null);
		ForkRecipe staff = new MeltStaff(), gear = new MeltGear();
		if (staff.enabled()) list.add(new QuickRecipe(staff, items(new AnyStaff()), new PactSap()));
		if (gear.enabled()) list.add(new QuickRecipe(gear, items(new AnyGear()), new LiquidMetal()));
		ForkRecipe piece = new MeltPiece();
		if (piece.enabled()) list.add(new QuickRecipe(piece, items(new AnyPiece()), new LiquidMetal()));
		return list;
	}

	private static ArrayList<Item> items( Item... items ){
		return new ArrayList<>(Arrays.asList(items));
	}

	private static void show( ArrayList<QuickRecipe> list, ForkRecipe recipe, Item... ingredients ){
		if (!recipe.enabled()) return;
		ArrayList<Item> in = items(ingredients);
		list.add(new QuickRecipe(recipe, in, recipe.sampleOutput(in)));
	}

	//three gems the hero can recast right now, or an example
	private static Item[] differentGems(){
		if (Dungeon.hero != null) for (int grade = 1; grade < Gem.MAX_GRADE; grade++){
			ArrayList<Item> have = new ArrayList<>();
			for (Gem.Kind k : Gem.Kind.values()){
				Item g = Gem.make(k, grade);
				if (have.size() < 3 && Dungeon.hero.belongings.getSimilar(g) != null) have.add(g);
			}
			if (have.size() == 3) return have.toArray(new Item[0]);
		}
		return new Item[]{ new Gem.Ruby(), new Gem.Sapphire(), new Gem.Emerald() };
	}

	//a gem the hero carries, the plainest first
	private static Item carriedGem( boolean roughOnly ){
		if (Dungeon.hero != null) for (int grade = 1; grade <= (roughOnly ? 1 : Gem.MAX_GRADE); grade++){
			for (Gem.Kind k : Gem.Kind.values()){
				Item g = Gem.make(k, grade);
				if (Dungeon.hero.belongings.getSimilar(g) != null) return g;
			}
		}
		return new Gem.Ruby();
	}

	public static class AnyFish extends Fish.River {
		@Override public boolean isSimilar( Item item ){ return commonFish(item); }
		@Override public String name(){ return Messages.get(this, "name"); }
		@Override public String info(){ return ""; }
	}

	public static class AnyAnkh extends Ankh {
		@Override public boolean isSimilar( Item item ){ return plainAnkh(item); }
	}

	public static class AnyRing extends Item {
		{ image = ItemSpriteSheet.RING_HOLDER; }
		@Override public boolean isSimilar( Item item ){ return GauntletRecipe.ring(item) && item.isIdentified() && usable(item); }
		@Override public String info(){ return ""; }
	}

	public static class AnyStaff extends Item {
		{ image = ForkItemSprites.FORK_STAFF_SKELETON; }
		@Override public boolean isSimilar( Item item ){ return item instanceof SummonStaff && usable(item); }
		@Override public String info(){ return ""; }
	}

	public static class AnyGear extends Item {
		{ image = ForkItemSprites.FORK_HELM_GUARD; }
		@Override public boolean isSimilar( Item item ){ return item instanceof Gear && usable(item); }
		@Override public String info(){ return ""; }
	}
}
