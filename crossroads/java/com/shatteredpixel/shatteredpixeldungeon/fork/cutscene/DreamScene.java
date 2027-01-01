package com.shatteredpixel.shatteredpixeldungeon.fork.cutscene;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.fork.farewell.FarewellScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GnollSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.watabou.utils.Point;

import java.util.ArrayList;

/**
 * The dream that calls each hero down, the night before leaving. What it shows is the hero's farewell place
 * with everything put right; a new hero needs one there and the texts night_, dream_, said_, promise_ and why_.
 */
public class DreamScene {

	private static final String[] CAMP = {
			"GGGGGGGGGGGGGGG",
			"GGGG\"\"GGG\"GGGGG",
			"GG\"\"\"\"\"\"\"\"\"\"\"GG",
			"GG\"\"\"\"\"\"\"\"\"\"\"\"G",
			"G\"\"\"\"\".,.\"\"\"\"GG",
			"GG\"\"\"\",*,\"\"\"\"\"G",
			"G\"\"\"\"\".,.\"\"\"\"GG",
			"GG\"\"\"\"\"\"\"\"\"\"\"GG",
			"GGG\"\"\"\"\".\"\"\"GGG",
			"GGGGGG\".,\"GGGGG",
			"GGGGGGG\".\"GGGGG"};

	//the Exile's: nobody from the city comes to the farewell
	private static final String[] HOUSE = {
			"###########",
			"#BB#D#D#BB#",
			"#:::::::::#",
			"#:::::::::#",
			"#::::P::::#",
			"#:::::::::#",
			"#:::::::::#",
			"#:::::::::#",
			"#:::::::::#",
			"###########"};

	static final int NIGHT = 0x081040, FIRE = 0xFF9944, AMULET = 0xAA44FF, DAY = 0xFFDD99;
	private static final int WARM = 0xFFD070;

	//the Warrior's company: where each one sits and the armor they wear
	private static final HeroClass[] COMPANY = { HeroClass.ROGUE, HeroClass.EXILE, HeroClass.DUELIST, HeroClass.HUNTRESS };
	private static final int[][] SEATS = {{5, 4, 3}, {9, 4, 3}, {5, 6, 2}, {9, 6, 4}};
	private static final int[][] RANKS = {{4, 6}, {3, 4}, {7, 4}, {7, 6}};

	public static boolean has( HeroClass cls ){
		return FarewellScene.of( cls ) != null;
	}

	public static Script script( HeroClass cls ){
		Script s = new Script( DreamScene.class );
		final String c = cls.name().toLowerCase( java.util.Locale.ENGLISH );

		//alone, asleep by a fire that has gone out
		s.fade( 0, 1, 0 );
		camp( s, NIGHT, 0.55f );
		final Role.HeroLook sleeper = new Role.HeroLook( cls, 1 );
		s.enter( "hero", sleeper, null, 6, 6 ).then( cut -> sleeper.lie() );
		s.fade( 0, 0, 1.2f );
		s.emote( "hero", Icons.SLEEP.get() ).pause( 0.6f );
		s.narrate( "night" ).narrate( "night_" + c );
		s.fade( 0xFFFFFF, 1, 1f );

		//everything is as it should be
		ArrayList<String> people = dream( s, cls, 1, false );
		s.tint( WARM, 0.12f, 0 ).fade( 0xFFFFFF, 0, 1f );
		s.narrate( "dream_" + c );
		String speaker = speaker( cls );
		s.emote( speaker, Icons.ALERT.get() ).pause( 0.8f );
		s.say( speaker, "said_" + c );
		s.emote( "hero", Icons.LOST.get() ).pause( 0.8f );

		//and it is not them who speak
		Point at = spot( cls, false );
		if (camps( cls, false )) s.light( "fire", false );
		s.tint( AMULET, 0.35f, 1.5f ).pause( 1f );
		s.candle( "amulet", new Candle( new ItemSprite( ItemSpriteSheet.AMULET ), at.x, at.y - 2, 0, AMULET, 40, 0.4f ) ).light( "amulet", true );
		s.sound( Assets.Sounds.GHOST, 0.6f, 0.7f ).pause( 1f );
		s.amulet( "amulet" ).amulet( "promise_" + c );
		for (String id : people) s.then( darken( id ) ).pause( 0.25f );
		s.narrate( "shadows" );
		s.fade( 0xFFFFFF, 1, 0.35f );

		//morning
		camp( s, DAY, 0.12f );
		s.enter( "hero", new Role.HeroLook( cls, 1 ), null, 6, 6 ).face( "hero", true );
		s.pause( 0.4f ).fade( 0xFFFFFF, 0, 1f );
		s.emote( "hero", Icons.ALERT.get() ).pause( 1f );
		s.narrate( "morning" ).narrate( "why_" + c );
		s.go( "hero", 7.5f, 10, 2.5f ).pause( 0.8f );
		return s.fade( 0, 1, 1.2f );
	}

	private static void camp( Script s, int light, float amount ){
		s.clear().tint( light, amount, 0 );
		s.place( Assets.Environment.TILES_CAVES, 0, CAMP ).look( 7, 5 );
		s.candle( "fire", new Candle( null, 7, 5, 8, FIRE, 56, 0.28f ) );
	}

	private static boolean camps( HeroClass cls, boolean mission ){
		return cls == HeroClass.WARRIOR && !mission;
	}

