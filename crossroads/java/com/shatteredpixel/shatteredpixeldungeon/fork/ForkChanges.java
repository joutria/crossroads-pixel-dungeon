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
import com.shatteredpixel.shatteredpixeldungeon.scenes.ChangesScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.ui.changelist.ChangeButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.changelist.ChangeInfo;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Locale;

/**
 * Our part of the changes screen, laid out like SPD's own notes: one header per version, then its
 * small updates, new content, changes and fixes. A separate tab sums up what this game adds to SPD.
 */
public class ForkChanges {

	//tab indexes in ChangesScene, SPD's own tabs are 0 to 8
	public static final int TAB = 100; //the current major version, v2
	public static final int TAB_OLD = 101; //v0, before the game had its own name
	public static final int TAB_SUMMARY = 102;
	public static final int TAB_V1 = 103;

	public static boolean isForkTab( int tab ){
		return tab >= TAB && tab <= TAB_V1;
	}

	//how ChangesScene makes the button of a tab: gives back where the next one goes
	public interface TabMaker {
		float add( int tab, String text, float left, float width );
	}

	//ChangesScene: our versions have their own row of tabs, and SPD's are narrower to fit the way back to ours
	public static void tabs( int selected, TabMaker maker, float left ){
		if (!isForkTab(selected)){
			left = maker.add(TAB, "<-Crossroads", left, 57);
			left = maker.add(0, "v4", left, 16);
			left = maker.add(1, "v3", left, 16);
			left = maker.add(2, "v2", left, 16);
			left = maker.add(3, "v1", left, 16);
			maker.add(4, "v0->", left, 28);
			return;
		}
		left = maker.add(TAB, "v2", left, 16);
		left = maker.add(TAB_V1, "v1", left, 16);
		left = maker.add(TAB_OLD, "v0", left, 16);
		left = maker.add(TAB_SUMMARY, Messages.get(ForkChanges.class, "tab_summary"), left, 44);
		maker.add(0, "Shattered->", left, 55);
	}

	public static void addAllChanges( ArrayList<ChangeInfo> changeInfos, int tab ){
		if (tab == TAB_SUMMARY)     addSummary(changeInfos);
		else                        addPatchNotes(changeInfos, tab == TAB_OLD ? "v0." : tab == TAB_V1 ? "v1." : "v2.");
	}

	private static void addSummary( ArrayList<ChangeInfo> changeInfos ){
		ChangeInfo changes = new ChangeInfo( Messages.get(ForkChanges.class, "title"), true, Messages.get(ForkChanges.class, "intro"));
		changes.hardlight(Window.TITLE_COLOR);
		changeInfos.add(changes);

		add(changes, Icons.STAIRS.get(), "regions");
		add(changes, Icons.STAIRS_CHASM.get(), "zones");
		add(changes, new ItemSprite(ForkItemSprites.FORK_GRIMOIRE), "classes");
		add(changes, new ItemSprite(ForkItemSprites.FORK_ROYAL_CROWN), "mods");
		add(changes, Icons.TALENT.get(), "styles");
		add(changes, Icons.STAIRS_SECRETS.get(), "abyss");
		add(changes, new ItemSprite(ForkItemSprites.FORK_WHISTLE), "allies");
		add(changes, new ItemSprite(ItemSpriteSheet.AMULET), "story");
		add(changes, new ItemSprite(ForkItemSprites.FORK_RELIC), "npcs");
		add(changes, new ItemSprite(ForkItemSprites.WAND_BLINK), "items");
		add(changes, new ItemSprite(ForkItemSprites.FORK_GEM_RUBY), "gems");
		add(changes, new ItemSprite(ForkItemSprites.FORK_BOOK_FIRE), "crossmods");
		add(changes, Icons.SKULL.get(), "enemies");
		add(changes, Icons.COMPASS.get(), "living");
		add(changes, new ItemSprite(ForkItemSprites.FORK_FISHING_ROD), "fate");
		add(changes, Icons.CHALLENGE_COLOR.get(), "runs");
		add(changes, Icons.DISPLAY_PORT.get(), "interface");
	}

