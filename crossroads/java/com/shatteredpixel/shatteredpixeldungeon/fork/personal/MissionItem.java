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

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Bundle;

/** Something a mission or an errand is looking for. Picking it up is all there is to it: it takes no room. */
public class MissionItem extends Item {

	public String taskId = "";

	{
		image = ItemSpriteSheet.SOMETHING;
		unique = true;
		bones = false;
	}

	public MissionItem(){}

	public MissionItem( String taskId ){
		this.taskId = taskId;
		look();
	}

	private void look(){
		Task t = MissionTable.byId(taskId);
		if (t != null) image = t.image;
	}

	@Override
	public boolean collect( Bag container ) {
		Missions.found(this);
		return true;
	}

	@Override
	public String name() {
		return taskId.isEmpty() ? super.name() : Messages.get(Missions.class, taskId + "_name");
	}

	@Override
	public String desc() {
		return taskId.isEmpty() ? super.desc() : Messages.get(Missions.class, taskId + "_desc");
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	private static final String TASK = "task";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(TASK, taskId);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		taskId = bundle.getString(TASK);
		look();
	}
}
