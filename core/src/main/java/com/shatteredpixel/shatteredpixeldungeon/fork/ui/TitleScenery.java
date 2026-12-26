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
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.scenes.TitleScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.WelcomeScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.SkinnedBlock;
import com.watabou.noosa.TextureFilm;

import java.util.ArrayList;
import java.util.Calendar;

/**
 * The living background of the menus: three layers that go by at different speeds, day and night, and the
 * creatures of the place walking past. In its changing mode, a new place comes with each day.
 *
 * Everything is worked out from one clock, so going from menu to menu doesn't restart it. Each layer is a single
 * rectangle with a small picture, much less work than SPD's own background.
 */
public class TitleScenery extends Group {

	//size of the pictures, and where the ground starts in them
	private static final int WIDTH = 512, HEIGHT = 256, FLOOR = 226;

	private static final float DAY = 180; //seconds
	private static final float FADE = 2;
	private static final int GROUND_SPEED = 14;

	private static TitlePlace place;
	private static float clock = -1;
	private static int daysGone;

	private final float width, height;
	//size of the pictures' pixels, always a whole number of the screen's
	private final float px;
	private final float screenPixel;

	private View now, before;
	private final ColorBlock shade;

	/** null when the player prefers SPD's background */
	public static TitleScenery create( float width, float height ){
		if (clock < 0){
			//starts at the time of the player's clock
			Calendar c = Calendar.getInstance();
			clock = DAY * (c.get( Calendar.HOUR_OF_DAY ) + c.get( Calendar.MINUTE )/60f) / 24f;
		}
		if (place == null){
			place = TitlePlace.pick();
			daysGone = (int)(clock / DAY);
		}
		return place == null ? null : new TitleScenery( width, height );
	}

	/** Next time, choose the place again. */
	public static void leave(){
		place = null;
	}

	private TitleScenery( float width, float height ){
		this.width = width;
		this.height = height;
		float zoom = Camera.main.zoom;
		screenPixel = 1 / zoom;
		px = Math.max( 1, (float)Math.ceil( height / HEIGHT * zoom ) / zoom );

		now = new View( place );
		add( now );

		//the other menus have text right on the background
		shade = new ColorBlock( width, height, 0xFF000000 );
		shade.alpha( 0.5f );
		shade.visible = false;
		add( shade );
	}

	@Override
	public synchronized void update(){
		super.update();
		clock += Math.min( Game.elapsed, 0.2f );
		shade.visible = !(Game.scene() instanceof TitleScene || Game.scene() instanceof WelcomeScene);

		if (before == null && (int)(clock / DAY) != daysGone){
			daysGone = (int)(clock / DAY);
			if (TitlePlace.chosen().equals( TitlePlace.CHANGING )){
				place = TitlePlace.pick();
				before = now;
				now = new View( place );
				now.fade = 0;
				addToBack( now );
			}
		}

		//the old place is in front and fades away
		if (before != null){
			now.fade = 1;
			before.fade -= Game.elapsed / FADE;
			if (before.fade <= 0){
				before.killAndErase();
				before.destroy();
				remove( before );
				before.forget();
				before = null;
			} else before.show();
		}
		now.show();
	}

	private static float mod( float a, float b ){
		a %= b;
		return a < 0 ? a + b : a;
	}

	private static float mix( float a, float b, float t ){
		return a + (b - a) * t;
	}

	private float align( float v ){
		return Math.round( v / screenPixel ) * screenPixel;
	}

	/** One place, as it is at this moment of the clock. */
	private class View extends Group {

		private final TitlePlace place;
		private final boolean open; //to the sky

		float fade = 1;

		private final Image night, day, dusk;
		private Image sun, moon;
		private final ArrayList<ColorBlock> stars = new ArrayList<>();
		private final ArrayList<Image> clouds = new ArrayList<>();
		private final SkinnedBlock back, mid, front;
		private final ArrayList<MovieClip> walkers = new ArrayList<>();
		private final ArrayList<TitlePlace.Walker> who = new ArrayList<>();
		private final ColorBlock[] motes = new ColorBlock[16];

