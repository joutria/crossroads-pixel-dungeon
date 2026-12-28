/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * Pixel dungeon fork additions
 * Copyright (C) 2026 fork contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */
package com.shatteredpixel.shatteredpixeldungeon.fork.cutscene;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ElmoParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.fork.lantern.Animal;
import com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternNight;
import com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternSprites;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;

import java.util.List;

/**
 * Lantern Night's four scenes: the street when its lights go out, the empty reunion table, the twelve gates, and
 * midnight, when the year turns. Their texts are under fork.cutscene.lanternscene.
 */
public class LanternScene {

	private static final String STREET_TILES = "custom/lantern/tiles_street.png", KITCHEN_TILES = "custom/lantern/tiles_kitchen.png",
			GATES_TILES = "custom/lantern/tiles_gates.png", DEN_TILES = "custom/lantern/tiles_den.png";

	private static final String[] STREET = {
			"#####################",
			"##D####D#####D####D##",
			"#:::::::::::::::::::#",
			"#.S.....,.....,...S.#",
			"#...................#",
			"#..,.....,.....,....#",
			"#.S...........,...S.#",
			"#...................#",
			"#####################"};

	private static final String[] KITCHEN = {
			"###############",
			"##B##D###D##B##",
			"#:::::::::::::#",
			"#:...........:#",
			"#:.P.P.P.P.P.:#",
			"#:...........:#",
			"#:::::::::::::#",
			"#.............#",
			"###############"};

	private static final String[] GATES = {
			"###########################",
			"#D+D+D+D+D+D+D+D+D+D+D+D+D#",
			"#:::::::::::::::::::::::::#",
			"#.........................#",
			"#..,.......,.......,......#",
			"#.........................#",
			"###########################"};

	private static final String[] DEN = {
			"###############",
			"##D#########D##",
			"#:::::::::::::#",
			"#:.S.......S.:#",
			"#:...........:#",
			"#:.....~.....:#",
			"#:.S.......S.:#",
			"#:::::::::::::#",
			"######.+.######"};

	static final int NIGHT = 0x081040, RED = 0xFF3020, GOLD = 0xFFC040, WARM = 0xFFB070;
	//the street's lanterns, from the near end to the far one
	private static final int[] POSTS = { 3, 6, 9, 12, 15, 18 };

	private static class Lines extends Script {

		Lines(){
			super( LanternScene.class );
		}

		@Override
		String txt( String key, Object... args ){
			return Animal.join( super.txt( key, args ) );
		}
	}

	private static Candle red( int x, int y ){
		return new Candle( new ItemSprite( ForkItemSprites.LANTERN_RED ), x, y, 1, RED, 30, 0.45f );
	}

	private static void place( Script s, String tex, String[] rows ){
		s.place( tex, tex.equals( KITCHEN_TILES ) ? Assets.Environment.WATER_PRISON : Assets.Environment.WATER_CITY, 0, StageTiles.read( rows ) );
	}

	/** The last night: the street, Lin, the lights going out, and what Lin gives you. */
	public static Script opening( HeroClass cls, int tier, Animal year ){
		Script s = new Lines();
		s.fade( 0, 1, 0 ).tint( NIGHT, 0.25f, 0 );
		place( s, STREET_TILES, STREET );
		s.look( 6, 4 );
		for (int i = 0; i < POSTS.length; i++) s.candle( "post" + i, red( POSTS[i], 2 ) ).light( "post" + i, true );
		s.enter( "lin", new LanternSprites.LinSprite(), "lin", 6, 4 ).face( "lin", false );
		s.enter( "hero", new Role.HeroLook( cls, tier ), null, 1, 5 );
		s.fade( 0, 0, 1.2f );
		s.narrate( "o_intro" );
		s.walk( "hero", 4, 5, 2.5f ).face( "hero", true ).pause( 0.4f );
		s.say( "lin", "o_lin_1" );
		s.narrate( "o_wind" );
		s.look( 10, 4 );
		for (int i = POSTS.length - 1; i >= 0; i--){
			s.light( "post" + i, false ).sound( Assets.Sounds.PUFF, 0.5f, 0.8f ).pause( 0.35f );
		}
		s.tint( NIGHT, 0.65f, 1.2f ).pause( 0.6f );
		s.sound( Assets.Sounds.CHALLENGE, 0.6f, 0.5f ).pause( 0.8f );
		s.narrate( "o_breath" );
		s.look( 6, 4 );
		s.emote( "lin", Icons.ALERT.get() ).pause( 0.6f );
		s.say( "lin", "o_lin_2" );
		s.candle( "paper", new Candle( new ItemSprite( ForkItemSprites.LANTERN_PAPER ), 5, 4, 1, WARM, 34, 0.5f ) );
		s.light( "paper", true ).sound( Assets.Sounds.BURNING, 0.4f, 1.2f ).tint( NIGHT, 0.45f, 1f ).pause( 0.5f );
		s.say( "lin", "o_lin_3" );
		s.say( "lin", "o_lin_4" );
		s.say( "lin", "o_lin_5", year.title() );
		s.go( "hero", 12, 5, 2.2f ).pan( 11, 4, 2.4f );
		return s.fade( 0, 1, 1.2f );
	}

