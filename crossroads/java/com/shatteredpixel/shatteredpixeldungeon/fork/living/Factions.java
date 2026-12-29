package com.shatteredpixel.shatteredpixeldungeon.fork.living;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs.ZombieGnoll;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.GameMath;
import com.watabou.utils.Random;

/**
 * What the gnolls, the dwarves and the undead think of you. Killing some pleases their enemies; with
 * a good name, part of their people on new floors leave you alone and sell you something.
 */
public class Factions {

	public enum Faction { GNOLLS, DWARVES, UNDEAD }

	public static final int LIMIT = 30, FRIEND = 12, BETRAYAL = 8;
	private static final float FRIENDLY_SHARE = 0.4f;

	public static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.FACTIONS);
	}

	//dwarves first: some of them count as undead for SPD
	public static Faction of( Char m ){
		if (m instanceof Monk || m instanceof Warlock && !(m instanceof com.shatteredpixel.shatteredpixeldungeon.fork.mobs.WandGuard)
				|| m instanceof Golem || m instanceof com.shatteredpixel.shatteredpixeldungeon.fork.mobs.CourtMage) return Faction.DWARVES;
		if (m instanceof ZombieGnoll) return Faction.UNDEAD;
		if (m instanceof Gnoll || m instanceof Brute || m instanceof Shaman) return Faction.GNOLLS;
		if (m instanceof Thief || m instanceof RipperDemon) return null;
		return Char.hasProp(m, Char.Property.UNDEAD) ? Faction.UNDEAD : null;
	}

	private static String key( Faction f ){
		return "fame_" + f.name().toLowerCase();
	}

	public static int fame( Faction f ){
		return Living.get(key(f));
	}

	public static void change( Faction f, int by ){
		boolean friend = friendly(f);
		Living.set(key(f), (int) GameMath.gate(-LIMIT, fame(f) + by, LIMIT));
		if (friendly(f) && !friend) GLog.p(Messages.get(Factions.class, "now_friend", name(f)));
		if (!friendly(f) && friend) GLog.w(Messages.get(Factions.class, "no_friend", name(f)));
	}

	public static boolean friendly( Faction f ){
		return on() && fame(f) >= FRIEND;
	}

	public static String name( Faction f ){
		return Messages.get(Factions.class, f.name().toLowerCase());
	}

	//Mob.die
	public static void killed( Mob m ){
		if (!on() || m.EXP <= 0 || m.alignment != Char.Alignment.ENEMY) return;
		Faction f = of(m);
		if (f == null) return;
		change(f, -1);
		switch (f){
			case GNOLLS:  change(Faction.DWARVES, 1); break;
			case DWARVES: change(Faction.UNDEAD, 1); break;
			case UNDEAD:  change(Faction.GNOLLS, 1); change(Faction.DWARVES, 1); break;
		}
	}

	public static void place( Level level ){
		if (!on()) return;
		for (Mob m : level.mobs){
			Faction f = of(m);
			if (f == null || !friendly(f) || m.alignment != Char.Alignment.ENEMY || !m.buffs(Peaceful.class).isEmpty()
					|| m.buff(LootBearer.class) != null || m.buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy.class) != null
					|| Char.hasProp(m, Char.Property.MINIBOSS) || Char.hasProp(m, Char.Property.IMMOVABLE)) continue;
			if (Random.Float() < FRIENDLY_SHARE) befriend(m);
		}
	}

	public static void befriend( Mob m ){
		Truce t = Buff.affect(m, Truce.class);
		do {
			t.goods = Generator.random(Random.oneOf(Generator.Category.POTION, Generator.Category.SCROLL,
					Generator.Category.SEED, Generator.Category.STONE, Generator.Category.FOOD));
		} while (t.goods == null);
		if (m.state == m.SLEEPING || m.state == m.HUNTING) m.state = m.WANDERING;
	}

	//hero window
	public static String mood( Faction f ){
		int v = fame(f);
		return Messages.get(Factions.class, v >= FRIEND ? "mood_friend" : v <= -FRIEND ? "mood_hated" : "mood_neutral")
				+ " (" + (v > 0 ? "+" : "") + v + ")";
	}

	public static String detail( Faction f ){
		return Messages.get(Factions.class, "detail", FRIEND, -LIMIT, LIMIT, Messages.get(Factions.class, "rises_" + f.name().toLowerCase()));
	}

	/** One of their people who leaves you alone, and has something to sell. */
	public static class Truce extends Peaceful {

		private Item goods;

		private int price(){
			return Math.max(10, goods.value() * (2 + Dungeon.scalingDepth() / 5));
		}

		//hurting one breaks the truce with everybody here
		@Override
		public void provoke() {
			Faction f = Factions.of(target);
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
				Truce t = m.buff(Truce.class);
				if (t != null && Factions.of(m) == f) t.turnHostile();
			}
			if (f != null){
				GLog.n(Messages.get(Factions.class, "betrayed", Factions.name(f)));
				change(f, -BETRAYAL);
			}
		}

		@Override
		protected void talk( final Mob self, final Hero hero ) {
			final boolean sells = goods != null;
			String[] options = sells
					? new String[]{ Messages.get(Factions.class, "buy", goods.name(), price()),
							Messages.get(Factions.class, "attack"), Messages.get(Factions.class, "leave") }
					: new String[]{ Messages.get(Factions.class, "attack"), Messages.get(Factions.class, "leave") };
			//called while the window is being made: may only use captured variables
			final boolean canBuy = !sells || Dungeon.gold >= price();
			GameScene.show(new WndOptions(self.sprite(), Messages.titleCase(self.name()),
					Messages.get(Factions.class, sells ? "ask_trade" : "ask"), options){
				@Override
				protected boolean enabled( int index ) {
					return index > 0 || canBuy;
				}

				@Override
				protected String lockedReason( int index ) {
					return com.shatteredpixel.shatteredpixeldungeon.fork.ui.Locks.gold(price());
				}

				@Override
				protected void onSelect( int index ) {
					if (!sells) index++;
					if (index == 0) buy(hero);
					else if (index == 1) provoke();
				}
			});
		}

		private void buy( Hero hero ){
			if (goods == null) return;
			int price = price();
			if (Dungeon.gold < price){
				GLog.w(Messages.get(Factions.class, "no_gold"));
				return;
			}
			Dungeon.gold -= price;
			Item i = goods;
			goods = null;
			Sample.INSTANCE.play(Assets.Sounds.GOLD);
			if (!i.doPickUp(hero)) Dungeon.level.drop(i, hero.pos).sprite.drop();
			GLog.p(Messages.get(Factions.class, "bought", i.name()));
		}

		@Override
		public void storeInBundle( Bundle b ) {
			super.storeInBundle(b);
			b.put("goods", goods);
		}

		@Override
		public void restoreFromBundle( Bundle b ) {
			super.restoreFromBundle(b);
			goods = (Item) b.get("goods");
		}
	}
}