		View( TitlePlace place ){
			this.place = place;
			open = place == TitlePlace.SURFACE;

			night = sky( place.night );
			day = sky( place.day );
			dusk = open ? sky( DUSK ) : null;

			if (open){
				for (int i = 0; i < 40; i++){
					ColorBlock star = new ColorBlock( px, px, 0xFFFFFFFF );
					star.x = align( noise( i ) * width );
					star.y = align( noise( i + 100 ) * height * 0.6f );
					stars.add( star );
					add( star );
				}
				sun = heavenly( 0 );
				moon = heavenly( 32 );
				for (int i = 0; i < 4; i++){
					Image cloud = new Image( Assets.Interfaces.SURFACE );
					//as in SurfaceScene
					if (i % 3 == 0)         cloud.frame( 88, 0, 49, 20 );
					else if (i % 3 == 1)    cloud.frame( 88, 20, 49, 22 );
					else                    cloud.frame( 88, 42, 50, 18 );
					cloud.scale.set( px * (i < 2 ? 1 : 2) );
					clouds.add( cloud );
					add( cloud );
				}
			}

			back = layer( "back" );
			mid = layer( "mid" );
			for (TitlePlace.Walker w : place.walkers) addWalker( w );
			front = layer( "front" );

			for (int i = 0; i < motes.length; i++){
				motes[i] = new ColorBlock( px, px, 0xFF000000 | place.airColor );
				add( motes[i] );
			}
		}

		private Image sky( int[] colors ){
			Image sky = new Image( TextureCache.createGradient( colors ) );
			sky.angle = 90;
			sky.x = width;
			sky.scale.set( height / colors.length, width );
			add( sky );
			return sky;
		}

		private Image heavenly( int x ){
			Image img = new Image( "custom/title/sky.png", x, 0, 32, 32 );
			img.scale.set( px );
			add( img );
			return img;
		}

		private SkinnedBlock layer( String name ){
			SkinnedBlock b = new SkinnedBlock( width / px, HEIGHT, place.layer( name ) );
			b.scale.set( px );
			b.y = height - HEIGHT * px;
			add( b );
			return b;
		}

		//null: the last hero played, on the way to the dungeon
		private void addWalker( TitlePlace.Walker w ){
			if (w == null){
				HeroClass cls = GamesInProgress.selectedClass == null ? HeroClass.WARRIOR : GamesInProgress.selectedClass;
				w = new TitlePlace.Walker( cls.spritesheet(), 12, 15, 14, 20, false, 2, 3, 4, 5, 6, 7 );
			}
			MovieClip clip = new MovieClip( w.sheet );
			TextureFilm film = w.sheet.startsWith( "custom" ) || w.speed != 20 || !open ?
					new TextureFilm( clip.texture, w.width, w.height ) :
					new TextureFilm( HeroSprite.tiers(), 1, 12, 15 );
			MovieClip.Animation walk = new MovieClip.Animation( w.fps, true );
			walk.frames( film, w.frames );
			clip.play( walk );
			clip.scale.set( px );
			clip.flipHorizontal = w.speed < 0;
			walkers.add( clip );
			who.add( w );
			add( clip );
		}

