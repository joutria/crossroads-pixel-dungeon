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
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Beam;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.PurpleParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TalismanOfForesight;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.EyeOfNewt;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

/**
 * Effects shared by the two Eyes of the Elder and their merged form.
 */
public class ElderEyes {

	//fires a death ray from the hero towards a cell, hitting everyone on the way
	public static void deathRay( Hero hero, int cell, int min, int max, Artifact source ){
		Ballistica beam = new Ballistica(hero.pos, cell, Ballistica.STOP_SOLID);
		hero.sprite.zap(cell);
		hero.sprite.parent.add(new Beam.DeathRay(hero.sprite.center(),
				DungeonTilemap.raisedTileCenterToWorld(beam.collisionPos)));
		Sample.INSTANCE.play(Assets.Sounds.RAY);
		for (int c : beam.subPath(1, beam.dist)){
			Char ch = Actor.findChar(c);
			if (ch != null && ch != hero){
				ch.damage(Random.NormalIntRange(min, max), source);
				ch.sprite.centerEmitter().burst(PurpleParticle.BURST, 6);
				ch.sprite.flash();
				Artifact.artifactProc(ch, source.visiblyUpgraded(), 1);
				newtMark(ch);
			}
		}
		CellEmitter.center(beam.collisionPos).burst(PurpleParticle.BURST, 8);
	}

	//the right eye's gaze: the target is exposed to harm and its grip on its weapon loosens
	public static void gaze( Char target, int turns ){
		Buff.prolong(target, Vulnerable.class, turns);
		Buff.prolong(target, Weakness.class, turns);
		target.sprite.showStatus(CharSprite.NEGATIVE, Messages.get(ElderEyes.class, "gazed"));
		target.sprite.emitter().burst(ShadowParticle.UP, 5);
		newtMark(target);
	}

	public static void cripple( Char target, int turns ){
		Buff.prolong(target, Cripple.class, turns);
		newtMark(target);
	}

	//Eye of Newt: while the hero carries it, whatever an Elder's eye hits (ray, gaze or stare) stays in the hero's senses
	//for a while, even out of sight. 0 without the trinket; 8 turns at its first level, 4 more for each level after
	public static int newtTurns(){
		return 4 * EyeOfNewt.mindVisionRange();
	}

	public static void newtMark( Char target ){
		Hero hero = Dungeon.hero;
		int turns = newtTurns();
		if (turns <= 0 || hero == null || target == null || target == hero || !target.isAlive()) return;
		for (TalismanOfForesight.CharAwareness a : hero.buffs(TalismanOfForesight.CharAwareness.class)){
			if (a.charID == target.id() && a.cooldown() >= turns) return;
		}
		Buff.append(hero, TalismanOfForesight.CharAwareness.class, turns).charID = target.id();
		Dungeon.observe();
	}

	//the line about the Eye of Newt at the end of each eye's description
	public static String newtDesc(){
		int turns = newtTurns();
		return turns > 0 ? Messages.get(ElderEyes.class, "newt", turns) : Messages.get(ElderEyes.class, "newt_hint");
	}

	public static Char targetAt( Hero hero, Integer cell ){
		Char target = Actor.findChar(cell);
		if (target == null || target == hero || !Dungeon.level.heroFOV[cell]){
			GLog.w( Messages.get(ElderEyes.class, "bad_target") );
			return null;
		}
		return target;
	}

	//if the hero carries both eyes, they can be merged
	public static boolean canMerge( Hero hero ){
		return find(hero, EyeOfElderLeft.class) != null && find(hero, EyeOfElderRight.class) != null;
	}

	private static Item find( Hero hero, Class<? extends Item> cls ){
		if (hero.belongings.artifact != null && hero.belongings.artifact.getClass() == cls) return hero.belongings.artifact;
		if (hero.belongings.misc != null && hero.belongings.misc.getClass() == cls) return hero.belongings.misc;
		return hero.belongings.getItem(cls);
	}

	public static void merge( Hero hero ){
		Item left = find(hero, EyeOfElderLeft.class);
		Item right = find(hero, EyeOfElderRight.class);
		if (left == null || right == null) return;
		int lvl = left.level();
		boolean cursed = left.cursed && right.cursed;
		for (Item i : new Item[]{left, right}){
			if (i.isEquipped(hero)) ((Artifact)i).doUnequip(hero, false, false);
			else i.detach(hero.belongings.backpack);
		}
		EyesOfElder eyes = new EyesOfElder();
		eyes.level(lvl);
		eyes.cursed = cursed;
		eyes.identify();
		if (!eyes.collect()) Dungeon.level.drop(eyes, hero.pos).sprite.drop();
		GLog.p( Messages.get(ElderEyes.class, "merged") );
		Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
		hero.sprite.operate(hero.pos);
		hero.spendAndNext(1f);
	}
}
