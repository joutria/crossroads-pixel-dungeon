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

package com.shatteredpixel.shatteredpixeldungeon.fork.hero;

import com.watabou.noosa.Group;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.fork.ui.HudText;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoBuff;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.ColorMath;
import com.watabou.utils.GameMath;
import com.watabou.utils.RectF;

/**
 * The pressure meter in the status pane, right under the health bar. It reuses the health
 * bar's frame and the grey shield strip (tinted), so it needs no art of its own.
 * Violet while calm, orange from 70 (nervous), pulsing at 100. A mark shows where 70 is.
 */
public class PressureBar extends Component {

	//how far the bar pushes the pieces around it in the status pane
	private static final int SHIFT_SMALL = 6;
	private static final int SHIFT_LARGE = 9;

	private static final int WIDTH_SMALL = 45;
	private static final int WIDTH_LARGE = 128;
	//with less room than this (camera cutouts) the old buff icon is used instead
	private static final int MIN_WIDTH = 25;

	private static final int CALM     = 0xA98CFF;
	private static final int NERVOUS  = 0xFF9030;
	private static final int BREAKING = 0xFF4020;
	private static final int PULSE    = 0xFFD060;

	//width of the meter in the current game scene, 0 if there is none
	private static int barWidth = 0;

	//StatusPane.createChildren: null when there is no pressure meter
	public static PressureBar addTo( Group pane, boolean large ){
		if (!shown()) return null;
		PressureBar bar = new PressureBar( large );
		pane.add( bar );
		return bar;
	}

	//GameScene.create, before the status pane is made. The cutout is null or in ui pixels
	public static void setup( boolean large, RectF cutout ){
		barWidth = 0;
		if (!Pressure.active() || com.shatteredpixel.shatteredpixeldungeon.fork.tutorial.Tutorial.in()) return;
		barWidth = large ? WIDTH_LARGE : WIDTH_SMALL;
		if (!large && cutout != null
				&& cutout.left >= 20 && cutout.left < 78 && cutout.right > 30
				&& cutout.top < 13 && cutout.bottom > 7){
			barWidth = Math.min(barWidth, Math.round(cutout.left - 32 + 4));
			if (barWidth < MIN_WIDTH) barWidth = 0;
		}
	}

	public static boolean shown(){
		return barWidth > 0;
	}

	//extra pixels the status pane needs: downward on the small one, upward on the large one
	public static int shift( boolean large ){
		if (!shown()) return 0;
		return large ? SHIFT_LARGE : SHIFT_SMALL;
	}

	private final boolean large;
	private final int fillWidth;

	private final NinePatch frame;
	private final Image fill;
	private final Image mark;
	private final BitmapText text;
	private final Button button;

	private float shownValue = -1;
	private int lastText = -1;
	private float pulse = 0;

	public PressureBar( boolean large ){
		super();
		this.large = large;
		fillWidth = barWidth;

		String asset = Assets.Interfaces.STATUS;

		if (large)  frame = new NinePatch( asset, 29, 81, 12, 13, 4, 0, 4, 0 );
		else        frame = new NinePatch( asset, 29,  1, 53,  8, 3, 0, 6, 0 );
		add( frame );

		if (large)  fill = new Image( asset, 0, 112, WIDTH_LARGE, 7 );
		else        fill = new Image( asset, 50 - fillWidth, 44, fillWidth, 4 );
		add( fill );

		mark = new Image( TextureCache.createSolid( 0xFFFFFFFF ) );
		mark.scale.set( 1, fill.height );
		mark.alpha( 0.5f );
		add( mark );

		text = new BitmapText( PixelScene.pixelFont );
		text.alpha( HudText.alpha() );
		add( text );

		button = new Button(){
			@Override
			protected void onPointerDown() {
				Sample.INSTANCE.play( Assets.Sounds.CLICK );
				frame.brightness( 1.2f );
			}

			@Override
			protected void onPointerUp() {
				frame.resetColor();
			}

			@Override
			protected void onClick() {
				Pressure p = Pressure.get( Dungeon.hero );
				if (p != null) GameScene.show( new WndInfoBuff( p ) );
			}

			@Override
			protected String hoverText() {
				return Messages.titleCase( Messages.get( Pressure.class, "name" ) );
			}
		};
		add( button );
	}

	//x is the left of the meter. On the small pane y is the health frame's last row,
	// on the large one it is the first row of the (raised) health frame
	@Override
	protected void layout() {
		frame.x = x - 1;
		frame.y = y;
		frame.size( fillWidth + (large ? 3 : 2), frame.height );

		fill.x = x;
		fill.y = y + (large ? 13 : 1);

		mark.x = x + Math.round( fillWidth * Pressure.NERVOUS / Pressure.BREAKING );
		mark.y = fill.y;

		if (large)  button.setRect( x, fill.y - 1, 130, 9 );
		//bigger than the bar, to be easy to touch. Buff icons below are made later, so they get their touches first
		else        button.setRect( x - 2, y, fillWidth + 12, 16 );

		layoutText();
	}

	private void layoutText(){
		if (large){
			text.measure();
			text.x = fill.x + (fillWidth - text.width()) / 2f;
			text.y = fill.y;
		} else {
			text.scale.set( PixelScene.align( HudText.scale() ) );
			text.x = fill.x + 1;
			text.y = fill.y + (fill.height - (text.baseLine() + text.scale.y)) / 2f;
			text.y -= 0.001f; //prefer to be slightly higher
		}
		PixelScene.align( text );
	}

	@Override
	public void update() {
		super.update();

		Pressure p = Dungeon.hero == null ? null : Pressure.get( Dungeon.hero );
		float value = p == null ? 0 : p.value();

		//slide to the new value, so that sudden changes can be seen
		if (shownValue < 0) shownValue = value;
		else shownValue += (value - shownValue) * Math.min( 1f, Game.elapsed * 6f );
		fill.scale.x = GameMath.gate( 0, shownValue / Pressure.BREAKING, 1 );

		if (value >= Pressure.BREAKING){
			pulse = (pulse + Game.elapsed) % 1f;
			fill.hardlight( ColorMath.interpolate( BREAKING, PULSE,
					0.5f - 0.5f * (float)Math.cos( pulse * 2 * Math.PI ) ) );
		} else {
			fill.hardlight( value >= Pressure.NERVOUS ? NERVOUS : CALM );
		}

		//rounded down, so that 70 and 100 are only shown when their effects are on
		if (lastText != (int)value){
			lastText = (int)value;
			text.text( lastText + "/" + (int)Pressure.BREAKING );
			layoutText();
		}
	}

	public void alpha( float value ){
		frame.alpha( value );
		fill.alpha( value );
		mark.alpha( 0.5f * value );
		text.alpha( HudText.alpha() * value );
	}
}
