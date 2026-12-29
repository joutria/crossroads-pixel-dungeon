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

package com.shatteredpixel.shatteredpixeldungeon.fork.ui;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.fork.hero.Burden;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;

/**
 * How loaded the hero is, under the title of the backpack window: a line of text and a bar with a mark where each tier
 * of Burden starts. Touching it (or the title above it) explains the tiers.
 */
public class BurdenBar extends Button {

	public static final int HEIGHT = 11;
	private static final int BAR = 2;

	private final int slots, tier;
	private final RenderedTextBlock left, right;
	private final ColorBlock back, fill;
	private final ColorBlock[] marks = new ColorBlock[Burden.TIERS];

	public BurdenBar(){
		super();
		slots = Burden.slots(Dungeon.hero);
		tier = Burden.tier(Dungeon.hero);

		left = PixelScene.renderTextBlock(Messages.get(BurdenBar.class, "load", slots, capacity()), 6);
		add(left);
		right = PixelScene.renderTextBlock(Burden.tierName(tier), 6);
		right.hardlight(Burden.color(tier));
		add(right);

		back = new ColorBlock(1, 1, 0xFF222222);
		add(back);
		fill = new ColorBlock(1, 1, 0xFF000000 | Burden.color(tier));
		add(fill);
		for (int i = 0; i < marks.length; i++){
			marks[i] = new ColorBlock(1, 1, 0xFF000000 | Burden.color(i + 1));
			add(marks[i]);
		}
	}

	private static int capacity(){
		return Burden.FREE + Burden.TIERS * Burden.TIER_SIZE;
	}

	//the texts and the bar go at the bottom; the rest of the height is only there to be easy to touch
	@Override
	protected void layout() {
		super.layout();
		if (left == null) return;
		float barY = y + height - BAR - 1;
		left.setPos(x + 1, barY - 1 - left.height());
		PixelScene.align(left);
		right.setPos(x + width - right.width() - 1, barY - 1 - right.height());
		PixelScene.align(right);
		back.x = fill.x = x;
		back.y = fill.y = barY;
		back.size(width, BAR);
		fill.size(width * Math.min(1f, slots / (float) capacity()), BAR);
		for (int i = 0; i < marks.length; i++){
			marks[i].size(1, BAR + 1);
			marks[i].x = x + Math.round(width * (Burden.FREE + i * Burden.TIER_SIZE) / (float) capacity());
			marks[i].y = barY - 1;
		}
	}

	@Override
	protected void onClick() {
		Game.scene().addToFront(new WndTitledMessage(new ItemSprite(ItemSpriteSheet.BACKPACK),
				Messages.titleCase(Messages.get(BurdenBar.class, "title")), Burden.describe(Dungeon.hero)));
	}

	@Override
	protected String hoverText() {
		return Messages.titleCase(Messages.get(BurdenBar.class, "title"));
	}

	//The line on an inventory slot that weighs the hero down, made when needed. Used to be written inside InventorySlot.
	//Returns the line, null while it isn't needed
	public static com.watabou.noosa.ColorBlock slotLine( com.shatteredpixel.shatteredpixeldungeon.ui.InventorySlot slot,
														 com.watabou.noosa.ColorBlock line, int tier ){
		if (tier > 0 && line == null){
			line = new com.watabou.noosa.ColorBlock( 1, 1, 0xFFFFFFFF );
			slot.add( line );
			layoutSlotLine( slot, line );
		}
		if (line != null){
			line.visible = tier > 0;
			line.hardlight( com.shatteredpixel.shatteredpixeldungeon.fork.ForkUi.loadColor( tier ) );
		}
		return line;
	}

	public static void layoutSlotLine( com.shatteredpixel.shatteredpixeldungeon.ui.InventorySlot slot, com.watabou.noosa.ColorBlock line ){
		if (line == null) return;
		line.size(slot.width(), 1);
		line.x = slot.left();
		line.y = slot.top();
	}
}
