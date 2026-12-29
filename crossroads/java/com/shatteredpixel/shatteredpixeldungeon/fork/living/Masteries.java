package com.shatteredpixel.shatteredpixeldungeon.fork.living;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Daze;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.time.Hours;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

import java.util.HashMap;

/**
 * Weapon masteries: each family has three milestones per run, reached by defeating enemies with it,
 * one count per enemy. Two small bonuses first, then the family's own touch. They stop there.
 */
public class Masteries {

	public enum Family { SWORDS, DAGGERS, AXES, MACES, POLEARMS, FISTS, SHIELDS, WHIPS, RANGED }

	public static final int[] MILESTONES = { 8, 25, 50 };

	//by class name, walking up to the parent class, so a new weapon only needs a line here (or
	//nothing, if it extends one of these)
	private static final HashMap<String, Family> FAMILIES = new HashMap<>();
	private static void put( Family f, String... names ){
		for (String n : names) FAMILIES.put(n, f);
	}
	static {
		put(Family.SWORDS, "WornShortsword", "MinuteHand", "Shortsword", "Rapier", "Sword", "Scimitar", "Longsword", "Katana",
				"RunicBlade", "Greatsword", "Cutlass", "Falx");
		put(Family.DAGGERS, "Dagger", "Dirk", "AssassinsBlade", "ElvenDagger", "BoneSaw");
		put(Family.AXES, "HandAxe", "BattleAxe", "Greataxe", "Pickaxe", "DwarvenAxe", "Tomahawk");
		put(Family.MACES, "Cudgel", "Mace", "WarHammer", "Quarterstaff", "MagesStaff", "Flail", "Club", "SorceressStaff",
				"SummonStaff", "PilgrimStaff");
		put(Family.POLEARMS, "Spear", "ShortSpear", "Glaive", "Sickle", "WarScythe", "Brandistock", "Guandao");
		put(Family.FISTS, "Gloves", "Sai", "Gauntlet", "SpikedKnuckles");
		put(Family.SHIELDS, "RoundShield", "Greatshield");
		put(Family.WHIPS, "Whip");
		put(Family.RANGED, "Crossbow", "MissileWeapon", "SpiritBow");
	}

	public static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.MASTERIES);
	}

	//bare hands are fists; null for a weapon nobody put in a family
	public static Family family( Object weapon ){
		if (weapon == null) return Family.FISTS;
		for (Class<?> c = weapon.getClass(); c != null; c = c.getSuperclass()){
			Family f = FAMILIES.get(c.getSimpleName());
			if (f != null) return f;
		}
		return null;
	}

	private static String key( Family f ){
		return "mastery_" + f.name().toLowerCase();
	}

	public static int count( Family f ){
		return Living.get(key(f));
	}

	public static int rank( Family f ){
		if (!on() || f == null) return 0;
		int n = count(f), rank = 0;
		for (int m : MILESTONES) if (n >= m) rank++;
		return rank;
	}

	public static String name( Family f ){
		return Messages.get(Masteries.class, f.name().toLowerCase());
	}

	private static Family inHand( Hero hero ){
		return family(hero.belongings.attackingWeapon());
	}

	//Mob.die: only blows struck by the hero count
	public static void killed( Mob m, Object cause ){
		Hero hero = Dungeon.hero;
		if (!on() || hero == null || m.alignment != Char.Alignment.ENEMY || m.EXP <= 0) return;
		if (cause != hero && !(cause instanceof Weapon) && !(cause instanceof Weapon.Enchantment)) return;
		Family f = cause instanceof MissileWeapon ? Family.RANGED : inHand(hero);
		if (f == null || rank(f) >= MILESTONES.length) return;
		int before = rank(f);
		Living.set(key(f), count(f) + 1);
		int rank = rank(f);
		if (rank > before) GLog.p(Messages.get(Masteries.class, "reached", name(f), rank, bonus(f, rank)));
	}

	public static String bonus( Family f, int rank ){
		return Messages.get(Masteries.class, rank == 1 ? "rank_1" : rank == 2 ? "rank_2" : f.name().toLowerCase() + "_3")
				+ (rank == 3 && f == Family.FISTS ? Hours.noCrit() : "");
	}

	//Hero.attackSkill
	public static float accuracyMulti( KindOfWeapon wep ){
		return rank(family(wep)) >= 1 ? 1.05f : 1f;
	}

	//Hero.attackProc
	public static int attackProc( Hero hero, Char enemy, int damage ){
		Family f = inHand(hero);
		int rank = rank(f);
		if (rank < 2 || enemy == null) return damage;
		float multi = 1.05f;
		if (rank >= 3) switch (f){
			case DAGGERS:
				if (enemy instanceof Mob && ((Mob) enemy).surprisedBy(hero)) multi += 0.15f;
				break;
			case AXES:
				if (Random.Int(7) == 0) Buff.affect(enemy, Bleeding.class).set(Math.max(1, damage * 0.4f));
				break;
			case MACES:
				if (Random.Int(8) == 0) Buff.prolong(enemy, Daze.class, 3f);
				break;
			case POLEARMS:
				if (!Dungeon.level.adjacent(hero.pos, enemy.pos)) multi += 0.15f;
				break;
			case FISTS:
				if (Hours.canCrit(hero) && Random.Int(8) == 0) multi += 0.5f;
				break;
			case WHIPS:
			case RANGED:
				if (Random.Int(7) == 0) Buff.prolong(enemy, Cripple.class, 3f);
				break;
			default:
		}
		return Math.round(damage * multi);
	}

	//Hero.damage: swords sometimes turn a blow aside, shields always take a bit
	public static int incomingDamage( Hero hero, int dmg, Object src ){
		if (!on() || !(src instanceof Char) || dmg <= 1) return dmg;
		Family f = family(hero.belongings.weapon());
		if (rank(f) < 3) return dmg;
		if (f == Family.SHIELDS) return Math.round(dmg * 0.9f);
		if (f == Family.SWORDS && Random.Int(10) == 0) return dmg / 2;
		return dmg;
	}

	//hero window: how far along the next rank is
	public static String progress( Family f ){
		int n = count(f), rank = rank(f);
		return rank >= MILESTONES.length ? Messages.get(Masteries.class, "complete")
				: Messages.get(Masteries.class, "progress", rank, n, MILESTONES[rank]);
	}

	public static float progressLevel( Family f ){
		int rank = rank(f);
		return rank >= MILESTONES.length ? 1f : count(f) / (float) MILESTONES[rank];
	}

	//hero window: the bonuses of each rank, with the ones you have highlighted
	public static String detail( Family f ){
		StringBuilder s = new StringBuilder(Messages.get(Masteries.class, "how", Messages.titleCase(name(f))));
		int rank = rank(f);
		for (int r = 1; r <= MILESTONES.length; r++){
			String head = Messages.get(Masteries.class, "rank", r, MILESTONES[r - 1]);
			s.append("\n\n").append(rank >= r ? "_" + head + "_" : head).append(" ").append(bonus(f, r));
		}
		return s.toString();
	}
}
