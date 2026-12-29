package com.shatteredpixel.shatteredpixeldungeon.fork.zones;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BloodParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.fork.alchemy.PortableBarrel;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.bombs.GateCharge;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.relics.Relic;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.NpcSprites;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Placement;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkZones.Lock;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkZones.Zone;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.WornKey;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Locale;

/**
 * The locked ways into the alternate paths. Each zone's way in is a gate in the top wall of a room
 * on the region's second floor (SPD's exit gate look) and opens one way (ForkZones.Lock):
 * a key carried by one enemy, burning a barricade, two explosions, a blood price or an offering.
 * The zone's portal blob checks every turn whether the lock gave way, and then adds the way in.
 */
public class ZoneGates {

	public static final int BLASTS_NEEDED = 2;
	public static final int RELICS_NEEDED = 3;

	//puts the zone's locked way in on this floor (and its altar or key bearer); false if no spot fits
	public static boolean place( Level level, Zone zone, boolean live ){
		int[] spot = findSpot(level);
		if (spot == null) return false;
		int wall = spot[0], floor = spot[1];
		ForkQuests.set(zone.id + "_door", Dungeon.depth);
		ForkQuests.set(zone.id + "_depth", Dungeon.depth + 1);
		ForkQuests.set(zone.id + "_lock", wall);

		//every way in is a gate in the top wall of a room, like SPD's own exits from boss floors;
		//once open it is a dark passage down
		switch (zone.lock){
			case KEY:
				Level.set(wall, Terrain.LOCKED_EXIT, level);
				pickKeyBearer(level, wall);
				break;
			case BURN:
				Level.set(wall, Terrain.BARRICADE, level);
				if (!live) supply(level, zone, QuestNPC.freeCell(level, wall, 6));
				break;
			case BLAST:
				Level.set(wall, Terrain.LOCKED_EXIT, level);
				//both bombs are somewhere on the floor
				int b = QuestNPC.freeCell(level, wall, 6);
				if (b >= 0 && !live) level.drop(new Bomb(), b);
				if (!live) supply(level, zone, QuestNPC.freeCell(level, wall, 6));
				break;
			case BLOOD: case OFFERING:
				Level.set(wall, Terrain.LOCKED_EXIT, level);
				Altar altar = addAltar(level, zone, floor);
				if (live) GameScene.add(altar);
				break;
		}
		ForkZones.markEntrance(zone, wall, level);
		if (live){
			GameScene.updateMap(wall);
			GameScene.add(level.blobs.get(zone.portal));
		}
		return true;
	}

	private static Altar addAltar( Level level, Zone zone, int cell ){
		Altar altar = zone.lock == Lock.BLOOD ? new BloodAltar() : new OfferingAltar();
		altar.zoneId = zone.id;
		altar.pos = cell;
		level.mobs.add(altar);
		return altar;
	}

	//what the lock needs, so there is always a way to open it: something to burn the planks with, or the
	//second bomb. Once per run.
	private static boolean supply( Level level, Zone zone, int cell ){
		if (cell < 0 || ForkQuests.get(zone.id + "_supply") > 0) return false;
		Item item;
		if (zone.lock == Lock.BURN) item = new PotionOfLiquidFlame();
		else if (zone.lock == Lock.BLAST) item = new Bomb();
		else return false;
		ForkQuests.set(zone.id + "_supply", 1);
		level.drop(item, cell);
		return true;
	}

