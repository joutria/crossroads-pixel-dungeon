package com.shatteredpixel.shatteredpixeldungeon.fork.alchemy;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.allies.AllyOrders;
import com.shatteredpixel.shatteredpixeldungeon.fork.hero.Pressure;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import java.util.ArrayList;

/** Meals and tea from the alchemy pot: they feed you, and calm you down as well. */
public class ForkFoods {

	private static void calm( Hero hero, float amount ){
		Pressure p = Pressure.get(hero);
		if (p != null) p.add(-amount);
	}

	/** Two fish and a seed: as filling as a ration. */
	public static class FisherStew extends Food {

		public static final int CALM = 30;

		{
			image = ForkItemSprites.FORK_FISHER_STEW;
			energy = 300f;
		}

		@Override
		protected void onEatFX( Hero hero ){
			calm(hero, CALM);
		}

		@Override
		public String desc(){
			return Messages.get(this, "desc", CALM);
		}

		@Override
		public int value(){
			return 40 * quantity;
		}
	}

	/** Ration, fish and meat: a meal to share with your allies. */
	public static class CampFeast extends Food {

		public static final int CALM = 40, RANGE = 8;

		{
			image = ForkItemSprites.FORK_CAMP_FEAST;
			energy = 600f;
		}

		@Override
		protected void onEatFX( Hero hero ){
			calm(hero, CALM);
			for (Mob m : AllyOrders.allies()){
				if (Dungeon.level.distance(hero.pos, m.pos) > RANGE || m.HP >= m.HT) continue;
				m.HP = Math.min(m.HT, m.HP + (m.HT + 1) / 2);
				if (m.sprite != null) m.sprite.emitter().burst(Speck.factory(Speck.HEALING), 4);
			}
		}

		@Override
		public String desc(){
			return Messages.get(this, "desc", CALM);
		}

		@Override
		public int value(){
			return 60 * quantity;
		}
	}

	/** Mageroyal and sungrass: lowers pressure, and keeps it from rising for a while. */
	public static class CalmTea extends Item {

		public static final String AC_DRINK = "DRINK";
		public static final int CALM = 60;

		{
			image = ForkItemSprites.FORK_CALM_TEA;
			stackable = true;
			defaultAction = AC_DRINK;
		}

		@Override
		public ArrayList<String> actions( Hero hero ){
			ArrayList<String> actions = super.actions(hero);
			actions.add(AC_DRINK);
			return actions;
		}

		@Override
		public void execute( Hero hero, String action ){
			super.execute(hero, action);
			if (!action.equals(AC_DRINK)) return;
			detach(hero.belongings.backpack);
			calm(hero, CALM);
			Buff.prolong(hero, Calm.class, Calm.DURATION);
			GLog.p(Messages.get(this, "msg"));
			Sample.INSTANCE.play(Assets.Sounds.DRINK);
			hero.sprite.operate(hero.pos);
			hero.spendAndNext(1f);
		}

		@Override
		public boolean isUpgradable(){
			return false;
		}

		@Override
		public boolean isIdentified(){
			return true;
		}

		@Override
		public String desc(){
			return Messages.get(this, "desc", CALM, (int) Calm.DURATION);
		}

		@Override
		public int value(){
			return 30 * quantity;
		}
	}

	/** While it lasts, nothing raises your pressure (Pressure.add). */
	public static class Calm extends FlavourBuff {

		public static final float DURATION = 100f;

		{
			type = buffType.POSITIVE;
			announced = true;
		}

		@Override
		public int icon(){
			return BuffIndicator.HERB_HEALING;
		}

		@Override
		public void tintIcon( Image icon ){
			icon.hardlight(0.7f, 0.5f, 1f);
		}

		@Override
		public float iconFadePercent(){
			return Math.max(0, (DURATION - visualcooldown()) / DURATION);
		}
	}
}
