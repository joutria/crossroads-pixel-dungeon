package com.shatteredpixel.shatteredpixeldungeon.fork.zones;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BloodParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.relics.Relic;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.NpcSprites;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkZones.Lock;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkZones.Zone;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.IronKey;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * The locked ways into the alternate paths. Each zone's way in sits in a wall of the region's
 * second floor, marked with the zone's particles, and opens one way (ForkZones.Lock):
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

		switch (zone.lock){
			case KEY:
				Level.set(wall, Terrain.LOCKED_DOOR, level);
				pickKeyBearer(level, wall);
				break;
			case BURN:
				Level.set(wall, Terrain.BARRICADE, level);
				break;
			case BLAST:
				Level.set(wall, Terrain.WALL_DECO, level);
				//one bomb on the floor; the second explosion is up to you
				int b = QuestNPC.freeCell(level, wall, 6);
				if (b >= 0 && !live) level.drop(new Bomb(), b);
				break;
			case BLOOD: case OFFERING:
				Level.set(wall, Terrain.WALL_DECO, level);
				Altar altar = zone.lock == Lock.BLOOD ? new BloodAltar() : new OfferingAltar();
				altar.zoneId = zone.id;
				altar.pos = floor;
				level.mobs.add(altar);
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

	//a plain wall with exactly one open side, next to a roomy floor cell away from the stairs
	private static int[] findSpot( Level level ){
		int w = level.width();
		for (int tries = 0; tries < 800; tries++){
			int c = QuestNPC.freeCell(level, level.entrance(), tries < 500 ? 6 : 3);
			if (c < 0 || level.map[c] != Terrain.EMPTY && level.map[c] != Terrain.EMPTY_DECO) continue;
			if (level.distance(c, level.exit()) < 4) continue;
			int open = 0;
			for (int n : PathFinder.NEIGHBOURS8){
				if (level.passable[c + n]) open++;
			}
			if (open < 5) continue;
			for (int n : PathFinder.NEIGHBOURS4){
				int wall = c + n;
				int x = wall % w, y = wall / w;
				if (x < 1 || y < 1 || x >= w - 1 || y >= level.height() - 1) continue;
				if (level.map[wall] != Terrain.WALL) continue;
				int sides = 0;
				for (int m : PathFinder.NEIGHBOURS4){
					if (level.passable[wall + m] || level.map[wall + m] == Terrain.DOOR
							|| level.map[wall + m] == Terrain.SECRET_DOOR) sides++;
				}
				if (sides == 1) return new int[]{wall, c};
			}
		}
		return null;
	}

	//the zone whose locked way in is on this cell of the current floor, if any
	public static Zone lockedAt( int cell ){
		if (Dungeon.branch != 0) return null;
		for (Zone z : Zone.values()){
			if (ForkQuests.get(z.id + "_door") == Dungeon.depth && ForkQuests.get(z.id + "_lock") == cell
					&& !z.sealed()) return z;
		}
		return null;
	}

	//called by the zone's portal blob every turn: has the lock given way?
	public static void check( Level level, Zone zone, int cell ){
		if (Dungeon.branch != 0 || zone.sealed() || QuestNPC.onTransition(level, cell)) return;
		if (ForkQuests.get(zone.id + "_lock") != cell || ForkQuests.get(zone.id + "_door") != Dungeon.depth) return;
		boolean open;
		switch (zone.lock){
			case KEY:   open = level.map[cell] == Terrain.DOOR || level.map[cell] == Terrain.OPEN_DOOR; break;
			case BURN:  open = level.map[cell] != Terrain.BARRICADE; break;
			case BLAST: open = ForkQuests.get(zone.id + "_blasts") >= BLASTS_NEEDED; break;
			default:    open = ForkQuests.get(zone.id + "_paid") > 0; break;
		}
		if (open) open(level, zone, cell);
	}

	public static void open( Level level, Zone zone, int cell ){
		if (!level.passable[cell] || level.map[cell] == Terrain.EMBERS){
			Level.set(cell, Terrain.EMPTY_SP, level);
		}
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

	//the normal stairs down were taken: this region's way in closes for good
	public static void seal( Level level, Zone zone ){
		if (zone.taken() || zone.sealed() || ForkQuests.get(zone.id + "_door") != Dungeon.depth) return;
		ForkQuests.set(zone.id + "_sealed", 1);
		int cell = ForkQuests.get(zone.id + "_lock");
		for (LevelTransition t : level.transitions.toArray(new LevelTransition[0])){
			if (t.destBranch == zone.branch) level.transitions.remove(t);
		}
		if (cell > 0 && cell < level.length()) Level.set(cell, Terrain.WALL, level);
		com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob portal = level.blobs.get(zone.portal);
		if (portal != null) portal.fullyClear();
		for (Mob m : level.mobs.toArray(new Mob[0])){
			if (m instanceof Altar) level.mobs.remove(m);
		}
		GLog.w(Messages.get(ZoneGates.class, "sealed", Messages.get(ForkZones.class, "name_" + zone.id)));
	}

	//Bomb.explode: an explosion next to a cracked wall counts towards breaking it
	public static void explosion( int cell ){
		if (Dungeon.branch != 0 || Dungeon.level == null) return;
		for (Zone z : Zone.values()){
			if (z.lock != Lock.BLAST || z.sealed() || ForkQuests.get(z.id + "_door") != Dungeon.depth) continue;
			int lock = ForkQuests.get(z.id + "_lock");
			if (QuestNPC.onTransition(Dungeon.level, lock)) continue;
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

		public void onDeath( boolean fell ){
			if (Dungeon.level == null) return;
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
			Dungeon.level.drop(new IronKey(Dungeon.depth), cell).sprite.drop();
			GLog.p(Messages.get(this, "dropped"));
		}
	}

	//--- the altars ---

	public static abstract class Altar extends QuestNPC {

		{
			spriteClass = NpcSprites.Altar.class;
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

		@Override
		protected void talk() {
			final Hero hero = Dungeon.hero;
			final ArrayList<Item> cursed = new ArrayList<>();
			for (Item i : hero.belongings.backpack.items){
				if (i.cursed && i.cursedKnown && !i.unique) cursed.add(i);
			}
			final Relic relics = hero.belongings.getItem(Relic.class);
			final boolean canRelics = relics != null && relics.quantity() >= RELICS_NEEDED;

			final ArrayList<String> options = new ArrayList<>();
			final Item first = cursed.isEmpty() ? null : cursed.get(0);
			if (first != null) options.add(txt("opt_cursed", first.name()));
			if (canRelics) options.add(txt("opt_relics", RELICS_NEEDED));
			options.add(txt("opt_leave"));

			if (first == null && !canRelics){
				say("nothing", zoneName(), RELICS_NEEDED);
				return;
			}
			ask(txt("intro", zoneName(), RELICS_NEEDED), new OptionHandler() {
				@Override
				public void onPick( int index ) {
					if (index < 0 || index >= options.size() - 1) return;
					if (first != null && index == 0){
						first.detachAll(hero.belongings.backpack);
					} else {
						if (relics.quantity() <= RELICS_NEEDED) relics.detachAll(hero.belongings.backpack);
						else relics.quantity(relics.quantity() - RELICS_NEEDED);
					}
					Item.updateQuickslot();
					CellEmitter.get(pos).burst(ShadowParticle.UP, 12);
					GLog.w(txt("paid"));
					paid();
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
