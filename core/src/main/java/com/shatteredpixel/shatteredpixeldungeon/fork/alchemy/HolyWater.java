package com.shatteredpixel.shatteredpixeldungeon.fork.alchemy;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LostInventory;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShaftParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.HolyBomb;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.Brew;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import java.util.ArrayList;

/** Burns undead and demons around where it breaks, and washes harmful effects off you and your allies. */
public class HolyWater extends Brew {

	{
		image = ForkItemSprites.FORK_HOLY_WATER;
		talentChance = 1 / (float) ForkRecipes.HOLY_QUANTITY;
	}

	@Override
	public void shatter( int cell ){
		splash(cell);
		if (Dungeon.level.heroFOV[cell]){
			Sample.INSTANCE.play(Assets.Sounds.SHATTER);
			Sample.INSTANCE.play(Assets.Sounds.READ);
		}
		ArrayList<Char> wet = new ArrayList<>();
		for (int n : PathFinder.NEIGHBOURS9){
			int c = cell + n;
			if (!Dungeon.level.insideMap(c) || Dungeon.level.solid[c]) continue;
			if (Dungeon.level.heroFOV[c]) CellEmitter.get(c).burst(ShaftParticle.FACTORY, 3);
			Char ch = Actor.findChar(c);
			if (ch != null && !wet.contains(ch)) wet.add(ch);
		}
		for (Char ch : wet){
			if (ch.alignment == Char.Alignment.ALLY){
				wash(ch);
			} else if (ch.alignment == Char.Alignment.ENEMY
					&& (Char.hasProp(ch, Char.Property.UNDEAD) || Char.hasProp(ch, Char.Property.DEMONIC))){
				if (ch.sprite != null) ch.sprite.emitter().start(ShadowParticle.UP, 0.05f, 10);
				//what a holy bomb adds against them
				ch.damage(Math.round(Random.NormalIntRange(4 + Dungeon.scalingDepth(), 12 + 3 * Dungeon.scalingDepth()) * 0.5f),
						new HolyBomb.HolyDamage());
			}
		}
	}

	public static void wash( Char ch ){
		for (Buff b : ch.buffs()){
			if (b.type == Buff.buffType.NEGATIVE && !(b instanceof AllyBuff) && !(b instanceof LostInventory)) b.detach();
		}
	}

	@Override
	public int value(){
		return 40 * quantity;
	}

	@Override
	public int energyVal(){
		return 3 * quantity;
	}
}
