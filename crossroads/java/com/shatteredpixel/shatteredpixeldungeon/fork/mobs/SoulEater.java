package com.shatteredpixel.shatteredpixeldungeon.fork.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Amulet;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.Key;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

/**
 * Soul eater (demon halls): a hungry dark mass. It swallows items lying on the floor and
 * the souls of creatures that die near it, and grows stronger and bigger each time
 * (up to 5 times). Holy blessed weapons hurt it more.
 * Sprite: Darkest Pixel Dungeon's rotten (GPL-3.0, by egoal).
 */
public class SoulEater extends Mob {

	public static final int MAX_GROWTH = 5;

	{
		spriteClass = Sprite.class;
		HP = HT = 70;
		defenseSkill = 22;
		EXP = 15;
		maxLvl = 28;
		properties.add(Property.DEMONIC);
	}

	private int growth = 0;

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(10 + 2*growth, 20 + 3*growth);
	}

	@Override
	public int attackSkill( Char target ) {
		return 32 + growth;
	}

	@Override
	protected boolean act() {
		//eats what lies at its feet, and walks to nearby items when it isn't chasing anyone
		Heap heap = Dungeon.level.heaps.get(pos);
		if (edible(heap) && growth < MAX_GROWTH){
			heap.destroy();
			grow();
			spend(TICK);
			return true;
		}
		if (state == WANDERING && growth < MAX_GROWTH){
			for (Heap h : Dungeon.level.heaps.valueList()){
				if (edible(h) && Dungeon.level.distance(h.pos, pos) <= 5){
					target = h.pos;
					break;
				}
			}
		}
		return super.act();
	}

	//plain loot only. It used to eat anything lying on the floor: keys, quest pieces like the Veil's shards of light,
	//things a personal mission asks for
	private static boolean edible( Heap h ){
		if (h == null || h.type != Heap.Type.HEAP || h.isEmpty()) return false;
		for (Item i : h.items){
			if (i.unique || i instanceof Key || i instanceof Amulet
					|| i.getClass().getName().contains(".items.quest.")) return false;
		}
		return true;
	}

	public void grow(){
		if (growth >= MAX_GROWTH) return;
		growth++;
		int bonus = 12;
		HT += bonus;
		HP = Math.min(HT, HP + bonus * 2);
		if (sprite != null){
			sprite.scale.set(1f + 0.08f * growth);
			if (sprite.visible){
				sprite.emitter().burst(Speck.factory(Speck.HEALING), 3);
				sprite.showStatus(CharSprite.WARNING, Messages.get(this, "grows"));
			}
		}
	}

	//ForkHooks.mobDied: souls of creatures dying near a soul eater feed it
	public static void soulReleased( Mob dead ){
		if (Dungeon.level == null) return;
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if (m instanceof SoulEater && m != dead && m.isAlive() && Dungeon.level.distance(m.pos, dead.pos) <= 4){
				((SoulEater) m).grow();
				return;
			}
		}
	}

	@Override
	public CharSprite sprite() {
		CharSprite s = super.sprite();
		s.scale.set(1f + 0.08f * growth);
		return s;
	}

	@Override
	public String description() {
		String d = super.description();
		if (growth > 0) d += "\n\n" + Messages.get(this, "grown", growth, MAX_GROWTH);
		return d;
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put("growth", growth);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		growth = bundle.getInt("growth");
	}

	public static class Sprite extends ForkMobSprite {
		public Sprite(){
			super();
			setup("custom/dpd_rotten.png", 16, 16, f(0, 1, 2, 3), 8, f(0, 1, 2, 3), f(4, 5, 6, 7), f(8, 9, 10, 11));
		}

		@Override
		public int blood() {
			return 0xFF2B2B4A;
		}
	}
}