	//Placement.onSwitch, when the hero comes to a floor of the normal path. Floors made by older versions
	//can be missing their gate, have it where nobody can get to it, or have lost what opens it.
	public static void repair( Level level ){
		Zone zone = ForkZones.forDepth(Dungeon.depth);
		if (zone == null || !zone.on()) return;
		int door = ForkQuests.get(zone.id + "_door");
		if (door == 0){
			//entered from an older version's crack, or never placed
			if (ForkQuests.get(zone.id + "_depth") > 0 || zone.taken()) return;
			if (place(level, zone, false)) GLog.i(Messages.get(ZoneGates.class, "moved", Messages.get(ForkZones.class, "name_" + zone.id)));
			return;
		}
		int lock = ForkQuests.get(zone.id + "_lock");
		if (door != Dungeon.depth || lock <= 0 || lock >= level.length() || QuestNPC.onTransition(level, lock)) return;

		boolean reachable = false;
		for (int n : PathFinder.NEIGHBOURS4){
			if (level.insideMap(lock + n) && Placement.reachable(level)[lock + n]) reachable = true;
		}
		if (!reachable && findSpot(level) != null){
			Level.set(lock, Terrain.WALL, level);
			Blob mark = level.blobs.get(zone.portal);
			if (mark != null && mark.cur != null) mark.clear(lock);
			for (Mob m : level.mobs.toArray(new Mob[0])){
				if (m instanceof Altar && ((Altar) m).zoneId.equals(zone.id)) level.mobs.remove(m);
				Buff bearer = m.buff(KeyBearer.class);
				if (bearer != null) bearer.detach();
			}
			if (place(level, zone, false)) GLog.i(Messages.get(ZoneGates.class, "moved", Messages.get(ForkZones.class, "name_" + zone.id)));
		}

		if (zone.lock == Lock.BLOOD || zone.lock == Lock.OFFERING){
			boolean altar = ForkQuests.get(zone.id + "_paid") > 0;
			for (Mob m : level.mobs) altar |= m instanceof Altar && ((Altar) m).zoneId.equals(zone.id);
			//the gate may just have moved
			int floor = ForkQuests.get(zone.id + "_lock") + level.width();
			if (!altar && level.insideMap(floor) && level.passable[floor] && level.findMob(floor) == null) addAltar(level, zone, floor);
		}
		resupply(level, zone);
	}

	//the key was lost, or the bombs or the fire were spent elsewhere: what is missing appears in front of the hero
	private static void resupply( Level level, Zone zone ){
		Item item = null;
		if (zone.lock == Lock.KEY){
			if (!keyAround(level)) item = new WornKey(Dungeon.depth);
		} else if (zone.lock == Lock.BLAST || zone.lock == Lock.BURN){
			int needed = zone.lock == Lock.BLAST ? BLASTS_NEEDED - ForkQuests.get(zone.id + "_blasts") : 1;
			int missing = needed - openersAround(level, zone);
			if (missing > 0) item = new GateCharge().quantity(missing);
		}
		if (item == null) return;
		Heap heap = level.drop(item, Placement.inFrontOfHero(level));
		if (heap.sprite != null) heap.sprite.drop();
		GLog.p(Messages.get(ZoneGates.class, "supplied"));
	}

	//how many bombs (or anything that burns planks) the hero carries or can walk to on this floor
	private static int openersAround( Level level, Zone zone ){
		int found = 0;
		for (Item i : Dungeon.hero.belongings) found += openers(i, zone);
		boolean[] reachable = Placement.reachable(level);
		//the hero may be somewhere the stairs don't lead to, like a locked room
		PathFinder.buildDistanceMap(Dungeon.hero.pos, level.passable);
		for (Heap h : level.heaps.valueList()){
			if (h.type == Heap.Type.FOR_SALE || !reachable[h.pos] && PathFinder.distance[h.pos] == Integer.MAX_VALUE) continue;
			for (Item i : h.items) found += openers(i, zone);
		}
		return found;
	}

	private static int openers( Item i, Zone zone ){
		if (i instanceof Bomb.DoubleBomb) return 2;
		if (i instanceof Bomb || i instanceof PortableBarrel) return i.quantity();
		return zone.lock == Lock.BURN && i instanceof PotionOfLiquidFlame ? i.quantity() : 0;
	}

	//Hero.actUnlock, without a key that fits: says how this gate opens, and makes sure it can be.
	//False if the cell is not a zone's gate
	public static boolean tapped( int cell ){
		Zone zone = lockedAt(cell);
		if (zone == null) return false;
		GLog.w(hint(zone));
		resupply(Dungeon.level, zone);
		return true;
	}

	//WndInfoCell: "locked depth exit" says nothing about where it leads. Null if the cell is not a zone's gate
	public static String gateName( int cell ){
		Zone zone = lockedAt(cell);
		return zone == null ? null : Messages.get(ZoneGates.class, "gate", Messages.get(ForkZones.class, "name_" + zone.id));
	}

	public static String hint( Zone zone ){
		return Messages.get(ForkZones.class, "hint_" + zone.lock.name().toLowerCase(Locale.ROOT));
	}

