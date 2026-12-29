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
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.audio.Sample;

/** Pick how the interface looks. Each card is drawn with its own style, and touching it changes the game at once. */
public class WndInterfaceStyles extends Window {

	private static final int GAP = 2;
	private static final int CARD_WIDTH = 40;
	private static final int CARD_HEIGHT = 46;

	//made again by the scene after each change, so it needs a constructor with nothing
	public WndInterfaceStyles(){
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

		float top = body.bottom() + 2*GAP;
		int i = 0;
		for (InterfaceStyle style : InterfaceStyle.values()){
			Card card = new Card( style );
			card.setRect( (i % cols)*(CARD_WIDTH + GAP), top + (i / cols)*(CARD_HEIGHT + GAP), CARD_WIDTH, CARD_HEIGHT );
			add( card );
			i++;
		}

		RedButton places = WndTitlePlaces.button();
		places.setRect( 0, top + ((i + cols - 1)/cols)*(CARD_HEIGHT + GAP), width, 16 );
		add( places );

		resize( width, (int)Math.ceil( places.bottom() ) );
	}

	//for the settings
	public static RedButton button(){
		RedButton btn = new RedButton( Messages.get(WndInterfaceStyles.class, "button", InterfaceStyle.current().title()), 9 ){
			@Override
			protected void onClick() {
				super.onClick();
				ShatteredPixelDungeon.scene().addToFront( new WndInterfaceStyles() );
			}
		};
		return btn;
	}

	private static class Card extends Button {

		private final InterfaceStyle style;

		private final NinePatch bg, main, second;
		private final Image slot, health, tick;
		private final RenderedTextBlock name;

		Card( InterfaceStyle style ){
			super();
			this.style = style;
			boolean used = style == InterfaceStyle.current();
			String chrome = style.sheet( Assets.Interfaces.CHROME );

			//same pieces as in Chrome, Toolbar and StatusPane
			bg = new NinePatch( chrome, 0, 0, 20, 20, 6 );
			add( bg );
			slot = new Image( style.sheet( Assets.Interfaces.TOOLBAR ), 64, 0, 22, 24 );
			add( slot );
			main = new NinePatch( chrome, 38, 0, 6, 6, 2 );
			add( main );
			second = new NinePatch( chrome, 38, 6, 6, 6, 2 );
			add( second );
			health = new Image( style.sheet( Assets.Interfaces.STATUS ), 22, 40, 28, 4 );
			add( health );

			tick = used ? Icons.get( Icons.CHECKED ) : null;
			if (tick != null) add( tick );

			name = PixelScene.renderTextBlock( style.title(), 6 );
			if (used) name.hardlight( TITLE_COLOR );
			add( name );
		}

		@Override
		protected void layout(){
			super.layout();
			bg.x = x;
			bg.y = y;
			bg.size( width, height );

			slot.x = x + 5;
			slot.y = y + 5;
			main.x = second.x = x + 28;
			main.y = y + 5;
			second.y = y + 16;
			main.size( 8, 10 );
			second.size( 8, 10 );
			health.x = x + 6;
			health.y = y + 30;

			if (tick != null){
				tick.x = slot.x + (slot.width() - tick.width())/2f;
				tick.y = slot.y + (slot.height() - tick.height())/2f;
				PixelScene.align( tick );
			}
			name.setPos( x + (width - name.width())/2f, y + 35 );
			PixelScene.align( name );
		}

		@Override
		protected void onPointerDown(){
			bg.brightness( 1.2f );
			Sample.INSTANCE.play( Assets.Sounds.CLICK );
		}

		@Override
		protected void onPointerUp(){
			bg.resetColor();
		}

		@Override
		protected void onClick(){
			if (style != InterfaceStyle.current()) style.use();
		}

		@Override
		protected String hoverText(){
			return style.title();
		}
	}
}
