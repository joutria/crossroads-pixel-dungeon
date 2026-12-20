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
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;

/**
 * Necromancer: tears life out of every enemy nearby and keeps part of it.
 * Lich: phylactery, heals more and any healing past full health becomes a shield.
 * Bone Lord: bone feast, the stolen life also mends every skeleton and drives them into a frenzy.
 */
public class SoulDrain extends ForkAbility {

	{
		baseChargeUse = 35f;
		iconIndex = 15;
	}

	@Override
	protected HeroSubClass[] forms() {
		return new HeroSubClass[]{HeroSubClass.LICH, HeroSubClass.BONELORD};
	}

	@Override
	protected void activate( ClassArmor armor, Hero hero, Integer target ) {
		int radius = 3 + hero.pointsInTalent(Talent.DRAIN_REACH)/2;
		ArrayList<Char> targets = enemiesNear(hero.pos, radius);
		pay(armor, hero);

		int total = 0;
		for (Char ch : targets){
			if (Char.hasProp(ch, Char.Property.INORGANIC)) continue;
			int dmg = Math.min(ch.HP, Math.round(spellDamage(hero) * 0.8f));
			ch.damage(dmg, this);
			total += dmg;
			if (ch.isAlive() && hero.hasTalent(Talent.WITHERING_DRAIN)){
				Buff.prolong(ch, Weakness.class, 2f*hero.pointsInTalent(Talent.WITHERING_DRAIN));
			}
			if (ch.sprite != null){
				hero.sprite.parent.add(new Beam.HealthRay(ch.sprite.center(), hero.sprite.center()));
				ch.sprite.emitter().burst(ShadowParticle.UP, 6);
			}
		}

		float pct = 0.4f + 0.1f*hero.pointsInTalent(Talent.SOUL_FEAST);
		if (is(hero, HeroSubClass.LICH)) pct *= 1.5f;
		int heal = Math.round(total * pct);
		int healed = Math.min(heal, hero.HT - hero.HP);
		if (healed > 0){
			hero.HP += healed;
			hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(healed), FloatingText.HEALING);
		}
		if (is(hero, HeroSubClass.LICH) && heal > healed){
			Buff.affect(hero, Barrier.class).incShield(heal - healed);
		}
		if (is(hero, HeroSubClass.BONELORD)){
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
				if (m instanceof BoneMinion && m.isAlive()){
					m.HP = Math.min(m.HT, m.HP + Math.max(heal, m.HT/4));
					Buff.prolong(m, Adrenaline.class, 6f);
					if (m.sprite != null) m.sprite.emitter().burst(Speck.factory(Speck.HEALING), 3);
				}
			}
		}

		Sample.INSTANCE.play(Assets.Sounds.GHOST);
		hero.sprite.operate(hero.pos);
		finish(hero);
	}

	@Override
	public Talent[] talents() {
		return new Talent[]{Talent.DRAIN_REACH, Talent.SOUL_FEAST, Talent.WITHERING_DRAIN, Talent.HEROIC_ENERGY};
	}
}
