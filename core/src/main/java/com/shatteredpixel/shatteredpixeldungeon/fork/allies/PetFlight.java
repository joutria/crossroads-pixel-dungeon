package com.shatteredpixel.shatteredpixeldungeon.fork.allies;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.Pet;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Placement;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;

/**
 * Seasoned pets don't die: from ally level {@link #FLEE_LEVEL} a killing blow makes them run away
 * hurt instead, and they find you again on the next floor you reach (up or down), at half health.
 * Pets that already reached that level in a saved game get this too.
 *
 * Hooks: Pet.die (tryFlee), ForkHooks.levelSwitched (comeBack), ForkQuests store/restore/reset.
 */
public class PetFlight {

	public static final int FLEE_LEVEL = 5;

	private static final ArrayList<Pet> fled = new ArrayList<>();
	private static int fledDepth = -1, fledBranch = 0;

	public static boolean canFlee( Pet p ){
		if (!AllyProgress.on() || Dungeon.hero == null || !Dungeon.hero.isAlive()) return false;
		AllyProgress.AllyData d = p.buff(AllyProgress.AllyData.class);
		return d != null && d.lvl >= FLEE_LEVEL;
	}

	//Pet.die: true if the pet ran away instead of dying
	public static boolean tryFlee( Pet p, Object cause ){
		if (!canFlee(p) || Dungeon.level == null) return false;

		//shake off what was hurting it
		for (Buff b : p.buffs().toArray(new Buff[0])){
			if (b.type == Buff.buffType.NEGATIVE) b.detach();
		}
		p.HP = Math.max(1, p.HT / 2);
		//it runs with its gear on, but what it was carrying is yours
		AllySenses.handBack(p, AllyProgress.data(p).unload());

		if (p.sprite != null){
			if (p.sprite.parent != null) CellEmitter.get(p.pos).burst(Speck.factory(Speck.WOOL), 6);
			p.sprite.killAndErase();
		}
		//keep a saved copy: taking a char out of the actor list strips its buffs (levels, gear, pack)
		Bundle snap = new Bundle();
		snap.put("pet", p);
		Pet copy = (Pet) snap.get("pet");

		Dungeon.level.mobs.remove(p);
		Actor.remove(p);
		p.HP = 0; //the one left behind is gone for everyone still aiming at it
		GLog.w(Messages.get(PetFlight.class, "fled", p.name()));

		fled.add(copy);
		fledDepth = Dungeon.depth;
		fledBranch = Dungeon.branch;
		return true;
	}

	//ForkHooks.levelSwitched: fled pets catch up with you once you reach another floor
	public static void comeBack(){
		if (fled.isEmpty() || Dungeon.level == null || Dungeon.hero == null) return;
		if (Dungeon.depth == fledDepth && Dungeon.branch == fledBranch) return;

		for (Pet p : fled.toArray(new Pet[0])){
			int cell = freeCellNear(Dungeon.hero.pos);
			if (cell == -1) continue;
			p.pos = cell;
			p.sprite = null;
			p.state = p.WANDERING;
			AllyOrders.arrived(p);
			Dungeon.level.mobs.add(p);
			Actor.add(p);
			fled.remove(p);
			GLog.p(Messages.get(PetFlight.class, "back", p.name()));
		}
	}

	//somewhere you can walk to: a pet put behind a wall could be lost
	private static int freeCellNear( int pos ){
		int cell = Placement.nearestFree(Dungeon.level, pos);
		return cell == pos ? -1 : cell;
	}

	public static int fledCount(){
		return fled.size();
	}

	public static boolean isFled( Char ch ){
		return fled.contains(ch);
	}

	// ---- save ----

	private static final String NODE = "fork_fled_pets";

	public static void reset(){
		fled.clear();
		fledDepth = -1;
		fledBranch = 0;
	}

	public static void store( Bundle quests ){
		Bundle b = new Bundle();
		b.put("pets", fled);
		b.put("depth", fledDepth);
		b.put("branch", fledBranch);
		quests.put(NODE, b);
	}

	public static void restore( Bundle quests ){
		reset();
		if (quests == null || !quests.contains(NODE)) return;
		Bundle b = quests.getBundle(NODE);
		for (Bundlable o : b.getCollection("pets")){
			if (o instanceof Pet) fled.add((Pet) o);
		}
		fledDepth = b.getInt("depth");
		fledBranch = b.getInt("branch");
	}
}
