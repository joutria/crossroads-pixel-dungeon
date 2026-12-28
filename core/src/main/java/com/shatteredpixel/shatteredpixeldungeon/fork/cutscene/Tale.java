package com.shatteredpixel.shatteredpixeldungeon.fork.cutscene;

import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.RoseEnding;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Rankings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.fork.farewell.FarewellScene;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.Rival;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.story.AmuletVoice;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkZones;
import com.watabou.utils.GameSettings;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.TreeSet;

/**
 * How a run ended: who the hero was, whom they helped, who stayed below and what waited at home. The last one of
 * each ending is kept between runs, so that the journal can show it again.
 */
public class Tale {

	/** Everyone who can be helped, from the bottom of the dungeon to the top: the ends of the "back_" texts. */
	static final String[] PEOPLE = { "veil", "rival", "chronicler", "alchemist", "volcanic", "hunter", "adventurer", "cold",
			"prisoner", "quarantine", "ash", "tamer", "cisterns" };
	//stands in for the lost adventurer if they died on the way
	static final String DEAD = "adventurer_dead";
	//someone who barely met anyone has not saved everyone
	private static final int CROWD = 5;

	private static final String LAST = "fork_tale_", SAVED = "fork_tale_saved", HEROES = "fork_tale_heroes";

	final HeroClass cls;
	final int tier;
	final List<String> helped, left, home;

	private Tale( HeroClass cls, int tier, List<String> helped, List<String> left, List<String> home ){
		this.cls = cls;
		this.tier = tier;
		this.helped = helped;
		this.left = left;
		this.home = home;
	}

	//who comes out and who stays below, for the windows that tell the ending without a scene
	public List<String> helped(){
		return helped;
	}

	public List<String> left(){
		return left;
	}

	/** The run being played, as if it ended here. */
	public static Tale now(){
		List<String> helped = AmuletVoice.helped(), left = new ArrayList<>();
		TreeSet<String> met = met();
		for (String who : PEOPLE){
			if (helped.contains( who )) continue;
			if (who.equals( "adventurer" ) && ForkQuests.get( "adventurer" ) == 4) left.add( DEAD );
			else if (met.contains( who )) left.add( who );
		}
		//the dried rose: carried out, left in the dungeon or fused
		RoseEnding.addTo( helped, left );
		return new Tale( Dungeon.hero.heroClass, Dungeon.hero.tier(), helped, left, AmuletVoice.homeKeys() );
	}

	//from the keys of the route map: "met_<floor>_<class>"
	private static TreeSet<String> met(){
		TreeSet<String> met = new TreeSet<>();
		for (String key : ForkQuests.keys( "met_" )){
			String[] parts = key.split( "_", 3 );
			if (parts.length < 3) continue;
			switch (parts[2].substring( parts[2].lastIndexOf( '.' ) + 1 )){
				case "SisterAsh":          met.add( "ash" ); break;
				case "Hunter":             met.add( "hunter" ); break;
				case "Chronicler":         met.add( "chronicler" ); break;
				case "Tamer":              met.add( "tamer" ); break;
				case "WanderingAlchemist": met.add( "alchemist" ); break;
				case "Prisoner":           met.add( "prisoner" ); break;
				case "LostAdventurer":     met.add( "adventurer" ); break;
				case "Rival":              if (!Rival.dead()) met.add( "rival" ); break;
				case "ZoneQuestGiver":
					ForkZones.Zone zone = ForkZones.ofBranch( Integer.parseInt( parts[1] ) / 1000 );
					if (zone != null) met.add( zone.id );
					break;
			}
		}
		return met;
	}

	/** The run is over: keeps it for the journal and gives the badges it earned. */
	public static Tale finish( boolean surface ){
		Tale tale = now();
		GameSettings.put( LAST + surface, tale.toString() );

		TreeSet<String> heroes = set( HEROES );
		//runs won before this was counted
		for (HeroClass cls : HeroClass.values()) if (wonBefore( cls )) heroes.add( cls.name() );
		heroes.add( tale.cls.name() );
		GameSettings.put( HEROES, String.join( ",", heroes ) );
		boolean allHeroes = true;
		for (FarewellScene s : FarewellScene.values()) allHeroes &= heroes.contains( s.cls.name() );

		com.shatteredpixel.shatteredpixeldungeon.fork.badges.BadgeGrants.validateStory( surface ? Badges.Badge.ENDING_SURFACE : Badges.Badge.ENDING_USED );
		if (allHeroes) com.shatteredpixel.shatteredpixeldungeon.fork.badges.BadgeGrants.validateStory( Badges.Badge.ALL_HEROES_HOME );
		if (surface){
			TreeSet<String> saved = set( SAVED );
			saved.addAll( RoseEnding.people( tale.helped ) );
			GameSettings.put( SAVED, String.join( ",", saved ) );
			if (RoseEnding.people( tale.left ).isEmpty() && RoseEnding.people( tale.helped ).size() >= CROWD) com.shatteredpixel.shatteredpixeldungeon.fork.badges.BadgeGrants.validateStory( Badges.Badge.SAVED_ALL_RUN );
			if (saved.containsAll( Arrays.asList( PEOPLE ) )) com.shatteredpixel.shatteredpixeldungeon.fork.badges.BadgeGrants.validateStory( Badges.Badge.SAVED_EVERYONE );
		}
		Badges.saveGlobal();
		return tale;
	}

	private static boolean wonBefore( HeroClass cls ){
		for (Badges.Badge b : Badges.Badge.values()){
			if (b.name().equals( "VICTORY_" + cls.name() )) return Badges.isUnlocked( b );
		}
		//SPD has no badge for the fork's heroes
		if (Rankings.INSTANCE.records == null) Rankings.INSTANCE.load();
		for (Rankings.Record r : Rankings.INSTANCE.records) if (r.win && r.heroClass == cls) return true;
		return false;
	}

	/** The last run with that ending; null if there is none. */
	static Tale last( boolean surface ){
		return read( GameSettings.getString( LAST + surface, "" ) );
	}

	@Override
	public String toString(){
		return cls.name() + ";" + tier + ";" + String.join( ",", helped ) + ";" + String.join( ",", left ) + ";" + String.join( ",", home );
	}

	private static Tale read( String text ){
		String[] parts = text.split( ";", -1 );
		if (parts.length != 5) return null;
		try {
			return new Tale( HeroClass.valueOf( parts[0] ), Integer.parseInt( parts[1] ), list( parts[2] ), list( parts[3] ), list( parts[4] ) );
		} catch (IllegalArgumentException e){
			return null;
		}
	}

	private static List<String> list( String text ){
		return text.isEmpty() ? new ArrayList<>() : Arrays.asList( text.split( "," ) );
	}

	private static TreeSet<String> set( String key ){
		return new TreeSet<>( list( GameSettings.getString( key, "" ) ) );
	}
}
