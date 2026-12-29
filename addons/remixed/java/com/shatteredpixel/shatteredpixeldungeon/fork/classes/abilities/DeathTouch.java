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

import com.shatteredpixel.shatteredpixeldungeon.fork.classes.BoneMinion;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;

/**
 * Necromancer: a deadly touch at range. Weakened enemies die at once and rise as skeletons.
 * Lich: harvest, kills at higher health and gives back half the charge on a kill.
 * Bone Lord: eternal servant, the risen skeleton never crumbles and keeps part of the victim's strength.
 */
public class DeathTouch extends ForkAbility {

	{
		baseChargeUse = 35f;
		iconIndex = 16;
	}

	@Override
	protected HeroSubClass[] forms() {
		return new HeroSubClass[]{HeroSubClass.LICH, HeroSubClass.BONELORD};
	}

	@Override
	public String targetingPrompt() {
		return Messages.get(this, "prompt");
	}

	@Override
	public int targetedPos( Char user, int dst ) {
		return dst;
	}

	private float threshold( Hero hero ){
		float t = 0.25f + 0.05f*hero.pointsInTalent(Talent.REAPER);
		if (is(hero, HeroSubClass.LICH)) t += 0.1f;
		return t;
	}

	@Override
	protected void activate( ClassArmor armor, Hero hero, Integer target ) {
		if (target == null) return;
		Char ch = enemyAt(target);
		if (ch == null || !Dungeon.level.heroFOV[target]){
			GLog.w(Messages.get(this, "no_target"));
			return;
		}
		float cost = chargeUse(hero);
		pay(armor, hero);
		hero.sprite.zap(target);
		if (ch.sprite != null) hero.sprite.parent.add(new Beam.DeathRay(hero.sprite.center(), ch.sprite.center()));

		boolean boss = Char.hasProp(ch, Char.Property.BOSS) || Char.hasProp(ch, Char.Property.MINIBOSS);
		if (!boss && ch.HP <= ch.HT * threshold(hero)){
			int pos = ch.pos;
			int victimHT = ch.HT;
			ch.damage(ch.HP + ch.shielding() + 1, hero);
			if (!ch.isAlive()){
				if (ch.sprite != null) ch.sprite.emitter().burst(ShadowParticle.UP, 12);
				raise(hero, pos, victimHT);
				if (is(hero, HeroSubClass.LICH)) refund(hero, cost/2f);
			}
		} else {
			float multi = 1.5f * (1f + 0.15f*hero.pointsInTalent(Talent.GRIM_FORCE));
			ch.damage(Math.round(spellDamage(hero) * multi), this);
			if (ch.sprite != null) ch.sprite.emitter().burst(ShadowParticle.CURSE, 8);
		}
		Sample.INSTANCE.play(Assets.Sounds.DEATH);
		finish(hero);
	}

	private void raise( Hero hero, int pos, int victimHT ){
		if (Actor.findChar(pos) != null || !Dungeon.level.passable[pos]) return;
		boolean eternal = is(hero, HeroSubClass.BONELORD);
		if (eternal){
			//only two eternal servants at once, the oldest crumbles
			ArrayList<BoneMinion> old = new ArrayList<>();
			for (Mob m : Dungeon.level.mobs){
				if (m instanceof BoneMinion && ((BoneMinion) m).kind() == BoneMinion.ETERNAL && m.isAlive()){
					old.add((BoneMinion) m);
				}
			}
			while (old.size() >= 2) old.remove(0).die(null);
		}
		BoneMinion minion = new BoneMinion();
		minion.setupAbility(hero, eternal ? BoneMinion.ETERNAL : BoneMinion.NORMAL,
				1f + 0.2f*hero.pointsInTalent(Talent.RISEN_SERVANT), 1f);
		if (eternal){
			minion.HT = Math.max(minion.HT, Math.round(victimHT * 0.6f * (1f + 0.2f*hero.pointsInTalent(Talent.RISEN_SERVANT))));
			minion.HP = minion.HT;
		}
		minion.pos = pos;
		GameScene.add(minion);
		ScrollOfTeleportation.appear(minion, pos);
		CellEmitter.get(pos).burst(Speck.factory(Speck.BONE), 8);
	}

	@Override
	public Talent[] talents() {
		return new Talent[]{Talent.REAPER, Talent.GRIM_FORCE, Talent.RISEN_SERVANT, Talent.HEROIC_ENERGY};
	}
}
