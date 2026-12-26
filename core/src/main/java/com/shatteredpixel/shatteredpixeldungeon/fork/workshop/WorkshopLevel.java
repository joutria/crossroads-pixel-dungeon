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

package com.shatteredpixel.shatteredpixeldungeon.fork.workshop;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkFloor;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.SlipperyIce;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ZoneHelper;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.CavesPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.CityPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.PrisonPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.RegularPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.AlarmTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.BurningTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ChillingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ConfusionTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GrippingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ShockingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.WornDartTrap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/** The four floors before Krampus: the snowy forest, the mail room, the toy factory and the coal cellar. */
public class WorkshopLevel extends RegularLevel {

	static final int FOREST = 1, MAIL = 2, FACTORY = 3, CELLAR = 4;
	//how many elves are locked up on each floor: six in all
	private static final int[] ELVES = { 0, 1, 2, 2, 1 };

	{
		color1 = 0x6a4a3a;
		color2 = 0xd8b070;
		if (Workshop.floor() == CELLAR) viewDistance = 4;
	}

	private int floor(){
		return Workshop.floor();
	}

	@Override
	public String tilesTex(){
		switch (floor()){
			case FOREST: default: return "custom/tiles_region_ice.png";
			case MAIL:    return "custom/workshop/tiles_mail.png";
			case FACTORY: return "custom/workshop/tiles_factory.png";
			case CELLAR:  return "custom/workshop/tiles_coal.png";
		}
	}

	@Override
	public String waterTex(){
		switch (floor()){
			case FOREST: default: return "custom/water_region_ice.png";
			case MAIL:    return Assets.Environment.WATER_PRISON;
			case FACTORY: return Assets.Environment.WATER_CITY;
			case CELLAR:  return Assets.Environment.WATER_CAVES;
		}
	}

	@Override
	public void playLevelMusic(){
		switch (floor()){
			case FOREST: default: Music.INSTANCE.play(Assets.Music.CITY_TENSE, true); break;
			case MAIL:    Music.INSTANCE.play(Assets.Music.PRISON_1, true); break;
			case FACTORY: Music.INSTANCE.play(Assets.Music.CITY_1, true); break;
			case CELLAR:  Music.INSTANCE.play(Assets.Music.CAVES_TENSE, true); break;
		}
	}

	@Override
	protected Painter painter(){
		RegularPainter p;
		switch (floor()){
			case FOREST: default: p = new CavesPainter().setWater(0.12f, 4).setGrass(0.45f, 4); break;
			case MAIL:    p = new PrisonPainter().setWater(0f, 4).setGrass(0f, 3); break;
			case FACTORY: p = new CityPainter().setWater(0.08f, 4).setGrass(0f, 3); break;
			case CELLAR:  p = new CavesPainter().setWater(0.15f, 5).setGrass(0f, 3); break;
		}
		return p.setTraps(nTraps(), trapClasses(), trapChances());
	}

