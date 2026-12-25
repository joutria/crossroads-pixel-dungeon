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

package com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Ghost;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.AbyssWarrior;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.Stasis;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

/**
 * The dried rose and the handle of abyss forced into one. The rose's ghost and the abyss warrior
 * become a single being: stronger than either, but with no name, no memory and a weak grip on orders.
 * It is a dried rose in everything else (gear, petals, charge, outfit), so the game's own rose code
 * keeps working for it. Merging can't be undone.
 */
public class HollowRose extends DriedRose {

	public static final String AC_FUSE = "FUSE";

	//one order in this many is forgotten
	public static final int FORGETS_ONE_IN = 3;

	// *** Fusing ***

	private static DriedRose rose( Hero hero ){
		for (Item i : new Item[]{hero.belongings.artifact, hero.belongings.misc}){
			if (i != null && i.getClass() == DriedRose.class) return (DriedRose) i;
		}
		for (Item i : hero.belongings){
			if (i.getClass() == DriedRose.class) return (DriedRose) i;
		}
		return null;
	}

	private static HandleOfAbyss handle( Hero hero ){
		for (Item i : new Item[]{hero.belongings.artifact, hero.belongings.misc}){
			if (i instanceof HandleOfAbyss) return (HandleOfAbyss) i;
		}
		return hero.belongings.getItem(HandleOfAbyss.class);
	}

	//the action shows when the hero carries both, and the rose already holds the ghost
	public static boolean canOffer( Hero hero ){
		return hero != null && Ghost.Quest.completed() && rose(hero) != null && handle(hero) != null;
	}

	//why the two can't be fused right now, or null if they can
	public static String refusal( Hero hero ){
		DriedRose rose = rose(hero);
		HandleOfAbyss handle = handle(hero);
		if (rose == null || handle == null || !Ghost.Quest.completed()) return Messages.get(HollowRose.class, "need_both");
		if (rose.cursed || handle.cursed) return Messages.get(HollowRose.class, "cursed");
		if (Stasis.getStasisAlly() instanceof GhostHero) return Messages.get(HollowRose.class, "stasis");
		return null;
	}

	//asks first: the two souls are lost for good
	public static void askToFuse( final Hero hero ){
		String no = refusal(hero);
		if (no != null){
			GLog.w(no);
			return;
		}
		GameScene.show(new WndOptions(
				Messages.get(HollowRose.class, "warn_title"),
				Messages.get(HollowRose.class, "warn_body"),
				Messages.get(HollowRose.class, "warn_yes"),
				Messages.get(HollowRose.class, "warn_no")){
			@Override
			protected void onSelect( int index ){
				if (index == 0) fuse(hero);
			}
		});
	}

	//returns the new rose, or null if the two could not be fused
	public static HollowRose fuse( Hero hero ){
		if (refusal(hero) != null) return null;
		DriedRose rose = rose(hero);
		HandleOfAbyss handle = handle(hero);
		boolean wasEquipped = rose.isEquipped(hero) || handle.isEquipped(hero);

		//everything the rose holds (level, gear, petals, charge, talked to) comes over as it was saved
		HollowRose hollow = new HollowRose();
		Bundle b = new Bundle();
		rose.storeInBundle(b);
		b.put(GHOST_ID, 0);
		hollow.restoreFromBundle(b);
		//the stronger of the two sets the level
		int lvl = Math.min(hollow.levelCap(), Math.max(rose.level(), handle.level()));
		while (hollow.level() < lvl) hollow.upgrade();
		hollow.identify();

		//a ghost already out and the abyss warrior both fade into the new being
		GhostHero oldGhost = rose.forkGhost();
		int ghostPos = -1;
		float ghostHealth = 1f;
		if (oldGhost != null && oldGhost.isAlive() && oldGhost.sprite != null){
			ghostPos = oldGhost.pos;
			ghostHealth = oldGhost.HP / (float) Math.max(1, oldGhost.HT);
			CellEmitter.get(ghostPos).burst(ShadowParticle.UP, 10);
			oldGhost.destroy();
			oldGhost.sprite.killAndErase();
		}
		if (Dungeon.level != null) for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if (m instanceof AbyssWarrior && m.isAlive()){
				CellEmitter.get(m.pos).burst(ShadowParticle.UP, 10);
				m.destroy();
				if (m.sprite != null) m.sprite.killAndErase();
			}
		}