	//is the gate's key still with an enemy, on the floor, or already picked up?
	private static boolean keyAround( Level level ){
		if (Notes.keyCount(new WornKey(Dungeon.depth)) > 0) return true;
		for (Heap h : level.heaps.valueList()){
			for (Item i : h.items) if (i instanceof WornKey) return true;
		}
		for (Mob m : level.mobs){
			KeyBearer b = m.buff(KeyBearer.class);
			if (b == null) continue;
			if (m.alignment != Char.Alignment.ALLY) return true;
			b.detach(); //it fights for you now: no need to kill it for the key
		}
		return false;
	}

	//a wall cell right above a roomy floor cell (walls to its sides and above), away from the stairs,
	//so the gate reads like the exit of a room
	private static int[] findSpot( Level level ){
		int w = level.width();
		//strict first (a room's top wall, roomy floor below), then looser, then on any floor: some floors have no plain one
		for (int pass = 0; pass < 4; pass++){
			for (int tries = 0; tries < 600; tries++){
				int c = QuestNPC.freeCell(level, level.entrance(), pass == 0 ? 6 : 3);
				if (c < 0 || !isFloor(level.map[c], pass == 3)) continue;
				if (pass < 2 && level.distance(c, level.exit()) < 4) continue;
				int open = 0;
				for (int n : PathFinder.NEIGHBOURS8){
					if (level.passable[c + n]) open++;
				}
				if (open < (pass == 0 ? 5 : 3)) continue;
				int wall = c - w;
				if (wall / w < 1) continue;
				if (pass < 2 ? level.map[wall] != Terrain.WALL : !isWall(level, wall)) continue;
				if (pass < 2 && !isWall(level, wall - w)) continue;
				if (pass < 2 && (!isWall(level, wall - 1) || !isWall(level, wall + 1))) continue;
				return new int[]{wall, c};
			}
		}
		return null;
	}

	private static boolean isFloor( int t, boolean any ){
		return t == Terrain.EMPTY || t == Terrain.EMPTY_DECO || any && (t == Terrain.EMPTY_SP || t == Terrain.GRASS || t == Terrain.EMBERS);
	}

	private static boolean isWall( Level level, int cell ){
		int t = level.map[cell];
		return t == Terrain.WALL || t == Terrain.WALL_DECO;
	}

	//the zone whose locked way in is on this cell of the current floor, if any
	public static Zone lockedAt( int cell ){
		if (Dungeon.branch != 0) return null;
		for (Zone z : Zone.values()){
			if (ForkQuests.get(z.id + "_door") == Dungeon.depth && ForkQuests.get(z.id + "_lock") == cell) return z;
		}
		return null;
	}

	//called by the zone's portal blob every turn: has the lock given way?
	public static void check( Level level, Zone zone, int cell ){
		if (Dungeon.branch != 0 || QuestNPC.onTransition(level, cell)) return;
		if (ForkQuests.get(zone.id + "_lock") != cell || ForkQuests.get(zone.id + "_door") != Dungeon.depth) return;
		boolean open;
		switch (zone.lock){
			case KEY:   open = level.map[cell] == Terrain.UNLOCKED_EXIT; break;
			case BURN:  open = level.map[cell] != Terrain.BARRICADE; break;
			case BLAST: open = ForkQuests.get(zone.id + "_blasts") >= BLASTS_NEEDED; break;
			default:    open = ForkQuests.get(zone.id + "_paid") > 0; break;
		}
		if (open) open(level, zone, cell);
	}

	public static void open( Level level, Zone zone, int cell ){
		Level.set(cell, Terrain.UNLOCKED_EXIT, level);
		level.transitions.add(new LevelTransition(level, cell, LevelTransition.Type.BRANCH_EXIT,
				Dungeon.depth + 1, zone.branch, LevelTransition.Type.BRANCH_ENTRANCE));
		if (level == Dungeon.level){
			GameScene.updateMap(cell);
			Dungeon.observe();
			CellEmitter.get(cell).burst(Speck.factory(Speck.LIGHT), 6);
			Sample.INSTANCE.play(com.shatteredpixel.shatteredpixeldungeon.Assets.Sounds.OPEN);
			GLog.p(Messages.get(ZoneGates.class, "opened", Messages.get(ForkZones.class, "name_" + zone.id)));
		}
	}

