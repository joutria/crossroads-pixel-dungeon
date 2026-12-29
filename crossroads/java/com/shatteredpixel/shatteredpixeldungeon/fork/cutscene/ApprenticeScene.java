package com.shatteredpixel.shatteredpixeldungeon.fork.cutscene;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.InfectedPatient;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.PlagueDoctor;
import com.shatteredpixel.shatteredpixeldungeon.sprites.WandmakerSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;

/** The Plague Doctor has fallen: his apprentice tells who he was before the dream found him. */
public class ApprenticeScene {

	private static final String[] WARD = {
			"###############",
			"###B#D#B#D#B###",
			"#.............#",
			"#.::..:::..::.#",
			"#.............#",
			"#.............#",
			"#.::..:::..::.#",
			"#.............#",
			"######...######",
			"######...######"};

	private static final int[][] BEDS = {{2, 3}, {12, 3}, {2, 6}, {12, 6}};

	public static Script script( HeroClass cls, int tier ){
		Script s = new Script( ApprenticeScene.class );
		s.fade( 0, 1, 0 );
		ward( s, DreamScene.NIGHT, 0.3f );
		s.enter( "hero", new Role.HeroLook( cls, tier ), null, 7, 4 );
		s.enter( "apprentice", new WandmakerSprite(), "apprentice", 7, 9 );
		s.fade( 0, 0, 1.2f );
		s.narrate( "intro" );
		s.walk( "apprentice", 7, 6, 3 ).walk( "apprentice", 6, 5, 3 ).face( "apprentice", true ).face( "hero", false ).pause( 0.4f );
		s.say( "apprentice", "apprentice_1" );
		s.fade( 0xFFFFFF, 1, 1f );

		//months ago, before he was the Plague Doctor
		ward( s, DreamScene.FIRE, 0.12f );
		s.candle( "lamp", new Candle( null, 7, 3, 3, DreamScene.FIRE, 56, 0.3f ) ).light( "lamp", true );
		s.enter( "doctor", new PlagueDoctor.Sprite(), "doctor", 6, 4 );
		s.enter( "apprentice", new WandmakerSprite(), "apprentice", 8, 5 ).face( "apprentice", false );
		s.fade( 0xFFFFFF, 0, 1f );
		s.narrate( "before" );
		s.walk( "doctor", 4, 4, 2 ).pause( 0.5f ).walk( "doctor", 6, 4, 2 );
		s.say( "doctor", "doctor_1" );
		s.say( "apprentice", "apprentice_2" );
		s.go( "apprentice", 8, 9, 2.5f ).pause( 1.4f ).then( c -> c.role( "apprentice" ).fade( 0, 0.5f ) ).pause( 0.6f );
		s.light( "lamp", false ).tint( DreamScene.AMULET, 0.4f, 1.5f ).sound( Assets.Sounds.GHOST, 0.6f, 0.7f ).pause( 1.2f );
		s.narrate( "dream" );
		s.amulet( "amulet" );
		s.emote( "doctor", Icons.ALERT.get() ).pause( 0.9f );
		s.then( DreamScene.darken( "doctor" ) ).pause( 0.6f );
		s.say( "doctor", "doctor_2" );
		s.fade( 0, 1, 1f );

		ward( s, DreamScene.NIGHT, 0.3f );
		s.enter( "hero", new Role.HeroLook( cls, tier ), null, 7, 4 ).face( "hero", false );
		s.enter( "apprentice", new WandmakerSprite(), "apprentice", 6, 5 ).face( "apprentice", true );
		s.candle( "lamp", new Candle( null, 7, 3, 3, DreamScene.FIRE, 56, 0.3f ) );
		s.fade( 0, 0, 1f );
		s.say( "apprentice", "apprentice_3" );
		s.light( "lamp", true ).tint( DreamScene.DAY, 0.15f, 1.5f ).pause( 1f );
		s.say( "apprentice", "apprentice_4" );
		return s.fade( 0, 1, 1.2f );
	}

	private static void ward( Script s, int light, float amount ){
		s.clear().tint( light, amount, 0 ).place( Assets.Environment.TILES_PRISON, 0, WARD ).look( 7, 5 );
		for (int i = 0; i < BEDS.length; i++) s.enter( "p" + i, new InfectedPatient.Sprite(), null, BEDS[i][0], BEDS[i][1] ).face( "p" + i, BEDS[i][0] < 7 );
	}
}
