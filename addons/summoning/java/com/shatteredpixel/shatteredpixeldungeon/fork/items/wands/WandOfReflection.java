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

package com.shatteredpixel.shatteredpixeldungeon.fork.items.wands;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Beam;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.PurpleParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.DamageWand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;
import java.util.ArrayList;
import java.util.HashMap;

/** From Summoning Pixel Dungeon ("bouncing beams" there): a ray that bounces off walls and strips defenses. */
public class WandOfReflection extends DamageWand {

	{
		image = ForkItemSprites.FORK_WAND_REFLECTION;
		collisionProperties = Ballistica.STOP_SOLID;
	}

	private static final int RANGE = 24;

	@Override
	public int min( int lvl ){
		return 2 + lvl;
	}

	@Override
	public int max( int lvl ){
		return 7 + 3*lvl;
	}

	public static int bounces( int lvl ){
		return Math.min(6, 2 + lvl/3);
	}

	@Override
	public int targetingPos( Hero user, int dst ) {
		return cursed && cursedKnown ? super.targetingPos(user, dst) : dst;
	}

	//every straight stretch of the ray, as lists of cells
	private ArrayList<ArrayList<Integer>> trace( int from, int to ){
		ArrayList<ArrayList<Integer>> rays = new ArrayList<>();
		int w = Dungeon.level.width(), h = Dungeon.level.height();
		int dx = to % w - from % w, dy = to / w - from / w;
		int left = RANGE;
		for (int b = 0; b <= bounces(buffedLvl()) && left > 0 && (dx != 0 || dy != 0); b++){
			//aim far away in the same direction, still inside the map
			int x = from % w, y = from / w, k = 1;
			while (x + dx*(k+1) >= 0 && x + dx*(k+1) < w && y + dy*(k+1) >= 0 && y + dy*(k+1) < h) k++;
			int aimX = Math.max(0, Math.min(w-1, x + dx*k)), aimY = Math.max(0, Math.min(h-1, y + dy*k));
			Ballistica line = new Ballistica(from, aimX + aimY*w, Ballistica.WONT_STOP);
			ArrayList<Integer> ray = new ArrayList<>();
			ray.add(from);
			int last = from, wall = -1;
			for (int c : line.subPath(1, line.path.size()-1)){
				if (Dungeon.level.solid[c] || !Dungeon.level.insideMap(c)){ wall = c; break; }
				if (left-- <= 0) break;
				ray.add(c);
				last = c;
			}
			rays.add(ray);
			if (wall == -1) break;
			int sx = wall % w - last % w, sy = wall / w - last / w;
			boolean flipX = sx != 0, flipY = sy != 0;
			if (flipX && flipY){
				boolean solidX = Dungeon.level.solid[last + sx], solidY = Dungeon.level.solid[last + sy*w];
				if (solidX != solidY){ flipX = solidX; flipY = solidY; }
			}
			if (flipX) dx = -dx;
			if (flipY) dy = -dy;
			from = last;
		}
		return rays;
	}

	@Override
	public void onZap( Ballistica bolt ) {
		HashMap<Char, Integer> hits = new HashMap<>();
		int n = 0;
		for (ArrayList<Integer> ray : trace(bolt.sourcePos, aim(bolt))){
			for (int i = 1; i < ray.size(); i++){
				int c = ray.get(i);
				CellEmitter.center(c).burst(PurpleParticle.BURST, 1);
				Char ch = Actor.findChar(c);
				if (ch == null || ch == curUser) continue;
				if (ch instanceof Mob && ((Mob) ch).state == ((Mob) ch).PASSIVE
						&& !(Dungeon.level.mapped[c] || Dungeon.level.visited[c])) continue;
				Integer had = hits.get(ch);
				hits.put(ch, had == null ? 1 : had + 1);
			}
			n++;
		}
		for (Char ch : hits.keySet()){
			wandProc(ch, chargesPerCast());
			//each time the ray passes again it does half damage
			ch.damage(Math.round(damageRoll() * (1f + 0.5f*(hits.get(ch)-1))), this);
			Buff.prolong(ch, Vulnerable.class, 3f + Math.min(7, buffedLvl()));
			if (ch.sprite != null) ch.sprite.flash();
		}
	}

	private int aim( Ballistica bolt ){
		return bolt.path.get(bolt.path.size()-1);
	}

	@Override
	public void fx( Ballistica bolt, Callback callback ) {
		for (ArrayList<Integer> ray : trace(bolt.sourcePos, aim(bolt))){
			if (ray.size() < 2) continue;
			curUser.sprite.parent.add(new Beam.DeathRay(DungeonTilemap.raisedTileCenterToWorld(ray.get(0)),
					DungeonTilemap.raisedTileCenterToWorld(ray.get(ray.size()-1))));
		}
		Sample.INSTANCE.play(Assets.Sounds.RAY, 1f, 1.2f);
		callback.call();
	}

	@Override
	public void onHit( MagesStaff staff, Char attacker, Char defender, int damage ) {
		// lvl 0 - 25%, lvl 1 - 40%, lvl 2 - 50%
		float chance = (buffedLvl()+1f)/(buffedLvl()+4f) * procChanceMultiplier(attacker);
		if (Random.Float() < chance) Buff.prolong(defender, Vulnerable.class, 4f);
	}

	@Override
	public String statsDesc() {
		int lvl = levelKnown ? buffedLvl() : 0;
		return Messages.get(this, "stats_desc", min(lvl), max(lvl), bounces(lvl));
	}

	@Override
	public String upgradeStat2( int level ) {
		return Integer.toString(bounces(level));
	}

	@Override
	public void staffFx( MagesStaff.StaffParticle particle ) {
		particle.color( 0xFF7722 );
		particle.am = 0.6f;
		particle.setLifespan(1f);
		particle.acc.set(10, -10);
		particle.setSize( 0.5f, 3f );
		particle.shuffleXY(1f);
	}
}
