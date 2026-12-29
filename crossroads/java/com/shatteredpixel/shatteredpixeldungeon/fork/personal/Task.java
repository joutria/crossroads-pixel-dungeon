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

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.ForkRegions;
import com.shatteredpixel.shatteredpixeldungeon.fork.route.RouteMap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;

/**
 * One thing to do for a personal mission or an errand. What it is about lives in the texts
 * (fork.personal.missions.[id]_...); how far it has got is saved with the fork's quest progress.
 */
public class Task {

	public enum Kind {
		FIND,    //pick up something that lies on the floor
		OFFER,   //hand something over to somebody
		VIGIL,   //stay beside something while enemies come
		CALM,    //stay beside something with no enemy in sight
		RESCUE,  //get to somebody before their attackers finish them
		BOX,     //open something while nobody is looking
		RIDDLE   //answer questions
	}

	//what somebody can ask for in an OFFER
	public enum Want { FOOD, SEED, SCROLL, HEALING, GOLD }

	public final String id;
	public final Kind kind;

	public int times = 1;      //on how many floors, one each
	public int amount = 1;     //turns, items or questions, by kind
	public Want want;
	private int from = 2;      //the first floor it can be on, as shown to the player
	public int image = -1;     //an item's picture, for things
	public Class<? extends CharSprite> look; //for people, creatures and things with a drawing of their own
	private boolean thing = false;

	public Task( String id, Kind kind ){
		this.id = id;
		this.kind = kind;
	}

	//the same task under its name
	Task( String id, Task t ){
		this(id, t.kind);
		times = t.times;
		amount = t.amount;
		want = t.want;
		from = t.from;
		image = t.image;
		look = t.look;
		thing = t.thing;
	}

	public Task times( int n ){ times = n; return this; }
	public Task amount( int n ){ amount = n; return this; }
	public Task want( Want w, int n ){ want = w; amount = n; return this; }
	public Task from( int floor ){ from = floor; return this; }
	public Task image( int i ){ image = i; return this; }
	public Task look( Class<? extends CharSprite> c ){ look = c; return this; }

	public Task thing(){ thing = true; return this; }

	public boolean isThing(){
		return thing || look == null;
	}

	//runs without the new regions have half as many floors
	public int from(){
		return ForkRegions.on() ? from : Math.max(2, from * 2 / 3);
	}

	//--- progress ---

	public int count(){
		return ForkQuests.noted("mt_" + id + "_n");
	}

	public void count( int n ){
		ForkQuests.set("mt_" + id + "_n", n);
	}

	public boolean done(){
		return count() >= times;
	}

	//the floor it waits on, as RouteMap.code, or 0
	public int floor(){
		return ForkQuests.noted("mt_" + id + "_at");
	}

	public void floor( int code ){
		ForkQuests.set("mt_" + id + "_at", code);
	}

	//the last floor where something of it was done or missed: the next one is always on another
	public int last(){
		return ForkQuests.noted("mt_" + id + "_last");
	}

	public void leaveFloor(){
		ForkQuests.set("mt_" + id + "_last", RouteMap.here());
		floor(0);
	}

	//--- texts ---

	public String text( String key, Object... args ){
		return Messages.get(Missions.class, id + "_" + key, args);
	}

	//the text for the current one of several, "done2", or the plain "done" if there is only one
	public String numbered( String key, int n, Object... args ){
		return text(times > 1 ? key + (n + 1) : key, args);
	}

	public CharSprite sprite(){
		if (look != null) return com.watabou.utils.Reflection.newInstance(look);
		return new MissionSprites.Thing(image);
	}

	public static boolean hostile( Mob m ){
		return m.isAlive() && m.alignment == com.shatteredpixel.shatteredpixeldungeon.actors.Char.Alignment.ENEMY;
	}
}
