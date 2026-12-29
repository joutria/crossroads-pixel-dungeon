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

package com.shatteredpixel.shatteredpixeldungeon.fork.lore;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndJournalItem;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

/**
 * A page of the surveyor's log lying on the floor. Picking it up reads it and files it in the journal,
 * like SPD's lore pages: it never takes room in the pack.
 */
public class ExpeditionPage extends Item {

	{
		image = ItemSpriteSheet.PRISON_PAGE;
		unique = true;
	}

	public String page = "";

	public ExpeditionPage(){}

	public ExpeditionPage( String page ){
		this.page = page;
		image = Expedition.image(page);
	}

	@Override
	public boolean doPickUp( Hero hero, int pos ){
		GameScene.pickUp(this, pos);
		Sample.INSTANCE.play(Assets.Sounds.ITEM);
		hero.spendAndNext(pickupDelay());
		if (!page.isEmpty()){
			boolean wasFound = Expedition.isFound(page);
			Expedition.markFound(page);
			GLog.p(Messages.get(this, wasFound ? "again" : "found", Expedition.foundCount(), Expedition.pages().size()));
			final int icon = image;
			final String title = Expedition.title(page), text = Expedition.text(page);
			//picked up on the actors' thread: windows go on the render thread, as QuestNPC does
			Game.runOnRenderThread(() -> GameScene.show(new WndJournalItem(new ItemSprite(icon), title, text)));
		}
		return true;
	}

	@Override
	public String name() {
		return Messages.get(this, "name");
	}

	@Override
	public String desc() {
		return page.isEmpty() ? Messages.get(this, "desc") : Messages.get(this, "desc_" + (Expedition.regionOf(page).equals("necro")
				|| Expedition.regionOf(page).equals("guts") ? "ilsa" : "bram"));
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		return new ArrayList<>();
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	private static final String PAGE = "page";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(PAGE, page);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		page = bundle.getString(PAGE);
		if (!page.isEmpty()) image = Expedition.image(page);
	}
}
