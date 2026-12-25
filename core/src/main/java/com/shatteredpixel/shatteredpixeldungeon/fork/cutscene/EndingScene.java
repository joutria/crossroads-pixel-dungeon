package com.shatteredpixel.shatteredpixeldungeon.fork.cutscene;

import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.AbyssWarrior;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.RoseEnding;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.farewell.FarewellScene;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.Rival;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.NpcSprites;
import com.shatteredpixel.shatteredpixeldungeon.fork.story.AmuletVoice;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BlacksmithSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GhostSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GnollExileSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ImpSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.WandmakerSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.watabou.utils.GameMath;

import java.util.ArrayList;

/**
 * The two ways a run can end, told from what happened in it. Using the Amulet: everyone obeys the hero.
 * Carrying it up: those who were helped come out into the light, the view climbs through the dungeon past
 * everyone who stayed below, and the hero goes home.
 */
public class EndingScene {

	private static final String[] SURFACE = {
			"GGGGGGGGGGGGGGG",
			"GGG\"\"\"\"\"\"\"\"GGGG",
			"GG\"\"\"##D##\"\"\"GG",
			"G\"\"\"\"#,X,#\"\"\"\"G",
			"GG\"\"\"..,..\"\"\"GG",
			"G\"\"\"\"\".,.\"\"\"\"\"G",
			"GG\"\"\"\"\"..\"\"\"\"GG",
			"G\"\"\"\"\".,\"\"\"\"\"\"G",
			"GG\"\"\"\"..\"\"\"\"\"GG",
			"GGGGG\".,\"GGGGGG",
			"GGGGG\",.\"GGGGGG"};

	private static final String[] SEWERS = {
			"###############",
			"#D###D##D###D##",
			"#..E..,...\"\"\".#",
			"#.....\"..~~\".,#",
			"#,.\"\"...~~~~..#",
			"#..\"....~~~~\".#",
			"#.....,..~~\"..#",
			"###############"};

	private static final String[] PRISON = {
			"###############",
			"##D##D#####D###",
			"#.....####.,.##",
			"#.,...#D##...##",
			"#.....L.,.#L###",
			"#...,.#...#...#",
			"#.....###.#.,.#",
			"###############"};

	private static final String[] CAVES = {
			"###############",
			"###D######D####",
			"##..\"\"...,...##",
			"#..\",......\"..#",
			"#.......,..\"\".#",
			"#.\"..,......\".#",
			"##\"\"......,..##",
			"###############"};

	private static final String[] CITY = {
			"###############",
			"#BBBB#D#D#BBBB#",
			"#::::::::::::.#",
			"#:S:::::::::S:#",
			"#:::::P:::::::#",
			"#::::::::::::,#",
			"#.:::::::::::.#",
			"###############"};

	private static final String[] HALLS = {
			"###############",
			"##D###D#D###D##",
			"#..,.......,..#",
			"#.S.........S.#",
			"#...*...,.....#",
			"#.....,.....*.#",
			"#.S.........S.#",
			"###############"};

	/** A stretch of the dungeon that the view goes by, from the top down, and who can be found in it. */
	private enum Zone {
		SEWERS ( Assets.Environment.TILES_SEWERS, EndingScene.SEWERS ),
		PRISON ( Assets.Environment.TILES_PRISON, EndingScene.PRISON ),
		CAVES  ( Assets.Environment.TILES_CAVES, EndingScene.CAVES ),
		CITY   ( Assets.Environment.TILES_CITY, EndingScene.CITY ),
		HALLS  ( Assets.Environment.TILES_HALLS, EndingScene.HALLS );

		final String tiles;
		final String[] rows;

		Zone( String tiles, String[] rows ){
			this.tiles = tiles;
			this.rows = rows;
		}
	}

	//where each one stays, by zone: column and row
	private static Zone zone( String who ){
		switch (who){
			case "veil": case "rival": case RoseEnding.FUSED: return Zone.HALLS;
			case "chronicler": case "alchemist": case "volcanic": return Zone.CITY;
			case "hunter": case "adventurer": case Tale.DEAD: case "cold": return Zone.CAVES;
			case "prisoner": case "quarantine": return Zone.PRISON;
			default: return Zone.SEWERS;
		}
	}

