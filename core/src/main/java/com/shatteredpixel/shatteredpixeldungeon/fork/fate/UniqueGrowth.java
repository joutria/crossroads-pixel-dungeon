package com.shatteredpixel.shatteredpixeldungeon.fork.fate;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.nods.NodGear;
import com.shatteredpixel.shatteredpixeldungeon.fork.ui.ItemGrowth;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

/**
 * Every unique weapon grows on its own: the enemies you defeat with it count for that weapon only,
 * and at each milestone it gains a level. Masteries (shared by a whole family) go on separately.
 * The count lives in Weapon.forkKills, so uniques from older saves start at zero.
 */
public class UniqueGrowth {

	public static final int[] MILESTONES = { 10, 25, 50 };

	public static boolean grows( Object item ){
		return item instanceof MeleeWeapon
				&& (item instanceof Uniques.Unique || item.getClass().getEnclosingClass() == NodGear.class);
	}

	public static int rank( Weapon w ){
		int rank = 0;
		for (int m : MILESTONES) if (w.forkKills >= m) rank++;
		return rank;
	}

	//Living.mobDied: only blows struck by the hero count, for the weapon that struck
	public static void killed( Mob m, Object cause ){
		Hero hero = Dungeon.hero;
		if (hero == null || m.alignment != Char.Alignment.ENEMY || m.EXP <= 0) return;
		Object used;
		if (cause instanceof Weapon) used = cause;
		else if (cause == hero || cause instanceof Weapon.Enchantment) used = hero.belongings.attackingWeapon();
		else return;
		if (!grows(used)) return;

		Weapon w = (Weapon) used;
		int before = rank(w);
		if (before >= MILESTONES.length) return;
		w.forkKills++;
		if (rank(w) > before){
			w.level(w.trueLevel() + 1);
			GLog.p(Messages.get(UniqueGrowth.class, "grows", w.name()));
			ItemGrowth.leveledUp(w);
		}
		Item.updateQuickslot();
	}
}
