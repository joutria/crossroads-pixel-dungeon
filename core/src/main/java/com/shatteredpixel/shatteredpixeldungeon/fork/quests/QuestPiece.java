package com.shatteredpixel.shatteredpixeldungeon.fork.quests;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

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
		int placed = 0;
		for (int i = 0; i < AMOUNT; i++){
			int cell = QuestNPC.freeCell(Dungeon.level, near, 6);
			if (cell < 0) break;
			Dungeon.level.drop(new QuestPiece(quest), cell);
			placed++;
		}
		ForkQuests.set(leftKey(quest), placed);
		return placed > 0;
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
