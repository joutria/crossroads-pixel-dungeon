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

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.AbyssWarrior;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Darkest PD's Handle of Abyss: calls up an Abyss Warrior to fight beside you.
 * A cursed handle can't be used, and now and then calls up a hostile warrior instead.
 */
public class HandleOfAbyss extends DarkestArtifact {

	public static final String AC_DIRECT = "DIRECT";

	{
		image = ForkItemSprites.DARKEST_HANDLE_ABYSS;
		levelCap = 10;
		chargeCap = 1;
		charge = 1;
	}

	@Override
	protected float turnsPerCharge() {
		return 150f;
	}

	@Override
	protected int expToLevel() {
		return 1 + level()/2;
	}

	private static AbyssWarrior findWarrior(){
		for (Mob m : Dungeon.level.mobs){
			if (m instanceof AbyssWarrior && m.isAlive()) return (AbyssWarrior) m;
		}
		return null;
	}

	@Override
	protected boolean canUse( Hero hero ) {
		if (findWarrior() != null){
			GLog.i( Messages.get(this, "already") );
			return false;
		}
		return true;
	}

	private static int freeCellNear( int pos ){
		ArrayList<Integer> cells = new ArrayList<>();
		for (int n : PathFinder.NEIGHBOURS8){
			int c = pos + n;
			if (Dungeon.level.passable[c] && Actor.findChar(c) == null && !Dungeon.level.avoid[c]) cells.add(c);
		}
		return cells.isEmpty() ? -1 : Random.element(cells);
	}

	@Override
	protected boolean use( Hero hero, Integer cell ) {
		int pos = freeCellNear(hero.pos);
		if (pos == -1){
			GLog.w( Messages.get(this, "no_space") );
			return false;
		}
		AbyssWarrior w = new AbyssWarrior();
		w.setPower(level());
		w.pos = pos;
		GameScene.add(w);
		Dungeon.level.occupyCell(w);
		CellEmitter.get(pos).burst(ShadowParticle.UP, 10);
		Sample.INSTANCE.play(Assets.Sounds.CURSED);
		hero.sprite.operate(hero.pos);
		hero.spendAndNext(1f);
		return true;
	}

	@Override
	protected void passiveTick( Char target ) {
		if (cursed && target == Dungeon.hero && Random.Int(400) == 0){
			int pos = freeCellNear(target.pos);
			if (pos != -1){
				AbyssWarrior.Hostile h = new AbyssWarrior.Hostile();
				h.pos = pos;
				GameScene.add(h);
				Dungeon.level.occupyCell(h);
				CellEmitter.get(pos).burst(ShadowParticle.UP, 10);
				GLog.n( Messages.get(this, "hostile") );
			}
		}
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions(hero);
		if (isEquipped(hero) && findWarrior() != null) actions.add(AC_DIRECT);
		if (HollowRose.canOffer(hero)) actions.add(HollowRose.AC_FUSE);
		return actions;
	}

	@Override
	public String actionName( String action, Hero hero ) {
		if (action.equals(AC_DIRECT)) return Messages.get(this, "ac_direct");
		if (action.equals(HollowRose.AC_FUSE)) return Messages.get(HollowRose.class, "ac_fuse");
		return super.actionName(action, hero);
	}

	@Override
	public void execute( Hero hero, String action ) {
		if (action.equals(HollowRose.AC_FUSE)) { HollowRose.askToFuse(hero); return; }
		super.execute(hero, action);
		if (action.equals(AC_DIRECT) && findWarrior() != null){
			GameScene.selectCell(director);
		}
	}

	private final CellSelector.Listener director = new CellSelector.Listener() {
		@Override
		public void onSelect( Integer cell ) {
			AbyssWarrior w = findWarrior();
			if (cell == null || w == null) return;
			w.directTocell(cell);
		}

		@Override
		public String prompt() {
			return Messages.get(HandleOfAbyss.class, "direct_prompt");
		}
	};

	@Override
	public String desc() {
		String desc = Messages.get(this, "desc");
		if (cursed && cursedKnown) desc += "\n\n" + Messages.get(this, "desc_cursed");
		if (Dungeon.hero != null && HollowRose.canOffer(Dungeon.hero)) desc += "\n\n" + Messages.get(HollowRose.class, "hint");
		return desc;
	}
}
