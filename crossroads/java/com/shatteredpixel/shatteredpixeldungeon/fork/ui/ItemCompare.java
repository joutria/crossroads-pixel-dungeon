package com.shatteredpixel.shatteredpixeldungeon.fork.ui;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

/**
 * One line that compares a weapon or armor with the one the hero wears.
 * Weapons by average damage per turn, counting their speed and the hero's strength; armor by average blocking.
 * It only uses what the player can know: unidentified items count as +0.
 */
public class ItemCompare {

	private static final int BETTER = 0x44FF44, WORSE = 0xFF6644, SAME = 0xBBBBBB;

	public final String text;
	public final int color;

	private ItemCompare( String text, int color ){
		this.text = text;
		this.color = color;
	}

	//null if there is nothing to compare
	public static ItemCompare of( Item item ){
		Hero hero = Dungeon.hero;
		if (hero == null || !ForkSettings.on(ForkSettings.Feature.ITEM_COMPARE)) return null;

		if (item instanceof MeleeWeapon && hero.belongings.weapon instanceof MeleeWeapon
				&& item != hero.belongings.weapon && item != hero.belongings.secondWep){
			return line("weapon", item, hero.belongings.weapon,
					damage((MeleeWeapon) item, hero), damage((MeleeWeapon) hero.belongings.weapon, hero));
		}
		if (item instanceof Armor && hero.belongings.armor != null && item != hero.belongings.armor){
			return line("armor", item, hero.belongings.armor, block((Armor) item), block(hero.belongings.armor));
		}
		return null;
	}

	private static ItemCompare line( String kind, Item item, Item worn, float now, float before ){
		float diff = now - before;
		boolean same = Math.abs(diff) < 0.05f * Math.max(1, before);
		String key = kind + (same ? "_same" : diff > 0 ? "_better" : "_worse");
		String s = Messages.get(ItemCompare.class, key, worn.name(),
				Messages.decimalFormat("#.#", now), Messages.decimalFormat("#.#", before));
		if (!item.levelKnown) s += " " + Messages.get(ItemCompare.class, "unknown");
		else if (item instanceof Armor && ((Armor) item).STRReq() > Dungeon.hero.STR()) s += " " + Messages.get(ItemCompare.class, "heavy");
		return new ItemCompare(s, same ? SAME : diff > 0 ? BETTER : WORSE);
	}

	private static float damage( Weapon w, Hero hero ){
		int min = w.levelKnown ? w.min() : w.min(0), max = w.levelKnown ? w.max() : w.max(0);
		float delay = w.delayFactor(hero);
		if (!w.levelKnown){
			//the real strength penalty would give the level away
			delay *= Math.pow(1.2, Math.max(0, w.STRReq(0) - hero.STR()) - Math.max(0, w.STRReq() - hero.STR()));
		}
		return (w.augment.damageFactor(min) + w.augment.damageFactor(max)) / 2f / Math.max(0.01f, delay);
	}

	private static float block( Armor a ){
		return a.levelKnown ? (a.DRMin() + a.DRMax()) / 2f : (a.DRMin(0) + a.DRMax(0)) / 2f;
	}
}
