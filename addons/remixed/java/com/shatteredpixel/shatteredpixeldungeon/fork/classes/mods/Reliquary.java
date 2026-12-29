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

package com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.ClassArtifact;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;
import java.util.ArrayList;

/** The Priest's blessing, from Remixed PD: it helps the hero and burns the undead and demons nearby. */
public class Reliquary extends ClassArtifact {

	public static final String AC_BLESS = "BLESS";

	{
		image = ForkItemSprites.FORK_RELIQUARY;
		defaultAction = AC_BLESS;
	}

	@Override
	protected int capFor( int lvl ){
		return 2 + lvl/4;
	}

	@Override
	protected float turnsPerCharge( int lvl ){
		return 90f * (1f - 0.04f*lvl);
	}

	@Override
	public ArrayList<String> actions( Hero hero ){
		ArrayList<String> actions = super.actions(hero);
		if (isEquipped(hero) && !cursed) actions.add(AC_BLESS);
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ){
		super.execute(hero, action);
		if (!action.equals(AC_BLESS) || !canUse(hero)) return;

		boolean oracle = hero.subClass == HeroSubClass.ORACLE, exorcist = hero.subClass == HeroSubClass.EXORCIST;
		float turns = 10f + level() + 3f*hero.pointsInTalent(Talent.HP_LONG_BLESSING);
		float heal = 0.05f + 0.005f*level();
		if (oracle) heal = 2f*heal + 0.03f*hero.pointsInTalent(Talent.ORA_MENDING);

		ArrayList<Char> blessed = new ArrayList<>();
		blessed.add(hero);
		if (oracle) blessed.addAll(ModClasses.alliesNear(hero.pos, 5));
		for (Char ch : blessed){
			Buff.prolong(ch, Bless.class, turns);
			ModClasses.heal(ch, Math.max(1, Math.round(ch.HT * heal)));
			if (oracle && hero.hasTalent(Talent.ORA_GUARD)){
				ModClasses.shield(ch, Math.round(ch.HT * 0.05f*hero.pointsInTalent(Talent.ORA_GUARD)));
			}
		}
		for (Char ch : ModClasses.enemiesNear(hero.pos, 4)){
			boolean unholy = ModClasses.unholy(ch);
			if (!unholy && !exorcist) continue;
			float dmg = Random.NormalIntRange(3 + hero.lvl/3 + level(), 8 + hero.lvl + 2*level());
			if (unholy && exorcist) dmg *= 1.5f + 0.25f*hero.pointsInTalent(Talent.EXO_BANISH);
			if (ch.sprite != null) ch.sprite.emitter().burst(Speck.factory(Speck.LIGHT), 4);
			ch.damage(Math.round(dmg), this);
		}
		spendCharge(1);
		if (hero.sprite != null) hero.sprite.operate(hero.pos);
		GameScene.flash(0x40FFFFCC);
		Sample.INSTANCE.play(Assets.Sounds.READ);
		Invisibility.dispel(hero);
		hero.spendAndNext(1f);
	}
}
