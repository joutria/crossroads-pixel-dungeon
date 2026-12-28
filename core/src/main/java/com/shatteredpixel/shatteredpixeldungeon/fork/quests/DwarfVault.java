/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * Pixel dungeon fork additions
 * Copyright (C) 2026 fork contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.fork.quests;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.DirectableAlly;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SnowParticle;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.Fame;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.trinkets.ForkTrinkets;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MonkSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

/**
 * The key that opens nothing you know: in a dwarven keep (CitadelRoom) stands a vault sealed with frost, left by the
 * dwarves who fled Rodney through the ice. Only the Suspicious Key trinket opens it. Inside, a dwarf of that exodus is
 * still frozen. Help them out, and they fight beside you for three floors before going their own way, leaving the
 * vault's treasure and some fame; if they fall, it is lost. Or loot the vault now and leave them in the frost.
 */
public class DwarfVault extends QuestNPC {

	public static final String QUEST = "dwarf_exile";
	public static final int FLOORS = 3;

	{
		spriteClass = FrozenSprite.class;
	}

	private boolean looted = false;

	//CitadelRoom.paint: the vault stands in the middle of the keep's hall
	public static void place( Level level, int cell ){
		DwarfVault v = new DwarfVault();
		v.pos = cell;
		level.mobs.add(v);
	}

	//what the dwarves sealed in with them: a ring they made, as good as it gets this deep
	public static Item treasure(){
		Item ring = Generator.random(Generator.Category.RING);
		ring.cursed = false;
		ring.level(2);
		ring.identify();
		return ring;
	}

	@Override
	protected void talk() {
		if (looted){
			say("looted");
			return;
		}
		if (!ForkTrinkets.hasSuspiciousKey()){
			say("sealed");
			return;
		}
		boolean canHelp = ForkQuests.get(QUEST) != 1;
		lockIf(com.shatteredpixel.shatteredpixeldungeon.fork.ui.Locks.unless(canHelp, txt("already")), null);
		ask(txt("open") + (canHelp ? "" : "\n\n" + txt("already")), new OptionHandler() {
			@Override
			public void onPick( int index ) {
				if (index == 0) help();
				else if (index == 1) loot();
			}
		}, txt("opt_help"), txt("opt_loot"), txt("opt_leave"));
	}

	private void help(){
		ForkQuests.set(QUEST, 1);
		ForkQuests.log(QUEST, Dungeon.depth);
		Exile exile = new Exile();
		exile.pos = pos;
		exile.scale();
		exile.HP = exile.HT;
		destroy();
		sprite.killAndErase();
		GameScene.add(exile);
		CellEmitter.get(pos).burst(SnowParticle.FACTORY, 12);
		Sample.INSTANCE.play(Assets.Sounds.SHATTER);
		exile.yell(Messages.get(DwarfVault.class, "freed"));
		Dungeon.hero.spendAndNext(1f);
	}

	private void loot(){
		looted = true;
		give(treasure());
		Sample.INSTANCE.play(Assets.Sounds.UNLOCK);
		say("loot_taken");
		Dungeon.hero.spendAndNext(1f);
	}

	private static final String LOOTED = "looted";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(LOOTED, looted);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		looted = bundle.getBoolean(LOOTED);
	}

	/** A dwarf of the exodus, freed from the frost: an ally for three floors. */
	public static class Exile extends DirectableAlly {

		{
			spriteClass = ExileSprite.class;
			HP = HT = 40;
			defenseSkill = 12;
		}

		private int lvl = 0;
		private int floorsLeft = FLOORS;
		private int lastDepth = -1;

		//scales with the hero's level and keeps the same share of health
		public void scale(){
			int heroLvl = Dungeon.hero == null ? 1 : Dungeon.hero.lvl;
			if (heroLvl == lvl) return;
			float ratio = HT > 0 ? HP / (float) HT : 1f;
			lvl = heroLvl;
			HT = 30 + 5 * lvl;
			HP = Math.max(1, Math.round(HT * ratio));
			defenseSkill = 8 + lvl;
		}

		public int floorsLeft(){
			return floorsLeft;
		}

		@Override
		protected boolean act() {
			scale();
			if (lastDepth < 0) lastDepth = Dungeon.depth;
			if (Dungeon.depth != lastDepth){
				lastDepth = Dungeon.depth;
				floorsLeft--;
				if (floorsLeft <= 0){
					farewell();
					return true;
				}
				yell(Messages.get(DwarfVault.class, "floors_left", floorsLeft));
			}
			return super.act();
		}

		//three floors down: they go their own way and leave the vault's treasure
		private void farewell(){
			ForkQuests.set(QUEST, 3);
			ForkQuests.finish(QUEST);
			yell(Messages.get(DwarfVault.class, "farewell"));
			Heap heap = Dungeon.level.drop(treasure(), Dungeon.hero.pos);
			if (heap.sprite != null) heap.sprite.drop();
			Fame.gain(3);
			CellEmitter.get(pos).burst(SnowParticle.FACTORY, 8);
			destroy();
			if (sprite != null) sprite.killAndErase();
		}

		@Override
		public void die( Object cause ) {
			if (ForkQuests.get(QUEST) == 1){
				ForkQuests.set(QUEST, 4);
				ForkQuests.finish(QUEST);
				GLog.n(Messages.get(DwarfVault.class, "fell"));
			}
			super.die(cause);
		}

		@Override
		public int attackSkill( Char target ) {
			return 12 + lvl;
		}

		@Override
		public int damageRoll() {
			return Random.NormalIntRange(4 + lvl / 2, 10 + lvl);
		}

		@Override
		public int drRoll() {
			return super.drRoll() + Random.NormalIntRange(1, 3 + lvl / 3);
		}

		private static final String LVL = "lvl", LEFT = "floors_left", DEPTH = "last_depth";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle(bundle);
			bundle.put(LVL, lvl);
			bundle.put(LEFT, floorsLeft);
			bundle.put(DEPTH, lastDepth);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle(bundle);
			lvl = bundle.getInt(LVL);
			floorsLeft = bundle.getInt(LEFT);
			lastDepth = bundle.getInt(DEPTH);
		}
	}

	//a dwarf monk under the ice
	public static class FrozenSprite extends MonkSprite {
		public FrozenSprite(){ super(); paint(); }
		@Override public void resetColor(){ super.resetColor(); paint(); }
		private void paint(){ tint(0.55f, 0.8f, 1f, 0.6f); }
	}

	//the same dwarf, with frost still on them
	public static class ExileSprite extends MonkSprite {
		public ExileSprite(){ super(); paint(); }
		@Override public void resetColor(){ super.resetColor(); paint(); }
		private void paint(){ tint(0.8f, 0.9f, 1f, 0.3f); }
	}
}
