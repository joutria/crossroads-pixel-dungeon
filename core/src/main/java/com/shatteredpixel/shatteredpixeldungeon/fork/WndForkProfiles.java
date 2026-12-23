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

import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Image;

/** Pick one of the ready-made sets of switches. What it does is explained before anything changes. */
public class WndForkProfiles extends WndOptions {

	public WndForkProfiles(){
		super( Messages.get(WndForkProfiles.class, "title"),
				Messages.get(WndForkProfiles.class, "body", currentName()),
				names() );
	}

	static String currentName(){
		ForkProfile p = ForkProfile.current();
		return p == null ? Messages.get(WndForkProfiles.class, "custom") : name(p);
	}

	private static String name( ForkProfile p ){
		return Messages.get(ForkProfile.class, p.key);
	}

	private static String[] names(){
		String[] names = new String[ForkProfile.values().length];
		for (ForkProfile p : ForkProfile.values()) names[p.ordinal()] = name(p);
		return names;
	}

	@Override
	protected boolean hasIcon( int index ){
		return true;
	}

	@Override
	protected Image getIcon( int index ){
		return icon(ForkProfile.values()[index]);
	}

	private static Image icon( ForkProfile p ){
		switch (p){
			case COMPLETE: return new ItemSprite(ItemSpriteSheet.AMULET);
			case SIMPLE:   return Icons.get(Icons.BACKPACK_LRG);
			case RELAXED:  return Icons.get(Icons.GRASS);
			case HARD:     return Icons.get(Icons.SKULL);
			case CLASSIC: default: return Icons.get(Icons.STAIRS);
		}
	}

	@Override
	protected void onSelect( int index ){
		final ForkProfile p = ForkProfile.values()[index];
		final int on = p.changes(true), off = p.changes(false);
		String body = Messages.get(ForkProfile.class, p.key + "_desc") + "\n\n";

		if (on + off == 0){
			ShatteredPixelDungeon.scene().addToFront(new WndOptions( icon(p), name(p),
					body + Messages.get(WndForkProfiles.class, "in_use"),
					Messages.get(WndForkProfiles.class, "back") ){
				@Override
				protected void onSelect( int index ){
					onBackPressed();
				}

				@Override
				public void onBackPressed(){
					hide();
					ShatteredPixelDungeon.scene().addToFront(new WndForkProfiles());
				}
			});
			return;
		}

		body += Messages.get(WndForkProfiles.class, "changes", on, off);
		if (ForkProfile.current() == null) body += " " + Messages.get(WndForkProfiles.class, "loses_custom");
		ShatteredPixelDungeon.scene().addToFront(new WndOptions( icon(p), name(p), body,
				Messages.get(WndForkProfiles.class, "use"),
				Messages.get(WndForkProfiles.class, "back") ){
			@Override
			protected void onSelect( int index ){
				if (index == 0){
					p.use();
					WndForkSettings.changed = true;
				} else onBackPressed();
			}

			@Override
			public void onBackPressed(){
				hide();
				ShatteredPixelDungeon.scene().addToFront(new WndForkProfiles());
			}
		});
	}
}