	//Bomb.explode and explosive barrels: an explosion next to a jammed gate counts towards opening it,
	//and blows up a boarded one
	public static void explosion( int cell ){
		com.shatteredpixel.shatteredpixeldungeon.fork.nods.Nods.explosion(cell);
		if (Dungeon.branch != 0 || Dungeon.level == null) return;
		for (Zone z : Zone.values()){
			if (z.lock != Lock.BLAST && z.lock != Lock.BURN || ForkQuests.get(z.id + "_door") != Dungeon.depth) continue;
			int lock = ForkQuests.get(z.id + "_lock");
			if (QuestNPC.onTransition(Dungeon.level, lock)) continue;
			if (z.lock == Lock.BURN){
				if (Dungeon.level.distance(cell, lock) <= 2 && Dungeon.level.map[lock] == Terrain.BARRICADE){
					Dungeon.level.destroy(lock);
					GameScene.updateMap(lock);
				}
				continue;
			}
			if (Dungeon.level.distance(cell, lock) <= 2){
				int blasts = ForkQuests.get(z.id + "_blasts") + 1;
				ForkQuests.set(z.id + "_blasts", blasts);
				if (Dungeon.level.heroFOV[lock]) CellEmitter.get(lock).burst(Speck.factory(Speck.ROCK), 8);
				if (blasts < BLASTS_NEEDED){
					GLog.i(Messages.get(ZoneGates.class, "cracks", blasts, BLASTS_NEEDED));
				}
			}
		}
	}

	//--- the key bearer ---

	private static void pickKeyBearer( Level level, int near ){
		ArrayList<Mob> candidates = new ArrayList<>();
		for (Mob m : level.mobs){
			if (m.alignment == Char.Alignment.ENEMY && !Char.hasProp(m, Char.Property.BOSS)
					&& !Char.hasProp(m, Char.Property.MINIBOSS) && !Char.hasProp(m, Char.Property.IMMOVABLE)
					&& !(m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic)){
				candidates.add(m);
			}
		}
		Mob bearer;
		if (!candidates.isEmpty()){
			bearer = Random.element(candidates);
		} else {
			bearer = level.createMob();
			int cell = QuestNPC.freeCell(level, level.entrance(), 8);
			if (bearer == null || cell < 0) return;
			bearer.pos = cell;
			level.mobs.add(bearer);
		}
		Buff.affect(bearer, KeyBearer.class);
	}

	//an enemy carrying the key to the grate: it glows gold and drops the key when it dies
	public static class KeyBearer extends Buff {

		{
			type = buffType.NEUTRAL;
			revivePersists = true;
		}

		@Override
		public int icon() {
			return BuffIndicator.MARK;
		}

		@Override
		public void tintIcon( Image icon ) {
			icon.hardlight(1f, 0.85f, 0.2f);
		}

		@Override
		public void fx( boolean on ) {
			if (on) target.sprite.aura(0xFFD040, 3);
			else target.sprite.clearAura();
		}

		@Override
		public String name() {
			return Messages.get(this, "name");
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc");
		}

		private boolean dropped = false;

		public void onDeath( boolean fell ){
			if (Dungeon.level == null || dropped) return;
			dropped = true;
			int cell = target.pos;
			if (fell || Dungeon.level.pit[cell] || !Dungeon.level.passable[cell]){
				//it fell or vanished: the key turns up by the grate
				int lock = ForkQuests.get(Zone.CISTERNS.id + "_lock");
				for (Zone z : Zone.values()){
					if (z.lock == Lock.KEY && ForkQuests.get(z.id + "_door") == Dungeon.depth) lock = ForkQuests.get(z.id + "_lock");
				}
				int c = QuestNPC.freeNeighbour(Dungeon.level, lock);
				if (c >= 0) cell = c;
			}
			Dungeon.level.drop(new WornKey(Dungeon.depth), cell).sprite.drop();
			GLog.p(Messages.get(this, "dropped"));
		}
	}

	//--- the altars ---

	public static abstract class Altar extends QuestNPC {

		{
			spriteClass = NpcSprites.Altar.class;
		}

		@Override
		public boolean isObject(){
			return true;
		}

		public String zoneId = "";

		protected Zone zone(){
			for (Zone z : Zone.values()) if (z.id.equals(zoneId)) return z;
			return Zone.COLD;
		}

