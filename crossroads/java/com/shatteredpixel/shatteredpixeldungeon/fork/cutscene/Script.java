package com.shatteredpixel.shatteredpixeldungeon.fork.cutscene;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

/**
 * What happens in a cutscene, step by step. Steps run one after another; the ones that say so don't
 * wait, so the next one happens at the same time. Positions are in tiles of the stage.
 * Texts are looked up under the class given, and names are the message key of whoever speaks.
 */
public class Script {

	static abstract class Step {
		void start( Cutscene c ){}
		boolean done( Cutscene c ){ return true; }
	}

	interface Action {
		void run( Cutscene c );
	}

	final ArrayList<Step> steps = new ArrayList<>();
	private final Class<?> texts;

	Script( Class<?> texts ){
		this.texts = texts;
	}

	private String txt( String key, Object... args ){
		return Messages.get( texts, key, args );
	}

	//anything else; doesn't wait
	Script then( final Action action ){
		steps.add( new Step(){
			@Override
			void start( Cutscene c ) {
				action.run( c );
			}
		} );
		return this;
	}

	Script pause( final float seconds ){
		steps.add( new Step(){
			private float left = seconds;
			@Override
			boolean done( Cutscene c ) {
				return (left -= Game.elapsed) <= 0;
			}
		} );
		return this;
	}

	//leaves the stage empty; places are added to it with place()
	Script clear(){
		return then( Cutscene::clearStage );
	}

	Script place( final String tex, final int row, final String... rows ){
		return place( tex, StageTiles.waterOf( tex ), row, StageTiles.read( rows ) );
	}

	Script place( final String tex, final String water, final int row, final int[][] rows ){
		return then( c -> c.addPlace( tex, water, row, rows ) );
	}

	Script enter( final String id, final CharSprite sprite, final String name, final float x, final float y ){
		return named( id, sprite, name == null ? null : txt( name ), x, y );
	}

	//with a name that is already in the player's language
	Script named( final String id, final CharSprite sprite, final String name, final float x, final float y ){
		final String shown = name == null ? null : Messages.titleCase( name );
		return then( c -> c.addActor( id, new Role( sprite, shown, x, y ) ) );
	}

	Script candle( final String id, final Candle candle ){
		return then( c -> c.addCandle( id, candle ) );
	}

	Script light( final String id, final boolean on ){
		return then( c -> c.candle( id ).light( on ) );
	}

	Script face( final String id, final boolean right ){
		return then( c -> c.role( id ).face( right ) );
	}

	//starts walking and goes on with the next step
	Script go( final String id, final float x, final float y, final float speed ){
		return then( c -> c.role( id ).walk( x, y, speed ) );
	}

	//walks and waits until they arrive
	Script walk( final String id, final float x, final float y, final float speed ){
		go( id, x, y, speed );
		steps.add( new Step(){
			@Override
			boolean done( Cutscene c ) {
				return !c.role( id ).moving();
			}
		} );
		return this;
	}

	Script look( final float x, final float y ){
		return then( c -> c.look( x, y ) );
	}

	//moves the view slowly and waits for it
	Script pan( final float x, final float y, final float seconds ){
		steps.add( new Step(){
			@Override
			void start( Cutscene c ) {
				c.pan( x, y, seconds );
			}
			@Override
			boolean done( Cutscene c ) {
				return !c.panning();
			}
		} );
		return this;
	}

	//covers the stage with a color, or uncovers it if amount is 0
	Script fade( final int color, final float amount, final float seconds ){
		steps.add( new Step(){
			@Override
			void start( Cutscene c ) {
				c.cover.to( color, amount, seconds );
			}
			@Override
			boolean done( Cutscene c ) {
				return c.cover.done();
			}
		} );
		return this;
	}

	//the light of the place: a color over everything on the stage, while the scene goes on
	Script tint( final int color, final float amount, final float seconds ){
		return then( c -> c.tint.to( color, amount, seconds ) );
	}

	//a picture over someone's head for a moment
	Script emote( final String id, final Image icon ){
		return then( c -> c.emote( id, icon ) );
	}

	Script sound( final String sound, final float volume, final float pitch ){
		return then( c -> Sample.INSTANCE.play( sound, volume, pitch ) );
	}

	Script say( final String id, final String key, final Object... args ){
		return words( id, null, txt( key, args ) );
	}

	//someone who is heard and not seen
	Script voice( final String name, final String key, final Object... args ){
		return words( null, txt( name ), txt( key, args ) );
	}

	//the voice of everyone's dreams, which always says who it is
	Script amulet( final String key, final Object... args ){
		return words( null, Messages.get( Cutscene.class, "amulet" ), txt( key, args ) );
	}

	Script narrate( final String key, final Object... args ){
		return words( null, null, txt( key, args ) );
	}

	//the narrator, with a text that is already in the player's language
	Script read( final String words ){
		return words( null, null, words );
	}

	Script tell( final String id, final String words ){
		return words( id, null, words );
	}

	//as many pages as the box needs; the player taps from one to the next
	private Script words( final String id, final String name, final String words ){
		steps.add( new Step(){
			private Role who;
			private ArrayList<String> pages;
			@Override
			void start( Cutscene c ) {
				who = id == null ? null : c.role( id );
				pages = c.pages( words, who != null, who != null || name != null );
				next( c );
			}
			private void next( Cutscene c ){
				c.speak( who == null ? null : who.face(), who == null ? name : who.name, pages.remove( 0 ) );
			}
			@Override
			boolean done( Cutscene c ) {
				if (c.speaking()) return false;
				if (pages.isEmpty()) return true;
				next( c );
				return false;
			}
		} );
		return this;
	}
}