		for (Artifact a : new Artifact[]{rose, handle}){
			if (a.isEquipped(hero)) a.doUnequip(hero, false, false);
			else a.detach(hero.belongings.backpack);
		}

		boolean equipped = false;
		if (wasEquipped){
			if (hero.belongings.artifact == null){
				hero.belongings.artifact = hollow;
				equipped = true;
			} else if (hero.belongings.misc == null){
				hero.belongings.misc = hollow;
				equipped = true;
			}
			if (equipped){
				hollow.cursedKnown = true;
				hollow.activate(hero);
			}
		}
		if (!equipped && !hollow.collect()) Dungeon.level.drop(hollow, hero.pos).sprite.drop();

		if (ghostPos != -1 && equipped){
			HollowSoul soul = new HollowSoul(hollow);
			soul.pos = ghostPos;
			soul.HP = Math.max(1, Math.round(soul.HT * ghostHealth));
			GameScene.add(soul, 1f);
			Dungeon.level.occupyCell(soul);
			hollow.forkTakeGhost(soul);
		} else if (ghostPos != -1){
			//no slot was free to wear it in: the being is gone until the rose is worn and charged again
			hollow.charge = 0;
		}

		RoseEnding.markFused();
		GLog.n( Messages.get(HollowRose.class, "fused") );
		if (hero.sprite != null){
			Sample.INSTANCE.play(Assets.Sounds.CURSED);
			hero.sprite.operate(hero.pos);
			hero.spendAndNext(1f);
		}
		updateQuickslot();
		return hollow;
	}

	private static final String GHOST_ID = "ghostID";

	// *** The rose ***

	@Override
	protected GhostHero newGhost(){
		return new HollowSoul(this);
	}

	@Override
	public ItemSprite.Glowing glowing(){
		return new ItemSprite.Glowing(0x5E2A84, 2f);
	}

	@Override
	public String desc(){
		return super.desc() + "\n\n" + Messages.get(this, "desc_fused", abyssMin(), abyssMax(), FORGETS_ONE_IN);
	}

	//the extra blows of the abyss in it, by the rose's level
	public int abyssMin(){
		return 1 + level()/2;
	}

	public int abyssMax(){
		return 3 + level();
	}

	/**
	 * The rose's ghost and the abyss warrior as one being. It fights like the ghost (with its gear) and
	 * hits harder like the warrior, but it remembers nobody: it mumbles instead of talking, and forgets
	 * one order in three.
	 */
	public static class HollowSoul extends GhostHero {

		{
			spriteClass = AbyssWarrior.Sprite.class;
		}

		public HollowSoul(){
			super();
		}

		public HollowSoul( DriedRose rose ){
			super(rose);
		}

		private HollowRose hollow(){
			return Dungeon.hero == null ? null : Dungeon.hero.belongings.getItem(HollowRose.class);
		}

		@Override
		public int damageRoll(){
			HollowRose r = hollow();
			int extra = r == null ? 0 : Random.NormalIntRange(r.abyssMin(), r.abyssMax());
			return super.damageRoll() + extra;
		}

		@Override
		public int drRoll(){
			return super.drRoll() + Random.NormalIntRange(0, 1 + Dungeon.scalingDepth()/4);
		}

		@Override
		public void directTocell( int cell ){
			if (Random.Int(FORGETS_ONE_IN) == 0){
				say(Messages.get(this, "forgot_" + Random.IntRange(1, 3)));
				return;
			}
			super.directTocell(cell);
		}

		//whatever the ghost would have said, the hollow soul only mumbles
		@Override
		public void yell( String str ){
			say(Messages.get(this, "mumble_" + Random.IntRange(1, 6)));
		}

		private void say( String str ){
			super.yell(str);
		}
	}
}