		protected String zoneName(){
			return Messages.get(ForkZones.class, "name_" + zoneId);
		}

		//the price is paid: the altar crumbles and the way in opens on the next turn
		protected void paid(){
			ForkQuests.set(zoneId + "_paid", 1);
			leave();
		}

		private static final String ZONE = "zone_id";

		@Override
		public void storeInBundle( com.watabou.utils.Bundle bundle ) {
			super.storeInBundle(bundle);
			bundle.put(ZONE, zoneId);
		}

		@Override
		public void restoreFromBundle( com.watabou.utils.Bundle bundle ) {
			super.restoreFromBundle(bundle);
			zoneId = bundle.getString(ZONE);
		}
	}

	//pay with your own blood: a third of your max health (never lethal)
	public static class BloodAltar extends Altar {

		{
			spriteClass = BloodAltarSprite.class;
		}

		public static int cost( Hero hero ){
			return Math.max(1, Math.round(hero.HT * 0.3f));
		}

		@Override
		protected void talk() {
			final Hero hero = Dungeon.hero;
			final int cost = cost(hero);
			if (hero.HP <= cost){
				say("too_weak", cost, zoneName());
				return;
			}
			ask(txt("intro", zoneName(), cost), new OptionHandler() {
				@Override
				public void onPick( int index ) {
					if (index != 0) return;
					hero.HP -= cost;
					hero.sprite.showStatus(CharSprite.NEGATIVE, Integer.toString(cost));
					hero.sprite.emitter().burst(BloodParticle.BURST, 12);
					Sample.INSTANCE.play(com.shatteredpixel.shatteredpixeldungeon.Assets.Sounds.HIT_SLASH);
					GLog.w(txt("paid"));
					paid();
				}
			}, txt("opt_pay", cost), txt("opt_leave"));
		}
	}

	//hand over a cursed item from your pack, or a few relics
	public static class OfferingAltar extends Altar {

		{
			spriteClass = OfferingAltarSprite.class;
		}

		private static boolean offerable( Item i ){
			return i.cursed && i.cursedKnown && !i.unique && !i.isEquipped(Dungeon.hero);
		}

		private void accept(){
			Item.updateQuickslot();
			CellEmitter.get(pos).burst(ShadowParticle.UP, 12);
			GLog.w(txt("paid"));
			paid();
		}

		//which cursed item to give up is the player's choice
		private final WndBag.ItemSelector selector = new WndBag.ItemSelector() {
			@Override
			public String textPrompt() {
				return Messages.get(OfferingAltar.class, "prompt");
			}

			@Override
			public boolean itemSelectable( Item item ) {
				return offerable(item);
			}

			@Override
			public void onSelect( Item item ) {
				if (item == null || !offerable(item)) return;
				item.detachAll(Dungeon.hero.belongings.backpack);
				accept();
			}
		};

		@Override
		protected void talk() {
			final Hero hero = Dungeon.hero;
			boolean cursed = false;
			for (Item i : hero.belongings) if (offerable(i)) cursed = true;
			final boolean hasCursed = cursed;
			final boolean canRelics = Relic.carried(hero) >= RELICS_NEEDED;
			if (!hasCursed && !canRelics){
				say("nothing", zoneName(), RELICS_NEEDED);
				return;
			}
			final ArrayList<String> options = new ArrayList<>();
			if (hasCursed) options.add(txt("opt_cursed"));
			if (canRelics) options.add(txt("opt_relics", RELICS_NEEDED));
			options.add(txt("opt_leave"));

			ask(txt("intro", zoneName(), RELICS_NEEDED), new OptionHandler() {
				@Override
				public void onPick( int index ) {
					if (index < 0 || index >= options.size() - 1) return;
					if (hasCursed && index == 0){
						GameScene.selectItem(selector);
					} else if (Relic.spend(hero, RELICS_NEEDED)){
						accept();
					}
				}
			}, options.toArray(new String[0]));
		}
	}

	public static class BloodAltarSprite extends NpcSprites.Altar {
		public BloodAltarSprite(){
			super();
			hardlight(1f, 0.55f, 0.55f);
		}
	}

	public static class OfferingAltarSprite extends NpcSprites.Altar {
		public OfferingAltarSprite(){
			super();
			hardlight(0.7f, 0.6f, 1f);
		}
	}
}
