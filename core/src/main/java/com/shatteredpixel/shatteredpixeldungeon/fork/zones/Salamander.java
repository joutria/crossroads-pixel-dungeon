package com.shatteredpixel.shatteredpixeldungeon.fork.zones;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SnakeSprite;
import com.watabou.utils.Random;

/**
 * Salamander: a fire lizard of the caves. Immune to fire, it leaves embers where it walks
 * and sets light things alight; water and cold hurt it more (see ElementWeakness).
 */
public class Salamander extends Mob {

	{
		spriteClass = Sprite.class;
		HP = HT = 45;
		defenseSkill = 16;
		EXP = 9;
		maxLvl = 18;
		loot = PotionOfFrost.class;
		lootChance = 0.15f;
		immunities.add(Fire.class);
		immunities.add(Burning.class);
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(5, 14);
	}

	@Override
	public int attackSkill( Char target ) {
		return 20;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 5);
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc(enemy, damage);
		if (Random.Int(3) == 0 && !Dungeon.level.water[enemy.pos]){
			Buff.affect(enemy, Burning.class).reignite(enemy);
		}
		return damage;
	}

	@Override
	public void move( int step, boolean travelling ) {
		int from = pos;
		super.move(step, travelling);
		Level level = Dungeon.level;
		if (level.map[from] == Terrain.EMPTY && Random.Int(2) == 0){
			Level.set(from, Terrain.EMBERS, level);
			GameScene.updateMap(from);
		} else if (level.flamable[from] && Random.Int(3) == 0){
			GameScene.add(Blob.seed(from, 2, Fire.class));
		}
	}

	public static class Sprite extends SnakeSprite {
		public Sprite(){ super(); paint(); }
		@Override public void resetColor(){ super.resetColor(); paint(); }
		private void paint(){ tint(1f, 0.35f, 0.05f, 0.6f); }
	}
}
