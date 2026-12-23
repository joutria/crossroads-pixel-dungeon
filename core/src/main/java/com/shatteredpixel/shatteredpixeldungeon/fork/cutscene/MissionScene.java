package com.shatteredpixel.shatteredpixeldungeon.fork.cutscene;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ElmoParticle;
import com.shatteredpixel.shatteredpixeldungeon.fork.personal.Missions;

import java.util.ArrayList;

/** The end of the hero's own mission: the dream that the Amulet offers, and what comes of the answer. */
public class MissionScene {

	public static Script script( HeroClass cls, int tier, boolean accepted ){
		Script s = new Script( MissionScene.class );
		s.fade( 0, 1, 0 );
		s.narrate( "intro", Missions.about( cls, "title" ) );

		ArrayList<String> people = DreamScene.dream( s, cls, tier, true );
		s.tint( DreamScene.AMULET, 0.22f, 0 ).fade( 0, 0, 1.2f );
		s.read( Missions.about( cls, "dream" ) );
		s.emote( "hero", com.shatteredpixel.shatteredpixeldungeon.ui.Icons.LOST.get() ).pause( 0.8f );
		s.narrate( "answer", Missions.about( cls, accepted ? "accept" : "refuse" ) );
		if (accepted){
			s.tint( DreamScene.AMULET, 0.45f, 1.5f ).sound( Assets.Sounds.GHOST, 0.6f, 0.6f );
			for (String id : people) s.then( DreamScene.darken( id ) ).pause( 0.2f );
		} else {
			s.tint( DreamScene.DAY, 0.15f, 1.5f ).sound( Assets.Sounds.CHARMS, 0.5f, 0.8f );
			for (final String id : people){
				s.then( c -> {
					Role who = c.role( id );
					who.fade( 0.35f, 1.5f );
					c.sparkle( ElmoParticle.FACTORY, who.x, who.y, 8 );
				} ).pause( 0.2f );
			}
		}
		s.read( Missions.about( cls, accepted ? "accepted" : "refused" ) );
		s.fade( accepted ? 0 : 0xFFFFFF, 1, 1f ).fade( 0, 1, 0.5f );
		return s.narrate( accepted ? "end_accepted" : "end_refused", Missions.keepsakeName( cls ) );
	}
}
