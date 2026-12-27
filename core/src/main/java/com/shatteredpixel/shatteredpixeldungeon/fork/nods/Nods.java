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

package com.shatteredpixel.shatteredpixeldungeon.fork.nods;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.gear.Gear;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.Living;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.ForkRegions;
import com.shatteredpixel.shatteredpixeldungeon.fork.skills.PassiveSkill;
import com.shatteredpixel.shatteredpixeldungeon.fork.skills.Skill;
import com.shatteredpixel.shatteredpixeldungeon.fork.skills.Skills;
import com.shatteredpixel.shatteredpixeldungeon.fork.rivals.RivalBoss;
import com.shatteredpixel.shatteredpixeldungeon.fork.temple.Chambers;
import com.shatteredpixel.shatteredpixeldungeon.fork.temple.Temple;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.GameMath;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;

/**
 * Items that wink at famous games, each behind a challenge as big as its reward. Names and art are our own.
 *
 * The 22 of levels 1-4 are drawn eight to a run (two of each level); each waits for its floor, and is put off to
 * the next one if there is no room for it. The four of level 5 are there in every run. What is drawn is decided
 * the first time it is needed, so runs saved before this existed get theirs on the floors still ahead.
 *
 * State lives in ForkQuests: "nod_<id>" is one of the constants below, "nodat_<id>" the floor it waits for.
 */
public class Nods {

	public static final int OUT = 0, WAITING = 1, PLACED = 2, WON = 3;

	public enum Nod {
		MUSHROOM ( 1, 0, NodItems.Mushroom.class ),
		CHICKEN  ( 1, 0, NodItems.WallChicken.class ),
		COLA     ( 1, 0, NodItems.Cola.class ),
		BALL     ( 1, 0, NodItems.MonsterBall.class ),
		ARROW    ( 1, 0, NodItems.KneeArrow.class ),

		BOX      ( 2, 0, NodItems.CardboardBox.class ),
		CROWBAR  ( 2, 0, NodGear.Crowbar.class ),
		PIECE    ( 2, 0, NodItems.LongPiece.class ),
		PILL     ( 2, 0, NodItems.DotPill.class ),
		CUBE     ( 2, 0, NodItems.CompanionCube.class ),
		PASS     ( 2, 0, NodItems.ImpostorPass.class ),

		FLASK    ( 3, 0, NodItems.Flask.class ),
		CAKE     ( 3, 0, NodItems.HoneyCake.class ),
		PICK     ( 3, 2, NodGear.DiamondPick.class ),
		SHOUT    ( 3, 0, NodItems.WarCry.class ),
		WHIP     ( 3, 0, NodGear.VampireWhip.class ),
		HAT      ( 3, 0, NodGear.RabbitHat.class ),

		EMERALD  ( 4, 1, NodRelics.Dongfus.class ),
		SWORD    ( 4, 1, NodGear.AlmostSword.class ),
		BUSTER   ( 4, 1, NodGear.BusterSword.class ),
		CANNON   ( 4, 0, NodItems.Cannon.class ),
		GFB      ( 4, 4, NodItems.Gfb.class ),

		ROPE     ( 5, 0, NodRelics.Rope.class ),
		CACAO    ( 5, 0, NodRelics.Cacao.class ),
		OCHRE    ( 5, 0, NodRelics.Ochre.class ),
		ZENITH   ( 5, 0, NodGear.Zenith.class );

		public final int level;
		//the first region it can be in, from 0
		final int region;
		public final Class<? extends Item> item;

		Nod( int level, int region, Class<? extends Item> item ){
			this.level = level;
			this.region = region;
			this.item = item;
		}

		public String id(){
			return name().toLowerCase(Locale.ENGLISH);
		}

		public String key(){
			return "nod_" + id();
		}

		public int state(){
			return level == 5 ? Math.max(WAITING, ForkQuests.get(key())) : ForkQuests.get(key());
		}

		//drawn for this run and not won yet
		public boolean open(){
			return on() && picked() && (state() == WAITING || state() == PLACED);
		}

		int target(){
			return ForkQuests.get("nodat_" + id());
		}

