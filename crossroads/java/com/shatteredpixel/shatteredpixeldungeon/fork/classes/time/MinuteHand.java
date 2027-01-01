/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * Pixel dungeon fork additions
 * Copyright (C) 2026 fork contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.fork.classes.time;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.fork.ui.Locks;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

/**
 * The Time Shifter's own weapon, the only one that doesn't age: the minute hand of a tower clock.
 * Its blows alternate between a weak tick and a strong tock (Hours). Scrolls and the sand of other weapons make it better
 * (Hours.wind: no level gate, a rising price), and its tier goes up only when the player gives up upgrades for it
 * (advance). Up to v2.7.41 the tier grew for free with the hero's level (6 and 12), which made it 13-15% stronger than
 * a found weapon on floors 6 to 12 (Jose, 2026-12-29: "not increasing the tier with levels but sacrificing upgrades").
 */
public class MinuteHand extends MeleeWeapon {

	public static final int STRENGTH = 10;

	//upgrades given up to reach tier 2, 3, 4 and 5. Jose's pick on 2026-12-29 was 1, 2, 3, 4 (v2.7.42); the same day he
	//asked for one more each ("the weapon needs an additional upgrade to increase tier"). A tier already bought stays
	public static final int[] TIER_COST = {2, 3, 4, 5};
	public static final int MAX_TIER = 1 + TIER_COST.length;

	//up to v2.7.41 the tier came from the hero's level: a Minute Hand saved then keeps the tier it had
	public static final int OLD_TIER_2 = 6, OLD_TIER_3 = 12;

	public static final String AC_WIND = "TIME_WIND";
	public static final String AC_ADVANCE = "TIME_ADVANCE";

	{
		image = ForkItemSprites.FORK_MINUTE_HAND;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 0.9f;
		tier = 1;
		unique = true;
		bones = false;
	}

	//it lights up when the next blow is a tock. Hours refreshes the slots each time that changes
	@Override
	public int image(){
		settle();
		return Hours.showsTock(Dungeon.hero) ? ForkItemSprites.FORK_MINUTE_HAND_TOCK : super.image();
	}

	// *** tier ***

	//false for a Minute Hand from a save made before tiers cost upgrades, until its tier is settled
	private boolean tierSettled = true;

	//the tier an old save had: from the level of the hero carrying it, once. While the game is still loading
	//(no hero yet, or another one) it waits, so it never settles on a level that isn't the run's
	private void settle(){
		if (tierSettled) return;
		Hero hero = Dungeon.hero;
		if (hero == null || !hero.belongings.contains(this)) return;
		tier = oldTier(hero.lvl);
		tierSettled = true;
	}

	public static int oldTier( int heroLevel ){
		return heroLevel >= OLD_TIER_3 ? 3 : heroLevel >= OLD_TIER_2 ? 2 : 1;
	}

	public int tier(){
		settle();
		return tier;
	}

	//upgrades the next tier takes, 0 at the top
	public int advanceCost(){
		int t = tier();
		return t >= MAX_TIER ? 0 : TIER_COST[t - 1];
	}

	//why it can't move on now; null when it can
	public String whyNotAdvance(){
		if (tier() >= MAX_TIER) return Messages.get(MinuteHand.class, "why_top", MAX_TIER);
		return Locks.need(trueLevel(), advanceCost(), Messages.get(MinuteHand.class, "upgrades"));
	}

	public boolean canAdvance(){
		return whyNotAdvance() == null;
	}

	//gives up upgrades for one tier. Not degrade(): the enchantment, glyph and curse stay as they are
	public boolean advance(){
		if (!canAdvance()) return false;
		level(trueLevel() - advanceCost());
		tier++;
		updateQuickslot();
		return true;
	}

	@Override
	public int min( int lvl ){
		settle();
		return super.min(lvl);
	}

	@Override
	public int max( int lvl ){
		settle();
		return super.max(lvl);
	}

	@Override
	public int STRReq( int lvl ){
		settle();
		return masteryPotionBonus ? STRENGTH - 2 : STRENGTH;
	}

	private static final String TIER = "minute_tier";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle(bundle);
		settle();
		//not settled yet (never carried since the update): saved without a tier, so the next load tries again
		if (tierSettled) bundle.put(TIER, tier);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle(bundle);
		if (bundle.contains(TIER)){
			tier = Math.max(1, Math.min(MAX_TIER, bundle.getInt(TIER)));
			tierSettled = true;
		} else {
			tier = 1;
			tierSettled = false;
		}
	}

	void wind(){
		//not upgrade(), which could wash away its enchantment
		level(level() + 1);
		updateQuickslot();
	}

	@Override
	public ArrayList<String> actions( Hero hero ){
		ArrayList<String> actions = super.actions(hero);
		if (Hours.is(hero)) actions.add(AC_WIND);
		if (tier() < MAX_TIER) actions.add(AC_ADVANCE);
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ){
		super.execute(hero, action);
		if (action.equals(AC_WIND) && Hours.is(hero)) WndSand.open(hero);
		if (action.equals(AC_ADVANCE)) askAdvance();
	}

	//what it gives and takes, before and after, so nothing is given up blind
	private void askAdvance(){
		final int cost = advanceCost();
		if (cost <= 0) return;
		int lvlNow = buffedLvl(), lvlThen = lvlNow - cost;
		int minNow = min(lvlNow), maxNow = max(lvlNow);
		tier++;
		int minThen = min(lvlThen), maxThen = max(lvlThen);
		tier--;
		String text = Messages.get(MinuteHand.class, "advance_text", cost, tier + 1, minNow, maxNow, minThen, maxThen);
		GameScene.show(new WndOptions(new ItemSprite(this), Messages.titleCase(title()), text,
				Messages.get(MinuteHand.class, "advance_yes", tier + 1, cost), Messages.get(MinuteHand.class, "advance_no")){
			@Override
			protected boolean enabled( int index ){
				return index != 0 || canAdvance();
			}

			@Override
			protected String lockedReason( int index ){
				return index == 0 ? whyNotAdvance() : null;
			}

			@Override
			protected void onSelect( int index ){
				if (index == 0 && advance()){
					GLog.p(Messages.get(MinuteHand.class, "advanced", tier));
					Sample.INSTANCE.play(Assets.Sounds.EVOKE);
				}
			}
		});
	}

	@Override
	public String statsInfo(){
		String next = tier() >= MAX_TIER ? Messages.get(MinuteHand.class, "next_top")
				: Messages.get(MinuteHand.class, "next_tier", tier() + 1, advanceCost());
		return Messages.get(this, "stats_desc", TIER_COST[0], TIER_COST[1], TIER_COST[2], TIER_COST[3], next, Hours.WINDING_MORE);
	}
}
