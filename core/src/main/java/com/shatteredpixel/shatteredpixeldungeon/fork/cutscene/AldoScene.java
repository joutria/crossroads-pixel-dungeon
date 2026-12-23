package com.shatteredpixel.shatteredpixeldungeon.fork.cutscene;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ElmoParticle;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.NpcSprites;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;

/** Sister Ash's last quest: who Aldo was, and the candle he always left for the end. */
public class AldoScene {

	private static final String[] SHRINE = {
			"###############",
			"###D##D#D##D###",
			"###S.......S###",
			"###,.P.P.P..###",
			"###...,.....###",
			"###...:::..,###",
			"####,.:::..####",
			"#####.:::.#####",
			"######:::######",
			"######:::######"};

	private static final String[] TEMPLE = {
			"###############",
			"#BB##D###D##BB#",
			"#:::::::::::::#",
			"#:S:P:P:P:P:S:#",
			"#:::::::::::::#",
			"#:::::::::::::#",
			"#S:::::::::::S#",
			"#:::::::::::::#",
			"####:::::::####",
			"######:::######"};

	private static final int FLAME = 0xFFCC77;
	private static final int NIGHT = 0x0A1030, GOLD = 0xFFB040;

	public static Script script( HeroClass cls, int tier ){
		Script s = new Script( AldoScene.class );

		//the shrine, with one candle out
		s.fade( 0, 1, 0 ).tint( NIGHT, 0.4f, 0 );
		s.place( Assets.Environment.TILES_CITY, 0, SHRINE ).look( 7, 5 );
		s.enter( "ash", new NpcSprites.Ash(), "ash", 6, 4 ).face( "ash", true );
		s.enter( "hero", new Role.HeroLook( cls, tier ), null, 7, 9 );
		for (int i = 0; i < 3; i++) s.candle( "c" + i, candle( 5 + 2 * i, 3 ) );
		s.light( "c0", true ).light( "c2", true );
		s.fade( 0, 0, 1.2f );
		s.narrate( "intro" );
		s.walk( "hero", 7, 6, 2.5f ).walk( "hero", 8, 4, 2.5f ).face( "hero", false ).pause( 0.5f );
		s.say( "ash", "ash_1" );
		s.narrate( "ribbon" );
		s.say( "ash", "ash_2" );
		s.fade( 0xFFFFFF, 1, 1f );

		//years ago, in the temple
		s.clear().tint( GOLD, 0.14f, 0 );
		s.place( Assets.Environment.TILES_CITY, 0, TEMPLE ).look( 7, 5 );
		s.enter( "ash", new NpcSprites.Ash(), "ash", 9, 6 ).face( "ash", false );
		s.enter( "aldo", new Role.HeroLook( HeroClass.CLERIC, 1 ), "aldo", 3, 4 );
		for (int i = 0; i < 4; i++) s.candle( "t" + i, candle( 4 + 2 * i, 3 ) );
		s.fade( 0xFFFFFF, 0, 1f );
		s.narrate( "temple" );
		for (int i = 0; i < 3; i++){
			s.walk( "aldo", 4 + 2 * i, 4, 4 ).light( "t" + i, true ).sound( Assets.Sounds.BURNING, 0.3f, 1.4f ).pause( 0.35f );
		}
		s.walk( "aldo", 8, 5, 4 );
		s.say( "aldo", "aldo_1" );
		s.say( "ash", "ash_3" );
		s.emote( "aldo", Icons.ALERT.get() ).pause( 0.6f );
		s.say( "aldo", "aldo_2" );
		s.walk( "aldo", 10, 4, 5 ).light( "t3", true ).sound( Assets.Sounds.BURNING, 0.3f, 1.4f ).pause( 0.9f );

		//the dream finds him too
		s.tint( NIGHT, 0.5f, 2f ).narrate( "dream" );
		for (int i = 0; i < 4; i++) s.light( "t" + i, false ).pause( 0.35f );
		s.sound( Assets.Sounds.GHOST, 0.5f, 0.7f );
		s.amulet( "amulet" );
		s.emote( "aldo", Icons.LOST.get() ).pause( 0.8f );
		s.walk( "aldo", 7, 6, 2 ).go( "aldo", 7, 9, 2 ).pause( 0.9f );
		s.then( c -> c.role( "aldo" ).fade( 0, 0.6f ) );
		s.emote( "ash", Icons.ALERT.get() ).go( "ash", 8, 7, 3 ).pause( 1.2f );
		s.say( "ash", "ash_4" );
		s.fade( 0, 1, 1.2f );
		s.narrate( "lost" );

		//back in the shrine
		s.clear().tint( NIGHT, 0.4f, 0 );
		s.place( Assets.Environment.TILES_CITY, 0, SHRINE ).look( 7, 5 );
		s.enter( "ash", new NpcSprites.Ash(), "ash", 6, 4 ).face( "ash", true );
		s.enter( "hero", new Role.HeroLook( cls, tier ), null, 8, 4 ).face( "hero", false );
		for (int i = 0; i < 3; i++) s.candle( "c" + i, candle( 5 + 2 * i, 3 ) );
		s.light( "c0", true ).light( "c2", true );
		s.fade( 0, 0, 1f );
		s.say( "ash", "ash_5" );
		s.go( "hero", 9, 5, 2.5f ).walk( "ash", 7, 4, 2 ).face( "hero", false ).pause( 0.5f );
		s.light( "c1", true ).sound( Assets.Sounds.BURNING, 0.4f, 1.2f ).tint( NIGHT, 0.15f, 1.5f ).pause( 1.2f );
		s.enter( "ghost", new Role.HeroLook( HeroClass.CLERIC, 1 ), "aldo", 7, 2 );
		s.then( c -> {
			c.role( "ghost" ).see( 0 );
			c.role( "ghost" ).fade( 0.6f, 1.2f );
			c.sparkle( ElmoParticle.FACTORY, 7, 2, 12 );
		} ).sound( Assets.Sounds.CHARMS, 0.4f, 0.8f );
		s.emote( "hero", Icons.ALERT.get() ).pause( 1.3f );
		s.say( "ghost", "aldo_3" );
		s.then( c -> {
			c.role( "ghost" ).rise( 0.6f );
			c.role( "ghost" ).fade( 0, 2f );
			c.sparkle( ElmoParticle.FACTORY, 7, 2, 16 );
		} ).pause( 2.2f );
		s.say( "ash", "ash_6" );
		s.pause( 0.4f ).face( "ash", true );
		s.say( "ash", "ash_7" );
		return s.fade( 0, 1, 1.2f );
	}

	private static Candle candle( int x, int y ){
		return new Candle( new ItemSprite( ItemSpriteSheet.CANDLE ), x, y, 1, FLAME, 28, 0.35f );
	}
}