		void target( int floor ){
			ForkQuests.set("nodat_" + id(), floor);
		}

		//another floor, another try: from two floors further down
		void again(){
			state(WAITING);
			target(ForkRegions.displayDepth() + 2);
		}

		void state( int state ){
			ForkQuests.set(key(), state);
		}
	}

	//items in the backpack that do something every turn
	interface Ticking {
		void tick( Hero hero );
	}

	public static final int PER_LEVEL = 2;

	//which part of the way down each level's challenges belong to
	private static final float[] FROM = { 0f, 0f, 0.1f, 0.2f, 0.4f }, TO = { 0f, 0.4f, 0.6f, 0.8f, 0.9f };

	public static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.NODS);
	}

	static boolean picked(){
		return ForkQuests.get("nods_picked") > 0;
	}

	public static int floors(){
		return (Living.lastRegion() + 1) * 5;
	}

	//------------------------------------------------------------------
	// drawing them

	private static void pick(){
		if (picked()) return;
		ForkQuests.set("nods_picked", 1);
		int floors = floors(), now = ForkRegions.displayDepth();
		Living.pushSeed(41);
		for (int level = 1; level <= 4; level++){
			ArrayList<Nod> pool = new ArrayList<>();
			for (Nod n : Nod.values()) if (n.level == level && possible(n)) pool.add(n);
			Random.shuffle(pool);
			for (int i = 0; i < PER_LEVEL && i < pool.size(); i++){
				Nod n = pool.get(i);
				int from = Math.max(Math.round(FROM[level] * floors), n.region * 5) + 1;
				int to = Math.max(from + 2, Math.round(TO[level] * floors));
				n.state(WAITING);
				//in a run already past them they come one after another, on the next floors
				n.target(now > from ? now + Random.Int(Math.max(3, to - now)) : Random.IntRange(from, to));
			}
		}
		Random.popGenerator();
	}

	//whether this run, as it is now, still has what the challenge needs
	private static boolean possible( Nod n ){
		int shown = ForkRegions.displayDepth();
		switch (n){
			case CUBE:   return Temple.on() && ForkQuests.get("temple_1") == 0 && Dungeon.depth < 18;
			case CANNON: return RivalBoss.on() && Dungeon.depth < 19;
			case GFB:    return shown < 25;
			default:     return shown < floors() - 3;
		}
	}

	//------------------------------------------------------------------
	// new floors

	//Extras.place, when a floor with rooms is made. Dungeon.level is still the floor before
	public static void place( Level level ){
		if (!on() || Dungeon.hero == null || !Living.mainFloor(level)) return;
		pick();
		NodRooms.everyFloor(level);
		int shown = ForkRegions.displayDepth();
		ArrayList<Nod> due = new ArrayList<>();
		for (Nod n : Nod.values()){
			if (n.level < 5 && n.state() == WAITING && n.target() <= shown && Living.region() >= n.region) due.add(n);
		}
		Collections.sort(due, (a, b) -> a.target() - b.target());
		//one a floor; one that doesn't fit lets the next one try
		for (Nod n : due){
			if (!NodRooms.place(n, level)) continue;
			n.state(PLACED);
			ForkQuests.set("nodfloor_" + n.id(), shown);
			return;
		}
	}

	//Extras.stock
	public static void stock( ArrayList<Item> items ){
		if (Nod.BALL.open()) items.add(new NodItems.MonsterBall());
	}

	//------------------------------------------------------------------
	// winning them

	//the prize falls on the floor and the challenge is over
	public static void win( Nod n, int cell ){
		if (n.state() == WON) return;
		Item prize = Reflection.newInstance(n.item);
		//what is learnt goes straight to the hero's abilities: nothing falls on the floor
		if (prize instanceof Skill && Dungeon.hero != null){
			won(n);
			//the ability has a name of its own: say which challenge it was for
			GLog.p(Messages.get(Nods.class, "won_ability", ForkQuests.title(n.key())));
			Skills.learn(Dungeon.hero, (Skill) prize);
			Sample.INSTANCE.play(Assets.Sounds.MASTERY, 0.7f);
			return;
		}
		if (prize instanceof Gear) ((Gear) prize).tier = tierHere();
		prize.identify();
		Heap h = Dungeon.level.drop(prize, cell);
		if (h.sprite != null) h.sprite.drop();
		won(n);
		GLog.p(Messages.get(Nods.class, "won", prize.name()));
		Sample.INSTANCE.play(Assets.Sounds.MASTERY, 0.7f);
	}

	static void won( Nod n ){
		n.state(WON);
		ForkQuests.log(n.key(), ForkRegions.noteDepth());
		ForkQuests.finish(n.key());
	}

	static int tierHere(){
		return (int) GameMath.gate(1, 1 + Dungeon.scalingDepth()/5, 5);
	}

	//------------------------------------------------------------------
	// what the hero carries and knows, looked at once a turn so that the hooks below are only a number

	static int rope, cacao;
	static boolean dongfus, ochre;

	private static void look( Hero hero, boolean tick ){
		int r = 0, c = 0;
		boolean d = false, o = false;
		for (Item i : hero.belongings.backpack.items.toArray(new Item[0])){
			if (tick && i instanceof Ticking) ((Ticking) i).tick(hero);
		}
		for (Skill s : Skills.of(hero)){
			if (s instanceof NodRelics.Rope) r = ((NodRelics.Rope) s).strands();
			else if (s instanceof NodRelics.Cacao) c = ((NodRelics.Cacao) s).pieces();
			else if (s instanceof NodRelics.Dongfus) d = true;
			else if (s instanceof NodRelics.Ochre) o = true;
		}
		if (tick && hero.belongings.weapon instanceof Ticking) ((Ticking) hero.belongings.weapon).tick(hero);
		rope = r;
		cacao = c;
		ochre = o;
		if (d != dongfus){
			dongfus = d;
			hero.updateHT(false);
		}
	}

	//Extras.Ticker
	public static void turn( Hero hero ){
		if (!on()) return;
		look(hero, true);
		NodRelics.turn(hero);
		NodRooms.turn(hero);
	}

	//ForkQuests.reset: another run, or another save
	public static void reset(){
		rope = cacao = 0;
		dongfus = ochre = false;
		NodRelics.reset();
	}

	//Extras.levelSwitched, also when a saved game is loaded
	public static void levelSwitched( Hero hero ){
		dongfus = false;
		look(hero, false);
		if (!on()) rope = cacao = 0;
	}

	//Extras.floorEntered: the first visit to a floor. What waits here, in a line and in the journal
	public static void floorEntered(){
		if (!on() || Dungeon.hero == null || !picked()) return;
		int shown = ForkRegions.displayDepth();
		if (Living.mainFloor(Dungeon.level)){
			for (Nod n : Nod.values()){
				if (n.state() != PLACED || ForkQuests.get("nodfloor_" + n.id()) != shown) continue;
				GLog.w(Messages.get(Nods.class, "hint_" + n.id()));
				ForkQuests.log(n.key(), ForkRegions.noteDepth());
			}
		}
		//these have no floor of their own: they are told once
		for (Nod n : new Nod[]{ Nod.COLA, Nod.BALL, Nod.EMERALD, Nod.CANNON, Nod.CUBE }){
			if (!n.open() || n.target() > shown || ForkQuests.get("log_" + n.key()) > 0) continue;
			GLog.w(Messages.get(Nods.class, "hint_" + n.id()));
			ForkQuests.log(n.key(), ForkRegions.noteDepth());
		}
		for (Nod n : Nod.values()) if (n.level == 5) ForkQuests.log(n.key(), ForkRegions.noteDepth());
	}

	//------------------------------------------------------------------
	// numbers

	//Hero.updateHT
	public static float healthMulti( Hero hero ){
		return dongfus && on() ? 1f + NodRelics.Dongfus.HEALTH : 1f;
	}

	//Hero.speed
	public static float speedMulti( Hero hero ){
		if (!on()) return 1f;
		float multi = 1f + NodRelics.Cacao.SPEED * cacao;
		return hero.buff(NodRelics.Golden.class) != null ? multi * 2f : multi;
	}

	//Hero.defenseSkill
	public static float evasionMulti( Hero hero ){
		return hero.buff(NodItems.Giant.class) != null ? NodItems.Giant.EVASION : 1f;
	}

	//Wand charger
	public static float wandRecharge( Char target ){
		return target == Dungeon.hero && on() ? 1f + NodRelics.Rope.share(NodRelics.Rope.WISDOM) : 1f;
	}

	//DamageWand.damageRoll
	public static int wandDamage( int dmg ){
		if (Dungeon.hero == null || !(Dungeon.hero.belongings.helmet() instanceof NodGear.RabbitHat)) return dmg;
		Gear hat = Dungeon.hero.belongings.helmet();
		return hat.cursed ? dmg : Math.round(dmg * (1f + hat.effect(hat.buffedLvl()) / 100f));
	}

	//Hero.spend: with the ochre Dongfus, one action in six takes no time
	public static float spend( Hero hero, float time ){
		return ochre && time > 0 && on() ? NodRelics.Ochre.spend(hero, time) : time;
	}

	//------------------------------------------------------------------
	// things that happen

	//Extras.attackProc
	public static int attackProc( Hero hero, Char enemy, int dmg ){
		if (!on()) return dmg;
		float multi = 1f + NodRelics.Rope.share(NodRelics.Rope.POWER);
		if (hero.buff(NodItems.Giant.class) != null) multi += NodItems.Giant.DAMAGE;
		dmg = Math.round(dmg * multi);
		NodItems.Hungry hungry = hero.buff(NodItems.Hungry.class);
		return hungry == null ? dmg : hungry.bite(enemy, dmg);
	}

	//Extras.incomingDamage
	public static int incomingDamage( Hero hero, int dmg, Object src ){
		NodItems.Boxed box = hero.buff(NodItems.Boxed.class);
		if (box != null && dmg > 0) box.crush();
		return hero.buff(NodRelics.Golden.class) != null ? Math.round(dmg * 0.1f) : dmg;
	}

	//Extras.mobDied
	public static void mobDied( Mob mob, Object cause ){
		if (!on()) return;
		NodRelics.mobDied(mob);
		NodRooms.mobDied(mob);
		if (Char.hasProp(mob, Char.Property.BOSS)) NodItems.Cannon.bossDied();
		if (Dungeon.hero != null){
			NodItems.Gfb gun = Skills.get(Dungeon.hero, NodItems.Gfb.class);
			if (gun != null) gun.kill();
		}
	}

	//ExplosiveBarrel.die: the caps of whoever drank next to it
	public static void barrelBlown( int cell ){
		if (Nod.COLA.state() > OUT && on()) Dungeon.level.drop(new NodItems.Cap().quantity(Random.IntRange(1, 2)), cell).sprite.drop();
	}

	//ZoneGates.explosion: bombs and barrels
	public static void explosion( int cell ){
		if (Dungeon.level == null) return;
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if (m instanceof NodProps.CrackedWall && Dungeon.level.distance(cell, m.pos) <= 1) ((NodProps.CrackedWall) m).open();
		}
	}

	//Trap.trigger
	public static void trapTriggered( int cell ){
		if (Dungeon.hero == null || cell != Dungeon.hero.pos) return;
		NodRelics.Race race = Dungeon.hero.buff(NodRelics.Race.class);
		if (race != null) race.lose("trap");
	}

	//Chambers.draw: the cube's chamber always comes while the cube can be won
	public static ArrayList<Chambers.Kind> chambers( ArrayList<Chambers.Kind> kinds ){
		if (!on()) return kinds;
		if (Nod.CUBE.open() && !kinds.contains(Chambers.Kind.BLOCKS) && !kinds.isEmpty()){
			kinds.set(kinds.size() - 1, Chambers.Kind.BLOCKS);
		}
		ForkQuests.set("cube_thread", 0);
		return kinds;
	}

	//TempleThread
	public static void threadPulled(){
		ForkQuests.set("cube_thread", 1);
	}

	//TempleLevel.blockMoved
	public static void blocksSolved( int cell ){
		if (!Nod.CUBE.open()) return;
		if (ForkQuests.get("cube_thread") > 0) GLog.w(Messages.get(Nods.class, "cube_thread"));
		else win(Nod.CUBE, cell);
	}

	//ForkRecipes: the pot
	public static void zenithForged(){
		if (Nod.ZENITH.state() != WON) won(Nod.ZENITH);
	}

	//Temple.finished
	public static void templeFinished(){
		NodRelics.Rope.strand(NodRelics.Rope.WISDOM);
	}

	//ForkWorld.activate: down the last stairs of an alternate path
	public static void pathFinished(){
		NodRelics.Rope.strand(NodRelics.Rope.COURAGE);
	}

	//------------------------------------------------------------------
	// journal

	//the floor where a challenge waits, as RouteMap.code, or -1 if it has none of its own right now
	public static int floor( String key ){
		for (Nod n : Nod.values()){
			if (!n.key().equals(key)) continue;
			int shown = n.state() == PLACED ? ForkQuests.get("nodfloor_" + n.id()) : 0;
			if (shown <= 0) return -1;
			int[] f = ForkRegions.fromDisplay(shown);
			return com.shatteredpixel.shatteredpixeldungeon.fork.route.RouteMap.code(f[0], f[1]);
		}
		return -1;
	}

	//what a challenge gives, for the journal, and once it is over where that went. The prize has a name of its own,
	//not the challenge's, and an ability never shows up in the pack, so the note has to say both
	public static String prize( String key, boolean over ){
		for (Nod n : Nod.values()){
			if (!n.key().equals(key)) continue;
			Item item = Reflection.newInstance(n.item);
			String name = item == null ? "" : Messages.titleCase(item.name());
			String kind = item instanceof PassiveSkill ? "passive"
					: item instanceof Skill ? "ability" : "item";
			boolean won = over || n.state() == WON;
			switch (n){
				//nothing to win but the creature you catch, and a drink you buy
				case BALL: return Messages.get(Nods.class, won ? "prize_won_ball" : "prize_ball");
				case COLA: return Messages.get(Nods.class, won ? "prize_won_cola" : "prize_item", name);
				//handed over or picked up, never dropped
				case ARROW: case BOX: if (won) return Messages.get(Nods.class, "prize_won_pack", name); break;
				case ZENITH: if (won) return Messages.get(Nods.class, "prize_won_zenith", name); break;
				case ROPE: if (won) return Messages.get(Nods.class, "prize_won_rope", name); break;
				default:
			}
			return Messages.get(Nods.class, (won ? "prize_won_" : "prize_") + kind, name);
		}
		return "";
	}

	//how a challenge in several parts is going, for the journal
	public static String journal( String key ){
		if (key.equals(Nod.ROPE.key())) return Messages.get(Nods.class, "state_rope", Integer.bitCount(NodRelics.Rope.won()));
		if (key.equals(Nod.CACAO.key())) return Messages.get(Nods.class, "state_cacao", NodRelics.Cacao.won());
		if (key.equals(Nod.OCHRE.key())) return Messages.get(Nods.class, "state_ochre", NodRelics.Ochre.species(), NodRelics.Ochre.need());
		if (key.equals(Nod.SHOUT.key())) return Messages.get(Nods.class, "state_shout", ForkQuests.get("nodn_shout"));
		return "";
	}

	//QuestIcons.icon
	public static Image icon( String key ){
		for (Nod n : Nod.values()) if (n.key().equals(key)) return new ItemSprite(Reflection.newInstance(n.item));
		return new ItemSprite(ItemSpriteSheet.SOMETHING);
	}

	//every item, for the dev menu
	public static ArrayList<Class<?>> all(){
		ArrayList<Class<?>> all = new ArrayList<>();
		for (Nod n : Nod.values()) all.add(n.item);
		all.add(NodItems.Cap.class);
		return all;
	}

	//enemies in sight that can be fought
	static ArrayList<Mob> foes( Hero hero ){
		ArrayList<Mob> foes = new ArrayList<>();
		for (Mob m : Dungeon.level.mobs){
			if (m.alignment == Char.Alignment.ENEMY && m.isAlive() && Dungeon.level.heroFOV[m.pos] && m.invisible <= 0) foes.add(m);
		}
		return foes;
	}

}
