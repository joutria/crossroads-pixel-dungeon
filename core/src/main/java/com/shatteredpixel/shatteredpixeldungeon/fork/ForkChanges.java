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

package com.shatteredpixel.shatteredpixeldungeon.fork;

import com.badlogic.gdx.Gdx;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.messages.Languages;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.ui.changelist.ChangeButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.changelist.ChangeInfo;
import com.watabou.noosa.Image;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Locale;

/**
 * The Crossroads tab of the changes screen: a summary of what this game adds to Shattered Pixel
 * Dungeon, then its patch notes by day.
 */
public class ForkChanges {

	//tab index in ChangesScene, SPD's own tabs are 0 to 8
	public static final int TAB = 100;

	public static void addAllChanges( ArrayList<ChangeInfo> changeInfos ){
		ChangeInfo changes = new ChangeInfo( Messages.get(ForkChanges.class, "title"), true, Messages.get(ForkChanges.class, "intro"));
		changes.hardlight(Window.TITLE_COLOR);
		changeInfos.add(changes);

		add(changes, Icons.STAIRS.get(), "regions");
		add(changes, Icons.STAIRS_CHASM.get(), "zones");
		add(changes, new ItemSprite(ItemSpriteSheet.FORK_GRIMOIRE), "classes");
		add(changes, new ItemSprite(ItemSpriteSheet.FORK_ROYAL_CROWN), "mods");
		add(changes, Icons.TALENT.get(), "styles");
		add(changes, Icons.STAIRS_SECRETS.get(), "abyss");
		add(changes, new ItemSprite(ItemSpriteSheet.FORK_WHISTLE), "allies");
		add(changes, new ItemSprite(ItemSpriteSheet.FORK_RELIC), "npcs");
		add(changes, new ItemSprite(ItemSpriteSheet.WAND_BLINK), "items");
		add(changes, new ItemSprite(ItemSpriteSheet.FORK_GEM_RUBY), "gems");
		add(changes, new ItemSprite(ItemSpriteSheet.FORK_BOOK_FIRE), "crossmods");
		add(changes, Icons.SKULL.get(), "enemies");
		add(changes, Icons.COMPASS.get(), "living");
		add(changes, new ItemSprite(ItemSpriteSheet.FORK_FISHING_ROD), "fate");
		add(changes, Icons.DISPLAY_PORT.get(), "interface");

		addPatchNotes(changeInfos);
	}

	//reads assets/custom/patch_notes.txt, format and rules in docs/fork/PATCH_NOTES.md
	private static void addPatchNotes( ArrayList<ChangeInfo> changeInfos ){
		int offset = Messages.lang() == Languages.SPANISH ? 1 : 3;
		ChangeInfo day = null;
		for (String line : Gdx.files.internal(Assets.Custom.PATCH_NOTES).readString("UTF-8").split("\\r?\\n")){
			line = line.trim();
			if (line.isEmpty() || line.startsWith("#")) continue;

			if (line.startsWith("==")){
				day = new ChangeInfo( date(line.substring(2).trim()), true, "" );
				day.hardlight(Window.TITLE_COLOR);
				changeInfos.add(day);
				continue;
			}

			String[] parts = line.split("\\s*\\|\\s*");
			//a badly written line is skipped, it must never break the menu
			if (day == null || parts.length < 5) continue;
			day.addButton( new ChangeButton( icon(parts[0]), parts[offset], parts[offset+1].replace("\\n", "\n") ));
		}
	}

	private static String date( String iso ){
		try {
			return new SimpleDateFormat("d MMM yyyy", Messages.locale())
					.format(new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).parse(iso));
		} catch (ParseException e){
			return iso;
		}
	}

	//"ICON <name in Icons>" or "ITEM <name in ItemSpriteSheet>"
	private static Image icon( String name ){
		try {
			String[] parts = name.split(" ");
			if (parts[0].equals("ITEM")){
				return new ItemSprite( ItemSpriteSheet.class.getField(parts[1]).getInt(null) );
			}
			return Icons.valueOf(parts[1]).get();
		} catch (Exception e){
			return Icons.CHANGES.get();
		}
	}

	private static void add( ChangeInfo changes, Image icon, String key ){
		changes.addButton( new ChangeButton( icon, Messages.get(ForkChanges.class, key), Messages.get(ForkChanges.class, key + "_desc")));
	}
}
