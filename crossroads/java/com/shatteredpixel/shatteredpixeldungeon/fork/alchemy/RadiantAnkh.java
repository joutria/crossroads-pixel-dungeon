package com.shatteredpixel.shatteredpixeldungeon.fork.alchemy;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Ankh;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

/** Two ankhs in one: brings you back like a blessed ankh, but at full health and blinding the enemies in sight. */
public class RadiantAnkh extends Ankh {

	public static final int BLIND_TURNS = 5;

	{
		image = ForkItemSprites.FORK_RADIANT_ANKH;
		bless();
	}

	//not the text of a blessed ankh
	@Override
	public String desc(){
		return Messages.get(this, "desc");
	}

	//blessed ankhs go first, this one is kept for last
	@Override
	public int reviveOrder(){
		return 1;
	}

	@Override
	public void onRevive( Hero hero ){
		hero.HP = hero.HT;
		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])){
			if (mob.alignment == Char.Alignment.ENEMY && Dungeon.level.heroFOV[mob.pos]){
				Buff.prolong(mob, Blindness.class, BLIND_TURNS);
			}
		}
	}

	@Override
	public int value(){
		return 110 * quantity;
	}
}
