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

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

/** The fifteen summoning staffs. */
public class Staffs {

	public static final Class<?>[] ALL = {
			Crab.class, Rat.class, Slime.class, Sheep.class,
			Skeleton.class, Gnoll.class, Chicken.class, Sentry.class,
			Wizard.class, Rose.class, Robot.class, Frost.class,
			Goo.class, Imp.class, Storm.class };

	public static class Crab extends SummonStaff {
		{
			image = ForkItemSprites.FORK_STAFF_CRAB;
			tier = 2;
		}

		@Override
		public Summon kind(){
			return Summon.CRAB;
		}
	}

	public static class Rat extends SummonStaff {
		{
			image = ForkItemSprites.FORK_STAFF_RAT;
			tier = 2;
		}

		@Override
		public Summon kind(){
			return Summon.RAT;
		}
	}

	public static class Slime extends SummonStaff {
		{
			image = ForkItemSprites.FORK_STAFF_SLIME;
			tier = 2;
		}

		@Override
		public Summon kind(){
			return Summon.SLIME;
		}
	}

	public static class Sheep extends SummonStaff {
		{
			image = ForkItemSprites.FORK_STAFF_SHEEP;
			tier = 2;
		}

		@Override
		public Summon kind(){
			return Summon.SHEEP;
		}
	}

	public static class Skeleton extends SummonStaff {
		{
			image = ForkItemSprites.FORK_STAFF_SKELETON;
			tier = 3;
		}

		@Override
		public Summon kind(){
			return Summon.SKELETON;
		}
	}

	public static class Gnoll extends SummonStaff {
		{
			image = ForkItemSprites.FORK_STAFF_GNOLL;
			tier = 3;
		}

		@Override
		public Summon kind(){
			return Summon.GNOLL;
		}
	}

	public static class Chicken extends SummonStaff {
		{
			image = ForkItemSprites.FORK_STAFF_CHICKEN;
			tier = 3;
		}

		@Override
		public Summon kind(){
			return Summon.CHICKEN;
		}
	}

	public static class Sentry extends SummonStaff {
		{
			image = ForkItemSprites.FORK_STAFF_SENTRY;
			tier = 3;
		}

		@Override
		public Summon kind(){
			return Summon.SENTRY;
		}
	}

	public static class Wizard extends SummonStaff {
		{
			image = ForkItemSprites.FORK_STAFF_WIZARD;
			tier = 4;
		}

		@Override
		public Summon kind(){
			return Summon.WIZARD;
		}
	}

	public static class Rose extends SummonStaff {
		{
			image = ForkItemSprites.FORK_STAFF_ROSE;
			tier = 4;
		}

		@Override
		public Summon kind(){
			return Summon.ROSE;
		}
	}

	public static class Robot extends SummonStaff {
		{
			image = ForkItemSprites.FORK_STAFF_ROBOT;
			tier = 4;
		}

		@Override
		public Summon kind(){
			return Summon.ROBOT;
		}
	}

	public static class Frost extends SummonStaff {
		{
			image = ForkItemSprites.FORK_STAFF_FROST;
			tier = 4;
		}

		@Override
		public Summon kind(){
			return Summon.FROST;
		}
	}

	public static class Goo extends SummonStaff {
		{
			image = ForkItemSprites.FORK_STAFF_GOO;
			tier = 5;
		}

		@Override
		public Summon kind(){
			return Summon.GOO;
		}
	}

	public static class Imp extends SummonStaff {
		{
			image = ForkItemSprites.FORK_STAFF_IMP;
			tier = 5;
		}

		@Override
		public Summon kind(){
			return Summon.IMP;
		}
	}

	public static class Storm extends SummonStaff {
		{
			image = ForkItemSprites.FORK_STAFF_STORM;
			tier = 5;
		}

		@Override
		public Summon kind(){
			return Summon.STORM;
		}
	}
}
