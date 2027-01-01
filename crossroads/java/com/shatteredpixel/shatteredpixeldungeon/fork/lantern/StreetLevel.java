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
package com.shatteredpixel.shatteredpixeldungeon.fork.lantern;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkFloor;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.fork.seasons.SeasonItems;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ZoneHelper;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.CavesPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.CityPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.PrisonPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.RegularPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.AlarmTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.BurningTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ConfusionTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ExplosiveTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.FlockTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GrippingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.WornDartTrap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/** The four floors before Nian's den: the lantern street, the reunion kitchen, the fireworks yard and the twelve gates. */
public class StreetLevel extends RegularLevel {

	//how many animals are shut in lanterns on each floor: eleven in all, the year's own is in the den
	static final int[] SPIRITS = { 0, 3, 3, 3, 2 };
	static final int LANTERNS = 6;

	{
		color1 = 0x5a1a14;
		color2 = 0xf0c050;
		viewDistance = LanternNight.DARK;
	}

	private int floor(){
		return LanternNight.floor();
	}

	@Override
	public String tilesTex(){
		switch (floor()){
			case LanternNight.STREET: default: return "custom/lantern/tiles_street.png";
			case LanternNight.KITCHEN: return "custom/lantern/tiles_kitchen.png";
			case LanternNight.YARD:    return "custom/lantern/tiles_yard.png";
			case LanternNight.GATES:   return "custom/lantern/tiles_gates.png";
		}
	}

	@Override
	public String waterTex(){
		switch (floor()){
			case LanternNight.STREET: default: return Assets.Environment.WATER_CITY;
			case LanternNight.KITCHEN: return Assets.Environment.WATER_PRISON;
			case LanternNight.YARD:    return Assets.Environment.WATER_CAVES;
			case LanternNight.GATES:   return Assets.Environment.WATER_CITY;
		}
	}

	@Override
	public void playLevelMusic(){
		switch (floor()){
			case LanternNight.STREET: default: Music.INSTANCE.play(Assets.Music.CITY_1, true); break;
			case LanternNight.KITCHEN: Music.INSTANCE.play(Assets.Music.PRISON_1, true); break;
			case LanternNight.YARD:    Music.INSTANCE.play(Assets.Music.CAVES_1, true); break;
			case LanternNight.GATES:   Music.INSTANCE.play(Assets.Music.CITY_TENSE, true); break;
		}
	}

	@Override
	protected Painter painter(){
		RegularPainter p;
		switch (floor()){
			case LanternNight.STREET: default: p = new CityPainter().setWater(0.08f, 4).setGrass(0.1f, 3); break;
			case LanternNight.KITCHEN: p = new PrisonPainter().setWater(0.1f, 4).setGrass(0f, 3); break;
			case LanternNight.YARD:    p = new CavesPainter().setWater(0.15f, 5).setGrass(0.2f, 3); break;
			case LanternNight.GATES:   p = new CityPainter().setWater(0.1f, 4).setGrass(0.25f, 4); break;
		}
		return p.setTraps(nTraps(), trapClasses(), trapChances());
	}

	@Override
	protected Class<?>[] trapClasses(){
		switch (floor()){
			case LanternNight.STREET: default: return new Class[]{ WornDartTrap.class, AlarmTrap.class };
			case LanternNight.KITCHEN: return new Class[]{ BurningTrap.class, ConfusionTrap.class };
			case LanternNight.YARD:    return new Class[]{ BurningTrap.class, ExplosiveTrap.class };
			case LanternNight.GATES:   return new Class[]{ GrippingTrap.class, FlockTrap.class };
		}
	}

	@Override
	protected float[] trapChances(){
		float[] c = new float[trapClasses().length];
		java.util.Arrays.fill(c, 1);
		return c;
	}

	@Override
	protected int standardRooms( boolean forceMax ){
		return 6;
	}

	@Override
	protected int specialRooms( boolean forceMax ){
		return 1;
	}

