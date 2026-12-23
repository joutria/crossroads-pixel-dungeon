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

package com.shatteredpixel.shatteredpixeldungeon.fork.farewell;

import com.shatteredpixel.shatteredpixeldungeon.fork.personal.Missions;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndQuest;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Bundle;

/** Someone who came to see the hero off. Some of them ask for something; the beasts never speak. */
public class Guest extends QuestNPC {

	//who they are and what they look like. Their texts start with the id
	static class Look {

		final String id, sheet;
		private int w = 12, h = 15, row = 0, fps = 1;
		private int[] frames = { 0, 0, 0, 1, 0, 0, 1, 1 };
		private float scale = 1f;
		boolean asks = false;

		private Look( String id, String sheet ){
			this.id = id;
			this.sheet = sheet;
		}

		Look asks(){
			asks = true;
			return this;
		}

		Look size( int w, int h ){
			this.w = w;
			this.h = h;
			return this;
		}

		Look scale( float scale ){
			this.scale = scale;
			return this;
		}
	}

	//a sheet with the size of a hero's, dressed in the armor of that tier
	static Look human( String id, String sheet, int tier ){
		Look look = new Look(id, sheet);
		look.row = tier;
		return look;
	}

	static Look child( String id, String sheet, int tier ){
		return human(id, sheet, tier).scale(0.75f);
	}

	static Look beast( String id, String sheet, int w, int h, int fps, int... frames ){
		Look look = new Look(id, sheet).size(w, h);
		look.fps = fps;
		look.frames = frames;
		return look;
	}

	private String id = "";
	private boolean met = false;

	static Guest make( Look look, int cell ){
		Guest g = new Guest();
		g.id = look.id;
		g.pos = cell;
		return g;
	}

	private Look look(){
		for (FarewellScene s : FarewellScene.values()) for (Look l : s.guests) if (l.id.equals(id)) return l;
		return FarewellScene.WARRIOR.guests[0];
	}

	@Override
	public String name(){
		return txt(look().id + "_name");
	}

	@Override
	public String description(){
		return txt(look().id + "_desc");
	}

	@Override
	public CharSprite sprite(){
		return new Sprite(look());
	}

	@Override
	protected void talk(){
		//with personal missions switched off nothing would come of the errand, so it isn't mentioned
		if (look().asks && !Missions.on()){
			GameScene.show(new WndQuest(this, txt(id + "_text").split("\n\n")[0]));
			return;
		}
		boolean accepted = look().asks && ForkQuests.get(Farewell.errand()) > 0;
		if (look().asks && !accepted){
			ask(txt(id + "_text"), new OptionHandler(){
				@Override
				public void onPick( int index ){
					if (index != 0) return;
					ForkQuests.set(Farewell.errand(), 1);
					say(id + "_yes", true);
				}
			}, txt("accept"), txt("decline"));
		} else {
			say(id + (met || accepted ? "_again" : "_text"), false);
			met = true;
		}
	}

	private void say( String key, boolean parcel ){
		GameScene.show(
				new WndQuest(this, txt(key) + (parcel ? "\n\n" + txt("parcel") : "")));
	}

	private static final String ID = "id", MET = "met";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle(bundle);
		bundle.put(ID, id);
		bundle.put(MET, met);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle(bundle);
		id = bundle.getString(ID);
		met = bundle.getBoolean(MET);
	}

	private static class Sprite extends MobSprite {

		Sprite( Look look ){
			super();
			texture(look.sheet);
			TextureFilm film = new TextureFilm(texture, look.w, look.h);
			int first = look.row * (texture.width / look.w);
			Object[] frames = new Object[look.frames.length];
			for (int i = 0; i < frames.length; i++) frames[i] = first + look.frames[i];
			idle = new Animation(look.fps, true);
			idle.frames(film, frames);
			run = idle.clone();
			attack = idle.clone();
			die = idle.clone();
			scale.set(look.scale);
			play(idle);
		}
	}
}
