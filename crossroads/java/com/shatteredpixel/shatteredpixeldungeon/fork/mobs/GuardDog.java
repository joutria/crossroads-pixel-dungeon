package com.shatteredpixel.shatteredpixeldungeon.fork.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.RatSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

/**
 * Guard dog (prison): follows your scent, so hiding or going out of sight doesn't shake it,
 * and the first time it notices you it barks and wakes everything nearby. Gas hurts it more.
 */
public class GuardDog extends Mob {

	{
		spriteClass = Sprite.class;
		HP = HT = 30;
		defenseSkill = 12;
		baseSpeed = 1.5f;
		EXP = 7;
		maxLvl = 14;
		loot = MysteryMeat.class;
		lootChance = 0.25f;
	}

	private boolean barked = false;

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(3, 9);
	}

	@Override
	public int attackSkill( Char target ) {
		return 16;
	}

	@Override
	protected boolean act() {
		//it smells you: no need to see you to keep hunting
		if (state == HUNTING && Dungeon.hero != null && Dungeon.hero.isAlive()
				&& Dungeon.level.distance(pos, Dungeon.hero.pos) <= 12){
			target = Dungeon.hero.pos;
		}
		return super.act();
	}

	@Override
	public void notice() {
		super.notice();
		if (!barked){
			barked = true;
			if (Dungeon.level.heroFOV[pos]) {
				GLog.w(Messages.get(this, "bark"));
				Sample.INSTANCE.play(Assets.Sounds.ALERT);
			}
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
				if (m != this && m.alignment == Alignment.ENEMY && Dungeon.level.distance(m.pos, pos) <= 8){
					m.beckon(Dungeon.hero.pos);
				}
			}
		}
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put("barked", barked);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		barked = bundle.getBoolean("barked");
	}

	//SPD's rat sprite, recoloured into a big grey hound: custom/fork_guard_dog.png
	public static class Sprite extends RatSprite {
		public Sprite(){
			super();
			texture("custom/fork_guard_dog.png");
			play(idle, true);
		}
	}
}
