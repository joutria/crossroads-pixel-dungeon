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

package com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLightning;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Darkest PD's Cracked Coin: it has no charge of its own and spends your gold instead,
 * either on a shield or on a lightning bolt. Spending gold through it levels it up.
 */
public class CrackedCoin extends DarkestArtifact {

	public static final String AC_SHIELD = "SHIELD";

	{
		image = ForkItemSprites.DARKEST_CRACKED_COIN;
		levelCap = 10;
		chargeCap = 0;
		charge = 0;
	}

	@Override
	protected int useCost() {
		return 0;
	}

	@Override
	protected int expToLevel() {
		return 3 + level();
	}

	public static int zapCost(){
		return 10 + 3*Dungeon.scalingDepth();
	}

	public static int shieldCost(){
		return 15 + 4*Dungeon.scalingDepth();
	}

	public int shieldAmount(){
		return 4 + Dungeon.scalingDepth() + 2*level();
	}

	public int minDmg(){
		return 3 + Dungeon.scalingDepth()/2 + level();
	}

	public int maxDmg(){
		return 8 + Dungeon.scalingDepth() + 2*level();
	}

	@Override
	protected String actionName() {
		return Messages.get(this, "ac_zap", zapCost());
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (action.equals(AC_SHIELD)) return Messages.get(this, "ac_shield", shieldCost());
		return super.actionName(action, hero);
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		if (isEquipped( hero ) && !cursed && hero.buff(MagicImmune.class) == null) {
			actions.add(AC_SHIELD);
		}
		return actions;
	}

	@Override
	protected boolean canUse( Hero hero ) {
		if (MidasSet.wealth(hero) < zapCost()){
			GLog.w( Messages.get(this, "no_gold") );
			return false;
		}
		return true;
	}

	@Override
	protected boolean targeted() {
		return true;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute(hero, action);
		if (action.equals(AC_SHIELD) && isEquipped(hero) && !cursed && hero.buff(MagicImmune.class) == null){
			if (!MidasSet.pay(hero, shieldCost())){
				GLog.w( Messages.get(this, "no_gold") );
				QuickSlotButton.cancel();
				return;
			}
			Buff.affect(hero, Barrier.class).setShield(shieldAmount());
			hero.sprite.showStatus(CharSprite.POSITIVE, Integer.toString(shieldAmount()));
			Sample.INSTANCE.play(Assets.Sounds.GOLD);
			spendCharge();
			hero.spendAndNext(1f);
		}
	}

	@Override
	protected boolean use( Hero hero, Integer cell ) {
		Char target = Actor.findChar(cell);
		if (target == null || target == hero || !Dungeon.level.heroFOV[cell]){
			GLog.w( Messages.get(this, "bad_target") );
			return false;
		}
		if (!MidasSet.pay(hero, zapCost())){
			GLog.w( Messages.get(this, "no_gold") );
			return false;
		}
		hero.sprite.zap(cell);
		hero.sprite.parent.addToFront( new Lightning( hero.pos, cell, null ) );
		Sample.INSTANCE.play( Assets.Sounds.LIGHTNING );
		target.damage(Random.NormalIntRange(minDmg(), maxDmg()), new WandOfLightning());
		target.sprite.flash();
		artifactProc(target, visiblyUpgraded(), 1);
		hero.spendAndNext(1f);
		return true;
	}

	@Override
	public String desc() {
		String desc = Messages.get(this, "desc");
		if (isIdentified()) desc += "\n\n" + Messages.get(this, "stats",
				zapCost(), minDmg(), maxDmg(), shieldCost(), shieldAmount());
		return desc + "\n\n" + MidasSet.desc();
	}
}
