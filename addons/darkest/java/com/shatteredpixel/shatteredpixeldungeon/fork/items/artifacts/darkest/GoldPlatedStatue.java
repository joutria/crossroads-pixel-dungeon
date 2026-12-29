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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

/**
 * Darkest PD's Gold Plated Statue: invest gold into it to level it up.
 * While worn, every pile of gold you pick up is worth a little more.
 */
public class GoldPlatedStatue extends DarkestArtifact {

	{
		image = ForkItemSprites.DARKEST_GOLD_STATUE;
		levelCap = 10;
		chargeCap = 0;
	}

	//gold the statue holds itself, put in by the Hand of Midas when the set is linked (MidasSet)
	int hoard = 0;

	public int hoard(){
		return hoard;
	}

	@Override
	protected int useCost() {
		return 0;
	}

	public int investCost(){
		return 40 * (level()+1);
	}

	//bonus on each gold pile, in percent
	public int bonusPercent(){
		return 10 + 6*level();
	}

	@Override
	protected String actionName() {
		return Messages.get(this, "ac_invest", investCost());
	}

	@Override
	protected boolean canUse( Hero hero ) {
		if (level() >= levelCap){
			GLog.i( Messages.get(this, "maxed") );
			return false;
		}
		if (MidasSet.wealth(hero) < investCost()){
			GLog.w( Messages.get(CrackedCoin.class, "no_gold") );
			return false;
		}
		return true;
	}

	@Override
	protected boolean use( Hero hero, Integer cell ) {
		int cost = investCost();
		if (!MidasSet.pay(hero, cost)) return false;
		upgrade();
		Sample.INSTANCE.play(Assets.Sounds.GOLD);
		GLog.p( Messages.get(this, "invested", bonusPercent()) );
		hero.sprite.operate(hero.pos);
		hero.spendAndNext(1f);
		return true;
	}

	@Override
	protected void gainExp( int amount ) {
		//levels only through investment
	}

	//hook from gold pickup: returns the extra gold to add
	public static int bonusFor( Hero hero, int quantity ){
		GoldPlatedStatue s = null;
		if (hero.belongings.artifact instanceof GoldPlatedStatue) s = (GoldPlatedStatue) hero.belongings.artifact;
		else if (hero.belongings.misc instanceof GoldPlatedStatue) s = (GoldPlatedStatue) hero.belongings.misc;
		if (s == null || s.cursed) return 0;
		return Math.round(quantity * s.bonusPercent() / 100f);
	}

	@Override
	public String desc() {
		String desc = Messages.get(this, "desc");
		if (isIdentified()) desc += "\n\n" + Messages.get(this, "stats", bonusPercent(), investCost());
		if (hoard > 0) desc += "\n\n" + Messages.get(this, "hoard", hoard);
		return desc + "\n\n" + MidasSet.desc();
	}

	private static final String HOARD = "hoard";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		if (hoard > 0) bundle.put(HOARD, hoard);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		hoard = bundle.getInt(HOARD);
	}
}