	//where the hero stands in the dream
	static Point spot( HeroClass cls, boolean mission ){
		if (camps( cls, mission )) return new Point( 7, 7 );
		if (cls == HeroClass.EXILE) return new Point( 5, 7 );
		return FarewellScene.of( cls ).spot( -1 );
	}

	/** Sets up what the hero dreams of, now or after their own mission. Returns everyone there but the hero. */
	static ArrayList<String> dream( Script s, HeroClass cls, int tier, boolean mission ){
		ArrayList<String> people = new ArrayList<>();
		if (camps( cls, mission )){
			camp( s, WARM, 0 );
			s.light( "fire", true );
			company( s, people, SEATS );
			s.enter( "captain", new Role.HeroLook( cls, 5 ), "captain", 7, 3 );
			people.add( "captain" );
		} else if (cls == HeroClass.EXILE){
			s.clear().place( Assets.Environment.TILES_CITY, 0, HOUSE ).look( 5, 5 );
			stranger( s, people, new Role.HeroLook( HeroClass.CLERIC, 0 ), "neighbor", 3, 4 );
			stranger( s, people, new Role.HeroLook( HeroClass.DUELIST, 1 ), "neighbor", 7, 4 );
			stranger( s, people, new Role.HeroLook( HeroClass.MAGE, 1 ), "neighbor", 5, 3 );
		} else if (cls == HeroClass.TIME_SHIFTER){
			//those who say goodbye are not the ones he lost
			FarewellScene place = FarewellScene.of( cls );
			s.clear().place( place.tiles(), place.water(), 0, place.scenery() ).look( 5, 5 );
			stranger( s, people, new Role.HeroLook( HeroClass.CLERIC, 1 ), "time_wife", 4, 5 );
			CharSprite son = new Role.HeroLook( HeroClass.ROGUE, 1 );
			son.scale.set( 0.75f );
			stranger( s, people, son, "time_son", 3, 6 );
			stranger( s, people, new Role.HeroLook( HeroClass.SORCERESS, 3 ), "time_sister", 7, 5 );
		} else {
			people = home( s, cls );
			if (cls == HeroClass.WARRIOR) company( s, people, RANKS );
			if (cls == HeroClass.CONJURER) stranger( s, people, new Role.HeroLook( HeroClass.HUNTRESS, 1 ), "next_door", 4, 7 );
			if (cls == HeroClass.GNOLL){
				int[][] places = {{4, 4}, {3, 7}, {7, 6}};
				for (int[] at : places) stranger( s, people, new GnollSprite(), "gnoll", at[0], at[1] );
			}
		}
		Point at = spot( cls, mission );
		s.named( "hero", new Role.HeroLook( cls, tier ), cls.title(), at.x, at.y );
		return people;
	}

	/** The hero's farewell place and the people in it. */
	static ArrayList<String> home( Script s, HeroClass cls ){
		ArrayList<String> people = new ArrayList<>();
		FarewellScene place = FarewellScene.of( cls );
		s.clear().place( place.tiles(), place.water(), 0, place.scenery() ).look( 5, 5 );
		int middle = place.spot( -1 ).x;
		for (int i = 0; i < place.guests(); i++){
			Point at = place.spot( i );
			String id = place.guest( i );
			s.named( id, place.guestSprite( i ), place.guestName( i ), at.x, at.y ).face( id, at.x < middle );
			people.add( id );
		}
		return people;
	}

	private static void company( Script s, ArrayList<String> people, int[][] places ){
		for (int i = 0; i < COMPANY.length; i++){
			stranger( s, people, new Role.HeroLook( COMPANY[i], SEATS[i][2] ), "soldier", places[i][0], places[i][1] );
			s.face( people.get( people.size() - 1 ), i % 2 == 0 );
		}
	}

	private static void stranger( Script s, ArrayList<String> people, CharSprite sprite, String name, int x, int y ){
		String id = "s" + people.size();
		s.named( id, sprite, Messages.get( DreamScene.class, name ), x, y );
		people.add( id );
	}

	//who speaks for all of them; the hero if they are beasts, who only screech
	private static String speaker( HeroClass cls ){
		switch (cls){
			case WARRIOR:     return "captain";
			case MAGE:        return "mage_sister";
			case ROGUE:       return "rogue_collector";
			case HUNTRESS:    return "huntress_grandmother";
			case DUELIST:     return "duelist_survivor";
			case CLERIC:      return "cleric_brother";
			case SORCERESS:   return "sorceress_sister";
			case EXILE:       return "s2";
			case NECROMANCER: return "necromancer_ghost";
			case ELF:         return "elf_child";
			case GNOLL:       return "gnoll_granny";
			case DOCTOR:      return "doctor_nurse";
			case HIGH_PRIEST: return "high_priest_mother";
			case CONJURER:    return "s3";
			case TIME_SHIFTER: return "s0";
			case DEVOURER:    return "devourer_grandmother";
			case RAT_KING: default: return "hero";
		}
	}

	//someone in the dream turns out to be a shadow
	static Script.Action darken( final String id ){
		return c -> {
			Role who = c.role( id );
			who.sprite.color( 0.12f, 0.04f, 0.2f );
			c.sparkle( ShadowParticle.UP, who.x, who.y, 10 );
		};
	}
}
