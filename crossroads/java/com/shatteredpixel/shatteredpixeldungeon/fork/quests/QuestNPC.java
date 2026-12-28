package com.shatteredpixel.shatteredpixeldungeon.fork.quests;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndQuest;
import com.watabou.noosa.Game;
import com.watabou.utils.Callback;

/**
 * Base for the fork's quest givers: they stand still, can't be hurt, and talk through
 * SPD's quest and option windows. Texts live under the subclass in custom.properties.
 */
public abstract class QuestNPC extends NPC {

	{
		properties.add(Property.IMMOVABLE);
		state = PASSIVE;
	}

	@Override
	public int defenseSkill( Char enemy ) {
		return INFINITE_EVASION;
	}

	@Override
	protected Char chooseEnemy() {
		return null;
	}

	@Override
	public void damage( int dmg, Object src ) {
	}

	@Override
	public boolean add( Buff buff ) {
		return false;
	}

	@Override
	public boolean reset() {
		return true;
	}

	@Override
	protected boolean act() {
		if (Dungeon.level.heroFOV[pos] && Dungeon.hero != null){
			sprite.turnTo(pos, Dungeon.hero.pos);
		}
		throwItems();
		return super.act();
	}

	@Override
	public boolean interact( Char c ) {
		sprite.turnTo(pos, c.pos);
		if (c != Dungeon.hero) return true;
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				opening = true;
				talk();
				opening = false;
			}
		});
		return true;
	}

	//true while talk() hasn't shown its first window yet
	private boolean opening = false;

	//the first window of a talk: their line about the Amulet goes after it while the hero carries it (AmuletTalk).
	//ask() and say() already use it; a talk that makes its own window passes its text through here
	protected String opening( String text ){
		if (!opening) return text;
		opening = false;
		return com.shatteredpixel.shatteredpixeldungeon.fork.story.AmuletTalk.after(this, text);
	}

	//altars, panels and other things that only work like an NPC: no green ring under them (AllyMark)
	public boolean isObject(){
		return false;
	}

	//what happens when the hero talks to this NPC, on the render thread
	protected abstract void talk();

	protected String txt( String key, Object... args ){
		return Messages.get(this, key, args);
	}

	protected void say( String key, Object... args ){
		GameScene.show(new WndQuest(this, opening(txt(key, args))));
	}

	//why each option of the next ask() can't be picked, or null where it can; options past the end always can.
	//A lock always comes with its reason, which the player gets by tapping it (fork/ui/Locks)
	private String[] whyNot = new String[0];

	protected void lockIf( String... why ){
		whyNot = why;
	}

	//shows a window with choices; index of the picked option goes to onPick
	protected void ask( String text, final OptionHandler handler, String... options ){
		final String[] why = whyNot;
		whyNot = new String[0];
		//with the Amulet carried, that is the news: no rumor on top of it
		String withAmulet = opening(text);
		final String shown = !withAmulet.equals(text) ? withAmulet : com.shatteredpixel.shatteredpixeldungeon.fork.story.Rumors.after(this, text);
		GameScene.show(new WndOptions(sprite(), Messages.titleCase(name()), shown, options){
			//called while the window is being made: may only use captured variables
			@Override
			protected boolean enabled( int index ) {
				return index >= why.length || why[index] == null;
			}
			@Override
			protected String lockedReason( int index ) {
				return why[index];
			}
			@Override
			protected void onSelect( int index ) {
				handler.onPick(index);
			}
		});
	}

	public interface OptionHandler {
		void onPick( int index );
	}

	//hands an item to the hero, or drops it at the NPC's feet if the pack is full
	public void give( Item item ){
		if (item.doPickUp(Dungeon.hero)){
			GLog.i( Messages.capitalize(Messages.get(Dungeon.hero, "you_now_have", item.name())) );
		} else {
			Dungeon.level.drop(item, Dungeon.hero.pos).sprite.drop();
		}
	}

	//leaves the level with a puff, like the Ghost does
	public void leave(){
		destroy();
		if (sprite != null) sprite.die();
	}

	//finds a free cell for an NPC: passable, empty and away from the stairs
	//and, if the floor allows it, where the hero can walk to and without getting in the way:
	//inside an ordinary room first, then out of the corridors' way, and never in a doorway or where it cuts the floor
	public static int freeCell( Level level, int awayFrom, int minDist ){
		for (int strict = 3; strict >= 1; strict--){
			int cell = freeCell(level, awayFrom, minDist, strict);
			//random tries can miss the few cells of a room: look at all of them before settling for a corridor
			if (cell < 0 && strict == 3) cell = anyCell(level, awayFrom, minDist, strict);
			if (cell >= 0) return cell;
		}
		//the random tries missed: every cell the hero can walk to, closer to awayFrom if it must be. It used to take any
		//free cell here, also behind a locked or hidden door, which could leave a quest giver or a reward out of reach
		int cell = walkableCell(level, awayFrom, minDist, 3);
		if (cell < 0) cell = walkableCell(level, awayFrom, minDist, 1);
		if (cell >= 0) return cell;
		//a floor whose way in isn't known yet
		return freeCell(level, awayFrom, minDist, 0);
	}

	private static int freeCell( Level level, int awayFrom, int minDist, int strict ){
		for (int tries = 0; tries < 500; tries++){
			int cell = com.watabou.utils.Random.Int(level.length());
			if (fits(level, cell, awayFrom, minDist, strict)) return cell;
		}
		return -1;
	}

	private static int anyCell( Level level, int awayFrom, int minDist, int strict ){
		java.util.ArrayList<Integer> cells = new java.util.ArrayList<>();
		for (int cell = 0; cell < level.length(); cell++){
			if (fits(level, cell, awayFrom, minDist, strict)) cells.add(cell);
		}
		return cells.isEmpty() ? -1 : com.watabou.utils.Random.element(cells);
	}

	//the closest cell to another where an NPC is in nobody's way, in a room if there is one; -1 if the floor has none
	public static int closestCell( Level level, int from ){
		int hero = com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero.pos;
		for (int strict = 3; strict >= 1; strict--){
			int best = -1;
			for (int cell = 0; cell < level.length(); cell++){
				if (best >= 0 && level.trueDistance(cell, from) >= level.trueDistance(best, from)) continue;
				if (fits(level, cell, hero, 2, strict)) best = cell;
			}
			if (best >= 0) return best;
		}
		return -1;
	}

	private static int walkableCell( Level level, int awayFrom, int minDist, int strict ){
		for (int dist : new int[]{ minDist, minDist / 2, 0 }){
			java.util.ArrayList<Integer> cells = new java.util.ArrayList<>();
			for (int cell = 0; cell < level.length(); cell++){
				if (fits(level, cell, awayFrom, dist, strict)) cells.add(cell);
			}
			if (!cells.isEmpty()) return com.watabou.utils.Random.element(cells);
		}
		return -1;
	}

	private static boolean fits( Level level, int cell, int awayFrom, int minDist, int strict ){
		if (!level.passable[cell] || level.solid[cell] || level.pit[cell] || level.avoid[cell]) return false;
		if (level.findMob(cell) != null || level.heaps.get(cell) != null) return false;
		if (onTransition(level, cell)) return false;
		if (level.map[cell] == com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.DOOR
				|| level.map[cell] == com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.OPEN_DOOR) return false;
		if (awayFrom >= 0 && level.distance(cell, awayFrom) < minDist) return false;
		if (level.plants.get(cell) != null || level.traps.get(cell) != null) return false;
		if (strict > 0 && !Placement.good(level, cell)) return false;
		if (strict > 1 && Placement.inSpecialRoom(level, cell)) return false;
		if (strict > 2 && !Placement.inRoom(level, cell)) return false;
		return true;
	}

	//like level.getTransition(cell) != null, but safe while the level is still being built
	//(LevelTransition.inside(int) reads Dungeon.level, which is the previous floor then)
	public static boolean onTransition( Level level, int cell ){
		com.watabou.utils.Point p = level.cellToPoint(cell);
		for (com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition t : level.transitions){
			if (t.inside(p)) return true;
		}
		return false;
	}

	//a free cell next to another cell, or -1
	public static int freeNeighbour( Level level, int cell ){
		java.util.ArrayList<Integer> cells = new java.util.ArrayList<>();
		for (int i : com.watabou.utils.PathFinder.NEIGHBOURS8){
			int c = cell + i;
			if (c < 0 || c >= level.length()) continue;
			if (level.passable[c] && !level.avoid[c] && level.findMob(c) == null && Actor.findChar(c) == null
					&& !onTransition(level, c)){
				cells.add(c);
			}
		}
		return cells.isEmpty() ? -1 : com.watabou.utils.Random.element(cells);
	}
}
