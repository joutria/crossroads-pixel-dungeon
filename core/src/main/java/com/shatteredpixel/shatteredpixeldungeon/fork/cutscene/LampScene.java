package com.shatteredpixel.shatteredpixeldungeon.fork.cutscene;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.NpcSprites;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;

/** The blind pilgrim's lamp is whole again, and they tell which light made them cover their eyes. */
public class LampScene {

	private static final String[] VEIL = {
			"###############",
			"##D###D#D###D##",
			"#..,.......,..#",
			"#.S.........S.#",
			"#...*...,.....#",
			"#.....,.....*.#",
			"#.S.........S.#",
			"#....,........#",
			"###############"};

	private static final String[] ROAD = {
			"#####################",
			"#D##D###D##D###D##D##",
			"#..,......*.....,...#",
			"#.*....,......*.....#",
			"#......*...,......P.#",
			"#..,......*.....,...#",
			"#.....,.....,..*....#",
			"#####################"};

	private static final int LAMP = 0xFFCC77;

	public static Script script( HeroClass cls, int tier ){
		Script s = new Script( LampScene.class );
		s.fade( 0, 1, 0 );
		veil( s, cls, tier );
		s.fade( 0, 0, 1.2f );
		s.narrate( "intro" );
		s.say( "pilgrim", "pilgrim_1" );
		s.light( "lamp", true ).sound( Assets.Sounds.BURNING, 0.4f, 1.2f ).tint( DreamScene.NIGHT, 0.35f, 1.5f ).pause( 1.2f );
		s.say( "pilgrim", "pilgrim_2" );
		s.fade( 0xFFFFFF, 1, 1f );

		//the light that called
		s.clear().tint( DreamScene.NIGHT, 0.4f, 0 ).place( Assets.Environment.TILES_HALLS, 0, ROAD ).look( 5, 4 );
		s.candle( "amulet", new Candle( new ItemSprite( ItemSpriteSheet.AMULET ), 18, 4, 0, DreamScene.AMULET, 44, 0.6f ) ).light( "amulet", true );
		s.enter( "pilgrim", new NpcSprites.Adventurer(), "pilgrim", 1, 4 );
		s.fade( 0xFFFFFF, 0, 1f );
		s.narrate( "road" );
		s.go( "pilgrim", 14, 4, 1.6f ).pan( 13, 4, 4f );
		s.amulet( "amulet" );
		s.say( "pilgrim", "pilgrim_3" );
		s.narrate( "bones" );
		s.emote( "pilgrim", Icons.LOST.get() ).pause( 0.8f );
		s.light( "amulet", false ).tint( 0x000000, 0.75f, 1.5f ).pause( 1.6f );
		s.narrate( "blindfold" );
		s.fade( 0, 1, 1f );

		veil( s, cls, tier );
		s.light( "lamp", true ).tint( DreamScene.NIGHT, 0.35f, 0 );
		s.fade( 0, 0, 1f );
		s.say( "pilgrim", "pilgrim_4" ).say( "pilgrim", "pilgrim_5" );
		return s.fade( 0, 1, 1.2f );
	}

	private static void veil( Script s, HeroClass cls, int tier ){
		s.clear().tint( DreamScene.NIGHT, 0.6f, 0 ).place( Assets.Environment.TILES_HALLS, 0, VEIL ).look( 7, 4 );
		s.candle( "lamp", new Candle( new ItemSprite( ItemSpriteSheet.CANDLE ), 7, 4, 1, LAMP, 48, 0.4f ) );
		s.enter( "pilgrim", new NpcSprites.Adventurer(), "pilgrim", 6, 4 ).face( "pilgrim", true );
		s.enter( "hero", new Role.HeroLook( cls, tier ), null, 8, 5 ).face( "hero", false );
	}
}
