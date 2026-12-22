package com.shatteredpixel.shatteredpixeldungeon.fork.alchemy;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.fork.elements.ExplosiveBarrel;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ZoneGates;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import java.util.ArrayList;

/** An explosive barrel to carry and place next to you. Touch it to pick it up again. */
public class PortableBarrel extends Item {

	public static final String AC_PLACE = "PLACE";

	{
		image = ItemSpriteSheet.FORK_PORTABLE_BARREL;
		stackable = true;
		defaultAction = AC_PLACE;
	}

	@Override
	public ArrayList<String> actions( Hero hero ){
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_PLACE);
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ){
		super.execute(hero, action);
		if (action.equals(AC_PLACE)) GameScene.selectCell(placer);
	}

	public static boolean canPlace( Hero hero, int cell ){
		return Dungeon.level.insideMap(cell) && Dungeon.level.adjacent(hero.pos, cell)
				&& Dungeon.level.heroFOV[cell] && Dungeon.level.passable[cell]
				&& !Dungeon.level.avoid[cell] && !Dungeon.level.pit[cell] && Actor.findChar(cell) == null;
	}

	public boolean place( Hero hero, int cell ){
		if (!canPlace(hero, cell)){
			GLog.w(Messages.get(this, "cant"));
			return false;
		}
		detach(hero.belongings.backpack);
		Placed barrel = new Placed();
		barrel.pos = cell;
		GameScene.add(barrel);
		Dungeon.level.occupyCell(barrel);
		Sample.INSTANCE.play(Assets.Sounds.ROCKS, 0.6f, 1.4f);
		hero.sprite.operate(cell);
		hero.spendAndNext(1f);
		return true;
	}

	private final CellSelector.Listener placer = new CellSelector.Listener(){
		@Override
		public void onSelect( Integer cell ){
			Hero hero = Dungeon.hero;
			if (cell != null && hero.belongings.backpack.contains(PortableBarrel.this)) place(hero, cell);
		}

		@Override
		public String prompt(){
			return Messages.get(PortableBarrel.class, "prompt");
		}
	};

	@Override
	public boolean isUpgradable(){
		return false;
	}

	@Override
	public boolean isIdentified(){
		return true;
	}

	@Override
	public int value(){
		return 35 * quantity;
	}

	/** The barrel on the floor. It can be taken back, so it never blocks the way for good. */
	public static class Placed extends ExplosiveBarrel {

		@Override
		public boolean interact( Char c ){
			if (c != Dungeon.hero) return true;
			if (new PortableBarrel().doPickUp(Dungeon.hero, pos)){
				destroy();
				if (sprite != null) sprite.killAndErase();
			} else {
				GLog.w(Messages.get(PortableBarrel.class, "no_room"));
			}
			return true;
		}

		//made from a bomb, so like one it opens cracked walls
		@Override
		public void die( Object cause ){
			super.die(cause);
			ZoneGates.explosion(pos);
		}
	}
}