	@Override
	protected boolean build(){
		if (!super.build()) return false;
		//the floors count two by two, and the first one's way up is the way home
		ArrayList<LevelTransition> old = new ArrayList<>(transitions);
		transitions.clear();
		for (LevelTransition t : old){
			if (t.type == LevelTransition.Type.REGULAR_EXIT){
				transitions.add(new LevelTransition(this, t.cell(), LevelTransition.Type.REGULAR_EXIT,
						Dungeon.depth + 2, LanternNight.BRANCH, LevelTransition.Type.REGULAR_ENTRANCE));
			} else if (floor() == 1){
				transitions.add(new LevelTransition(this, t.cell(), LevelTransition.Type.SURFACE));
			} else {
				transitions.add(new LevelTransition(this, t.cell(), LevelTransition.Type.REGULAR_ENTRANCE,
						Dungeon.depth - 2, LanternNight.BRANCH, LevelTransition.Type.REGULAR_EXIT));
			}
		}
		return true;
	}

	//--- who is here ---

	//the animals shut in lanterns on a floor, in the order of the race, leaving out the year's own
	static ArrayList<Animal> spiritsOf( int floor, Animal year ){
		ArrayList<Animal> order = new ArrayList<>();
		for (Animal a : Animal.values()) if (a != year) order.add(a);
		int first = 0;
		for (int f = 1; f < floor; f++) first += SPIRITS[f];
		ArrayList<Animal> here = new ArrayList<>();
		for (int i = first; i < first + SPIRITS[Math.min(floor, SPIRITS.length - 1)] && i < order.size(); i++) here.add(order.get(i));
		return here;
	}

	@Override
	public int mobLimit(){
		return 7 + floor()/2;
	}

	@Override
	public Mob createMob(){
		switch (floor()){
			case LanternNight.STREET: default: return Random.Int(5) < 3 ? new LanternMobs.LionHead() : new LanternMobs.ColdWisp();
			case LanternNight.KITCHEN: return Random.Int(5) < 3 ? new LanternMobs.SteamSpirit() : new LanternMobs.Dumpling();
			case LanternNight.YARD:    return Random.Int(5) < 3 ? new LanternMobs.SparkImp() : new LanternMobs.LionHead();
			case LanternNight.GATES:   return Random.Int(5) < 2 ? new LanternMobs.StoneGuardian() : new LanternMobs.ColdWisp();
		}
	}

	@Override
	protected void createMobs(){
		decorate();
		super.createMobs();
		int floor = floor();
		//dumplings run off together
		if (floor == LanternNight.KITCHEN) for (Mob m : mobs.toArray(new Mob[0])){
			if (!(m instanceof LanternMobs.Dumpling)) continue;
			for (int i = 0; i < 2; i++) beside(new LanternMobs.Dumpling(), m.pos);
		}
		for (Animal a : spiritsOf(floor, LanternNight.year())){
			LanternProps.CagedSpirit s = new LanternProps.CagedSpirit();
			s.animal = a;
			if (!put(s, 10)) continue;
			//nobody is left without a guard
			Mob guard = createMob();
			guard.state = guard.SLEEPING;
			beside(guard, s.pos);
		}
		//a cook's hearth on every floor, two in the kitchen
		for (int i = 0; i < (floor == LanternNight.KITCHEN ? 2 : 1); i++) put(new LanternProps.Hearth(), 5);
	}

	private boolean put( Mob m, int away ){
		int cell = QuestNPC.freeCell(this, entrance(), away);
		if (cell < 0) return false;
		m.pos = cell;
		mobs.add(m);
		return true;
	}

	private void beside( Mob m, int near ){
		ArrayList<Integer> cells = new ArrayList<>();
		for (int n : PathFinder.NEIGHBOURS8){
			int c = near + n;
			if (insideMap(c) && passable[c] && !solid[c] && findMob(c) == null && traps.get(c) == null && !QuestNPC.onTransition(this, c)) cells.add(c);
		}
		if (cells.isEmpty()) return;
		m.pos = Random.element(cells);
		mobs.add(m);
	}

