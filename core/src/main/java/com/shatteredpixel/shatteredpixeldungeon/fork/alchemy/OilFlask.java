package com.shatteredpixel.shatteredpixeldungeon.fork.alchemy;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.fork.elements.Oil;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.Brew;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;

/** Shatters into a puddle of lamp oil that burns all at once when fire touches it. */
public class OilFlask extends Brew {

	{
		image = ForkItemSprites.FORK_OIL_FLASK;
		talentChance = 1 / (float) ForkRecipes.OIL_QUANTITY;
	}

	//no super.shatter: other potions put out fires, this one feeds them
	@Override
	public void shatter( int cell ){
		boolean seen = Dungeon.level.heroFOV[cell];
		for (int n : PathFinder.NEIGHBOURS9){
			int c = cell + n;
			if (!Dungeon.level.insideMap(c) || Dungeon.level.solid[c] || Dungeon.level.pit[c] || Dungeon.level.water[c]) continue;
			GameScene.add(Blob.seed(c, 1, Oil.class));
		}
		if (seen){
			Splash.at(cell, 0xFF5A3A10, 8);
			Sample.INSTANCE.play(Assets.Sounds.SHATTER);
			if (Dungeon.level.water[cell]) GLog.i(Messages.get(this, "on_water"));
		}
	}

	@Override
	public int value(){
		return 10 * quantity;
	}

	@Override
	public int energyVal(){
		return quantity;
	}
}
