package com.shatteredpixel.shatteredpixeldungeon.fork.cutscene;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.GameMath;
import com.watabou.utils.PointF;
import com.watabou.utils.RectF;

/** Someone in a cutscene: one of the game's sprites, moved around the stage without a character behind it. */
class Role {

	//how far up from the bottom of its tile a character stands, as in the game's raised view
	private static final float RAISE = 6f;
	private static final float HOP = 2f;

	final CharSprite sprite;
	final String name;

	//in tiles
	float x, y;
	private float toX, toY, speed;
	private boolean moving;
	private float walked;

	//0 = unseen, 1 = solid
	private float alpha = 1, toAlpha = 1, alphaSpeed;
	private float lift, liftSpeed;

	Role( CharSprite sprite, String name, float x, float y ){
		this.sprite = sprite;
		this.name = name;
		this.x = x;
		this.y = y;
		sprite.pose( false );
		place();
	}

	void walk( float x, float y, float speed ){
		toX = x;
		toY = y;
		this.speed = speed;
		moving = true;
		if (x != this.x) face( x > this.x );
		sprite.pose( true );
	}

	void face( boolean right ){
		sprite.flipHorizontal = !right;
		sprite.frame( sprite.frame() );
	}

	void fade( float to, float seconds ){
		toAlpha = to;
		alphaSpeed = 1f / seconds;
	}

	void see( float alpha ){
		this.alpha = toAlpha = alpha;
		sprite.alpha( alpha );
	}

	//floats up, tiles per second
	void rise( float speed ){
		liftSpeed = speed;
	}

	boolean moving(){
		return moving;
	}

	void update(){
		if (moving){
			float dx = toX - x, dy = toY - y;
			float left = (float)Math.sqrt( dx * dx + dy * dy );
			float step = speed * Game.elapsed;
			walked += step;
			if (left <= step){
				x = toX;
				y = toY;
				moving = false;
				sprite.pose( false );
			} else {
				x += dx / left * step;
				y += dy / left * step;
			}
		}
		if (alpha != toAlpha){
			float step = alphaSpeed * Game.elapsed;
			alpha += GameMath.gate( -step, toAlpha - alpha, step );
			sprite.alpha( alpha );
		}
		lift += liftSpeed * Game.elapsed;
		place();
	}

	//most of the game's people have no walking frames: they take little hops instead
	private void place(){
		float size = DungeonTilemap.SIZE;
		float hop = moving && !(sprite instanceof HeroLook) ? (float)Math.abs( Math.sin( walked * Math.PI ) ) * HOP : 0;
		sprite.x = x * size + (size - sprite.width()) / 2f;
		sprite.y = (y + 1 - lift) * size - sprite.height() - RAISE - hop;
	}

	//head and shoulders, for the box where they speak
	Image face(){
		Image face = new Image( sprite );
		RectF frame = new RectF( sprite.frame() );
		float shown = Math.min( 1f, SpeechBox.FACE_ROWS / sprite.height() );
		frame.bottom = frame.top + (frame.bottom - frame.top) * shown;
		face.scale = new PointF( 1, 1 ); //a copy shares the scale of the original
		face.flipHorizontal = false;
		face.frame( frame );
		face.alpha( 1 );
		return face;
	}

	/** Any hero, in the clothes of any armor tier. HeroSprite can't be used: it is always the player's. */
	static class HeroLook extends MobSprite {
		HeroLook( HeroClass cls, int tier ){
			super();
			texture( cls.spritesheet() );
			TextureFilm film = new TextureFilm( HeroSprite.tiers(), tier, 12, 15 );
			idle = new Animation( 1, true );
			idle.frames( film, 0, 0, 0, 1, 0, 0, 1, 1 );
			run = new Animation( 14, true );
			run.frames( film, 2, 3, 4, 5, 6, 7 );
			play( idle );
		}

		//lying on the ground, asleep
		void lie(){
			paused = true;
			renderShadow = false;
			originToCenter();
			angle = -90;
		}
	}
}
