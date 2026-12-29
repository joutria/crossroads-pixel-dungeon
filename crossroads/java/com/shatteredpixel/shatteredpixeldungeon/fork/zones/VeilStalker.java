package com.shatteredpixel.shatteredpixeldungeon.fork.zones;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ai.Smart;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.ForkMobSprite;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.utils.Random;

/**
 * Veil stalker (the Veil): a floating skull that hunts you through the dark and flees
 * from light. Caught in the light, it takes double damage.
 * Sprite: Darkest Pixel Dungeon's ashes skull (GPL-3.0, by egoal), recoloured.
 */
public class VeilStalker extends Mob implements Smart {

	{
		spriteClass = Sprite.class;
		HP = HT = 60;
		defenseSkill = 30;
		baseSpeed = 1.5f;
		EXP = 15;
		maxLvl = 28;
		flying = true;
		properties.add(Property.UNDEAD);
		properties.add(Property.DEMONIC);
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(12, 20);
	}

	@Override
	public int attackSkill( Char target ) {
		return 34;
	}

	@Override
	protected boolean act() {
		boolean lit = Brazier.isLit(pos);
		if (lit && state == HUNTING){
			state = FLEEING;
			if (sprite != null && sprite.visible) sprite.showStatus(CharSprite.NEUTRAL, Messages.get(this, "flees"));
		} else if (!lit && state == FLEEING && buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror.class) == null){
			state = HUNTING;
		}
		return super.act();
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (Brazier.isLit(pos)) dmg *= 2;
		super.damage(dmg, src);
	}

	@Override
	public void die( Object cause ) {
		flying = false;
		super.die(cause);
	}

	public static class Sprite extends ForkMobSprite {
		public Sprite(){
			super();
			setup("custom/fork_veil_stalker.png", 16, 16, f(0, 0, 0, 1), 4, f(0, 1), f(0, 1, 2, 3, 4), f(0, 4, 3, 5));
		}
	}
}
