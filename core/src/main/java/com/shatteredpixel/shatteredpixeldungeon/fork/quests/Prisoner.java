package com.shatteredpixel.shatteredpixeldungeon.fork.quests;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.relics.BrokenShackle;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.DirectableAlly;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

/**
 * A captive chained up in a guarded room, like Brogue's captives. Breaking the chains takes
 * a few turns while the guards wake up; then the captive follows and fights for you,
 * grows with your level, and dies for real.
 */
public class Prisoner extends QuestNPC {

	{
		spriteClass = NpcSprites.Prisoner.class;
	}

	public static final float FREE_TIME = 3f;

	@Override
	protected void talk() {
		ask(txt("plea"), new OptionHandler() {
			@Override
			public void onPick( int index ) {
				if (index == 0) free();
			}
		}, txt("opt_free"), txt("opt_leave"));
	}

	private void free(){
		ForkQuests.log("prisoner", Dungeon.depth);
		ForkQuests.finish("prisoner");
		//the guards notice the noise
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if (m.alignment == Char.Alignment.ENEMY && Dungeon.level.distance(m.pos, pos) <= 6){
				m.beckon(pos);
			}
		}
		Sample.INSTANCE.play(Assets.Sounds.UNLOCK);
		Dungeon.hero.sprite.operate(pos);
		Dungeon.hero.spendAndNext(FREE_TIME);
		Ally ally = new Ally();
		ally.pos = pos;
		ally.scale();
		ally.HP = ally.HT;
		destroy();
		sprite.killAndErase();
		GameScene.add(ally);
		ally.yell(Messages.get(Prisoner.class, "freed"));
		//the shackle he wore stays behind
		Heap shackle = Dungeon.level.drop(new BrokenShackle(), Dungeon.hero.pos);
		if (shackle.sprite != null) shackle.sprite.drop();
	}

	//places the prisoner and two sleeping guards on a floor
	public static boolean place( Level level ){
		int cell = freeCell(level, level.entrance(), 8);
		if (cell < 0) return false;
		Prisoner p = new Prisoner();
		p.pos = cell;
		level.mobs.add(p);
		for (int i = 0; i < 2; i++){
			int g = freeNeighbour(level, cell);
			Mob guard = level.createMob();
			if (g < 0 || guard == null || !Placement.reachable(level)[g]) continue;
			guard.pos = g;
			guard.state = guard.SLEEPING;
			level.mobs.add(guard);
		}
		return true;
	}

	public static class Ally extends DirectableAlly {

		{
			spriteClass = NpcSprites.Prisoner.class;
			HP = HT = 20;
			defenseSkill = 8;
		}

		private int lvl = 0;

		//scales with the hero's level and keeps the same share of health
		public void scale(){
			int heroLvl = Dungeon.hero == null ? 1 : Dungeon.hero.lvl;
			if (heroLvl == lvl) return;
			float ratio = HT > 0 ? HP / (float)HT : 1f;
			lvl = heroLvl;
			HT = 20 + 5*lvl;
			HP = Math.max(1, Math.round(HT * ratio));
			defenseSkill = 5 + lvl;
		}

		@Override
		protected boolean act() {
			scale();
			return super.act();
		}

		@Override
		public int attackSkill( Char target ) {
			return 10 + lvl;
		}

		@Override
		public int damageRoll() {
			return Random.NormalIntRange(2 + lvl/3, 5 + lvl);
		}

		@Override
		public int drRoll() {
			return super.drRoll() + Random.NormalIntRange(0, 1 + lvl/4);
		}

		private static final String LVL = "lvl";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle(bundle);
			bundle.put(LVL, lvl);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle(bundle);
			lvl = bundle.getInt(LVL);
		}
	}
}