	private static int[] spot( String who ){
		switch (who){
			case "veil":       return new int[]{4, 5};
			case "rival":      return new int[]{9, 4};
			case "chronicler": return new int[]{7, 5};
			case "alchemist":  return new int[]{4, 5};
			case "volcanic":   return new int[]{11, 5};
			case "hunter":     return new int[]{10, 5};
			case "adventurer": case Tale.DEAD: return new int[]{6, 4};
			case "cold":       return new int[]{3, 5};
			case "prisoner":   return new int[]{8, 4};
			case "quarantine": return new int[]{3, 4};
			case "ash":        return new int[]{4, 5};
			case "tamer":      return new int[]{12, 4};
			case RoseEnding.CARRIED: return new int[]{6, 3};
			case RoseEnding.FUSED:   return new int[]{11, 3};
			default:           return new int[]{9, 4};
		}
	}

	private static CharSprite sprite( String who ){
		switch (who){
			case "veil": case "adventurer": return new NpcSprites.Adventurer();
			case "rival":      return new Rival.Sprite();
			case "chronicler": return new NpcSprites.Chronicler();
			case "alchemist":  return new NpcSprites.Alchemist();
			case "volcanic":   return new BlacksmithSprite();
			case "hunter":     return new GnollExileSprite();
			case "cold":       return new ImpSprite();
			case "prisoner":   return new NpcSprites.Prisoner();
			case "quarantine": return new WandmakerSprite();
			case "ash":        return new NpcSprites.Ash();
			case "tamer":      return new NpcSprites.Tamer();
			case RoseEnding.FUSED: return new AbyssWarrior.Sprite();
			default:           return new GhostSprite();
		}
	}

	private static final int ZONE_ROWS = 8;
	//the row of a place that ends up in the middle of the view
	private static final int MIDDLE = 4;
	//people come out of the dungeon in groups that fit on the grass
	private static final int[][] GROUP = {{5, 5}, {9, 5}, {4, 7}, {10, 7}};

	private static final int NIGHT = 0x0A1030, DAY = 0xFFE0A0, AMULET = 0xAA44FF;

	/** Whether it can be told as a scene; otherwise the ending is shown in windows. */
	public static boolean plays( Tale tale ){
		return ForkSettings.on( ForkSettings.Feature.CUTSCENES ) && FarewellScene.of( tale.cls ) != null;
	}

	//--- the Amulet is used ---

	public static Script used( Tale tale ){
		Script s = new Script( EndingScene.class );
		s.fade( 0, 1, 0 );
		s.narrate( "used" );
		ArrayList<String> people = DreamScene.home( s, tale.cls );
		FarewellScene place = FarewellScene.of( tale.cls );
		float x = place.spot( -1 ).x, y = place.spot( -1 ).y;
		s.enter( "hero", new Role.HeroLook( tale.cls, tale.tier ), null, x, y );
		s.tint( AMULET, 0.12f, 0 );
		s.candle( "amulet", new Candle( new ItemSprite( ItemSpriteSheet.AMULET ), x, y - 2, 0, AMULET, 50, 0.4f ) ).light( "amulet", true );
		s.fade( 0, 0, 1.5f ).pause( 0.6f );
		s.amulet( "granted" );
		s.tint( AMULET, 0.35f, 1.5f ).sound( Assets.Sounds.GHOST, 0.6f, 0.6f );
		for (final String id : people){
			s.then( c -> {
				Role who = c.role( id );
				who.sprite.tint( 0.5f, 0.1f, 0.8f, 0.45f );
				who.face( who.x < x );
			} ).emote( id, Icons.ALERT.get() ).pause( 0.25f );
		}
		s.pause( 0.6f );
		s.read( AmuletVoice.txt( "use_" + name( tale ) ) );
		s.emote( "hero", Icons.LOST.get() ).pause( 0.8f );
		s.narrate( "trick" );
		s.fade( 0, 1, 1.5f );
		return s.narrate( "rodney" ).narrate( "again" );
	}

	//--- the Amulet is carried up ---

