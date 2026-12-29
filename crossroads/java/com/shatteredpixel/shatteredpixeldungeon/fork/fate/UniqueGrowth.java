package com.shatteredpixel.shatteredpixeldungeon.fork.fate;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.nods.NodGear;
import com.shatteredpixel.shatteredpixeldungeon.fork.ui.ItemGrowth;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

/**
 * Every unique weapon and armor grows on its own, and at each milestone it gains a level.
 * A weapon counts the enemies you defeat with it; an armor, those that fall while you wear it, whatever killed them.
 * Masteries (shared by a whole weapon family) go on separately.
 * The count lives in Weapon.forkKills and Armor.forkKills. Weapons from older saves start at zero;
 * the armor worn in an older save is credited once, see {@link #catchUp}.
 */
public class UniqueGrowth {

	public static final int[] MILESTONES = { 10, 25, 50 };

	private static final String CAUGHT_UP = "unique_armor_growth";

	public static boolean grows( Object item ){
		return growingWeapon(item) || growingArmor(item);
	}

	private static boolean growingWeapon( Object item ){
		return item instanceof MeleeWeapon
				&& (item instanceof Uniques.Unique || item.getClass().getEnclosingClass() == NodGear.class);
	}

	private static boolean growingArmor( Object item ){
		return item instanceof Armor && item instanceof Uniques.Unique;
	}

	public static int kills( Item item ){
		if (item instanceof Weapon) return ((Weapon) item).forkKills;
		if (item instanceof Armor)  return ((Armor) item).forkKills;
		return 0;
	}

	public static int rank( Item item ){
		int rank = 0, kills = kills(item);
		for (int m : MILESTONES) if (kills >= m) rank++;
		return rank;
	}

	//Living.mobDied
	public static void killed( Mob m, Object cause ){
		Hero hero = Dungeon.hero;
		if (hero == null || m.alignment != Char.Alignment.ENEMY || m.EXP <= 0) return;

		Armor worn = hero.belongings.armor();
		if (growingArmor(worn)) add(worn, 1);

		//only blows struck by the hero count, for the weapon that struck
		Object used = null;
		if (cause instanceof Weapon) used = cause;
		else if (cause == hero || cause instanceof Weapon.Enchantment) used = hero.belongings.attackingWeapon();
		if (growingWeapon(used)) add((Weapon) used, 1);
	}

	//Living.tick: once per run. Armor didn't grow before v1.8.8, so the one worn in a run from back then
	//is credited with the enemies already defeated in that run (when it was found isn't known)
	public static void catchUp( Hero hero ){
		if (ForkQuests.get(CAUGHT_UP) > 0) return;
		ForkQuests.set(CAUGHT_UP, 1);
		Armor worn = hero.belongings.armor;
		if (growingArmor(worn)) add(worn, Statistics.enemiesSlain);
	}

	private static void add( Item item, int kills ){
		int before = rank(item);
		if (kills <= 0 || before >= MILESTONES.length) return;
		int total = Math.min(kills(item) + kills, MILESTONES[MILESTONES.length - 1]);
		if (item instanceof Weapon) ((Weapon) item).forkKills = total;
		else                        ((Armor) item).forkKills = total;

		int gained = rank(item) - before;
		if (gained > 0){
			item.level(item.trueLevel() + gained);
			GLog.p(Messages.get(UniqueGrowth.class, "grows", item.name()));
			ItemGrowth.leveledUp(item);
		}
		Item.updateQuickslot();
	}
}
