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

package com.shatteredpixel.shatteredpixeldungeon.fork.personal;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.NpcSprites;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.gltextures.SmartTexture;
import com.watabou.noosa.TextureFilm;

/** Looks for the people and things of the missions, all from art the game already has. */
public class MissionSprites {

	//something that lies there, drawn as an item
	public static class Thing extends MobSprite {
		public Thing( int image ){
			super();
			copy(new ItemSprite(image));
			idle = new Animation(1, true);
			idle.frames(frame());
			run = idle.clone();
			attack = idle.clone();
			zap = idle.clone();
			die = new Animation(20, false);
			die.frames(frame());
			perspectiveRaise = 0.1f;
			renderShadow = false;
			play(idle);
		}
	}

	public static class Banner extends NpcSprites.Npc {
		public Banner(){ super(); setup("custom/mods/army_flag.png", 16, 24, 4, 0, 1, 2, 3, 4); }
	}

	//people of the surface: the heroes' own sheets, dressed in the armor of a tier
	private static abstract class Person extends MobSprite {
		protected Person( HeroClass cls, int tier ){
			super();
			texture(cls.spritesheet());
			TextureFilm film = new TextureFilm(HeroSprite.tiers(), tier, 12, 15);
			idle = new Animation(1, true);
			idle.frames(film, 0, 0, 0, 1, 0, 0, 1, 1);
			run = new Animation(20, true);
			run.frames(film, 2, 3, 4, 5, 6, 7);
			attack = new Animation(15, false);
			attack.frames(film, 13, 14, 15, 0);
			die = new Animation(20, false);
			die.frames(film, 8, 9, 10, 11, 12, 11);
			play(idle);
		}
	}

	public static class Soldier extends Person { public Soldier(){ super(HeroClass.WARRIOR, 3); } }
	public static class Scribe extends Person { public Scribe(){ super(HeroClass.MAGE, 1); } }
	public static class Timekeeper extends Person {
		public Timekeeper(){
			super(HeroClass.MAGE, 5);
			alpha(0.6f);
		}
	}
	public static class Villager extends Person { public Villager(){ super(HeroClass.ROGUE, 1); } }
	public static class Woman extends Person { public Woman(){ super(HeroClass.HUNTRESS, 1); } }
	public static class Pilgrim extends Person { public Pilgrim(){ super(HeroClass.CLERIC, 1); } }

	public static class Patient extends NpcSprites.Npc {
		public Patient(){ super(); setup("custom/fork_patient.png", 12, 16, 2, 0, 0, 1, 1); }
	}

	//a small doll-like ghost that keeps the Conjurer company
	public static class Spirit extends com.shatteredpixel.shatteredpixeldungeon.sprites.GhostSprite {
		public Spirit(){ super(); scale.set(0.75f); }
	}
}
