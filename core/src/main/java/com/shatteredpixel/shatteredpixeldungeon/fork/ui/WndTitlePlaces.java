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
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.audio.Sample;

/** Pick what is behind the main menu. */
public class WndTitlePlaces extends Window {

	private static final int GAP = 2;
	private static final int CARD_WIDTH = 42;
	private static final int CARD_HEIGHT = 37;
	private static final int THUMB_WIDTH = 36, THUMB_HEIGHT = 24, THUMBS_PER_ROW = 7;

	//made again by the scene after each change, so it needs a constructor with nothing
	public WndTitlePlaces(){
		super();

		final int cols = PixelScene.landscape() ? 5 : 3;
		final int width = cols*CARD_WIDTH + (cols-1)*GAP;

		RenderedTextBlock title = PixelScene.renderTextBlock( Messages.get(this, "title"), 9 );
		title.hardlight( TITLE_COLOR );
		title.setPos( (width - title.width())/2, GAP );
		PixelScene.align( title );
		add( title );

		RenderedTextBlock body = PixelScene.renderTextBlock( Messages.get(this, "body"), 6 );
		body.maxWidth( width );
		body.setPos( 0, title.bottom() + 2*GAP );
		PixelScene.align( body );
		add( body );

		//same order as the small pictures in thumbs.png
		String[] choices = new String[TitlePlace.values().length + 2];
		choices[0] = TitlePlace.CHANGING;
		choices[1] = TitlePlace.CLASSIC;
		for (TitlePlace p : TitlePlace.values()) choices[p.ordinal() + 2] = p.name();

		float top = body.bottom() + 2*GAP;
		for (int i = 0; i < choices.length; i++){
			Card card = new Card( choices[i], i );
			card.setRect( (i % cols)*(CARD_WIDTH + GAP), top + (i / cols)*(CARD_HEIGHT + GAP), CARD_WIDTH, CARD_HEIGHT );
			add( card );
		}

		resize( width, (int)Math.ceil( top + ((choices.length + cols - 1)/cols)*(CARD_HEIGHT + GAP) - GAP ) );
	}

	public static RedButton button(){
		return new RedButton( Messages.get(WndTitlePlaces.class, "button", TitlePlace.title( TitlePlace.chosen() )), 6 ){
			@Override
			protected void onClick() {
				super.onClick();
				ShatteredPixelDungeon.scene().addToFront( new WndTitlePlaces() );
			}
		};
	}

	private static class Card extends Button {

		private final String choice;
		private final boolean used;

		private final NinePatch bg;
		private final Image thumb;
		private final RenderedTextBlock name;

		Card( String choice, int index ){
			super();
			this.choice = choice;
			used = choice.equals( TitlePlace.chosen() );

			bg = Chrome.get( Chrome.Type.GREY_BUTTON );
			if (used) bg.hardlight( TITLE_COLOR );
			add( bg );

			thumb = new Image( "custom/title/thumbs.png", (index % THUMBS_PER_ROW)*THUMB_WIDTH,
					(index / THUMBS_PER_ROW)*THUMB_HEIGHT, THUMB_WIDTH, THUMB_HEIGHT );
			add( thumb );

			name = PixelScene.renderTextBlock( TitlePlace.title( choice ), 6 );
			if (used) name.hardlight( TITLE_COLOR );
			add( name );
		}

		@Override
		protected void layout(){
			super.layout();
			bg.x = x;
			bg.y = y;
			bg.size( width, THUMB_HEIGHT + 6 );
			thumb.x = x + 3;
			thumb.y = y + 3;
			name.setPos( x + (width - name.width())/2f, bg.y + bg.height() + 1 );
			PixelScene.align( name );
		}

		@Override
		protected void onPointerDown(){
			thumb.brightness( 1.3f );
			Sample.INSTANCE.play( Assets.Sounds.CLICK );
		}

		@Override
		protected void onPointerUp(){
			thumb.resetColor();
		}

		@Override
		protected void onClick(){
			if (used) return;
			TitlePlace.choose( choice );
			ShatteredPixelDungeon.seamlessResetScene();
		}

		@Override
		protected String hoverText(){
			return TitlePlace.title( choice );
		}
	}
}
