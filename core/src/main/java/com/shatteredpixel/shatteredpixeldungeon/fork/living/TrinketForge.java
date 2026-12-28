package com.shatteredpixel.shatteredpixeldungeon.fork.living;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.trinkets.ForkTrinkets;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.trinkets.TrinketSkill;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.NpcSprites;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.*;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

/**
 * The trinket forge, on one of the last floors: takes the drawback out of a +3 trinket for good, for 30% of the
 * hero's max health. It can be used again with another trinket. Each trinket reads its own "reforged" flag where its
 * drawback happens; the ones without a drawback aren't in stats() and can't be chosen.
 */
public class TrinketForge extends QuestNPC {

	public static final int LEVEL = 3;
	private static final float HEALTH = 0.7f;
	private static final String USES = "forge_uses";

	public static final ItemSprite.Glowing GLOW = new ItemSprite.Glowing(0xFF7A1A, 1.5f);

	{
		spriteClass = Sprite.class;
	}

	@Override
	public boolean isObject(){
		return true;
	}

	//Hero.updateHT
	public static float healthMulti( Hero hero ){
		int uses = hero == Dungeon.hero ? ForkQuests.noted(USES) : 0;
		return uses == 0 ? 1f : (float) Math.pow(HEALTH, uses);
	}

	//------------------------------------------------------------------
	// what a reforged trinket does

	//the numbers of its new text; null if it has no drawback to take away
	private static Object[] numbers( Trinket t ){
		int l = t.buffedLvl();
		if (t instanceof ChaoticCenser)       return args(ChaoticCenser.averageTurnsUntilGas(l));
		if (t instanceof CrackedSpyglass)     return args(100 * (CrackedSpyglass.extraLootChance(l) - 1));
		if (t instanceof DimensionalSundial)  return args(100 * (1 - DimensionalSundial.enemySpawnMultiplierDaytime(l)));
		if (t instanceof EyeOfNewt)           return args(EyeOfNewt.mindVisionRange(l));
		if (t instanceof FerretTuft)          return args(100 * (FerretTuft.evasionMultiplier(l) - 1));
		if (t instanceof MimicTooth)          return args(MimicTooth.mimicChanceMultiplier(l), 100 * MimicTooth.ebonyMimicChance(l));
		if (t instanceof SaltCube)            return args(100 * (1 / SaltCube.hungerGainMultiplier(l) - 1));
		if (t instanceof ShardOfOblivion)     return args(l + 1, ShardOfOblivion.REFORGED_ITEMS);
		if (t instanceof ThirteenLeafClover)  return args(100 * ThirteenLeafClover.MAX_CHANCE * ThirteenLeafClover.alterHeroDamageChance(l));
		if (t instanceof TrapMechanism)       return args(100 * TrapMechanism.overrideNormalLevelChance(l));
		if (t instanceof VialOfBlood)         return args(100 * (VialOfBlood.totalHealMultiplier(l) - 1));
		if (t instanceof ForkTrinkets.BrokenGlass || t instanceof ForkTrinkets.SuspiciousKey
				|| t instanceof ForkTrinkets.PinkGem || t instanceof ForkTrinkets.FateDie)
			return ((ForkTrinkets.ForkTrinket) t).numbers();
		return null;
	}

	private static Object[] args( float... numbers ){
		Object[] args = new Object[numbers.length];
		for (int i = 0; i < numbers.length; i++) args[i] = Messages.decimalFormat("#.##", numbers[i]);
		return args;
	}

	public static boolean hasDrawback( Trinket t ){
		return numbers(t) != null;
	}

	//Trinket.info
	public static String stats( Trinket t ){
		return Messages.get(TrinketForge.class, "reforged") + " "
				+ Messages.get(TrinketForge.class, "stats_" + t.getClass().getSimpleName().toLowerCase(java.util.Locale.ENGLISH), numbers(t));
	}

	public static boolean accepts( Item i ){
		return i instanceof Trinket && i.trueLevel() >= LEVEL && !((Trinket) i).reforged && hasDrawback((Trinket) i);
	}

	//------------------------------------------------------------------
	// using it

	@Override
	protected void talk() {
		ForkQuests.log("forge", Dungeon.depth);
		final ArrayList<Trinket> trinkets = new ArrayList<>();
		for (Trinket t : TrinketSkill.all(Dungeon.hero)) if (accepts(t)) trinkets.add(t);
		boolean any = !trinkets.isEmpty();
		lockIf(com.shatteredpixel.shatteredpixeldungeon.fork.ui.Locks.unless(any, txt("none")));
		ask(txt("intro") + (any ? "" : "\n\n" + txt("none")), new OptionHandler() {
			@Override
			public void onPick( int index ) {
				if (index == 0) pick(trinkets);
			}
		}, txt("opt_pick"), txt("opt_leave"));
	}

	//at +3 they are abilities, so they are chosen from a list and not from the backpack
	private void pick( final ArrayList<Trinket> trinkets ){
		String[] names = new String[trinkets.size()];
		for (int i = 0; i < names.length; i++) names[i] = Messages.titleCase(trinkets.get(i).name());
		GameScene.show(new WndOptions(sprite(), Messages.titleCase(name()), txt("pick"), names){
			@Override
			protected void onSelect( int index ){
				confirm(trinkets.get(index));
			}

			@Override
			protected boolean hasIcon( int index ){
				return true;
			}

			@Override
			protected Image getIcon( int index ){
				return new ItemSprite(trinkets.get(index));
			}
		});
	}

	private void confirm( final Trinket t ){
		GameScene.show(new WndOptions(sprite(), Messages.titleCase(name()),
				txt("confirm", t.name(), Dungeon.hero.HT, healthAfter(Dungeon.hero), stats(t)),
				txt("opt_yes"), txt("opt_leave")){
			@Override
			protected void onSelect( int index ) {
				if (index != 0 || !accepts(t)) return;
				reforge(t);
				Dungeon.hero.sprite.emitter().burst(FlameParticle.FACTORY, 12);
				Sample.INSTANCE.play(Assets.Sounds.EVOKE);
				Sample.INSTANCE.play(Assets.Sounds.BURNING);
				GLog.p(TrinketForge.this.txt("done", t.name()));
			}
		});
	}

	public static void reforge( Trinket t ){
		t.reforged = true;
		TrinketSkill.reforged(Dungeon.hero, t);
		ForkQuests.add(USES, 1);
		Dungeon.hero.updateHT(false);
		Item.updateQuickslot();
	}

	//the max health that one more use would leave
	public static int healthAfter( Hero hero ){
		int hp = hero.HP, now = hero.HT;
		ForkQuests.add(USES, 1);
		hero.updateHT(false);
		int after = hero.HT;
		ForkQuests.add(USES, -1);
		hero.updateHT(false);
		hero.HT = now;
		hero.HP = hp;
		return after;
	}

	//DPD's idol, red-hot
	public static class Sprite extends NpcSprites.Npc {
		private float next;

		public Sprite(){ super(); setup("custom/dpd_statuary.png", 14, 16, 10, 1); paint(); }

		@Override public void resetColor(){ super.resetColor(); paint(); }

		private void paint(){ tint(1f, 0.4f, 0f, 0.4f); }

		@Override public void update(){
			super.update();
			if (!visible || parent == null || (next -= Game.elapsed) > 0) return;
			next = 0.3f;
			emitter().burst(FlameParticle.FACTORY, 1);
		}
	}
}
