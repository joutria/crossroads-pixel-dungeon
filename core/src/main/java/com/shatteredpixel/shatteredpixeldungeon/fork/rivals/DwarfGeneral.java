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

package com.shatteredpixel.shatteredpixeldungeon.fork.rivals;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.ForkMobSprite;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs.RegionMob;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;

/**
 * The Dwarf General, in the city. No blow reaches it while its war banner stands: it plants one when the fight
 * begins and another at half health. It calls up soldiers and sweeps the ground around you with its axe.
 */
public class DwarfGeneral extends RivalBoss {

	private int banners = 0;
	private boolean sweep = false;

	{
		spriteClass = Sprite.class;
		HP = HT = 350;
		defenseSkill = 22;
		acc = 36;
		dmgMin = 18; dmgMax = 32;
		armor = 14;
		EXP = 55;
		maxLvl = 35;
		specialCooldown = 5f;
		properties.add(Property.UNDEAD);
	}

	@Override
	public boolean isInvulnerable( Class effect ){
		return any(Banner.class) || super.isInvulnerable(effect);
	}

	@Override
	protected void firstSeen(){
		plant();
	}

	private void plant(){
		banners++;
		put(new Banner(), spot(4));
		yell(Messages.get(this, "banner"));
	}

	@Override
	public void damage( int dmg, Object src ){
		super.damage(dmg, src);
		if (isAlive() && banners == 1 && HP*2 <= HT) plant();
	}

	@Override
	protected boolean special( Char enemy ){
		sweep = !sweep;
		if (!sweep && count(Soldier.class) < 3){
			summon(Soldier.class, pos);
			if (sprite != null) sprite.showStatus(CharSprite.NEGATIVE, Messages.get(this, "to_me"));
			spend(TICK);
			return true;
		}
		if (Dungeon.level.distance(pos, enemy.pos) > 4) return false;
		ArrayList<Integer> cells = new ArrayList<>();
		for (int i : PathFinder.NEIGHBOURS9) cells.add(enemy.pos + i);
		warn(cells);
		return true;
	}

	@Override
	protected void strike( int cell, Char ch ){
		if (Dungeon.level.heroFOV[cell]) CellEmitter.get(cell).burst(Speck.factory(Speck.ROCK), 2);
		hurt(ch, 26, 42);
	}

	@Override
	protected void struck( int[] cells ){
		if (sprite != null) sprite.attack(cells.length > 0 ? cells[0] : pos);
		PixelScene.shake(2, 0.3f);
		Sample.INSTANCE.play(Assets.Sounds.ROCKS);
	}

	@Override
	public void die( Object cause ){
		super.die(cause);
		clear(Thing.class);
		clear(Soldier.class);
	}

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle(bundle);
		bundle.put("banners", banners);
		bundle.put("sweep", sweep);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle(bundle);
		banners = bundle.getInt("banners");
		sweep = bundle.getBoolean("sweep");
	}

	/** The General can't be hurt while it stands. */
	public static class Banner extends Thing {
		{
			spriteClass = BannerSprite.class;
			HP = HT = 60;
			defenseSkill = 0;
		}
	}

	public static class Soldier extends RegionMob {
		{
			spriteClass = SoldierSprite.class;
			HP = HT = 40;
			defenseSkill = 16;
			acc = 26;
			dmgMin = 9; dmgMax = 16;
			armor = 6;
			EXP = 0;
			properties.add(Property.UNDEAD);
		}
	}

	public static class Sprite extends ForkMobSprite {
		public Sprite(){
			super();
			setup("custom/mods/dwarf_general.png", 32, 32, f(0, 1, 2, 3), 4, f(4, 5, 6, 7, 8, 9), f(10, 11, 12, 13), f(19, 20, 21, 22));
		}
	}

	public static class BannerSprite extends ForkMobSprite {
		public BannerSprite(){
			super();
			setup("custom/mods/army_flag.png", 16, 24, f(0, 1, 2, 3, 4), 8, f(0), f(0), f(5, 6, 7));
		}
	}

	public static class SoldierSprite extends ForkMobSprite {
		public SoldierSprite(){
			super();
			setup("custom/mods/dwarf_soldier.png", 20, 16, f(0, 0, 0, 1), 2, f(2, 3, 4, 5), f(6, 7, 8), f(8, 9, 10));
		}
	}
}
