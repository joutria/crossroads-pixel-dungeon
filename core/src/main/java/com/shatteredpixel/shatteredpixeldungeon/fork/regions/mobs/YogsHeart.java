package com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

/**
 * The last boss: Yog's still-beating heart, rooted by the way to the Amulet. It never moves.
 * Each beat sends a shock through everything close to it, and it keeps birthing teeth and
 * nightmares (up to four) to defend itself.
 */
public class YogsHeart extends RegionBoss {

	{
		spriteClass = Sprite.class;
		HP = HT = 1500;
		defenseSkill = 20;
		acc = 54;
		dmgMin = 30; dmgMax = 45;
		armor = 16;
		EXP = 150;
		stationary = true;
		specialCooldown = 5f;
		properties.add(Property.DEMONIC);
		properties.add(Property.IMMOVABLE);
		properties.add(Property.LARGE);
	}

	@Override
	protected boolean special( Char enemy ) {
		boolean acted = false;
		if (count(YogsTeeth.class) + count(Nightmare.class) < 4){
			summon(Random.Int(2) == 0 ? YogsTeeth.class : Nightmare.class, pos);
			acted = true;
		}
		if (Dungeon.level.distance(pos, enemy.pos) <= 3){
			yell(Messages.get(this, "beat"));
			PixelScene.shake(2, 0.4f);
			for (Char ch : Actor.chars()){
				if (ch != this && ch.alignment != alignment && Dungeon.level.distance(pos, ch.pos) <= 3){
					ch.damage(Random.NormalIntRange(12, 22), this);
					if (ch == Dungeon.hero && !ch.isAlive()){
						Dungeon.fail(this);
						GLog.n(Messages.get(this, "kill"));
					}
				}
			}
			acted = true;
		}
		if (acted) spend(TICK);
		return acted;
	}

	public static class Sprite extends RegionSprite {
		public Sprite(){
			super();
			sheet("yogs_heart", 20, 19, f(0, 1, 3, 4), 4, f(0, 1, 2, 3), f(0, 1), null, f(4, 5, 6));
			scale.set(1.5f);
		}
	}
}
