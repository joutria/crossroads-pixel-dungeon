package com.shatteredpixel.shatteredpixeldungeon.fork.living;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.elements.Ice;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

/**
 * Short spells of weather that change the floor's rules, with a warning some turns before:
 * humid air (fires die sooner, lightning reaches further), dry heat (fires last longer, ice melts)
 * and fog (you see less and are seen less).
 *
 * It all comes from the run's seed and the turn counter, so there is nothing to save, and it works
 * on the fires and ice that are already there instead of drawing anything on the map.
 */
public class FloorWeather {

	public enum Weather { NONE, HUMID, DRY, FOG }

	//one chance of weather every CYCLE turns, in the middle of it
	public static final int CYCLE = 500, START = 200, LENGTH = 120, WARN = 12;

	private static int time(){
		return (int) Statistics.duration;
	}

	public static Weather scheduled( int slot ){
		Random.pushGenerator(Dungeon.seedCurDepth() + 6113L * slot);
		int roll = Random.Int(5);
		Random.popGenerator();
		switch (roll){
			case 0: return Weather.HUMID;
			case 1: return Weather.DRY;
			case 2: return Weather.FOG;
			default: return Weather.NONE;
		}
	}

	private static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.FLOOR_WEATHER) && Living.mainFloor(Dungeon.level);
	}

	//weather from a bottle, on one floor at a time and stronger than the schedule; kept with the quests of the save
	private static final String KIND = "weather_kind", UNTIL = "weather_until", WHERE = "weather_where";

	private static int here(){
		return Dungeon.depth * 100 + Dungeon.branch;
	}

	private static boolean bottled(){
		return ForkQuests.get(UNTIL) > time() && ForkQuests.get(WHERE) == here() && on();
	}

	//false where there is no weather
	public static boolean brew( Weather w ){
		if (!on() || w == Weather.NONE) return false;
		boolean change = now() != Weather.NONE;
		ForkQuests.set(KIND, w.ordinal());
		ForkQuests.set(UNTIL, time() + LENGTH);
		ForkQuests.set(WHERE, here());
		//tick() only announces it when there was none before
		if (change) GLog.w(txt(w, "_start"));
		return true;
	}

	public static Weather now(){
		if (bottled()) return Weather.values()[ForkQuests.get(KIND)];
		int t = time() % CYCLE;
		if (t < START || t >= START + LENGTH || !on()) return Weather.NONE;
		return scheduled(time() / CYCLE);
	}

	public static int turnsLeft(){
		if (bottled()) return ForkQuests.get(UNTIL) - time();
		return START + LENGTH - time() % CYCLE;
	}

	private static String txt( Weather w, String what ){
		return Messages.get(FloorWeather.class, w.name().toLowerCase() + what);
	}

	//the last spell announced, so it is only said once
	private static long warned = -1;

	public static void tick( Hero hero ){
		int t = time() % CYCLE;
		if (t >= START - WARN && t < START && on()){
			long id = Dungeon.seedCurDepth() + time() / CYCLE;
			Weather next = scheduled(time() / CYCLE);
			if (warned != id && next != Weather.NONE){
				warned = id;
				GLog.w(txt(next, "_soon"));
			}
		}
		Weather w = now();
		Sign sign = hero.buff(Sign.class);
		if (w == Weather.NONE){
			if (sign != null){
				sign.detach();
				GLog.i(Messages.get(FloorWeather.class, "over"));
			}
		} else if (sign == null){
			Buff.affect(hero, Sign.class);
			GLog.w(txt(w, "_start"));
		}
	}

	//DayNight.heroSight
	public static int sight( int sight ){
		return now() == Weather.FOG ? Math.min(sight, Math.max(3, sight - 3)) : sight;
	}

	public static float stealth(){
		return now() == Weather.FOG ? 2f : 0f;
	}

	//Blob.act, after the blob's turn
	public static void afterTick( Blob blob ){
		boolean fire = blob instanceof Fire, shock = blob instanceof Electricity, ice = blob instanceof Ice;
		if (!fire && !shock && !ice || blob.cur == null) return;
		Weather w = now();
		if (w != Weather.HUMID && w != Weather.DRY) return;

		int width = Dungeon.level.width();
		int top = Math.max(1, blob.area.top - 1), bottom = Math.min(Dungeon.level.height() - 2, blob.area.bottom);
		int left = Math.max(1, blob.area.left - 1), right = Math.min(width - 2, blob.area.right);
		int[] before = shock && w == Weather.HUMID ? blob.cur.clone() : blob.cur;
		for (int y = top; y <= bottom; y++){
			for (int x = left; x <= right; x++){
				int cell = x + y * width;
				if (before[cell] <= 0) continue;
				if (w == Weather.HUMID){
					if (fire && Random.Int(3) == 0) blob.clear(cell);
					if (shock && before[cell] > 1) for (int n : PathFinder.NEIGHBOURS4){
						int c = cell + n;
						if (!Dungeon.level.insideMap(c) || Dungeon.level.solid[c] || blob.cur[c] > 0) continue;
						blob.cur[c] = before[cell] - 1;
						blob.volume += blob.cur[c];
						blob.area.union(c % width, c / width);
					}
				} else {
					if (fire && blob.cur[cell] == 1 && !Dungeon.level.water[cell] && Random.Int(5) < 2){
						blob.cur[cell]++;
						blob.volume++;
					}
					if (ice){
						if (blob.cur[cell] <= 25) blob.clear(cell);
						else {
							blob.cur[cell] -= 25;
							blob.volume -= 25;
						}
					}
				}
			}
		}
	}

	/** Shows the weather among the hero's effects. */
	public static class Sign extends Buff {

		{
			type = buffType.NEUTRAL;
			revivePersists = true;
		}

		@Override
		public boolean act() {
			spend(TICK);
			return true;
		}

		@Override
		public int icon() {
			switch (FloorWeather.now()){
				case HUMID: return BuffIndicator.FROST;
				case DRY:   return BuffIndicator.FIRE;
				case FOG:   return BuffIndicator.SHADOWS;
				default:    return BuffIndicator.NONE;
			}
		}

		@Override
		public void tintIcon( Image icon ) {
			if (FloorWeather.now() == Weather.FOG) icon.hardlight(0.8f, 0.8f, 0.9f);
			else if (FloorWeather.now() == Weather.DRY) icon.hardlight(1f, 0.8f, 0.4f);
			else icon.hardlight(0.4f, 0.8f, 1f);
		}

		@Override
		public String name() {
			return FloorWeather.now() == Weather.NONE ? "" : txt(FloorWeather.now(), "");
		}

		@Override
		public String desc() {
			return FloorWeather.now() == Weather.NONE ? "" : txt(FloorWeather.now(), "_desc") + "\n\n"
					+ Messages.get(FloorWeather.class, "left", turnsLeft());
		}
	}
}