	//the red lanterns: one by the stairs, lit, so that nobody starts blind, and the rest out, spread over the floor.
	//Every free cell is a candidate, so a floor with few open ones still gets all six (once it got five)
	private void decorate(){
		PathFinder.buildDistanceMap(entrance(), passable);
		int[] dist = PathFinder.distance.clone();
		ArrayList<Integer> cells = new ArrayList<>();
		for (int c = 0; c < length(); c++) if (fits(c) && dist[c] != Integer.MAX_VALUE && !QuestNPC.onTransition(this, c)) cells.add(c);
		if (cells.isEmpty()) return;
		//the lit one: the closest cell at least 2 away from the stairs
		int lit = -1;
		for (int c : cells) if (dist[c] >= 2 && (lit < 0 || dist[c] < dist[lit])) lit = c;
		if (lit < 0) lit = cells.get(0);
		RedLanterns.put(this, lit, true);
		ArrayList<Integer> placed = new ArrayList<>();
		placed.add(lit);
		Random.shuffle(cells);
		//apart from each other first, and closer only if the floor has no room for that
		for (int apart = 6; apart >= 0 && placed.size() < LANTERNS; apart -= 2){
			for (int c : cells){
				if (placed.size() >= LANTERNS) break;
				if (!fits(c) || dist[c] < Math.min(4, apart)) continue;
				boolean far = true;
				for (int p : placed) if (distance(p, c) < apart) far = false;
				if (!far) continue;
				RedLanterns.put(this, c, false);
				placed.add(c);
			}
		}
	}

	boolean fits( int cell ){
		if (cell < 0 || traps.get(cell) != null || findMob(cell) != null) return false;
		//any open floor: some floors have little plain floor and much grass or embers (one got five lanterns)
		int t = map[cell];
		if (t != Terrain.EMPTY && t != Terrain.EMPTY_DECO && t != Terrain.EMPTY_SP && t != Terrain.GRASS && t != Terrain.EMBERS) return false;
		com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob b = blobs.get(RedLanterns.class);
		return b == null || b.cur == null || b.cur[cell] == 0;
	}

	//--- what is here ---

	@Override
	protected void createItems(){
		int floor = floor();
		addItemToSpawn(new ScrollOfUpgrade().quantity(floor == 1 ? 1 : 2));
		addItemToSpawn(new PotionOfStrength());
		addItemToSpawn(new PotionOfHealing());
		if (floor == 1) addItemToSpawn(sound(Generator.randomArmor()));
		if (floor == 2) addItemToSpawn(sound(Generator.random(Generator.Category.WAND)));
		if (floor == 3) addItemToSpawn(sound(Generator.random(Generator.Category.RING)));
		if (floor == 4) addItemToSpawn(sound(Generator.randomWeapon()));
		super.createItems();
		ZoneHelper.fixLocks(this);
		//there is nothing to buy here
		for (Heap h : heaps.valueList()){
			for (Item i : h.items.toArray(new Item[0])){
				if (i instanceof Gold) h.items.set(h.items.indexOf(i), Generator.randomUsingDefaults(
						Random.Int(2) == 0 ? Generator.Category.POTION : Generator.Category.SCROLL));
			}
		}
		for (Item i : loot(floor)) ForkFloor.dropSomewhere(this, i);
	}

	//what the street leaves about on each floor
	static ArrayList<Item> loot( int floor ){
		ArrayList<Item> list = new ArrayList<>();
		int envelopes = 3 + (LanternNight.year() == Animal.RAT ? 1 : 0);
		for (int i = 0; i < envelopes; i++) list.add(new LanternItems.RedEnvelope());
		for (int i = 0; i < 2; i++) list.add(new LanternItems.LampOil());
		list.add(new SeasonItems.Firecrackers().quantity(floor == LanternNight.YARD ? 6 : 2));
		int food = (floor == LanternNight.KITCHEN ? 4 : 2) + (LanternNight.year() == Animal.PIG ? 1 : 0);
		for (int i = 0; i < food; i++){
			list.add(new LanternItems.Flour());
			list.add(LanternItems.Filling.any());
		}
		return list;
	}

	static Item sound( Item i ){
		if (i instanceof Armor && ((Armor) i).hasCurseGlyph()) ((Armor) i).inscribe(null);
		if (i instanceof Weapon && ((Weapon) i).hasCurseEnchant()) ((Weapon) i).enchant(null);
		i.cursed = false;
		i.cursedKnown = true;
		return i;
	}

	//--- names of things ---

	@Override
	public String tileDesc( int tile ){
		if (tile == Terrain.ENTRANCE && floor() == 1) return Messages.get(StreetLevel.class, "home_desc");
		return super.tileDesc(tile);
	}
}