	/** Lin's family kitchen: the table laid for the reunion dinner, and every chair empty. */
	public static Script kitchen( HeroClass cls, int tier ){
		Script s = new Lines();
		s.fade( 0, 1, 0 ).tint( NIGHT, 0.4f, 0 );
		place( s, KITCHEN_TILES, KITCHEN );
		s.look( 7, 4 );
		s.candle( "hearth", new Candle( null, 12, 2, 6, WARM, 36, 0.4f ) );
		for (int i = 0; i < 5; i++){
			s.candle( "dish" + i, new Candle( new ItemSprite( i % 2 == 0 ? ForkItemSprites.LANTERN_DUMPLINGS : ForkItemSprites.LANTERN_STEAMED_FISH ),
					3 + 2 * i, 3, 0, WARM, 14, 0.25f ) );
		}
		s.enter( "hero", new Role.HeroLook( cls, tier ), null, 7, 7 );
		s.fade( 0, 0, 1.2f );
		s.narrate( "k_intro" );
		s.walk( "hero", 7, 5, 2f ).pause( 0.5f );
		s.narrate( "k_table" );
		s.voice( "lin", "k_lin" );
		s.walk( "hero", 11, 3, 2f ).face( "hero", true );
		s.light( "hearth", true ).sound( Assets.Sounds.BURNING, 0.4f, 1.1f ).tint( NIGHT, 0.25f, 1.2f ).pause( 0.6f );
		for (int i = 0; i < 5; i++) s.light( "dish" + i, true );
		s.narrate( "k_hearth" );
		return s.fade( 0, 1, 1.2f );
	}

	/** The twelve gates: those freed this run wait at theirs, and the year's own gate is dark. */
	public static Script gates( HeroClass cls, int tier, Animal year, List<Animal> freed ){
		Script s = new Lines();
		s.fade( 0, 1, 0 ).tint( NIGHT, 0.45f, 0 );
		place( s, GATES_TILES, GATES );
		s.look( 5, 3 );
		for (Animal a : Animal.values()){
			int x = 2 + 2 * a.ordinal();
			if (a == year) continue;
			s.candle( "gate" + a.ordinal(), new Candle( new ItemSprite( ForkItemSprites.LANTERN_RED ), x, 2, 1, RED, 22, 0.35f ) );
			if (freed.contains( a )){
				s.light( "gate" + a.ordinal(), true );
				s.named( a.id(), new LanternSprites.SpiritSprite().as( a ), a.title(), x, 3 );
			}
		}
		s.enter( "hero", new Role.HeroLook( cls, tier ), null, 1, 4 );
		s.fade( 0, 0, 1.2f );
		s.narrate( "g_intro" );
		s.go( "hero", 24, 4, 2.4f ).pan( 21, 3, 6f );
		s.narrate( "g_dark", year.title() );
		Animal old = year.previous();
		if (freed.contains( old )){
			s.tell( old.id(), s.txt( "g_old", year.title() ) );
		} else {
			s.narrate( "g_old_missing", old.title() );
		}
		return s.fade( 0, 1, 1.2f );
	}

	/** Midnight: Nian runs into the old year, the year's animal is free, and the old animal hands it the lantern. */
	public static Script ending( HeroClass cls, int tier, Animal year, boolean night ){
		Script s = new Lines();
		Animal old = year.previous();
		s.fade( 0, 1, 0 ).tint( NIGHT, 0.4f, 0 );
		place( s, DEN_TILES, DEN );
		s.look( 7, 4 );
		int[][] corners = { { 3, 3 }, { 11, 3 }, { 3, 6 }, { 11, 6 } };
		for (int i = 0; i < 4; i++) s.candle( "c" + i, red( corners[i][0], corners[i][1] ) ).light( "c" + i, true );
		s.enter( "nian", new LanternSprites.NianSprite(), "nian", 7, 3 );
		s.enter( "hero", new Role.HeroLook( cls, tier ), null, 7, 6 ).face( "hero", false );
		s.fade( 0, 0, 1.2f );
		s.narrate( "e_intro" );
		s.walk( "nian", 7, 2, 1.2f );
		s.then( c -> c.role( "nian" ).fade( 0, 1.6f ) ).sound( Assets.Sounds.CHALLENGE, 0.5f, 0.6f ).pause( 1.8f );
		s.narrate( "e_flees" );
		s.named( "year", new LanternSprites.SpiritSprite().as( year ), year.title(), 7, 2 );
		s.then( c -> {
			c.role( "year" ).see( 0 );
			c.role( "year" ).fade( 1, 1f );
			c.sparkle( ElmoParticle.FACTORY, 7, 2, 14 );
		} ).sound( Assets.Sounds.CHARMS, 0.5f, 1f ).pause( 1.2f );
		s.named( "old", new LanternSprites.SpiritSprite().as( old ), old.title(), 7, 8 );
		s.walk( "old", 7, 4, 1.5f ).pause( 0.4f );
		s.narrate( "e_hand", old.title(), year.title() );
		s.then( c -> c.sparkle( FlameParticle.FACTORY, 7, 3, 12 ) ).pause( 0.6f );
		s.then( c -> c.role( "old" ).fade( 0, 1.4f ) ).pause( 1.5f );
		s.tint( GOLD, 0.2f, 1.5f );
		for (int i = 0; i < 4; i++) s.sound( Assets.Sounds.BLAST, 0.35f, 1.4f + 0.1f * i ).then( c -> c.sparkle( FlameParticle.FACTORY, 7, 0, 10 ) ).pause( 0.4f );
		s.enter( "lin", new LanternSprites.LinSprite(), "lin", 7, 8 );
		s.walk( "lin", 8, 6, 2f ).face( "lin", false );
		s.say( "lin", "e_lin_1" );
		s.say( "lin", "e_lin_2", year.title() );
		if (night) s.say( "lin", "e_lin_night" );
		return s.fade( 0, 1, 1.2f );
	}
}
