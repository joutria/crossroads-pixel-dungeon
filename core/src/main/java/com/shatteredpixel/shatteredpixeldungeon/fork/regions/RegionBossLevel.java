package com.shatteredpixel.shatteredpixeldungeon.fork.regions;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs.Lich;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs.RegionBoss;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ZoneHelper;
import com.watabou.noosa.audio.Music;

/**
 * The last floor of a new region: a normal floor with fewer enemies, where the region's boss
 * waits by the stairs down. Nothing is sealed, so you can sneak or run past it.
 */
public class RegionBossLevel extends RegionLevel {

	@Override
	protected int specialRooms( boolean forceMax ) {
		return forceMax ? 1 : 0;
	}

	@Override
	public int mobLimit() {
		return Math.max(2, super.mobLimit() / 2);
	}

	@Override
	protected void createMobs() {
		super.createMobs();
		Region r = region();
		if (r == null || RegionBoss.beaten(r)) return;
		Mob boss = r.newBoss();
		int cell = ZoneHelper.nearExit(this);
		if (cell < 0) return;
		if (boss instanceof RegionBoss) ((RegionBoss) boss).setHome(cell);
		else boss.pos = cell;
		mobs.add(boss);
		if (boss instanceof Lich) Lich.placeJar(this);
	}

	@Override
	public void playLevelMusic() {
		Region r = region();
		if (r == null) return;
		for (Mob m : mobs){
			if (m instanceof RegionBoss && m.isAlive() && m.state == m.HUNTING){
				Music.INSTANCE.play(r.bossMusic(), true);
				return;
			}
		}
		super.playLevelMusic();
	}
}
