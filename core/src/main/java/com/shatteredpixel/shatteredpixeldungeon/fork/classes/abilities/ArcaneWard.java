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

/**
 * Sorceress: a shield of arcane energy.
 * Astrologer: eye of the cosmos, also sees every creature on the floor and through walls.
 * Witch: instant brew, also drinks a random brew (healing, haste or invisibility).
 */
public class ArcaneWard extends ForkAbility {

	{
		baseChargeUse = 35f;
		iconIndex = 10;
	}

	@Override
	protected HeroSubClass[] forms() {
		return new HeroSubClass[]{HeroSubClass.ASTROLOGER, HeroSubClass.WITCH};
	}

	@Override
	protected void activate( ClassArmor armor, Hero hero, Integer target ) {
		pay(armor, hero);

		float pct = 0.2f + 0.05f*hero.pointsInTalent(Talent.WARD_STRENGTH);
		Buff.affect(hero, Barrier.class).setShield(Math.round(hero.HT * pct) + hero.lvl);
		hero.sprite.emitter().burst(EnergyParticle.FACTORY, 15);

		if (hero.hasTalent(Talent.WARD_RECHARGE)){
			Buff.affect(hero, ArtifactRecharge.class).extend(3f*hero.pointsInTalent(Talent.WARD_RECHARGE)).ignoreHornOfPlenty = false;
		}
		if (hero.hasTalent(Talent.ARCANE_PURGE)){
			com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfCleansing.cleanse(hero,
					2f*hero.pointsInTalent(Talent.ARCANE_PURGE));
		}

		if (is(hero, HeroSubClass.ASTROLOGER)){
			Buff.affect(hero, MindVision.class, 10f);
			Buff.affect(hero, MagicalSight.class, 10f);
			Dungeon.observe();
		} else if (is(hero, HeroSubClass.WITCH)){
			switch (Random.Int(3)){
				case 0: default:
					Buff.affect(hero, Healing.class).setHeal(Math.round(hero.HT*0.3f), 0.25f, 0);
					break;
				case 1:
					Buff.affect(hero, Haste.class, 6f);
					break;
				case 2:
					Buff.affect(hero, Invisibility.class, 8f);
					break;
			}
			hero.sprite.emitter().burst(PoisonParticle.SPLASH, 8);
		}

		Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
		hero.sprite.operate(hero.pos);
		hero.spendAndNext(Actor.TICK);
	}

	@Override
	public Talent[] talents() {
		return new Talent[]{Talent.WARD_STRENGTH, Talent.WARD_RECHARGE, Talent.ARCANE_PURGE, Talent.HEROIC_ENERGY};
	}
}
