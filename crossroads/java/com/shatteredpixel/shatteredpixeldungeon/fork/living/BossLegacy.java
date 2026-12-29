package com.shatteredpixel.shatteredpixeldungeon.fork.living;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.elements.Ice;
import com.shatteredpixel.shatteredpixeldungeon.fork.hero.DayNight;
import com.shatteredpixel.shatteredpixeldungeon.fork.oaths.Oaths;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs.RegionBoss;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

/**
 * A dead boss changes the world: the player picks one of two changes for the next region.
 * Winter (water freezes, fire creatures are weaker, hunger comes faster), rivers of blood (water heals
 * a little, the undead too) or a dead sun (always night).
 */
public class BossLegacy {

	public enum Change { WINTER, BLOOD, DEAD_SUN }

	private static final int ICE_CELLS = 40, ICE_TURNS = 3000;

	private static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.BOSS_LEGACY);
	}

	private static String key( int region ){
		return "legacy_" + region;
	}

	//the change of the region the hero is in, or null
	public static Change now(){
		if (!on() || Dungeon.hero == null || Dungeon.branch == 1 || Dungeon.branch == 3) return null;
		int v = Living.get(key(Living.region()));
		return v <= 0 || v > Change.values().length ? null : Change.values()[v - 1];
	}

	public static boolean is( Change c ){
		return now() == c;
	}

	public static String name( Change c ){
		return Messages.get(BossLegacy.class, c.name().toLowerCase());
	}

	public static String desc( Change c ){
		return Messages.get(BossLegacy.class, c.name().toLowerCase() + "_desc");
	}

	//---- the choice ----

	private static final String OWED = "legacy_owed"; //the region it is for, plus one
	private static Object offeredOn = null; //the floor whose window is open, so it only opens once

	//the window closed without an answer: ask again on the next turn
	public static void windowLost(){
		offeredOn = null;
	}

	public static void bossKilled( Mob mob ){
		if (!on()) return;
		boolean boss = mob instanceof RegionBoss || Dungeon.branch == 0 && Oaths.isRegionBoss(mob);
		int next = Living.region() + 1;
		if (!boss || next > Living.lastRegion() || Living.get(key(next)) > 0) return;
		Living.set(OWED, next + 1);
	}

	//two of the three, the same every time it is asked
	public static Change[] offered( int region ){
		Living.pushSeed(500 + region);
		int out = Random.Int(3);
		Random.popGenerator();
		//without day and night there is no sun to lose
		if (!DayNight.active()) out = Change.DEAD_SUN.ordinal();
		Change[] all = Change.values();
		return new Change[]{ all[out == 0 ? 1 : 0], all[out == 2 ? 1 : 2] };
	}

	public static void choose( int region, Change c ){
		Living.set(key(region), c.ordinal() + 1);
		Living.set(OWED, 0);
		GLog.p(Messages.get(BossLegacy.class, "chosen", name(c)));
	}

	static void offerNow(){
		if (Living.region() < Living.lastRegion()) Living.set(OWED, Living.region() + 2);
		offer();
	}

	private static void offer(){
		final int region = Living.get(OWED) - 1;
		if (region < 0) return;
		final Change[] two = offered(region);
		StringBuilder text = new StringBuilder(Messages.get(BossLegacy.class, "ask"));
		for (Change c : two) text.append("\n\n_").append(name(c)).append(":_ ").append(desc(c));
		GameScene.show(new WndOptions(Messages.get(BossLegacy.class, "title"), text.toString(), name(two[0]), name(two[1])){
			@Override
			protected void onSelect( int index ) {
				choose(region, two[index]);
			}

			@Override
			public void onBackPressed() {
				//one of them must be chosen
			}
		});
	}

	//---- effects ----

	public static void tick( Hero hero ){
		if (!on()) return;
		if (Living.get(OWED) > 0 && offeredOn != Dungeon.level && !Oaths.offering() && GameScene.interfaceBlockingHero() == false){
			offeredOn = Dungeon.level;
			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					offer();
				}
			});
		}
		if (is(Change.BLOOD) && ((int) com.shatteredpixel.shatteredpixeldungeon.Statistics.duration) % 2 == 0) bleedingRivers(hero);
	}

	private static void bleedingRivers( Hero hero ){
		//a little on each floor, so waiting in a puddle is not a way to heal
		String given = Living.floorKey("blood");
		if (Dungeon.level.water[hero.pos] && !hero.flying && hero.HP < hero.HT && Living.get(given) < hero.HT / 4){
			Living.set(given, Living.get(given) + 1);
			hero.HP++;
			if (hero.sprite != null && Living.get(given) % 4 == 1) hero.sprite.emitter().burst(Speck.factory(Speck.HEALING), 1);
		}
		for (Mob m : Dungeon.level.mobs){
			if (Dungeon.level.water[m.pos] && !m.flying && m.HP < m.HT && m.isAlive()
					&& Char.hasProp(m, Char.Property.UNDEAD)) m.HP++;
		}
	}

	//winter: part of each floor's water is frozen when you first get there
	public static void freeze( Level level ){
		String key = Living.floorKey("winter");
		if (!is(Change.WINTER) || Living.get(key) > 0) return;
		Living.set(key, 1);
		int left = ICE_CELLS, start = Random.Int(level.length());
		for (int i = 0; i < level.length() && left > 0; i++){
			int c = (start + i) % level.length();
			if (level.water[c] && level.insideMap(c)){
				Blob.seed(c, ICE_TURNS, Ice.class, level);
				left--;
			}
		}
	}

	public static float damageMulti( Char attacker ){
		return Char.hasProp(attacker, Char.Property.FIERY) && is(Change.WINTER) ? 0.75f : 1f;
	}

	public static boolean darkSun(){
		return is(Change.DEAD_SUN);
	}

	public static void announce(){
		Change c = now();
		if (c != null && Living.floorInRegion() == 1) GLog.w(Messages.get(BossLegacy.class, c.name().toLowerCase() + "_here"));
	}
}
