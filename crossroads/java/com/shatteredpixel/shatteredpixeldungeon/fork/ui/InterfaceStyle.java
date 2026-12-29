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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.gltextures.TextureSwap;
import com.watabou.noosa.Game;
import com.watabou.utils.ColorMath;
import com.watabou.utils.GameSettings;

import java.util.Locale;

/**
 * How windows, buttons, bars and slots look. A style only swaps pictures and slot colours: every piece stays in the
 * same place, so scenes and windows know nothing about it. The pictures are in custom/styles/ and are made from
 * SPD's by tools/fork/interface_styles.py.
 *
 * A new style is one line here, its colours in that script and its name in the texts (fork.ui.interfacestyle).
 */
public enum InterfaceStyle {

	//slots of the backpack, slots with something you wear, scroll bars
	STONE    ( 0, 0, 0 ),
	DARKEST  ( 0x994A5162, 0x998791A8, 0xFF7F8596 ),
	MARBLE   ( 0x99645C5A, 0x99A89E98, 0xFF9A8F8A ),
	WOOD     ( 0x996B4A30, 0x99AD835A, 0xFF8A5A33 ),
	GOLD     ( 0x99405080, 0x99A08A50, 0xFFB5822A ),
	ARCANE   ( 0x99564A78, 0x999488BC, 0xFF7A69A8 ),
	INFERNAL ( 0x995E403A, 0x99A87058, 0xFF7A4A38 ),
	FLAT     ( 0x99464C56, 0x99818A98, 0xFF6F7884 ),
	CONTRAST ( 0xFF303030, 0xFF686868, 0xFFFFFFFF );

	//the same colours as in SPD: InventorySlot, ScrollingGridPane, WndRanking and others; ScrollPane
	private static final int SLOT  = 0x9953564D;
	private static final int WORN  = 0x9991938C;
	private static final int THUMB = 0xFF7b8073;

	private static final String[] SHEETS = {
			Assets.Interfaces.CHROME, Assets.Interfaces.STATUS, Assets.Interfaces.TOOLBAR, Assets.Interfaces.MENU_BTN,
			Assets.Interfaces.MENU, Assets.Interfaces.BOSSHP, Assets.Interfaces.TALENT_BUTTON };

	private static final String KEY = "fork_interface_style";

	private static InterfaceStyle current = STONE;

	private final int slot, worn, thumb;

	InterfaceStyle( int slot, int worn, int thumb ){
		this.slot = slot;
		this.worn = worn;
		this.thumb = thumb;
	}

	public static InterfaceStyle current(){
		return current;
	}

	//scroll bar of whole windows (WindowScroll): it sits on the frame, so it is lighter than the one of lists
	public int lightThumb(){
		return 0xFF000000 | ColorMath.interpolate( (this == STONE ? THUMB : thumb) & 0xFFFFFF, 0xFFFFFF, 0.6f );
	}

	public String title(){
		return Messages.get( InterfaceStyle.class, id() );
	}

	private String id(){
		return name().toLowerCase( Locale.ENGLISH );
	}

	//one of the interface's pictures as this style has it, whichever style is in use
	public String sheet( String original ){
		if (this == STONE) return TextureSwap.ORIGINAL + original;
		return "custom/styles/" + id() + original.substring( original.lastIndexOf( '/' ) );
	}

	private static InterfaceStyle saved(){
		String name = GameSettings.getString( KEY, STONE.name() );
		for (InterfaceStyle s : values()) if (s.name().equals( name )) return s;
		return STONE;
	}

	//only when no scene is showing
	private void wear(){
		TextureSwap.clear();
		if (this != STONE){
			for (String sheet : SHEETS) TextureSwap.path( sheet, sheet( sheet ) );
			TextureSwap.color( SLOT, slot );
			TextureSwap.color( WORN, worn );
			TextureSwap.color( THUMB, thumb );
			TextureSwap.forgetTextures();
		}
		current = this;
	}

	//at launch, before the first scene
	public static void load(){
		saved().wear();
	}

	//the screen is made again at once with the new look, and its windows are kept
	public void use(){
		GameSettings.put( KEY, name() );
		show();
	}

	//after a backup is restored
	public static void reload(){
		if (saved() != current) saved().show();
	}

	private void show(){
		if (!(ShatteredPixelDungeon.scene() instanceof PixelScene)) return; //at the next launch
		ShatteredPixelDungeon.seamlessResetScene( new Game.SceneChangeCallback() {
			@Override
			public void beforeCreate(){
				wear();
			}

			@Override
			public void afterCreate(){}
		} );
	}
}
