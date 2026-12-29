package com.shatteredpixel.shatteredpixeldungeon.fork.quests;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.watabou.utils.FileUtils;
import com.watabou.utils.Reflection;
import java.io.IOException;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.relics.Relic;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;

/**
 * The echo of the hero who died in your last run, standing on the floor where their
 * remains lie. A champion guards the spot; avenge them for relics and a blessing.
 * Ignore it and the remains are still there, as in normal SPD.
 */
public class FallenEcho extends QuestNPC {

	{
		spriteClass = NpcSprites.Echo.class;
		flying = true;
	}

	private boolean marked = false;

	@Override
	protected void talk() {
		if (marked) QuestMark.checkLost("echo");
		int q = ForkQuests.get("echo");
		if (q <= 1){
			if (!marked){
				Class<? extends Mob> killer = killer();
				if (QuestMark.markTarget("echo", pos, true, killer) == null){
					say("calm");
					return;
				}
				marked = true;
				ForkQuests.set("echo", 1);
				ForkQuests.log("echo", Dungeon.depth);
			}
			Mob target = QuestMark.target("echo");
			Class<? extends Mob> killer = killer();
			if (target != null && killer != null && target.getClass() == killer) say("avenge_killer", target.name());
			else say("avenge");
		} else if (q == 2){
			ForkQuests.set("echo", 3);
			ForkQuests.finish("echo");
			give(new Relic().quantity(2));
			Buff.prolong(Dungeon.hero, Bless.class, 100f);
			yell(Messages.get(FallenEcho.class, "farewell"));
			leave();
		}
	}

	//---- what killed your last hero, in a small file of its own ----

	public static final String FILE = "fork_last_death.dat"; //also in the local backup (ForkBackup)

	//Hero.reallyDie
	public static void heroDied( Object cause ){
		Bundle b = new Bundle();
		if (cause instanceof Mob && ((Mob) cause).EXP > 0 && !Char.hasProp((Mob) cause, Char.Property.BOSS)
				&& !Char.hasProp((Mob) cause, Char.Property.MINIBOSS) && !Char.hasProp((Mob) cause, Char.Property.IMMOVABLE)
				&& !cause.getClass().isAnonymousClass()){
			b.put("killer", cause.getClass().getName());
		}
		try {
			FileUtils.bundleToFile(FILE, b);
		} catch (IOException e){
			//the echo will mark any enemy, as before
		}
	}

	@SuppressWarnings("unchecked")
	private static Class<? extends Mob> killer(){
		try {
			if (!FileUtils.fileExists(FILE)) return null;
			Bundle b = FileUtils.bundleFromFile(FILE);
			if (!b.contains("killer")) return null;
			Class<?> c = Reflection.forName(b.getString("killer"));
			return c != null && Mob.class.isAssignableFrom(c) ? (Class<? extends Mob>) c : null;
		} catch (Exception e){
			return null;
		}
	}

	//called after a floor is built: if your last hero's remains are here, the echo waits by them
	public static void placeIfBones( Level level ){
		for (Heap h : level.heaps.valueList()){
			if (h.type == Heap.Type.REMAINS){
				int cell = freeNeighbour(level, h.pos);
				if (cell < 0) return;
				FallenEcho e = new FallenEcho();
				e.pos = cell;
				level.mobs.add(e);
				return;
			}
		}
	}

	private static final String MARKED = "marked";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(MARKED, marked);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		marked = bundle.getBoolean(MARKED);
	}
}
