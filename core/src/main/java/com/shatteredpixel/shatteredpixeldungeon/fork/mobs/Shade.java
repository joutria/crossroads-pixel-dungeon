package com.shatteredpixel.shatteredpixeldungeon.fork.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.Brazier;
import com.shatteredpixel.shatteredpixeldungeon.sprites.WraithSprite;
import com.watabou.utils.Random;

/**
 * Shade (demon halls): a living shadow. In the dark you can't see it until it is right
 * next to you; carry a light or stand by a lit brazier to see it coming. It puts out the
 * braziers it passes. Fire hurts it more.
 */
public class Shade extends Mob {

	{
		spriteClass = Sprite.class;
		HP = HT = 60;
		defenseSkill = 28;
		EXP = 14;
		maxLvl = 28;
		properties.add(Property.DEMONIC);
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(12, 22);
	}

	@Override
	public int attackSkill( Char target ) {
		return 34;
	}

	@Override
	protected boolean act() {
		hideInDark(this);
		for (int n : com.watabou.utils.PathFinder.NEIGHBOURS8){
			Brazier.douse(pos + n);
		}
		return super.act();
	}

	//shadow creatures turn invisible away from light and from the hero
	public static void hideInDark( Mob m ){
		boolean seen = Brazier.isLit(m.pos)
				|| (Dungeon.hero != null && Dungeon.level.adjacent(m.pos, Dungeon.hero.pos))
				|| m.buff(Burning.class) != null;
		if (seen){
			if (m.invisible > 0) Invisibility.dispel(m);
		} else {
			Buff.prolong(m, Invisibility.class, 1.5f);
		}
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (src instanceof Burning || src instanceof Fire) dmg = Math.round(dmg * 1.5f);
		super.damage(dmg, src);
	}

	//SPD's wraith sprite, recoloured into a black shadow: custom/fork_shade.png
	public static class Sprite extends WraithSprite {
		public Sprite(){
			super();
			texture("custom/fork_shade.png");
			play(idle, true);
		}
	}
}