	public static Script surface( Tale tale ){
		Script s = new Script( EndingScene.class );

		//out into the light
		s.fade( 0xFFFFFF, 1, 0 ).tint( DAY, 0.12f, 0 );
		s.place( Assets.Environment.TILES_SEWERS, 0, SURFACE ).look( 7, 5 );
		s.enter( "hero", new Role.HeroLook( tale.cls, tale.tier ), null, 7, 3 );
		s.fade( 0xFFFFFF, 0, 1.5f );
		s.walk( "hero", 7, 7, 2 ).pause( 0.4f );
		s.candle( "amulet", new Candle( new ItemSprite( ItemSpriteSheet.AMULET ), 7, 6, 0, AMULET, 30, 0.4f ) ).light( "amulet", true ).pause( 0.8f );
		s.narrate( "surface" ).narrate( "yog" );
		s.light( "amulet", false ).sound( Assets.Sounds.GHOST, 0.4f, 0.5f ).pause( 0.8f );
		s.narrate( "silent" );

		//those who can go home
		if (tale.helped.isEmpty()){
			s.read( AmuletVoice.txt( "back_nobody" ) );
		} else {
			s.emote( "hero", Icons.ALERT.get() ).narrate( "helped" );
			for (int i = 0; i < tale.helped.size(); i++){
				if (i > 0 && i % GROUP.length == 0) leave( s, tale, i );
				comesOut( s, tale.helped.get( i ), GROUP[i % GROUP.length] );
			}
		}

		//and those who can't
		if (!tale.left.isEmpty()){
			s.narrate( "left" ).fade( 0, 1, 1.2f );
			below( s, tale );
		} else {
			if (!tale.helped.isEmpty()) s.narrate( "all_out" );
			s.fade( 0, 1, 1.2f );
		}

		//home
		ArrayList<String> people = DreamScene.home( s, tale.cls );
		FarewellScene place = FarewellScene.of( tale.cls );
		s.tint( DAY, 0.12f, 0 ).enter( "hero", new Role.HeroLook( tale.cls, tale.tier ), null, place.spot( -1 ).x, place.spot( -1 ).y );
		s.fade( 0, 0, 1.2f );
		s.narrate( "home" );
		for (String id : people) s.emote( id, Icons.ALERT.get() ).pause( 0.2f );
		s.pause( 0.6f );
		for (String key : tale.home) s.read( AmuletVoice.txt( key ) );
		s.fade( 0, 1, 1.5f );
		return s.narrate( "end" );
	}

	private static String name( Tale tale ){
		return tale.cls.name().toLowerCase( java.util.Locale.ENGLISH );
	}

	private static void comesOut( Script s, final String who, int[] at ){
		s.enter( who, sprite( who ), null, 7, 3 ).then( c -> {
			c.role( who ).see( 0 );
			c.role( who ).fade( 1, 0.5f );
		} );
		s.walk( who, 7, 4, 3 ).walk( who, at[0], at[1], 3 ).face( who, at[0] < 7 );
		s.read( AmuletVoice.txt( "back_" + who ) );
	}

	//makes room on the grass for the next ones
	private static void leave( Script s, Tale tale, int next ){
		for (int i = next - GROUP.length; i < next; i++){
			final String who = tale.helped.get( i );
			int[] at = GROUP[i % GROUP.length];
			s.go( who, at[0] < 7 ? 1 : 13, at[1] + 2, 3 ).then( c -> c.role( who ).fade( 0, 1f ) );
		}
		s.pause( 1.2f );
	}

	private static void below( Script s, Tale tale ){
		//only the zones where someone stayed, one under another
		ArrayList<Zone> zones = new ArrayList<>();
		for (Zone z : Zone.values()){
			for (String who : tale.left){
				if (zone( who ) == z && !zones.contains( z )) zones.add( z );
			}
		}
		s.clear().tint( NIGHT, 0.35f, 0 );
		for (int i = zones.size() - 1; i >= 0; i--) s.place( zones.get( i ).tiles, i * ZONE_ROWS, zones.get( i ).rows );
		for (String who : tale.left){
			int[] at = spot( who );
			int y = zones.indexOf( zone( who ) ) * ZONE_ROWS + at[1];
			if (who.equals( Tale.DEAD )) s.candle( who, new Candle( new ItemSprite( ItemSpriteSheet.TOMB ), at[0], y, 0, DAY, 24, 0.3f ) );
			else {
				s.candle( who, new Candle( null, at[0], y, 0, DAY, 24, 0.3f ) );
				s.enter( who, sprite( who ), null, at[0], y );
			}
		}
		boolean first = true;
		for (String who : tale.left){
			int[] at = spot( who );
			float x = GameMath.gate( 5, at[0], 9 );
			int y = zones.indexOf( zone( who ) ) * ZONE_ROWS + MIDDLE;
			if (first) s.look( x, y ).fade( 0, 0, 1.2f );
			else s.pan( x, y, 2f );
			first = false;
			s.light( who, true ).pause( 0.6f );
			s.read( AmuletVoice.txt( "below_" + who ) );
			s.light( who, false );
		}
		s.fade( 0, 1, 1.2f );
	}
}
