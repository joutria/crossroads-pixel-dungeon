package com.shatteredpixel.shatteredpixeldungeon.fork.living;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Bat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Crab;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Snake;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.GuardDog;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs.RockSnail;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs.SpiderServant;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs.YogsTeeth;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs.Zombie;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

/**
 * Things that happen on a floor, at most one per region:
 * - migration: a herd crosses the floor and leaves; it only fights if you hurt it;
 * - plague: a nest keeps breeding until you destroy it, never more than a few at a time;
 * - raid: thieves come for the shop; stop them all and the shop is cheaper.
 */
public class FloorEvents {

	public enum Event { NONE, MIGRATION, PLAGUE, RAID }

	public static final int HERD = 6, HERD_STAYS = 350, RAIDERS = 3;

	//who migrates and who breeds in each region, by Living.region(); null where nothing fits
	private static final Class<?>[] HERDS = {
			Crab.class, SpiderServant.class, GuardDog.class, RockSnail.class, Bat.class,
			null, null, null, null, null };
	private static final Class<?>[] PESTS = {
			Rat.class, SpiderServant.class, Snake.class, RockSnail.class, Bat.class,
			null, Bat.class, Zombie.class, null, YogsTeeth.class };

	static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.FLOOR_EVENTS);
	}

	//what this region has in store, and on which of its floors
	private static int[] plan(){
		int r = Living.region();
		Living.pushSeed(300 + r);
		float chance = Random.Float();
		int floor = Random.IntRange(2, 4);
		int roll = Random.Int(3);
		Random.popGenerator();
		if (chance > 0.7f || r < 0 || r >= HERDS.length) return new int[]{0, 0};
		//the first region has no shop, and some regions have no beasts for the others
		if (roll == 2 && r > 0 || HERDS[r] == null && PESTS[r] == null) return new int[]{Event.RAID.ordinal(), 1};
		if (HERDS[r] != null && (roll == 0 || PESTS[r] == null)) return new int[]{Event.MIGRATION.ordinal(), floor};
		return new int[]{Event.PLAGUE.ordinal(), floor};
	}

	public static Event here(){
		if (!on() || !Living.mainFloor(Dungeon.level)) return Event.NONE;
		int[] p = plan();
		return p[1] == Living.floorInRegion() ? Event.values()[p[0]] : Event.NONE;
	}

	private static String key(){
		return "event_" + Living.region();
	}

	public static void place( Level level ){
		if (!on() || Living.get(key()) > 0) return;
		int[] p = plan();
		if (p[1] != Living.floorInRegion()) return;
		Event e = Event.values()[p[0]];
		if (e == Event.MIGRATION && placeHerd(level) || e == Event.PLAGUE && placeNest(level)
				|| e == Event.RAID && shopkeeper(level) != null){
			Living.set(key(), 1);
		}
	}

	private static Mob create( Class<?> cls ){
		return (Mob) Reflection.newInstance(cls);
	}

	public static boolean placeHerd( Level level ){
		int r = Math.min(Living.region(), HERDS.length - 1);
		Class<?> cls = HERDS[r] == null ? Crab.class : HERDS[r];
		int at = QuestNPC.freeCell(level, level.entrance(), 8);
		if (at < 0) return false;
		int made = 0;
		PathFinder.buildDistanceMap(at, level.passable, 3);
		int[] near = PathFinder.distance.clone();
		for (int c = 0; c < near.length && made < HERD; c++){
			if (near[c] == Integer.MAX_VALUE || level.findMob(c) != null || level.avoid[c]
					|| level.solid[c] || QuestNPC.onTransition(level, c)) continue;
			Mob m = create(cls);
			m.pos = c;
			m.state = m.WANDERING;
			level.mobs.add(m);
			Buff.affect(m, Herd.class);
			made++;
		}
		return made > 0;
	}

	public static boolean placeNest( Level level ){
		int cell = QuestNPC.freeCell(level, level.entrance(), 8);
		if (cell < 0) return false;
		PlagueNest nest = new PlagueNest();
		nest.setup(pest());
		nest.pos = cell;
		level.mobs.add(nest);
		return true;
	}

	static Class<?> pest(){
		int r = Math.min(Living.region(), PESTS.length - 1);
		return PESTS[r] == null ? Rat.class : PESTS[r];
	}

	static Shopkeeper shopkeeper( Level level ){
		for (Mob m : level.mobs) if (m instanceof Shopkeeper) return (Shopkeeper) m;
		return null;
	}

	//first visit
	public static void announce(){
		Event e = here();
		if (Living.get(key()) != 1 || e == Event.NONE) return;
		GLog.w(Messages.get(FloorEvents.class, e.name().toLowerCase()));
	}

	//---- the raid ----

	//0 not yet, 1 going on, 2 over; kept by region
	private static String raidKey(){
		return "raid_" + Living.region();
	}

	public static void tick( Hero hero ){
		if (!on()) return;
		int state = Living.get(raidKey());
		if (state == 1) checkRaid();
		else if (state == 0 && Living.get(key()) == 1 && here() == Event.RAID){
			Shopkeeper keeper = shopkeeper(Dungeon.level);
			if (keeper != null && Dungeon.level.heroFOV[keeper.pos] && Dungeon.level.distance(hero.pos, keeper.pos) <= 8){
				startRaid(keeper);
			}
		}
	}

	public static boolean startRaid( Shopkeeper keeper ){
		int made = 0;
		PathFinder.buildDistanceMap(keeper.pos, Dungeon.level.passable, 25);
		int[] dist = PathFinder.distance.clone();
		for (int tries = 0; tries < 200 && made < RAIDERS; tries++){
			int c = Random.Int(Dungeon.level.length());
			if (dist[c] == Integer.MAX_VALUE || dist[c] < 9 || Dungeon.level.heroFOV[c]
					|| Actor.findChar(c) != null || Dungeon.level.avoid[c]) continue;
			Raider raider = new Raider();
			raider.setup();
			raider.pos = c;
			raider.state = raider.WANDERING;
			GameScene.add(raider);
			made++;
		}
		if (made == 0) return false; //they'll try again on a later turn
		Living.set(raidKey(), 1);
		Living.set(raidKey() + "_lost", 0);
		Sample.INSTANCE.play(Assets.Sounds.ALERT);
		GLog.w(Messages.get(FloorEvents.class, "raid_start"));
		Dungeon.hero.interrupt();
		return true;
	}

	private static void checkRaid(){
		if (here() != Event.RAID && !anyRaider()) return;
		if (anyRaider()) return;
		Living.set(raidKey(), 2);
		if (Living.get(raidKey() + "_lost") > 0) GLog.w(Messages.get(FloorEvents.class, "raid_lost"));
		else GLog.p(Messages.get(FloorEvents.class, "raid_won"));
	}

	private static boolean anyRaider(){
		for (Mob m : Dungeon.level.mobs) if (m instanceof Raider && m.isAlive()) return true;
		return false;
	}

	static void stolen(){
		Living.set(raidKey() + "_lost", Living.get(raidKey() + "_lost") + 1);
	}

	//ShopRescue.price
	public static boolean shopSaved(){
		return on() && Living.get(raidKey()) == 2 && Living.get(raidKey() + "_lost") == 0;
	}

	/** Walks with the rest of the herd, then leaves the floor. */
	public static class Herd extends Peaceful {

		private int stay = HERD_STAYS;

		@Override
		public boolean act() {
			super.act();
			Mob self = (Mob) target;
			if (self.state == self.SLEEPING) self.state = self.WANDERING;
			//everybody follows the one with the lowest id
			Mob leader = self;
			for (Mob m : Dungeon.level.mobs) if (m.buff(Herd.class) != null && m.id() < leader.id()) leader = m;
			stay--;
			int exit = Dungeon.level.exit();
			if (stay <= 0 && exit >= 0){
				self.forkTarget(exit);
				if (Dungeon.level.distance(self.pos, exit) <= 2 || stay < -200 && !Dungeon.level.heroFOV[self.pos]){
					self.EXP = 0;
					self.destroy();
					if (self.sprite != null) self.sprite.killAndErase();
				}
			} else if (leader != self && Dungeon.level.distance(self.pos, leader.pos) > 2){
				self.forkTarget(leader.pos);
			}
			return true;
		}

		@Override
		public void provoke() {
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
				Herd h = m.buff(Herd.class);
				if (h != null) h.turnHostile();
			}
			GLog.w(Messages.get(FloorEvents.class, "herd_angry"));
		}

		@Override
		protected void talk( Mob self, final Hero hero ) {
			GameScene.show(new WndOptions(self.sprite(), Messages.titleCase(self.name()),
					Messages.get(FloorEvents.class, "herd_ask"),
					Messages.get(FloorEvents.class, "herd_attack"), Messages.get(FloorEvents.class, "herd_leave")){
				@Override
				protected void onSelect( int index ) {
					if (index == 0) provoke();
				}
			});
		}

		@Override
		public void storeInBundle( Bundle b ) {
			super.storeInBundle(b);
			b.put("stay", stay);
		}

		@Override
		public void restoreFromBundle( Bundle b ) {
			super.restoreFromBundle(b);
			stay = b.getInt("stay");
		}
	}

	/** Born from a nest: worth nothing, so a nest is never something to farm. */
	public static class Brood extends Buff {
		@Override
		public boolean attachTo( Char target ) {
			if (!super.attachTo(target)) return false;
			((Mob) target).EXP = 0;
			((Mob) target).maxLvl = -5;
			return true;
		}

		@Override
		public boolean act() {
			spend(TICK);
			return true;
		}
	}
}