		void show(){
			float hour = (clock / DAY) % 1f;            //0 is midnight
			float sunHeight = (float)Math.sin( (hour - 0.25f) * 2 * Math.PI );
			float light = Math.max( 0, Math.min( 1, sunHeight * 2.5f + 0.5f ) );

			night.alpha( fade );
			day.alpha( light * fade );
			if (open){
				float red = Math.max( 0, 1 - Math.abs( sunHeight ) * 3.5f );
				dusk.alpha( red * 0.8f * fade );

				float arc = height * 0.55f;
				sun.x = align( mod( hour - 0.25f, 1 ) * 2 * (width + 32*px) - 32*px );
				sun.y = align( height * 0.62f - Math.max( -0.2f, sunHeight ) * arc );
				moon.x = align( mod( hour - 0.75f, 1 ) * 2 * (width + 32*px) - 32*px );
				moon.y = align( height * 0.62f - Math.max( -0.2f, -sunHeight ) * arc );
				sun.visible = sunHeight > -0.2f;
				moon.visible = sunHeight < 0.2f;
				sun.alpha( fade );
				moon.alpha( fade );

				for (int i = 0; i < stars.size(); i++){
					float twinkle = 0.65f + 0.35f * (float)Math.sin( clock * (1 + noise( i ) * 2) + i );
					stars.get( i ).alpha( (1 - light) * twinkle * fade );
				}
				for (int i = 0; i < clouds.size(); i++){
					Image c = clouds.get( i );
					c.x = align( mod( noise( i + 50 ) * width * 2 - clock * (2 + i), width * 1.5f + c.width() ) - c.width() );
					c.y = align( height * (0.06f + 0.14f * i) );
					c.hardlight( mix( 0.35f, 1, light ), mix( 0.4f, 1 - 0.2f * red, light ), mix( 0.6f, 1 - 0.3f * red, light ) );
					c.alpha( 0.85f * fade );
				}
			}

			move( back, 4, light, open ? 0.35f : 0.6f );
			move( mid, 8, light, open ? 0.4f : 0.65f );
			move( front, GROUND_SPEED, light, open ? 0.45f : 0.7f );

			float across = width / px;
			for (int i = 0; i < walkers.size(); i++){
				TitlePlace.Walker w = who.get( i );
				MovieClip clip = walkers.get( i );
				float at = mod( across * (0.3f + 0.45f * i) + clock * (w.speed - GROUND_SPEED), across + 90 ) - 45;
				float feet = w.flies ? 120 + 14 * (float)Math.sin( clock * 1.3f ) : FLOOR + 3;
				clip.x = align( at * px );
				clip.y = align( height - (HEIGHT - feet + w.height) * px );
				tint( clip, light, open ? 0.5f : 0.75f );
			}

			for (int i = 0; i < motes.length; i++) mote( i, light );
		}

		private void move( SkinnedBlock b, float speed, float light, float dark ){
			float step = screenPixel / px;
			b.offsetTo( Math.round( mod( clock * speed, WIDTH ) / step ) * step, 0 );
			tint( b, light, dark );
		}

		//nights are darker, and blue
		private void tint( Image img, float light, float dark ){
			img.hardlight( mix( dark, 1, light ), mix( dark * 1.05f, 1, light ), mix( Math.min( 1, dark * 1.35f ), 1, light ) );
			img.alpha( fade );
		}

		private void mote( int i, float light ){
			ColorBlock m = motes[i];
			float a = noise( i ), b = noise( i + 30 ), c = noise( i + 60 );
			float sway = (float)Math.sin( clock * (0.4f + c) + i * 2 );
			float x = a * width * 1.2f - clock * GROUND_SPEED * px * (0.5f + 0.5f * c), y = b * height, alpha;
			switch (place.air){
				case SNOW:
					y += clock * (12 + 14 * c) * px;
					alpha = 0.85f;
					break;
				case EMBERS:
					y -= clock * (8 + 14 * c) * px;
					alpha = 0.5f + 0.4f * sway;
					break;
				case FIREFLIES:
					y = height - (34 + 50 * b) * px + sway * 8 * px;
					alpha = (1 - light) * Math.max( 0, (float)Math.sin( clock * (1 + c) + i ) );
					break;
				case DUST: default:
					y += sway * 6 * px + clock * 2 * px;
					alpha = 0.22f + 0.15f * sway;
			}
			m.x = align( mod( x + sway * 4 * px, width * 1.2f ) );
			m.y = align( mod( y, height ) );
			m.alpha( alpha * fade );
		}

		//its pictures won't be needed for a while
		void forget(){
			if (place == TitleScenery.place) return;
			TextureCache.remove( place.layer( "back" ) );
			TextureCache.remove( place.layer( "mid" ) );
			TextureCache.remove( place.layer( "front" ) );
		}
	}

	private static final int[] DUSK = { 0xFF5C4C94, 0xFFFF9050 };

	//always the same number from 0 to 1 for each i
	private static float noise( int i ){
		return mod( (float)Math.sin( i * 12.9898 + 4.1 ) * 437.585f, 1 );
	}
}
