package com.shatteredpixel.shatteredpixeldungeon.fork.cutscene;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternNight;
import com.shatteredpixel.shatteredpixeldungeon.fork.personal.Keepsake;
import com.shatteredpixel.shatteredpixeldungeon.fork.personal.Missions;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.rush.Rush;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GnollExileSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.GameSettings;

import java.util.ArrayList;

/** Every scene of the story, when it has happened, and how the journal lists it. */
public enum StoryScene {

	DREAM, APPRENTICE, ADVENTURER, ALDO, COLLAR, LAMP, MISSION,
	//Lantern Night (fork/lantern): seen once, they can be played again from any run
	LANTERN_OPENING, LANTERN_KITCHEN, LANTERN_GATES, LANTERN_ENDING,
	USED, SURFACE;

	private static final String DREAMT = "fork_scene_dream_", TOLD = "scenes_told";

	/** Whether it is part of what this run has been through; an ending also counts from earlier runs. */
	public boolean happened(){
		switch (this){
			case DREAM:      return DreamScene.has( Dungeon.hero.heroClass );
			case APPRENTICE: return ForkQuests.get( "quarantine" ) == 2;
			case ADVENTURER: return ForkQuests.get( "adventurer" ) == 3;
			case ALDO:       return ForkQuests.finished( "ash3" );
			case COLLAR:     return ForkQuests.finished( "hunter5" );
			case LAMP:       return ForkQuests.finished( "zq_veil" );
			case MISSION:    return Missions.state() > Missions.CHOOSING && DreamScene.has( Dungeon.hero.heroClass );
			case LANTERN_OPENING: case LANTERN_KITCHEN: case LANTERN_GATES: case LANTERN_ENDING:
				return GameSettings.getBoolean( seenKey(), false );
			case USED:       return Tale.last( false ) != null;
			case SURFACE: default: return Tale.last( true ) != null || Badges.isUnlocked( Badges.Badge.HAPPY_END );
		}
	}

	private Script script(){
		HeroClass cls = Dungeon.hero.heroClass;
		int tier = Dungeon.hero.tier();
		switch (this){
			case DREAM:      return DreamScene.script( cls );
			case APPRENTICE: return ApprenticeScene.script( cls, tier );
			case ADVENTURER: return AdventurerScene.script( cls, tier );
			case ALDO:       return AldoScene.script( cls, tier );
			case COLLAR:     return CollarScene.script( cls, tier );
			case LAMP:       return LampScene.script( cls, tier );
			case MISSION:    return MissionScene.script( cls, tier, Missions.state() == Missions.ACCEPTED );
			case LANTERN_OPENING: return LanternScene.opening( cls, tier, LanternNight.year() );
			case LANTERN_KITCHEN: return LanternScene.kitchen( cls, tier );
			case LANTERN_GATES:   return LanternScene.gates( cls, tier, LanternNight.year(), LanternNight.freedThisRun() );
			case LANTERN_ENDING:  return LanternScene.ending( cls, tier, LanternNight.year(), LanternNight.night() );
			case USED:       return EndingScene.used( lastOrNow( false ) );
			case SURFACE: default: return EndingScene.surface( lastOrNow( true ) );
		}
	}

	private static Tale lastOrNow( boolean surface ){
		Tale last = Tale.last( surface );
		return last == null ? Tale.now() : last;
	}

	/** Plays it over the game; if scenes are switched off, goes straight to the ending as if it was skipped. */
	public void play( final Cutscene.Ending ending ){
		Game.runOnRenderThread( () -> {
			if (Game.scene() instanceof PixelScene) Cutscene.play( (PixelScene) Game.scene(), script(), ending );
		} );
	}

	private String seenKey(){
		return "fork_scene_" + name().toLowerCase( java.util.Locale.ENGLISH );
	}

	/** Lantern Night: the first time it comes up, and it is kept as seen for the journal. */
	public void playOnce(){
		GameSettings.put( seenKey(), true );
		play( skipped -> {} );
	}

	/** Shows it again, from the journal. */
	public void replay(){
		Cutscene.play( (PixelScene) Game.scene(), script(), skipped -> {}, true );
	}

	/** The hero's dream, the first time each hero sets out. */
	public static void setOut( final Runnable after ){
		final String key = DREAMT + Dungeon.hero.heroClass.name();
		if (GameSettings.getBoolean( key, false ) || !DREAM.happened()){
			after.run();
			return;
		}
		DREAM.play( skipped -> {
			GameSettings.put( key, true );
			after.run();
		} );
	}

	/** ForkHooks.floorEntered: a run that was already under way learns once where to see what it has missed. */
	public static void floorEntered(){
		if (Dungeon.depth == 1 && Dungeon.branch == 0 && Statistics.deepestFloor <= 1 && !Rush.in()) setOut( () -> {} );
		if (ForkQuests.get( TOLD ) != 0) return;
		for (StoryScene s : values()){
			if (s == DREAM || s == USED || s == SURFACE || !s.happened()) continue;
			ForkQuests.set( TOLD, 1 );
			GLog.p( Messages.get( StoryScene.class, "told" ) );
			return;
		}
	}

	//--- the journal ---

	public static ArrayList<StoryScene> seen(){
		ArrayList<StoryScene> seen = new ArrayList<>();
		for (StoryScene s : values()) if (s.happened()) seen.add( s );
		return seen;
	}

	public String title(){
		return text( "title" );
	}

	public String about(){
		return text( "about" );
	}

	private String text( String what ){
		return Messages.get( StoryScene.class, name().toLowerCase( java.util.Locale.ENGLISH ) + "_" + what );
	}

	public Image icon(){
		switch (this){
			case DREAM:      return Icons.SLEEP.get();
			case APPRENTICE: return new ItemSprite( ItemSpriteSheet.POTION_JADE );
			case ADVENTURER: return new ItemSprite( ItemSpriteSheet.BACKPACK );
			case ALDO:       return new ItemSprite( ItemSpriteSheet.CANDLE );
			case COLLAR:     return new GnollExileSprite();
			case LAMP:       return new ItemSprite( ItemSpriteSheet.TORCH );
			case MISSION:    return new Keepsake().bigIcon();
			case LANTERN_OPENING: case LANTERN_GATES: return new ItemSprite( ForkItemSprites.LANTERN_RED );
			case LANTERN_KITCHEN: return new ItemSprite( ForkItemSprites.LANTERN_DUMPLINGS );
			case LANTERN_ENDING:  return new ItemSprite( ForkItemSprites.LANTERN_PAPER );
			case USED: case SURFACE: default: return new ItemSprite( ItemSpriteSheet.AMULET );
		}
	}
}
