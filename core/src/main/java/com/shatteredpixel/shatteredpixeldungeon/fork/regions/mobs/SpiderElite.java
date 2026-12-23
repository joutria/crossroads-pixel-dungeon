package com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Web;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Random;

/** Spider Nest, mid-tier: a red hunter spider. Spits webs to pin you down, and its bite poisons hard. */
public class SpiderElite extends RegionMob {

	{
		spriteClass = Sprite.class;
		HP = HT = 50;
		defenseSkill = 14;
		acc = 18;
		dmgMin = 5; dmgMax = 11;
		armor = 6;
		EXP = 15;
		maxLvl = 14;
		baseSpeed = 1.2f;
		zapRange = 5;
		zapCooldown = 6f;
		immunities.add(Web.class);
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc(enemy, damage);
		if (Random.Int(2) == 0) Buff.affect(enemy, Poison.class).extend(3);
		return damage;
	}

	@Override
	protected void onZap( Char enemy ) {
		//a sticky glob: roots you, and strands of web land around you
		Buff.prolong(enemy, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots.class, 3f);
		for (int i : com.watabou.utils.PathFinder.NEIGHBOURS8){
			int c = enemy.pos + i;
			if (Random.Int(3) == 0 && Dungeon.level.passable[c] && com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar(c) == null){
				GameScene.add(Blob.seed(c, 20, Web.class));
			}
		}
	}

	public static class Sprite extends RegionSprite {
		public Sprite(){
			super();
			boltType = MagicMissile.FOLIAGE;
			sheet("spider_servant", 16, 16, f(32, 33, 34), 2, f(35, 36, 37, 38), f(32, 39, 40, 41), f(32, 39, 40, 41), f(32, 42, 43, 44, 45));
		}
	}
}