	//reads assets/custom/patch_notes.txt, format and rules in docs/fork/PATCH_NOTES.md
	private static void addPatchNotes( ArrayList<ChangeInfo> changeInfos, String major ){
		int lang = Messages.lang() == Languages.SPANISH ? 0 : 1;
		ChangeInfo section = null;
		boolean skip = true;
		for (String line : lines()){

			if (line.startsWith("==")){
				if (skip) continue;
				section = section( line.substring(2).trim() );
				changeInfos.add(section);

			} else if (line.startsWith("=")){
				String[] parts = split(line.substring(1).trim());
				section = null;
				skip = !parts[0].startsWith(major);
				if (skip) continue;
				ChangeInfo version = new ChangeInfo( parts.length < 4 ? parts[0] : parts[0] + ": " + parts[2+lang], true,
						parts.length < 2 ? "" : date(parts[1]) );
				version.hardlight(Window.TITLE_COLOR);
				version.textAsSubtitle();
				changeInfos.add(version);

			} else {
				String[] parts = split(line);
				//a badly written line is skipped, it must never break the menu
				if (section == null || parts.length < 5) continue;
				section.addButton( new ChangeButton( icon(parts[0]), parts[1+2*lang], parts[2+2*lang].replace("\\n", "\n") ));
			}
		}
	}

	//the same names and colors as SPD's sections, anything else is the number of a small update
	private static ChangeInfo section( String name ){
		String title = name;
		int color = Window.TITLE_COLOR;
		switch (name){
			case "new":
				title = Messages.get(ChangesScene.class, "new");
				break;
			case "changes":
				title = Messages.get(ChangesScene.class, "changes");
				color = CharSprite.WARNING;
				break;
			case "fixes":
				title = Messages.get(ChangesScene.class, "bugfixes");
				color = CharSprite.POSITIVE;
				break;
		}
		ChangeInfo section = new ChangeInfo( title, false, null );
		section.hardlight(color);
		return section;
	}

	private static String label;

	//what the menus show: our version and the build, such as "v1.8.1 b270"
	public static String versionLabel(){
		if (label == null){
			String version = currentVersion();
			int build = Game.version == null ? -1 : Game.version.lastIndexOf("-b");
			if (version.isEmpty())  label = "v" + Game.version;
			else                    label = build < 0 ? version : version + " " + Game.version.substring(build+1);
		}
		return label;
	}

	//the newest version in the patch notes, such as "v1.8.1", or an empty text if there is none
	public static String currentVersion(){
		String version = "";
		for (String line : lines()){
			if (line.startsWith("== v"))    return line.substring(3).trim();
			if (line.startsWith("==") || !line.startsWith("=")){
				if (!version.isEmpty())     return version;
			} else {
				version = split(line.substring(1).trim())[0];
			}
		}
		return version;
	}

	private static ArrayList<String> lines(){
		ArrayList<String> lines = new ArrayList<>();
		for (String line : Gdx.files.internal(ForkAssets.Custom.PATCH_NOTES).readString("UTF-8").split("\\r?\\n")){
			line = line.trim();
			if (!line.isEmpty() && !line.startsWith("#")) lines.add(line);
		}
		return lines;
	}

	private static String[] split( String line ){
		return line.split("\\s*\\|\\s*");
	}

	private static String date( String iso ){
		try {
			return new SimpleDateFormat("d MMM yyyy", Messages.locale())
					.format(new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).parse(iso));
		} catch (ParseException e){
			return iso;
		}
	}

	//the picture of an item by its name: ours are in ForkItemSprites, SPD's in ItemSpriteSheet
	public static int itemImage( String name ) throws ReflectiveOperationException {
		try {
			return ForkItemSprites.class.getField(name).getInt(null);
		} catch (NoSuchFieldException e){
			return ItemSpriteSheet.class.getField(name).getInt(null);
		}
	}

	//"ICON <name in Icons>" or "ITEM <name in ForkItemSprites or ItemSpriteSheet>"
	private static Image icon( String name ){
		try {
			String[] parts = name.split(" ");
			if (parts[0].equals("ITEM")){
				return new ItemSprite( itemImage(parts[1]) );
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
