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

package com.shatteredpixel.shatteredpixeldungeon.fork.workshop;

import com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternNight;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.GameSettings;

import java.util.Locale;

/** Other looks for the heroes: they change the drawing and nothing else. Chosen on the hero screen, for every run. */
public class Skins {

	public enum Skin {

		ELF     ( HeroClass.ELF, "custom/workshop/skin_elf.png", "splashes/fork_skin_elf.png", 1 ),
		GRUMBLER( HeroClass.ROGUE, "custom/workshop/skin_grumbler.png", "splashes/fork_skin_grumbler.png", 0 ),
		//Lantern Night's two (fork/lantern)
		LION_DANCER( HeroClass.WARRIOR, "custom/lantern/skin_liondancer.png", "splashes/fork_skin_liondancer.png", 2 ),
		NEW_YEAR( HeroClass.MAGE, "custom/lantern/skin_newyear.png", "splashes/fork_skin_newyear.png", 3 );

		public final HeroClass cls;
		public final String sheet, splash;
		//its 24x32 portrait in PORTRAITS, like the heroes' own in their victory pictures
		public final int portrait;

		Skin( HeroClass cls, String sheet, String splash, int portrait ){
			this.cls = cls;
			this.sheet = sheet;
			this.splash = splash;
			this.portrait = portrait;
		}

		private String id(){
			return name().toLowerCase(Locale.ENGLISH);
		}

		public String title(){
			return Messages.get(Skins.class, id());
		}

		public String desc(){
			return Messages.get(Skins.class, id() + "_desc");
		}

		public boolean unlocked(){
			switch (this){
				case ELF:  return Workshop.elves() >= Workshop.ELVES;
				case LION_DANCER: return LanternNight.spirits() >= SPIRITS;
				case NEW_YEAR:    return LanternNight.wins() > 0;
				default:   return Workshop.catches() >= Workshop.CATCHES;
			}
		}

		//how far along the way to it, 0 to 1
		public float progress(){
			switch (this){
				case ELF:  return Math.min(1f, Workshop.elves() / (float) Workshop.ELVES);
				case LION_DANCER: return Math.min(1f, LanternNight.spirits() / (float) SPIRITS);
				case NEW_YEAR:    return LanternNight.wins() > 0 ? 1f : 0f;
				default:   return Math.min(1f, Workshop.catches() / (float) Workshop.CATCHES);
			}
		}

		//what is missing to get it
		public String goal(){
			switch (this){
				case ELF:  return Messages.get(Skins.class, "elf_goal", Workshop.elves(), Workshop.ELVES);
				case LION_DANCER: return Messages.get(Skins.class, "lion_dancer_goal", LanternNight.spirits(), SPIRITS);
				case NEW_YEAR:    return Messages.get(Skins.class, "new_year_goal");
				default:   return Messages.get(Skins.class, "grumbler_goal", Workshop.catches(), Workshop.CATCHES);
			}
		}
	}

	//the twelve animals of Lantern Night
	private static final int SPIRITS = 12;

	private static String key( HeroClass cls ){
		return "fork_skin_" + cls.name();
	}

	public static final String PORTRAITS = "custom/workshop/skin_portraits.png";

	//a look's 24x32 portrait, or the hero's own for the usual look (null)
	public static com.watabou.noosa.Image portrait( HeroClass cls, Skin s ){
		if (s != null) return new com.watabou.noosa.Image(PORTRAITS, s.portrait * 24, 0, 24, 32);
		if (com.shatteredpixel.shatteredpixeldungeon.fork.ForkHooks.isForkClass(cls)){
			return com.shatteredpixel.shatteredpixeldungeon.fork.ForkUi.classAvatar(cls);
		}
		return new com.watabou.noosa.Image(com.shatteredpixel.shatteredpixeldungeon.Assets.Sprites.AVATARS, cls.ordinal() * 24, 0, 24, 32);
	}

	//while true, every hero is asked for its own drawing (SkinsScene shows the usual look beside the others)
	private static boolean own = false;

	public static String ownSplash( HeroClass cls ){
		own = true;
		try { return cls.splashArt(); } finally { own = false; }
	}

	public static String ownSheet( HeroClass cls ){
		own = true;
		try { return cls.spritesheet(); } finally { own = false; }
	}

	//the heroes that have at least one other look, in the order of the looks
	public static java.util.List<HeroClass> heroes(){
		java.util.ArrayList<HeroClass> list = new java.util.ArrayList<>();
		for (Skin s : Skin.values()) if (!list.contains(s.cls)) list.add(s.cls);
		return list;
	}

	public static java.util.List<Skin> of( HeroClass cls ){
		java.util.ArrayList<Skin> list = new java.util.ArrayList<>();
		for (Skin s : Skin.values()) if (s.cls == cls) list.add(s);
		return list;
	}

	//the look a hero wears, or null for the usual one. A debug build may try them all
	public static Skin worn( HeroClass cls ){
		if (own) return null;
		String name = null;
		for (Skin s : Skin.values()){
			if (s.cls != cls) continue;
			//most heroes have none, and this is asked often
			if (name == null) name = GameSettings.getString(key(cls), "");
			if (s.name().equals(name) && (s.unlocked() || DeviceCompat.isDebug())) return s;
		}
		return null;
	}

	public static void wear( HeroClass cls, Skin skin ){
		GameSettings.put(key(cls), skin == null ? "" : skin.name());
	}

	//HeroClass.spritesheet and splashArt: null for the usual ones
	public static String sheet( HeroClass cls ){
		Skin s = worn(cls);
		return s == null ? null : s.sheet;
	}

	public static String splash( HeroClass cls ){
		Skin s = worn(cls);
		return s == null ? null : s.splash;
	}
}
