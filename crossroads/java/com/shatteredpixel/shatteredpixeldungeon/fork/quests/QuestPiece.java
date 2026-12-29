package com.shatteredpixel.shatteredpixeldungeon.fork.quests;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Something a quest giver wants found: a few of them lie around the floor and picking one up only counts it,
 * so it never takes room in the pack. The Hunter's are the trail of a beast, which shows up at the last one.
 * "<quest>_left" keeps how many are missing, for the journal.
 */
public class QuestPiece extends Item {

	public static final int AMOUNT = 3;

	{
		image = ItemSpriteSheet.REMAINS;
		unique = true;
	}

	public String questKey = "";

	public QuestPiece(){}

	public QuestPiece( String questKey ){
		this.questKey = questKey;
		image = look(questKey);
	}

	private static boolean isTrail( String quest ){
		return quest.startsWith("hunter");
	}

	private static String kind( String quest ){
		return isTrail(quest) ? "trail" : quest.substring("zq_".length());
	}

	private static int look( String quest ){
		switch (kind(quest)){
			case "quarantine": return ItemSpriteSheet.BLOOD_VIAL;
			case "veil":       return ItemSpriteSheet.EMBER;
			default:           return ItemSpriteSheet.REMAINS;
		}
	}

	private static String leftKey( String quest ){
		return quest + "_left";
	}

	//how many are still to be found, from the saved progress
	public static int left( String quest ){
		return ForkQuests.noted(leftKey(quest));
	}

	//leaves them around this floor; false if there is no room for even one
	public static boolean scatter( String quest, int near ){
		int placed = place(quest, near, AMOUNT);
		ForkQuests.set(leftKey(quest), placed);
		return placed > 0;
	}

	private static int place( String quest, int near, int amount ){
		int placed = 0;
		for (int i = 0; i < amount; i++){
			int cell = pieceCell(Dungeon.level, near);
			if (cell < 0) break;
			Heap h = Dungeon.level.drop(new QuestPiece(quest), cell);
			if (glows(quest)) reveal(h);
			placed++;
		}
		return placed;
	}

	//A cell the hero can walk to from the stairs, without keys or secret doors. Away from the giver and outside shops and
	//vaults if there is room; closer if not; never somewhere sealed. -1 only if the floor has no free cell at all.
	//(It used to try random cells and, when those failed, take any free cell, also behind a locked or hidden door.)
	static int pieceCell( Level level, int near ){
		boolean[] reach = Placement.reachable(level);
		int[][] tiers = { {6, 1}, {6, 0}, {2, 0}, {0, 0} }; //distance from the giver, outside special rooms
		for (int[] tier : tiers){
			ArrayList<Integer> cells = new ArrayList<>();
			for (int cell = 0; cell < level.length(); cell++){
				if (!reach[cell] || !free(level, cell)) continue;
				if (near >= 0 && level.distance(cell, near) < tier[0]) continue;
				if (tier[1] == 1 && Placement.inSpecialRoom(level, cell)) continue;
				cells.add(cell);
			}
			if (!cells.isEmpty()) return Random.element(cells);
		}
		return -1;
	}

	private static boolean free( Level level, int cell ){
		if (!level.passable[cell] || level.solid[cell] || level.pit[cell] || level.avoid[cell]) return false;
		if (level.findMob(cell) != null || level.heaps.get(cell) != null) return false;
		if (QuestNPC.onTransition(level, cell)) return false;
		if (level.map[cell] == Terrain.DOOR || level.map[cell] == Terrain.OPEN_DOOR) return false;
		return level.plants.get(cell) == null && level.traps.get(cell) == null;
	}

	//the shards of light shine in the Veil's darkness: they show from anywhere on the floor
	private static boolean glows( String quest ){
		return quest.equals("zq_veil");
	}

	private static void reveal( Heap h ){
		if (h == null || h.pos < 0) return;
		h.seen = true;
		Dungeon.level.mapped[h.pos] = true;
		GameScene.updateFog(h.pos, 1);
	}

	//Talking to the giver while the errand is open: pieces lying out of reach move to cells the hero can walk to, pieces
	//that are gone come back, and the shards of light shine again. Mends runs where one was never found.
	//Returns how many were put back
	public static int recover( String quest, int near ){
		Level level = Dungeon.level;
		int left = left(quest);
		if (level == null || left <= 0 || ForkQuests.get(quest) != 1) return 0;
		boolean[] reach = Placement.reachable(level);
		int lying = 0;
		for (Heap h : level.heaps.valueList().toArray(new Heap[0])){
			for (Item i : new ArrayList<>(h.items)){
				if (!(i instanceof QuestPiece) || !((QuestPiece) i).questKey.equals(quest)) continue;
				if (reach[h.pos] && lying < left){
					lying++;
					if (glows(quest)) reveal(h);
				} else {
					h.remove(i);
				}
			}
		}
		int missing = left - lying;
		if (missing <= 0) return 0;
		int placed = place(quest, near, missing);
		if (placed < missing){
			ForkQuests.set(leftKey(quest), lying + placed);
			if (lying + placed == 0) ForkQuests.set(quest, 2);
		}
		return placed;
	}

	//how many lie on this floor
	static int here( String quest ){
		int n = 0;
		for (Heap h : Dungeon.level.heaps.valueList()){
			for (Item i : h.items){
				if (i instanceof QuestPiece && ((QuestPiece) i).questKey.equals(quest)) n++;
			}
		}
		return n;
	}

	@Override
	public boolean doPickUp( Hero hero, int pos ){
		GameScene.pickUp(this, pos);
		Sample.INSTANCE.play(Assets.Sounds.ITEM);
		hero.spendAndNext(pickupDelay());
		if (ForkQuests.get(questKey) == 1) found(hero);
		return true;
	}

	private void found( Hero hero ){
		//the heap still holds this one while it is being picked up
		int left = Math.max(0, left(questKey) - 1);
		ForkQuests.set(leftKey(questKey), left);
		if (left > 0){
			GLog.i(Messages.get(this, "left_" + kind(questKey), left));
		} else if (isTrail(questKey)){
			if (QuestMark.markTarget(questKey, hero.pos, true) != null) GLog.w(Messages.get(this, "beast"));
			else ForkQuests.set(questKey, 2);
		} else {
			ForkQuests.set(questKey, 2);
			GLog.p(Messages.get(this, "all_" + kind(questKey)));
		}
	}

	@Override
	public String name() {
		return questKey.isEmpty() ? super.name() : Messages.get(this, "name_" + kind(questKey));
	}

	@Override
	public String desc() {
		return questKey.isEmpty() ? super.desc() : Messages.get(this, "desc_" + kind(questKey));
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return glows(questKey) ? LIGHT : super.glowing();
	}

	private static final ItemSprite.Glowing LIGHT = new ItemSprite.Glowing(0xFFE6A0);

	@Override
	public ArrayList<String> actions( Hero hero ) {
		return new ArrayList<>();
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	private static final String KEY = "quest_key";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(KEY, questKey);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		questKey = bundle.getString(KEY);
		if (!questKey.isEmpty()) image = look(questKey);
	}
}
