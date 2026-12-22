package com.shatteredpixel.shatteredpixeldungeon.fork.living;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs.DeathKnight;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs.DreadKnight;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs.FrostKobold;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs.SkeletonWarrior;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.*;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Once per region an enemy has picked up a weapon, armor or wand from the floor and uses it against
 * you. It is one of the items the floor already had, so there is no extra loot: beat it to get it back.
 */
public class LootBearer extends Buff {

	//anything with hands
	private static final Class<?>[] HANDS = {
			Gnoll.class, Thief.class, Skeleton.class, Guard.class, Necromancer.class, Brute.class, Shaman.class,
			Monk.class, Warlock.class, Ghoul.class, Succubus.class,
			SkeletonWarrior.class, DeathKnight.class, DreadKnight.class, FrostKobold.class
	};

	private static final int WAND_EVERY = 5;

	private Item item;
	private int recharge = 0;

	{
		type = buffType.POSITIVE;
		revivePersists = true;
	}

	private static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.LOOT_BEARERS);
	}

	public static boolean canBear( Mob m ){
		if (m.alignment != Char.Alignment.ENEMY || m instanceof Raider || Char.hasProp(m, Char.Property.BOSS)
				|| Char.hasProp(m, Char.Property.MINIBOSS) || m.buff(LootBearer.class) != null) return false;
		for (Class<?> c : HANDS) if (c.isInstance(m)) return true;
		return false;
	}

	private static boolean usable( Item i ){
		return (i instanceof MeleeWeapon && !(i instanceof MagesStaff) || i instanceof Armor || i instanceof Wand) && !i.unique;
	}

	public static void place( Level level ){
		String key = "bearer_" + Living.region();
		if (!on() || Living.get(key) > 0 || Dungeon.depth < 2) return;
		ArrayList<Mob> hands = new ArrayList<>();
		for (Mob m : level.mobs) if (canBear(m)) hands.add(m);
		if (hands.isEmpty()) return;
		for (Heap h : level.heaps.valueList()){
			if (h.type != Heap.Type.HEAP && h.type != Heap.Type.CHEST || h.size() != 1 || !usable(h.peek())) continue;
			Item i = h.peek();
			level.heaps.remove(h.pos);
			give(Random.element(hands), i);
			Living.set(key, 1);
			return;
		}
	}

	public static void give( Mob m, Item i ){
		LootBearer b = Buff.affect(m, LootBearer.class);
		b.item = i;
	}

	public static Item carriedBy( Char ch ){
		LootBearer b = ch.buff(LootBearer.class);
		return b == null ? null : b.item;
	}

	//Mob.die
	public static void died( Mob m ){
		LootBearer b = m.buff(LootBearer.class);
		if (b == null || b.item == null) return;
		Item i = b.item;
		b.item = null;
		Heap h = Dungeon.level.drop(i, m.pos);
		if (h.sprite != null) h.sprite.drop();
	}

	//Char.attack, before the defender's armor: a weapon hits as hard as it would in your hand
	public static float damage( Char attacker, float dmg ){
		if (attacker == Dungeon.hero) return dmg;
		Item i = carriedBy(attacker);
		return i instanceof MeleeWeapon ? Math.max(dmg, ((MeleeWeapon) i).damageRoll(attacker)) : dmg;
	}

	//Char.damage: armor protects from physical blows
	public static int armor( Char ch, int dmg, Object src ){
		if (ch == Dungeon.hero || !(src instanceof Char)) return dmg;
		Item i = carriedBy(ch);
		if (!(i instanceof Armor)) return dmg;
		Armor a = (Armor) i;
		return Math.max(0, dmg - Random.NormalIntRange(a.DRMin(), a.DRMax()));
	}

	//Mob.act: a wand is zapped every few turns. True if it used up the turn
	public static boolean tryZap( Mob mob ){
		LootBearer b = mob.buff(LootBearer.class);
		if (b == null || !(b.item instanceof Wand)) return false;
		if (b.recharge > 0){
			b.recharge--;
			return false;
		}
		Char enemy = mob.forkEnemy();
		if (mob.state != mob.HUNTING || enemy == null || !enemy.isAlive() || enemy.invisible > 0 || mob.fieldOfView == null
				|| !mob.fieldOfView[enemy.pos] || mob.paralysed > 0 || Dungeon.level.distance(mob.pos, enemy.pos) > 7
				|| new Ballistica(mob.pos, enemy.pos, Ballistica.MAGIC_BOLT).collisionPos != enemy.pos) return false;
		b.recharge = WAND_EVERY;
		boolean fire = b.item instanceof WandOfFireblast, frost = b.item instanceof WandOfFrost;
		if (mob.sprite != null && mob.sprite.parent != null && (mob.sprite.visible || enemy.sprite != null && enemy.sprite.visible)){
			MagicMissile.boltFromChar(mob.sprite.parent, fire ? MagicMissile.FIRE : frost ? MagicMissile.FROST
					: b.item instanceof WandOfLightning ? MagicMissile.SHAMAN_BLUE : MagicMissile.MAGIC_MISSILE, mob.sprite, enemy.pos, null);
		}
		if (Char.hit(mob, enemy, true)){
			int max = 6 + Dungeon.scalingDepth() + 2 * Math.max(0, b.item.level());
			enemy.damage(Random.NormalIntRange(2 + Dungeon.scalingDepth() / 3, max), b.item);
			if (enemy.isAlive()){
				if (fire) Buff.affect(enemy, Burning.class).reignite(enemy, 4f);
				if (frost) Buff.prolong(enemy, Chill.class, 4f);
			} else if (enemy == Dungeon.hero){
				Dungeon.fail(mob);
				GLog.n(Messages.get(LootBearer.class, "kill", mob.name()));
			}
		} else if (enemy.sprite != null){
			enemy.sprite.showStatus(com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite.NEUTRAL, enemy.defenseVerb());
		}
		return true;
	}

	//ForkMobInfo
	public static String note( Mob m ){
		Item i = carriedBy(m);
		if (i == null) return null;
		return Messages.get(LootBearer.class, i instanceof Wand ? "note_wand" : i instanceof Armor ? "note_armor" : "note_weapon", i.name());
	}

	@Override
	public boolean act() {
		spend(TICK);
		return true;
	}

	@Override
	public int icon() {
		return BuffIndicator.WEAPON;
	}

	@Override
	public void tintIcon( Image icon ) {
		icon.hardlight(1f, 0.85f, 0.3f);
	}

	@Override
	public String desc() {
		return item == null ? "" : Messages.get(this, "desc", item.name());
	}

	@Override
	public void storeInBundle( Bundle b ) {
		super.storeInBundle(b);
		b.put("item", item);
		b.put("recharge", recharge);
	}

	@Override
	public void restoreFromBundle( Bundle b ) {
		super.restoreFromBundle(b);
		item = (Item) b.get("item");
		recharge = b.getInt("recharge");
	}
}
