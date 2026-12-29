package com.shatteredpixel.shatteredpixeldungeon.fork.quests;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

/**
 * Marks an enemy that a quest wants dead: the Hunter's bounty, the defiler of Sister Ash's
 * shrine, or whatever killed your last hero. When it dies the quest key moves to step 2.
 */
public class QuestMark extends Buff {

	{
		type = buffType.NEGATIVE;
		revivePersists = true;
	}

	public String questKey = "";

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
		if (on) target.sprite.add(CharSprite.State.ILLUMINATED);
		else target.sprite.remove(CharSprite.State.ILLUMINATED);
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc");
	}

	private boolean counted = false;

	//called when the target dies, and also when it leaves the floor for good in some other way
	//(turned into a sheep, scared away by dread...), so the quest never waits for something that is gone
	public void onDeath(){
		if (counted) return;
		counted = true;
		if (ForkQuests.get(questKey) == 1){
			int others = marked(questKey, target);
			if (others > 0){
				GLog.i(Messages.get(QuestMark.class, "others", others));
			} else {
				ForkQuests.set(questKey, 2);
				GLog.p(Messages.get(QuestMark.class, "killed"));
			}
		}
		//a fulfilled contract teaches a lot about this kind of enemy
		Bestiary.countEncounters(target.getClass(), 10);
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
	}

	//the quest givers ask this when you talk to them: if the target is no longer on the floor (or fights
	//for you now), the quest counts as done. Also rescues quests stuck in older saves.
	public static void checkLost( String questKey ){
		if (ForkQuests.get(questKey) != 1 || Dungeon.level == null) return;
		for (Mob m : Dungeon.level.mobs){
			QuestMark mark = m.buff(QuestMark.class);
			if (mark != null && mark.questKey.equals(questKey) && m.isAlive()
					&& m.alignment != Char.Alignment.ALLY) return;
		}
		if (QuestPiece.here(questKey) > 0) return;
		ForkQuests.set(questKey, 2);
	}

	//enemies on this floor marked for a quest, apart from one
	private static int marked( String questKey, Char except ){
		int n = 0;
		for (Mob m : Dungeon.level.mobs){
			QuestMark mark = m.buff(QuestMark.class);
			if (m != except && mark != null && !mark.counted && mark.questKey.equals(questKey) && m.isAlive()
					&& m.alignment != Char.Alignment.ALLY) n++;
		}
		return n;
	}

	//marks several enemies of this floor and calls them to a place; all of them have to die
	public static boolean markGroup( String questKey, int near, int amount ){
		boolean any = false;
		for (int i = 0; i < amount; i++){
			Mob m = markTarget(questKey, near, false);
			if (m == null) break;
			m.beckon(near);
			any = true;
		}
		if (any) ForkQuests.set(questKey + "_group", 1);
		return any;
	}

	//picks an enemy on this floor (or makes one), turns it into a champion and marks it
	public static Mob markTarget( String questKey, int near, boolean champion ){
		return markTarget(questKey, near, champion, null);
	}

	//the marked enemy of a quest, if it is on this floor
	public static Mob target( String questKey ){
		for (Mob m : Dungeon.level.mobs){
			QuestMark mark = m.buff(QuestMark.class);
			if (mark != null && mark.questKey.equals(questKey) && m.isAlive()) return m;
		}
		return null;
	}

	//with a species: one of those if there is any, or a new one
	public static Mob markTarget( String questKey, int near, boolean champion, Class<? extends Mob> species ){
		Mob target = null;
		java.util.ArrayList<Mob> candidates = new java.util.ArrayList<>();
		for (Mob m : Dungeon.level.mobs){
			if (m.alignment == Char.Alignment.ENEMY && !Char.hasProp(m, Char.Property.BOSS)
					&& !Char.hasProp(m, Char.Property.MINIBOSS) && !Char.hasProp(m, Char.Property.IMMOVABLE)
					&& m.buff(QuestMark.class) == null && m.EXP > 0){
				candidates.add(m);
			}
		}
		if (species != null){
			java.util.ArrayList<Mob> same = new java.util.ArrayList<>();
			for (Mob m : candidates) if (m.getClass() == species) same.add(m);
			candidates = same;
		}
		if (!candidates.isEmpty()){
			target = Random.element(candidates);
		} else {
			if (species != null) target = com.watabou.utils.Reflection.newInstance(species);
			if (target == null) target = Dungeon.level.createMob();
			if (target == null) return null;
			int cell = QuestNPC.freeCell(Dungeon.level, near, 6);
			if (cell < 0) return null;
			target.pos = cell;
			target.state = target.WANDERING;
			GameScene.add(target);
		}
		if (champion && target.buff(ChampionEnemy.class) == null){
			Class<? extends ChampionEnemy> cls;
			switch (Random.Int(6)){
				case 0: default: cls = ChampionEnemy.Blazing.class; break;
				case 1: cls = ChampionEnemy.Projecting.class; break;
				case 2: cls = ChampionEnemy.AntiMagic.class; break;
				case 3: cls = ChampionEnemy.Giant.class; break;
				case 4: cls = ChampionEnemy.Blessed.class; break;
				case 5: cls = ChampionEnemy.Growing.class; break;
			}
			Buff.affect(target, cls);
		}
		QuestMark mark = Buff.affect(target, QuestMark.class);
		mark.questKey = questKey;
		return target;
	}
}
