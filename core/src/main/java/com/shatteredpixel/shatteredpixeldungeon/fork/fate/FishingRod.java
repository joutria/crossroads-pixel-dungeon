package com.shatteredpixel.shatteredpixeldungeon.fork.fate;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Piranha;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkZones;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * A fishing rod (an idea from FATE). Cast it into water you can see, up to 4 tiles away:
 * it takes a few turns and may bring up a fish, some junk, or an angry piranha.
 * Each floor's water gives at most a few catches.
 */
public class FishingRod extends Item {

	public static final String AC_FISH = "FISH";
	public static final int CAST_RANGE = 4;
	public static final float FISH_TIME = 5f;
	public static final int CATCHES_PER_FLOOR = 4;

	{
		image = ForkItemSprites.FORK_FISHING_ROD;
		defaultAction = AC_FISH;
		unique = true;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions(hero);
		if (ForkSettings.on(ForkSettings.Feature.FISHING)) actions.add(AC_FISH);
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute(hero, action);
		if (action.equals(AC_FISH)){
			if (!ForkSettings.on(ForkSettings.Feature.FISHING)) return;
			GameScene.selectCell(caster);
		}
	}

	private static String floorKey(){
		return "fished_" + Dungeon.depth + "_" + Dungeon.branch;
	}

	private final CellSelector.Listener caster = new CellSelector.Listener() {
		@Override
		public void onSelect( Integer cell ) {
			if (cell == null) return;
			Hero hero = Dungeon.hero;
			if (!Dungeon.level.water[cell] || !Dungeon.level.heroFOV[cell]
					|| Dungeon.level.distance(hero.pos, cell) > CAST_RANGE){
				GLog.w(Messages.get(FishingRod.class, "no_water"));
				return;
			}
			if (Actor.findChar(cell) != null){
				GLog.w(Messages.get(FishingRod.class, "occupied"));
				return;
			}
			hero.sprite.operate(cell);
			hero.spend(FISH_TIME);
			hero.busy();
			Sample.INSTANCE.play(Assets.Sounds.WATER);
			CellEmitter.get(cell).burst(Speck.factory(Speck.BUBBLE), 6);
			catchSomething(hero, cell);
		}

		@Override
		public String prompt() {
			return Messages.get(FishingRod.class, "prompt");
		}
	};

	private void catchSomething( Hero hero, int cell ){
		int caught = ForkQuests.get(floorKey());
		if (caught >= CATCHES_PER_FLOOR){
			GLog.i(Messages.get(FishingRod.class, "fished_out"));
			return;
		}
		int roll = Random.Int(100);
		if (roll < 18){
			GLog.i(Messages.get(FishingRod.class, "nothing"));
			return;
		}
		if (roll < 26 && ForkZones.current() != ForkZones.Zone.VOLCANIC){
			//something with teeth bites back
			Piranha p = Piranha.random();
			p.pos = cell;
			p.state = p.HUNTING;
			GameScene.add(p);
			GLog.w(Messages.get(FishingRod.class, "piranha"));
			return;
		}
		ForkQuests.add(floorKey(), 1);
		Fish fish = randomFish();
		if (fish.doPickUp(hero)){
			GLog.p(Messages.get(FishingRod.class, "caught", fish.name()));
		} else {
			Dungeon.level.drop(fish, hero.pos).sprite.drop();
		}
	}

	public static Fish randomFish(){
		int depth = Dungeon.depth;
		float lava = depth >= 11 ? 16 : 6;
		float cave = depth >= 6 ? 14 : 6;
		float[] chances = { 45, 14, 14, lava, cave, 3 };
		switch (Random.chances(chances)){
			case 0: default: return new Fish.River();
			case 1: return new Fish.Armored();
			case 2: return new Fish.Night();
			case 3: return new Fish.Lava();
			case 4: return new Fish.Cave();
			case 5: return new Fish.Golden();
		}
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public int value() {
		return 30;
	}
}
