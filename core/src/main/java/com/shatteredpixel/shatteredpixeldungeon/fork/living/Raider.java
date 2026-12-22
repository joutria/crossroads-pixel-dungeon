package com.shatteredpixel.shatteredpixeldungeon.fork.living;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Thief;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

/**
 * A thief who comes for the shop's goods, not for yours, unless you hit them first. If they fall, what
 * they took goes back on sale.
 */
public class Raider extends Thief {

	private int from = -1;
	private boolean provoked = false;
	private int carrying = 0;

	{
		loot = null;
		lootChance = 0;
		FLEEING = new Running();
	}

	//out of sight with the goods: gone for good, unlike SPD's thief
	private boolean gone = false;

	private class Running extends Mob.Fleeing {
		@Override
		protected void escaped() {
			if (item != null && !Dungeon.level.heroFOV[pos]) gone = true;
			else state = WANDERING;
		}
	}

	public void setup(){
		int d = Dungeon.scalingDepth();
		HP = HT = 12 + 3 * d;
		defenseSkill = 6 + d;
		EXP = 2 + d / 3;
		maxLvl = d + 7;
	}

	@Override
	public int attackSkill( com.shatteredpixel.shatteredpixeldungeon.actors.Char target ) {
		return 8 + Dungeon.scalingDepth();
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(1, 5 + Dungeon.scalingDepth());
	}

	@Override
	protected boolean steal( com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero hero ) {
		return false;
	}

	@Override
	public void damage( int dmg, Object src ) {
		super.damage(dmg, src);
		provoked = true;
	}

	private Heap goods(){
		Heap best = null;
		for (Heap h : Dungeon.level.heaps.valueList()){
			if (h.type != Heap.Type.FOR_SALE || h.isEmpty()) continue;
			if (best == null || Dungeon.level.distance(pos, h.pos) < Dungeon.level.distance(pos, best.pos)) best = h;
		}
		return best;
	}

	@Override
	protected boolean act() {
		if (item != null){
			//after a while they are gone with it
			if (gone || ++carrying > 25 && !Dungeon.level.heroFOV[pos]) return escape();
			if (paralysed <= 0 && state != SLEEPING) state = FLEEING;
		} else if (!provoked && paralysed <= 0 && !rooted && fieldOfView != null){
			Heap h = goods();
			if (h != null){
				if (Dungeon.level.distance(pos, h.pos) <= 1){
					from = h.pos;
					item = h.pickUp();
					carrying = 1;
					state = FLEEING;
					Sample.INSTANCE.play(Assets.Sounds.EVOKE);
					if (Dungeon.level.heroFOV[pos]) GLog.w(Messages.get(this, "took", item.name()));
					spend(TICK);
					return true;
				}
				int step = Dungeon.findStep(this, h.pos, Dungeon.level.passable, fieldOfView, true);
				if (step != -1 && Actor.findChar(step) == null){
					int old = pos;
					move(step);
					spend(1 / speed());
					return moveSprite(old, pos);
				}
			}
		}
		return super.act();
	}

	private boolean escape(){
		FloorEvents.stolen();
		if (Dungeon.hero != null) GLog.n(Messages.get(this, "escaped"));
		item = null;
		EXP = 0;
		destroy();
		if (sprite != null) sprite.killAndErase();
		spend(TICK);
		return true;
	}

	@Override
	public void rollToDropLoot() {
		if (item != null && from >= 0){
			Item back = item;
			item = null;
			Heap there = Dungeon.level.heaps.get(from);
			if (there == null && Actor.findChar(from) == null){
				Dungeon.level.drop(back, from).type = Heap.Type.FOR_SALE;
				GLog.i(Messages.get(this, "returned", back.name()));
			} else {
				item = back; //no room at the shop: it stays where the thief fell
			}
		}
		super.rollToDropLoot();
	}

	@Override
	public void storeInBundle( Bundle b ) {
		super.storeInBundle(b);
		b.put("from", from);
		b.put("provoked", provoked);
		b.put("carrying", carrying);
		b.put("defense", defenseSkill);
		b.put("exp", EXP);
		b.put("max_lvl", maxLvl);
	}

	@Override
	public void restoreFromBundle( Bundle b ) {
		super.restoreFromBundle(b);
		from = b.getInt("from");
		provoked = b.getBoolean("provoked");
		carrying = b.getInt("carrying");
		defenseSkill = b.getInt("defense");
		EXP = b.getInt("exp");
		maxLvl = b.getInt("max_lvl");
	}
}
