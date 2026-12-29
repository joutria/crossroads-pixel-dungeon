package com.shatteredpixel.shatteredpixeldungeon.fork.cutscene;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.NpcSprites;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;

/** The lost adventurer reaches the stairs down, remembers why they came, and goes home. */
public class AdventurerScene {

	private static final String[] STAIRS = {
			"###############",
			"###D###X###D###",
			"###....,....###",
			"##..,.....\"..##",
			"#......,......#",
			"#.\"..........,#",
			"##....,..\"...##",
			"###.........###",
			"######...######",
			"######...######"};

	private static final String[] VILLAGE = {
			"GGGGGGGGGGGGGGG",
			"G####\"\"\"\"\"####G",
			"G#D+#\"\"G\"\"#+D#G",
			"G\"\".\"\"\"\"\"\"\".\"\"G",
			"G\"\".,...,..,\"\"G",
			"GG\"\"\"\".,\"\"\"\"\"GG",
			"G\"\"\"\"\"..\"\"\"\"\"\"G",
			"GG\"\"\"\",.\"\"\"\"GGG",
			"GGGGG\"..\"GGGGGG",
			"GGGGGG.,GGGGGGG"};

	public static Script script( HeroClass cls, int tier ){
		Script s = new Script( AdventurerScene.class );
		s.fade( 0, 1, 0 );
		stairs( s, cls, tier, 9 );
		s.fade( 0, 0, 1.2f );
		s.go( "hero", 8, 4, 2 ).walk( "lost", 6, 4, 1.7f );
		s.narrate( "intro" );
		s.emote( "lost", Icons.ALERT.get() ).pause( 0.8f );
		s.say( "lost", "lost_1" );
		s.fade( 0xFFFFFF, 1, 1f );

		//before the dungeon
		s.clear().tint( DreamScene.DAY, 0.12f, 0 ).place( Assets.Environment.TILES_SEWERS, 0, VILLAGE ).look( 7, 4 );
		s.enter( "lost", new NpcSprites.Adventurer(), "lost", 6, 5 ).face( "lost", true );
		s.enter( "mother", new Role.HeroLook( HeroClass.DUELIST, 1 ), "mother", 9, 4 ).face( "mother", false );
		s.enter( "child", new Role.HeroLook( HeroClass.ROGUE, 0 ), null, 10, 5 ).face( "child", false );
		s.then( c -> c.role( "child" ).sprite.scale.set( 0.75f ) );
		s.fade( 0xFFFFFF, 0, 1f );
		s.narrate( "village" );
		s.say( "mother", "mother_1" );
		s.say( "lost", "lost_2" );
		s.go( "lost", 6, 9, 2 ).pause( 1.2f ).emote( "child", Icons.LOST.get() ).pause( 0.8f );
		s.fade( 0, 1, 1f );

		stairs( s, cls, tier, 4 );
		s.fade( 0, 0, 1f );
		s.say( "lost", "lost_3" );
		s.walk( "lost", 7, 5, 1.5f ).face( "lost", true ).pause( 0.4f );
		s.say( "lost", "lost_4" );
		s.go( "lost", 7, 9, 1.8f ).pause( 1.6f ).then( c -> c.role( "lost" ).fade( 0, 0.6f ) ).pause( 0.7f );
		s.narrate( "end" );
		return s.fade( 0, 1, 1.2f );
	}

	private static void stairs( Script s, HeroClass cls, int tier, int y ){
		s.clear().tint( DreamScene.NIGHT, 0.3f, 0 ).place( Assets.Environment.TILES_CAVES, 0, STAIRS ).look( 7, 4 );
		s.enter( "hero", new Role.HeroLook( cls, tier ), null, y == 9 ? 7 : 8, y ).face( "hero", false );
		s.enter( "lost", new NpcSprites.Adventurer(), "lost", y == 9 ? 7 : 6, y == 9 ? 10 : y ).face( "lost", true );
	}
}
