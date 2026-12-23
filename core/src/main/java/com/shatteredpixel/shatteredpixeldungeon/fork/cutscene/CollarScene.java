package com.shatteredpixel.shatteredpixeldungeon.fork.cutscene;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ElmoParticle;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GnollExileSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GnollSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;

/** The Hunter's last contract: whose collar the beast was wearing, and why his tribe went down without him. */
public class CollarScene {

	private static final String[] CAVE = {
			"###############",
			"###D######D####",
			"##..\"\"...,...##",
			"#..\",......\"..#",
			"#.......,..\"\".#",
			"#.\"..,......\".#",
			"##\"\"......,..##",
			"###,......\"####",
			"###############"};

	private static final String[] CAMP = {
			"###############",
			"####D##X##D####",
			"##::..,.,..::##",
			"#.::.......::.#",
			"#.,...\"......,#",
			"#.....,*......#",
			"#::.......,.::#",
			"#::..\"......::#",
			"##...........##",
			"###############"};

	private static final int[][] TRIBE = {{5, 4}, {9, 4}, {5, 7}, {9, 7}};

	public static Script script( HeroClass cls, int tier ){
		Script s = new Script( CollarScene.class );
		s.fade( 0, 1, 0 );
		cave( s, cls, tier );
		s.fade( 0, 0, 1.2f );
		s.narrate( "intro" );
		s.walk( "hero", 8, 5, 2 ).pause( 0.3f );
		s.say( "hunter", "hunter_1" ).say( "hunter", "hunter_2" );
		s.fade( 0xFFFFFF, 1, 1f );

		//years ago
		s.clear().tint( DreamScene.FIRE, 0.12f, 0 ).place( Assets.Environment.TILES_CAVES, 0, CAMP ).look( 7, 5 );
		s.candle( "fire", new Candle( null, 7, 5, 8, DreamScene.FIRE, 60, 0.28f ) ).light( "fire", true );
		for (int i = 0; i < TRIBE.length; i++) s.enter( "g" + i, new GnollSprite(), null, TRIBE[i][0], TRIBE[i][1] ).face( "g" + i, TRIBE[i][0] < 7 );
		s.enter( "brother", new GnollSprite(), "brother", 7, 3 );
		s.enter( "hunter", new GnollExileSprite(), "hunter", 8, 7 ).face( "hunter", false );
		s.fade( 0xFFFFFF, 0, 1f );
		s.narrate( "camp" );
		s.tint( DreamScene.AMULET, 0.35f, 1.5f ).sound( Assets.Sounds.GHOST, 0.6f, 0.7f ).pause( 1f );
		s.amulet( "amulet" );
		for (int i = 0; i < TRIBE.length; i++) s.emote( "g" + i, Icons.ALERT.get() );
		s.pause( 0.8f );
		s.say( "brother", "brother_1" );
		s.say( "hunter", "hunter_3" );
		//all of them go down but one
		s.go( "brother", 7, 2, 1.5f ).pause( 0.8f ).then( c -> c.role( "brother" ).fade( 0, 0.6f ) );
		for (int i = 0; i < TRIBE.length; i++){
			final String id = "g" + i;
			s.walk( id, 7, 3, 4 ).go( id, 7, 2, 3 ).then( c -> c.role( id ).fade( 0, 0.4f ) );
		}
		s.light( "fire", false ).tint( DreamScene.NIGHT, 0.45f, 1.5f ).pause( 1.4f );
		s.narrate( "alone" );
		s.fade( 0, 1, 1f );

		cave( s, cls, tier );
		s.then( c -> { c.role( "hero" ).x = 8; c.role( "hero" ).y = 5; } );
		s.fade( 0, 0, 1f );
		s.say( "hunter", "hunter_4" );
		s.light( "fire", true ).then( c -> c.sparkle( ElmoParticle.FACTORY, 7, 4, 12 ) ).sound( Assets.Sounds.CHARMS, 0.4f, 0.8f ).pause( 1f );
		s.say( "hunter", "hunter_5" );
		return s.fade( 0, 1, 1.2f );
	}

	private static void cave( Script s, HeroClass cls, int tier ){
		s.clear().tint( DreamScene.NIGHT, 0.3f, 0 ).place( Assets.Environment.TILES_CAVES, 0, CAVE ).look( 7, 4 );
		s.candle( "fire", new Candle( null, 7, 4, 6, DreamScene.FIRE, 50, 0.28f ) );
		s.enter( "hunter", new GnollExileSprite(), "hunter", 5, 4 ).face( "hunter", true );
		s.enter( "hero", new Role.HeroLook( cls, tier ), null, 9, 7 ).face( "hero", false );
	}
}
