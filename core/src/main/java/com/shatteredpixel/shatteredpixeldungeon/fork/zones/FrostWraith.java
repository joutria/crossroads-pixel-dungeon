package com.shatteredpixel.shatteredpixeldungeon.fork.zones;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Freezing;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.sprites.WraithSprite;
import com.watabou.utils.Random;

/**
 * Frost wraith (Cold Vaults): a floating cold spirit. Its touch chills you and freezes the
 * floor under you into slippery ice; it floats over the ice itself. Fire hurts it more.
 */
public class FrostWraith extends Mob {

	{
		spriteClass = Sprite.class;
		HP = HT = 50;
		defenseSkill = 22;
		EXP = 12;
		maxLvl = 24;
		flying = true;
		properties.add(Property.UNDEAD);
		immunities.add(Frost.class);
		immunities.add(Chill.class);
		immunities.add(Freezing.class);
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(8, 15);
	}

	@Override
	public int attackSkill( Char target ) {
		return 27;
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc(enemy, damage);
		Buff.prolong(enemy, Chill.class, 3f);
		SlipperyIce.freeze(enemy.pos);
		return damage;
	}

	@Override
	public void die( Object cause ) {
		flying = false;
		super.die(cause);
	}

	//SPD's wraith sprite, recoloured icy blue: custom/fork_frost_wraith.png
	public static class Sprite extends WraithSprite {
		public Sprite(){
			super();
			texture("custom/fork_frost_wraith.png");
			play(idle, true);
		}
	}
}
