package com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.relics.Relic;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.WndChooseReward;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.ForkRegions;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.Region;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;

import java.util.ArrayList;

/**
 * A new region's boss. It waits by the stairs down of the region's last floor and goes back
 * there when it loses you; nothing is sealed, so you can run past it. Every few turns it uses
 * its special move (special()). Beaten, it leaves gold and two relics and offers a pick of
 * a wand, a ring or an artifact.
 */
public abstract class RegionBoss extends RegionMob {

	protected int home = -1;
	protected float specialCooldown = 6f;
	protected float specialTimer = 4f;

	{
		properties.add(Property.BOSS);
		state = WANDERING;
	}

	public static String key( Region r ){
		return "region_boss_" + r.id;
	}

	public static boolean beaten( Region r ){
		return ForkQuests.get(key(r)) > 0;
	}

	public void setHome( int cell ){
		home = cell;
		pos = cell;
	}

	@Override
	protected boolean act() {
		if (state == WANDERING && home >= 0 && enemy == null){
			target = home;
		}
		if (state == HUNTING && enemy != null && enemy.isAlive() && fieldOfView != null
				&& fieldOfView[enemy.pos] && specialTimer <= 0){
			specialTimer = specialCooldown;
			if (special(enemy)) return true;
		}
		return super.act();
	}

	//the boss's special move; return true if it used up the turn (and called spend)
	protected abstract boolean special( Char enemy );

	@Override
	protected void spend( float time ) {
		specialTimer -= time;
		super.spend(time);
	}

	@Override
	public void notice() {
		super.notice();
		if (!BossHealthBar.isAssigned()){
			BossHealthBar.assignBoss(this);
			yell(Messages.get(this, "notice"));
			Region r = ForkRegions.current();
			if (r != null) Music.INSTANCE.play(r.bossMusic(), true);
		}
	}

	@Override
	public void die( Object cause ) {
		super.die(cause);
		Region r = ForkRegions.current();
		if (r == null) return;
		ForkQuests.set(key(r), 1);
		GLog.p(Messages.get(this, "defeated"));
		Dungeon.level.drop(new Gold(60 * (r.index + 1) * (r.index + 1)), pos).sprite.drop();
		Dungeon.level.drop(new Relic().quantity(2), pos).sprite.drop();
		Dungeon.level.playLevelMusic();

		final ArrayList<Item> rewards = new ArrayList<>();
		rewards.add(prize(Generator.Category.WAND, r));
		rewards.add(prize(Generator.Category.RING, r));
		rewards.add(prize(Generator.Category.ARTIFACT, r));
		final RegionBoss boss = this;
		final String name = Messages.titleCase(name());
		final String text = Messages.get(RegionBoss.class, "reward");
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				CharSprite icon = boss.sprite();
				GameScene.show(new WndChooseReward(icon, name, text, rewards, new WndChooseReward.Listener() {
					@Override
					public void onChosen( Item item ) {
						WndChooseReward.grant(item);
					}
				}));
			}
		});
	}

	//uncursed and identified; the last region's boss gives +2, the others +1
	private static Item prize( Generator.Category cat, Region r ){
		Item i = Generator.random(cat);
		if (i == null) i = Generator.random(Generator.Category.WAND);
		i.cursed = false;
		i.level(r.index >= 5 ? 2 : 1);
		i.identify();
		return i;
	}

	private static final String HOME = "home";
	private static final String SPECIAL = "special_timer";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(HOME, home);
		bundle.put(SPECIAL, specialTimer);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		home = bundle.getInt(HOME);
		specialTimer = bundle.getFloat(SPECIAL);
		if (state == HUNTING) BossHealthBar.assignBoss(this);
	}

	protected static boolean alive( Mob m ){
		return m != null && m.isAlive();
	}
}