	@Override
	protected Class<?>[] trapClasses(){
		switch (floor()){
			case FOREST: default: return new Class[]{ ChillingTrap.class };
			case MAIL:    return new Class[]{ WornDartTrap.class, AlarmTrap.class };
			case FACTORY: return new Class[]{ ShockingTrap.class, AlarmTrap.class, ConfusionTrap.class };
			case CELLAR:  return new Class[]{ BurningTrap.class, GrippingTrap.class };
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
	protected ArrayList<Room> initRooms(){
		ArrayList<Room> rooms = super.initRooms();
		if (floor() == FACTORY) for (int i = 0; i < 3; i++) rooms.add(new BeltRoom());
		return rooms;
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
						Dungeon.depth + 2, Workshop.BRANCH, LevelTransition.Type.REGULAR_ENTRANCE));
			} else if (floor() == 1){
				transitions.add(new LevelTransition(this, t.cell(), LevelTransition.Type.SURFACE));
			} else {
				transitions.add(new LevelTransition(this, t.cell(), LevelTransition.Type.REGULAR_ENTRANCE,
						Dungeon.depth - 2, Workshop.BRANCH, LevelTransition.Type.REGULAR_EXIT));
			}
		}
		return true;
	}

	//--- who is here ---

	@Override
	public int mobLimit(){
		return 7 + floor()/2;
	}

	@Override
	public Mob createMob(){
		switch (floor()){
			case FOREST: default: return Random.Int(5) < 2 ? new WorkshopMobs.Wolf() : new WorkshopMobs.Snowman();
			case MAIL:
				return Random.Int(5) < 2 ? new WorkshopMobs.PaperBird()
						: Random.Int(3) == 0 ? new WorkshopMobs.Snowman() : new WorkshopMobs.TinSoldier();
			case FACTORY: return Random.Int(5) < 3 ? new WorkshopMobs.TinSoldier() : new WorkshopMobs.WindUp();
			case CELLAR:  return Random.Int(5) < 3 ? new WorkshopMobs.CoalImp() : new WorkshopMobs.Helper();
		}
	}

	@Override
	protected void createMobs(){
		decorateFloor();
		super.createMobs();
		int floor = floor(), first = 0;
		for (int f = 1; f < floor; f++) first += ELVES[f];
		//wolves come in packs
		if (floor == FOREST) for (Mob m : mobs.toArray(new Mob[0])){
			if (!(m instanceof WorkshopMobs.Wolf)) continue;
			for (int i = 0; i < 2; i++) beside(new WorkshopMobs.Wolf(), m.pos);
			break;
		}
		for (int i = 0; i < ELVES[floor]; i++){
			WorkshopProps.CagedElf elf = new WorkshopProps.CagedElf();
			elf.who = first + i;
			if (!put(elf, 10)) continue;
			//nobody is left without a guard
			Mob guard = createMob();
			guard.state = guard.SLEEPING;
			beside(guard, elf.pos);
		}
		put(new WorkshopMobs.Grumbler(), 9);
		if (floor == MAIL){
			for (int i = 0; i < WorkshopProps.Letters.ABOUT.length; i++){
				WorkshopProps.Letters pile = new WorkshopProps.Letters();
				pile.about = i;
				put(pile, 4);
			}
			for (int i = 0; i < 3; i++) put(new WorkshopMobs.Biter().filled(), 6);
		}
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

	private void decorateFloor(){
		if (floor() == FOREST){
			for (int n = 0; n < 6; n++){
				int c = randomRespawnCell(null);
				if (c < 0) continue;
				for (int i : PathFinder.NEIGHBOURS9){
					if (insideMap(c + i) && map[c + i] == Terrain.EMPTY && Random.Int(3) > 0){
						Blob.seed(c + i, SlipperyIce.PERMANENT, SlipperyIce.class, this);
					}
				}
			}
		} else if (floor() == CELLAR){
			//one by the stairs, so that nobody starts blind, and the rest where they fall
			ArrayList<Integer> close = new ArrayList<>();
			PathFinder.buildDistanceMap(entrance(), passable, 3);
			for (int c = 0; c < length(); c++){
				if (PathFinder.distance[c] >= 2 && PathFinder.distance[c] <= 3 && stoveFits(c)) close.add(c);
			}
			if (!close.isEmpty()) Stove.put(this, Random.element(close), true);
			for (int i = 0; i < 8; i++){
				for (int tries = 0; tries < 100; tries++){
					int c = QuestNPC.freeCell(this, entrance(), 6);
					if (!stoveFits(c)) continue;
					Stove.put(this, c, false);
					break;
				}
			}
		}
	}

	private boolean stoveFits( int cell ){
		return cell >= 0 && (map[cell] == Terrain.EMPTY || map[cell] == Terrain.EMPTY_DECO) && traps.get(cell) == null && findMob(cell) == null;
	}

	//--- what is here ---

	@Override
	protected void createItems(){
		int floor = floor();
		addItemToSpawn(new ScrollOfUpgrade().quantity(floor == 1 ? 1 : 2));
		addItemToSpawn(new PotionOfStrength());
		addItemToSpawn(new PotionOfHealing());
		addItemToSpawn(new Food());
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
		for (int i = 0; i < 2; i++) ForkFloor.dropSomewhere(this, WorkshopLevel.gift());
	}

	//anything but gold, which is no use here
	static Item gift(){
		Item i;
		do i = Generator.randomUsingDefaults(); while (i instanceof Gold);
		return i;
	}

	static Item sound( Item i ){
		if (i instanceof Armor && ((Armor) i).hasCurseGlyph()) ((Armor) i).inscribe(null);
		if (i instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon
				&& ((com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon) i).hasCurseEnchant()){
			((com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon) i).enchant(null);
		}
		i.cursed = false;
		i.cursedKnown = true;
		return i;
	}

	//whoever walks on the snow leaves tracks in it, so you know what is near before you see it
	@Override
	public void occupyCell( Char ch ){
		super.occupyCell(ch);
		if (Dungeon.level != this || floor() != FOREST || !(ch instanceof Mob) || ch.flying || ch.alignment != Char.Alignment.ENEMY) return;
		if (map[ch.pos] == Terrain.WATER || solid[ch.pos]) return;
		GameScene.add(Blob.seed(ch.pos, Tracks.LAST, Tracks.class, this));
	}

	//--- names of things ---

	@Override
	public String tileName( int tile ){
		String own = own(tile, "_name");
		return own != null ? own : super.tileName(tile);
	}

	@Override
	public String tileDesc( int tile ){
		if (tile == Terrain.ENTRANCE && floor() == 1) return Messages.get(WorkshopLevel.class, "home_desc");
		String own = own(tile, "_desc");
		return own != null ? own : super.tileDesc(tile);
	}

	private String own( int tile, String part ){
		if (floor() != FOREST) return null;
		if (tile == Terrain.HIGH_GRASS) return Messages.get(WorkshopLevel.class, "bush" + part);
		if (tile == Terrain.GRASS || tile == Terrain.FURROWED_GRASS) return Messages.get(WorkshopLevel.class, "snow" + part);
		if (tile == Terrain.WATER) return Messages.get(WorkshopLevel.class, "water" + part);
		return null;
	}
}
