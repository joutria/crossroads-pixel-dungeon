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

package com.shatteredpixel.shatteredpixeldungeon.fork.items.staffs;

import com.shatteredpixel.shatteredpixeldungeon.sprites.AlbinoSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CrabSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ElementalSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GnollSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GooSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SheepSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SkeletonSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SlimeSprite;
import java.util.Locale;

/**
 * The kinds of creatures that summoning staffs call (ideas from Summoning PD, with SPD's creatures where that mod
 * borrows from other games). Everything about their strength is worked out here from the staff's tier and level and
 * the hero's level, with no cap.
 */
public enum Summon {

	//        tier  health damage speed delay cost  range  sprite
	CRAB      ( 2,  0.9f,  0.9f,  2f,   1f,   1f,   1, CrabSprite.class ),
	RAT       ( 2,  0.6f,  0.55f, 1f,   1f,   1f,   1, AlbinoSprite.class ),
	SLIME     ( 2,  1.2f,  0.7f,  1f,   1f,   1f,   1, SlimeSprite.class ),
	SHEEP     ( 2,  2.6f,  0f,    1f,   1f,   1f,   1, SheepSprite.class ),

	SKELETON  ( 3,  1.1f,  1f,    1f,   1f,   1f,   1, SkeletonSprite.class ),
	GNOLL     ( 3,  0.7f,  0.8f,  1f,   1f,   1f,   5, GnollSprite.class ),
	CHICKEN   ( 3,  0.25f, 0.55f, 2f,   0.5f, 0.5f, 1, SummonSprites.Chicken.class ),
	SENTRY    ( 3,  1f,    1.2f,  1f,   1f,   0.5f, 7, SummonSprites.Sentry.class ),

	WIZARD    ( 4,  0.6f,  0.8f,  1f,   1f,   1f,   6, SummonSprites.Wizard.class ),
	ROSE      ( 4,  0.8f,  0f,    1f,   1f,   1f,   7, SummonSprites.Rose.class ),
	ROBOT     ( 4,  2.2f,  0.7f,  0.7f, 1.3f, 1.5f, 1, SummonSprites.Robot.class ),
	FROST     ( 4,  1f,    1f,    1f,   1f,   1f,   1, ElementalSprite.Frost.class ),

	GOO       ( 5,  1.4f,  1f,    1f,   1f,   1.5f, 1, GooSprite.class ),
	IMP       ( 5,  1.2f,  1f,    1f,   1f,   2f,   5, SummonSprites.ImpQueen.class ),
	STORM     ( 5,  0.7f,  0.9f,  1f,   1f,   1f,   5, ElementalSprite.Shock.class ),

	//called by other summons, and gone after a while
	WRAITH    ( 4,  0.35f, 0.7f,  1f,   1f,   0f,   1, SummonSprites.RoseWraith.class ),
	IMPLING   ( 5,  0.6f,  0.8f,  1f,   1f,   0f,   1, SummonSprites.Impling.class );

	public final int tier, range;
	public final float health, damage, speed, delay, cost;
	public final Class<? extends CharSprite> sprite;

	Summon( int tier, float health, float damage, float speed, float delay, float cost, int range, Class<? extends CharSprite> sprite ){
		this.tier = tier;
		this.health = health;
		this.damage = damage;
		this.speed = speed;
		this.delay = delay;
		this.cost = cost;
		this.range = range;
		this.sprite = sprite;
	}

	public int maxHP( int lvl, int heroLvl ){
		return Math.max(2, Math.round(health * (4 + 10*tier + lvl * (4 + 2*tier) + heroLvl * (1 + 0.25f*tier))));
	}

	//about half of what a weapon of the same tier and level deals
	public int damageMin( int lvl, int heroLvl ){
		return Math.round(damage * 0.55f * (tier + lvl + heroLvl * 0.2f));
	}

	public int damageMax( int lvl, int heroLvl ){
		return Math.round(damage * 0.55f * (5*(tier+1) + lvl*(tier+1) + heroLvl * 0.4f));
	}

	//stays where it was planted, and withers
	public boolean planted(){
		return this == SENTRY || this == ROSE;
	}

	public boolean fleeting(){
		return this == WRAITH || this == IMPLING;
	}

	public int lifetime(){
		return planted() ? 120 : 20;
	}

	//how many come at once
	public int number(){
		return this == RAT ? 2 : 1;
	}

	public String key(){
		return name().toLowerCase(Locale.ENGLISH);
	}
}
