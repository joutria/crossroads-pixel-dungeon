package com.shatteredpixel.shatteredpixeldungeon.fork.zones;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BatSprite;
import com.watabou.utils.Random;

/**
 * Ash Bat: lives over the lava of the Volcanic Rifts. Its wing beats shove you a tile
 * away, and it likes to shove you towards the lava.
 */
public class AshBat extends Mob {

	{
		spriteClass = Sprite.class;
		HP = HT = 32;
		defenseSkill = 17;
		baseSpeed = 2f;
		EXP = 9;
		maxLvl = 18;
		flying = true;
		immunities.add(Fire.class);
		immunities.add(Burning.class);
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(4, 13);
	}

	@Override
	public int attackSkill( Char target ) {
		return 19;
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc(enemy, damage);
		if (Random.Int(3) == 0 && !Char.hasProp(enemy, Property.IMMOVABLE)
				&& !com.shatteredpixel.shatteredpixeldungeon.fork.elements.GlyphTerrain.anchored(enemy)){
			//shove the target one tile, towards lava if there is some next to it,
			//otherwise straight away from the bat
			int away = enemy.pos + (enemy.pos - pos);
			int best = -1;
			Lava lava = (Lava) Dungeon.level.blobs.get(Lava.class);
			for (int n : com.watabou.utils.PathFinder.NEIGHBOURS8){
				int c = enemy.pos + n;
				if (c == pos || !Dungeon.level.insideMap(c) || Dungeon.level.solid[c]) continue;
				if (com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar(c) != null) continue;
				if (com.shatteredpixel.shatteredpixeldungeon.fork.elements.ForkBlobs.at(lava, c) > 0 && Dungeon.level.adjacent(c, away)){
					best = c;
					break;
				}
			}
			if (best < 0 && Dungeon.level.insideMap(away) && !Dungeon.level.solid[away]) best = away;
			if (best >= 0){
				Ballistica trajectory = new Ballistica(enemy.pos, best, Ballistica.MAGIC_BOLT);
				WandOfBlastWave.throwChar(enemy, trajectory, 1, false, false, this);
			}
		}
		return damage;
	}

	@Override
	public void die( Object cause ) {
		flying = false;
		super.die(cause);
	}

	public static class Sprite extends BatSprite {
		//SPD's own sprite, recoloured: custom/fork_ashbat.png
		public Sprite(){
			super();
			texture("custom/fork_ashbat.png");
			play(idle, true);
		}
	}
}
