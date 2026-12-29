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

package com.shatteredpixel.shatteredpixeldungeon.fork.classes.abilities;

import com.shatteredpixel.shatteredpixeldungeon.fork.fx.ForkFx;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.*;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.*;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;

/**
 * Elf: rides the wind to a nearby spot. The next attack is carried by the wind and hits harder.
 * Scout: shadow step, much longer reach, and the Elf arrives unseen and quick.
 * Shaman: gust, enemies next to the start and the end of the step are blown away.
 */
public class WindStep extends ForkAbility {

	{
		baseChargeUse = 25f;
		iconIndex = 19;
	}

	@Override
	protected HeroSubClass[] forms() {
		return new HeroSubClass[]{HeroSubClass.SCOUT, HeroSubClass.SHAMAN};
	}

	@Override
	public String targetingPrompt() {
		return Messages.get(this, "prompt");
	}

	@Override
	public float chargeUse( Hero hero ) {
		float use = super.chargeUse(hero);
		if (hero.buff(ChainTracker.class) != null){
			use *= Math.pow(0.84, hero.pointsInTalent(Talent.STEP_CHAIN));
		}
		return use;
	}

	private int range( Hero hero ){
		return 6 + hero.pointsInTalent(Talent.FAR_STEP) + (is(hero, HeroSubClass.SCOUT) ? 3 : 0);
	}

	@Override
	protected void activate( ClassArmor armor, Hero hero, Integer target ) {
		if (target == null || target == hero.pos) return;
		if (hero.rooted){
			PixelScene.shake(1, 1f);
			return;
		}
		Ballistica path = new Ballistica(hero.pos, target, Ballistica.STOP_SOLID | Ballistica.STOP_TARGET);
		int dest = -1;
		for (int i = Math.min(path.dist, range(hero)); i >= 1; i--){
			int cell = path.path.get(i);
			if (Dungeon.level.passable[cell] && Actor.findChar(cell) == null){
				dest = cell;
				break;
			}
		}
		if (dest < 0){
			GLog.w(Messages.get(this, "blocked"));
			return;
		}
		pay(armor, hero);

		int from = hero.pos;
		boolean shaman = is(hero, HeroSubClass.SHAMAN);
		if (shaman) gust(hero, from);
		CellEmitter.get(from).burst(Speck.factory(Speck.JET), 8);

		ArrayList<Integer> way = new ArrayList<>();
		for (int c : path.path){
			way.add(c);
			if (c == dest) break;
		}
		ForkFx.windTrail(way);
		ScrollOfTeleportation.appear(hero, dest);
		Dungeon.level.occupyCell(hero);
		Dungeon.observe();
		GameScene.updateFog();
		if (shaman) gust(hero, dest);

		Buff.affect(hero, Tailwind.class).power = 0.5f + 0.15f*hero.pointsInTalent(Talent.TAILWIND);
		if (is(hero, HeroSubClass.SCOUT)){
			Buff.affect(hero, Invisibility.class, 3f);
			Buff.prolong(hero, Haste.class, 3f);
		}

		if (hero.buff(ChainTracker.class) != null){
			hero.buff(ChainTracker.class).detach();
		} else if (hero.hasTalent(Talent.STEP_CHAIN)){
			Buff.affect(hero, ChainTracker.class, 3f);
		}

		Sample.INSTANCE.play(Assets.Sounds.PUFF);
		hero.spendAndNext(Actor.TICK);
	}

	private void gust( Hero hero, int center ){
		for (int n : PathFinder.NEIGHBOURS8){
			Char ch = enemyAt(center + n);
			if (ch == null) continue;
			Ballistica traj = new Ballistica(ch.pos, ch.pos + n, Ballistica.MAGIC_BOLT);
			WandOfBlastWave.throwChar(ch, traj, 3, true, true, this);
		}
		WandOfBlastWave.BlastWave.blast(center);
	}

	public static class ChainTracker extends FlavourBuff {}

	//the next attack hits harder, checked in ForkClasses.attackProc
	public static class Tailwind extends Buff {

		{
			type = buffType.POSITIVE;
		}

		public float power = 0.5f;

		@Override
		public int icon() {
			return BuffIndicator.MOMENTUM;
		}

		@Override
		public void tintIcon( com.watabou.noosa.Image icon ) {
			icon.hardlight(0.6f, 1f, 0.8f);
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", Math.round(power*100));
		}

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle(bundle);
			bundle.put("power", power);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle(bundle);
			power = bundle.getFloat("power");
		}
	}

	@Override
	public Talent[] talents() {
		return new Talent[]{Talent.FAR_STEP, Talent.TAILWIND, Talent.STEP_CHAIN, Talent.HEROIC_ENERGY};
	}
}
