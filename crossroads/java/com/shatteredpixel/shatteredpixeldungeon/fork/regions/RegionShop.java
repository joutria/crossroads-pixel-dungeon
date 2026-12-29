package com.shatteredpixel.shatteredpixeldungeon.fork.regions;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfCleansing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfEarthenArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfShielding;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfSnapFreeze;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRemoveCurse;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRetribution;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfPsionicBlast;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfBlast;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfShock;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.ChillingDart;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.HolyDart;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.ParalyticDart;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.PoisonDart;
import com.shatteredpixel.shatteredpixeldungeon.plants.Earthroot;
import com.shatteredpixel.shatteredpixeldungeon.plants.Icecap;
import com.shatteredpixel.shatteredpixeldungeon.plants.Sorrowmoss;
import com.shatteredpixel.shatteredpixeldungeon.plants.Starflower;
import com.shatteredpixel.shatteredpixeldungeon.plants.Sungrass;

import java.util.ArrayList;

/**
 * Each new region has a shop on its first floor. On top of the normal stock it sells
 * a few things themed on the region and useful against its enemies.
 */
public class RegionShop {

	public static ArrayList<Item> themedStock(){
		ArrayList<Item> items = new ArrayList<>();
		Region r = ForkRegions.current();
		if (r == null) return items;
		switch (r){
			case SPIDERS: //poisons and webs
				items.add(new PotionOfToxicGas());
				items.add(new PotionOfParalyticGas());
				items.add(new ParalyticDart().quantity(3));
				items.add(new PoisonDart().quantity(3));
				items.add(new Sorrowmoss.Seed());
				break;
			case EARTH: //digging and stone
				items.add(new Bomb.DoubleBomb());
				items.add(new StoneOfBlast().quantity(2));
				items.add(new PotionOfEarthenArmor());
				items.add(new Earthroot.Seed());
				break;
			case ICE: //cold
				items.add(new PotionOfFrost());
				items.add(new PotionOfSnapFreeze());
				items.add(new ChillingDart().quantity(3));
				items.add(new Icecap.Seed());
				break;
			case NECRO: //holy things against the dead
				items.add(new ScrollOfRetribution());
				items.add(new ScrollOfRemoveCurse());
				items.add(new PotionOfCleansing());
				items.add(new HolyDart().quantity(3));
				items.add(new Sungrass.Seed());
				break;
			case GUTS: //to survive the last stretch
				items.add(new PotionOfHealing());
				items.add(new PotionOfShielding());
				items.add(new ScrollOfPsionicBlast());
				items.add(new StoneOfShock().quantity(2));
				items.add(new Starflower.Seed());
				break;
		}
		for (Item i : items) i.identify(false);
		return items;
	}
}
