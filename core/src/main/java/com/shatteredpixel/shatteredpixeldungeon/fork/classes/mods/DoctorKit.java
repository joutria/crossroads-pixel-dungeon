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
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.ClassArtifact;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import java.util.ArrayList;

/** The Doctor's anesthesia and care, from Remixed PD: one tool that heals friends and puts enemies to sleep. */
public class DoctorKit extends ClassArtifact {

	public static final String AC_TREAT = "TREAT";

	{
		image = ForkItemSprites.FORK_DOCTOR_KIT;
		defaultAction = AC_TREAT;
	}

	@Override
	protected int capFor( int lvl ){
		return 3 + lvl/4;
	}

	@Override
	protected float turnsPerCharge( int lvl ){
		return 90f * (1f - 0.04f*lvl);
	}

	@Override
	public ArrayList<String> actions( Hero hero ){
		ArrayList<String> actions = super.actions(hero);
		if (isEquipped(hero) && !cursed) actions.add(AC_TREAT);
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ){
		super.execute(hero, action);
		if (action.equals(AC_TREAT) && canUse(hero)){
			curUser = hero;
			GameScene.selectCell(patient);
		}
	}

	public boolean treat( Hero hero, Char ch ){
		int range = 3 + hero.pointsInTalent(Talent.DOC_LONG_SLEEP);
		if (ch == null || Dungeon.level.distance(hero.pos, ch.pos) > range || !Dungeon.level.heroFOV[ch.pos]){
			GLog.w(Messages.get(this, "no_patient"));
			return false;
		}
		if (ch == hero || ch.alignment == Char.Alignment.ALLY){
			int heal = Math.round(ch.HT * (0.15f + 0.01f*level()));
			ModClasses.heal(ch, Math.max(3, heal));
			Buff.detach(ch, Bleeding.class);
			Buff.detach(ch, Poison.class);
			if (ch == hero && hero.hasTalent(Talent.SURG_FIELD)){
				ModClasses.shield(hero, Math.round(hero.HT * 0.05f*hero.pointsInTalent(Talent.SURG_FIELD)));
			}
			Sample.INSTANCE.play(Assets.Sounds.DRINK);
		} else {
			if (Char.hasProp(ch, Char.Property.INORGANIC)){
				GLog.w(Messages.get(this, "not_alive"));
				return false;
			}
			float turns = 3f + level()/3 + hero.pointsInTalent(Talent.DOC_LONG_SLEEP);
			if (Char.hasProp(ch, Char.Property.BOSS)) Buff.prolong(ch, Slow.class, turns);
			else Buff.prolong(ch, Paralysis.class, turns);
			if (hero.subClass == HeroSubClass.PLAGUE_DOCTOR){
				GameScene.add(Blob.seed(ch.pos, 60 + 5*hero.lvl + 60*hero.pointsInTalent(Talent.PLAGUE_SPREAD), ToxicGas.class));
			}
			Sample.INSTANCE.play(Assets.Sounds.DEBUFF);
		}
		spendCharge(1);
		if (hero.sprite != null) hero.sprite.operate(hero.pos);
		Invisibility.dispel(hero);
		hero.spendAndNext(1f);
		return true;
	}

	private final CellSelector.Listener patient = new CellSelector.Listener(){
		@Override
		public void onSelect( Integer cell ){
			if (cell != null) treat(curUser, Actor.findChar(cell));
		}

		@Override
		public String prompt(){
			return Messages.get(DoctorKit.class, "prompt");
		}
	};
}
