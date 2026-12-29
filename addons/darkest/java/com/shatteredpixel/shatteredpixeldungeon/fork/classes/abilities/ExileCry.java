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
 * Exile: a terrible shout that makes nearby enemies flee.
 * Lancer: wall of spears, fleeing enemies are also left exposed to attacks.
 * Drunkard: a round for everyone, instead of fleeing, enemies go berserk and fight each other.
 */
public class ExileCry extends ForkAbility {

	{
		baseChargeUse = 35f;
		iconIndex = 12;
	}

	@Override
	protected HeroSubClass[] forms() {
		return new HeroSubClass[]{HeroSubClass.LANCER, HeroSubClass.DRUNKARD};
	}

	@Override
	protected void activate( ClassArmor armor, Hero hero, Integer target ) {
		pay(armor, hero);
		int radius = 3 + hero.pointsInTalent(Talent.ECHOING_CRY);
		float dur = 6f + hero.pointsInTalent(Talent.LASTING_CRY)*1.5f;

		for (Char ch : enemiesNear(hero.pos, radius)){
			boolean boss = Char.hasProp(ch, Char.Property.BOSS) || Char.hasProp(ch, Char.Property.MINIBOSS);
			if (is(hero, HeroSubClass.DRUNKARD)){
				if (!boss) Buff.prolong(ch, Amok.class, dur);
				else Buff.prolong(ch, Vertigo.class, dur/2f);
			} else if (!boss){
				Buff.affect(ch, Terror.class, dur).object = hero.id();
			}
			if (is(hero, HeroSubClass.LANCER)){
				Buff.prolong(ch, Vulnerable.class, dur);
			}
			if (ch.sprite != null) ch.sprite.showStatus(CharSprite.NEGATIVE, Messages.get(this, "shaken"));
		}
		if (hero.hasTalent(Talent.RALLYING_CRY)){
			Buff.prolong(hero, Bless.class, 3f*hero.pointsInTalent(Talent.RALLYING_CRY));
		}

		hero.sprite.centerEmitter().start(Speck.factory(Speck.SCREAM), 0.3f, 3);
		Sample.INSTANCE.play(Assets.Sounds.CHALLENGE);
		PixelScene.shake(1, 0.5f);
		hero.sprite.operate(hero.pos);
		finish(hero);
	}

	@Override
	public Talent[] talents() {
		return new Talent[]{Talent.ECHOING_CRY, Talent.LASTING_CRY, Talent.RALLYING_CRY, Talent.HEROIC_ENERGY};
	}
}
