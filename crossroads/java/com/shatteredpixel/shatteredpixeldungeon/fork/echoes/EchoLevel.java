package com.shatteredpixel.shatteredpixeldungeon.fork.echoes;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.audio.Music;

/**
 * One Echo of the past: a single arena in the colours of its region, with that region's
 * old boss. The level's depth is the region's boss depth (5, 10, 15, 20 or 25) on branch 3.
 * The way out takes you back to where you entered.
 */
public class EchoLevel extends Level {

	public static final int BRANCH = 3;
	private static final int W = 19, H = 21;

	{
		color1 = 0x2b2440;
		color2 = 0x8a7cff;
		viewDistance = 8;
	}

	private int region(){
		return Math.max(0, Math.min(4, (Dungeon.depth - 1) / 5));
	}

	@Override
	public String tilesTex() {
		switch (region()){
			case 0: default: return Assets.Environment.TILES_SEWERS;
			case 1: return Assets.Environment.TILES_PRISON;
			case 2: return Assets.Environment.TILES_CAVES;
			case 3: return Assets.Environment.TILES_CITY;
			case 4: return Assets.Environment.TILES_HALLS;
		}
	}

	@Override
	public String waterTex() {
		switch (region()){
			case 0: default: return Assets.Environment.WATER_SEWERS;
			case 1: return Assets.Environment.WATER_PRISON;
			case 2: return Assets.Environment.WATER_CAVES;
			case 3: return Assets.Environment.WATER_CITY;
			case 4: return Assets.Environment.WATER_HALLS;
		}
	}

	@Override
	public void playLevelMusic() {
		switch (region()){
			case 0: default: Music.INSTANCE.play(Assets.Music.SEWERS_BOSS, true); break;
			case 1: Music.INSTANCE.play(Assets.Music.PRISON_BOSS, true); break;
			case 2: Music.INSTANCE.play(Assets.Music.CAVES_BOSS, true); break;
			case 3: Music.INSTANCE.play(Assets.Music.CITY_BOSS, true); break;
			case 4: Music.INSTANCE.play(Assets.Music.HALLS_BOSS, true); break;
		}
	}

	@Override
	protected boolean build() {
		setSize(W, H);
		Painter.fill(this, 0, 0, W, H, Terrain.WALL);
		Painter.fill(this, 1, 1, W-2, H-2, Terrain.EMPTY);
		Painter.fill(this, 2, 2, W-4, H-4, Terrain.EMPTY_SP);
		Painter.fill(this, 3, 3, W-6, H-6, Terrain.EMPTY);

		//pillars
		int[][] pillars = {{5,5},{W-6,5},{5,H-7},{W-6,H-7}};
		for (int[] p : pillars){
			Painter.fill(this, p[0], p[1], 2, 2, Terrain.WALL);
		}

		switch (region()){
			case 0:
				//Goo heals in water
				Painter.fill(this, 3, 8, 4, 4, Terrain.WATER);
				Painter.fill(this, W-7, 8, 4, 4, Terrain.WATER);
				break;
			case 2:
				//the old DM-300 heals on these vents
				for (int[] v : new int[][]{{4,3},{W-5,3},{4,H-8},{W-5,H-8}}){
					map[v[0] + v[1]*W] = Terrain.INACTIVE_TRAP;
				}
				break;
			case 3:
				//the old Dwarf King's throne
				map[W/2 + 3*W] = Terrain.PEDESTAL;
				break;
			default:
				break;
		}

		int entrance = W/2 + (H-2)*W;
		map[entrance] = Terrain.ENTRANCE;
		transitions.add(new LevelTransition(this, entrance, LevelTransition.Type.REGULAR_ENTRANCE));
		return true;
	}

	public int bossCell(){
		return W/2 + 4*W;
	}

	@Override
	protected void createMobs() {
		Mob boss;
		switch (region()){
			case 0: default: boss = new EchoGoo(); break;
			case 1: boss = new EchoTengu(); break;
			case 2: boss = new EchoDM300(); break;
			case 3: boss = new EchoKing(); break;
			case 4: boss = new EchoYog(); break;
		}
		boss.pos = bossCell();
		mobs.add(boss);
		if (boss instanceof EchoYog){
			EchoYog.Fist burning = new EchoYog.BurningFist();
			burning.pos = bossCell() + 3 + 2*W;
			mobs.add(burning);
			EchoYog.Fist rotting = new EchoYog.RottingFist();
			rotting.pos = bossCell() - 3 + 2*W;
			mobs.add(rotting);
		}
	}

	//the boss rush: the same fists, added to a floor in play
	public static void fists( int bossCell, int width ){
		EchoYog.Fist burning = new EchoYog.BurningFist();
		burning.pos = bossCell + 3 + 2*width;
		com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.add(burning, 1f);
		EchoYog.Fist rotting = new EchoYog.RottingFist();
		rotting.pos = bossCell - 3 + 2*width;
		com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.add(rotting, 1f);
	}

	@Override
	protected void createItems() {
	}

	@Override
	public Mob createMob() {
		return null;
	}

	@Override
	public Actor addRespawner() {
		return null;
	}

	@Override
	public int randomRespawnCell( Char ch ) {
		return entrance() - width();
	}

	@Override
	public String tileName( int tile ) {
		if (tile == Terrain.INACTIVE_TRAP) return Messages.get(EchoLevel.class, "vent_name");
		return super.tileName(tile);
	}

	@Override
	public String tileDesc( int tile ) {
		if (tile == Terrain.INACTIVE_TRAP) return Messages.get(EchoLevel.class, "vent_desc");
		return super.tileDesc(tile);
	}
}
