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

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.util.ArrayList;

/**
 * Shared base for the artifacts ported from Darkest Pixel Dungeon.
 * Handles one "use" action, charge that refills over time, optional cell targeting,
 * and levelling up through use, so each artifact only describes its own effect.
 */
public abstract class DarkestArtifact extends Artifact {

	public static final String AC_USE = "USE";

	{
		defaultAction = AC_USE;
	}

	protected Hero user;

	//turns to regain one charge at level 0; faster at higher levels
	protected float turnsPerCharge(){
		return 40f;
	}

	//charges each use costs
	protected int useCost(){
		return 1;
	}

	//uses needed to gain a level, at the current level
	protected int expToLevel(){
		return 2 + level();
	}

	public int expNeeded(){
		return expToLevel();
	}

	//whether using the artifact needs a target cell
	protected boolean targeted(){
		return false;
	}

	//whether the artifact can be used right now beyond the charge check
	protected boolean canUse( Hero hero ){
		return true;
	}

	//returns true if the use went through and should cost charge
	protected abstract boolean use( Hero hero, Integer cell );

	protected String actionName(){
		return Messages.get(this, "ac_use");
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (action.equals(AC_USE)) return actionName();
		return super.actionName(action, hero);
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		if (isEquipped( hero ) && hero.buff(MagicImmune.class) == null
				&& (!cursed || usableWhenCursed())) {
			actions.add(AC_USE);
		}
		return actions;
	}

	protected boolean usableWhenCursed(){
		return false;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute(hero, action);

		if (hero.buff(MagicImmune.class) != null) return;

		if (action.equals(AC_USE)){
			user = hero;
			if (!isEquipped(hero)) {
				GLog.i( Messages.get(Artifact.class, "need_to_equip") );
				QuickSlotButton.cancel();
			} else if (charge < useCost()) {
				GLog.i( Messages.get(DarkestArtifact.class, "no_charge") );
				QuickSlotButton.cancel();
			} else if (cursed && !usableWhenCursed()) {
				GLog.i( Messages.get(DarkestArtifact.class, "cursed") );
				QuickSlotButton.cancel();
			} else if (!canUse(hero)) {
				QuickSlotButton.cancel();
			} else if (targeted()) {
				GameScene.selectCell(targeter);
			} else if (use(hero, null)) {
				spendCharge();
			}
		}
	}

	//An artifact that can't level (levelCap 0, like the right Eye of the Elder) stays at +0, whatever tries to give it
	//levels: boss prizes, gifts, heirlooms. Saves load through upgrade(), so old ones with a level come back at +0
	@Override
	public Item level( int value ){
		return super.level(levelCap > 0 ? value : 0);
	}

	@Override
	public Item upgrade(){
		return levelCap > 0 ? super.upgrade() : this;
	}

	@Override
	public Item degrade(){
		return levelCap > 0 ? super.degrade() : this;
	}

	protected void spendCharge(){
		charge -= useCost();
		if (charge < 0) charge = 0;
		Catalog.countUse(getClass());
		gainExp(1);
		updateQuickslot();
	}

	protected void gainExp( int amount ){
		if (level() >= levelCap) return;
		exp += amount;
		if (exp >= expToLevel()){
			exp -= expToLevel();
			upgrade();
			onLevelUp();
			GLog.p( Messages.get(DarkestArtifact.class, "levelup", name()) );
		}
	}

	protected void onLevelUp(){
		chargeCap = Math.max(chargeCap, chargeCapAt(level()));
	}

	protected int chargeCapAt( int lvl ){
		return chargeCap;
	}

	protected final CellSelector.Listener targeter = new CellSelector.Listener() {
		@Override
		public void onSelect( Integer cell ) {
			if (cell == null || user == null) return;
			if (use(user, cell)) {
				spendCharge();
			}
		}

		@Override
		public String prompt() {
			return Messages.get(DarkestArtifact.this, "prompt");
		}
	};

	@Override
	protected ArtifactBuff passiveBuff() {
		return new Recharge();
	}

	@Override
	public void charge( Hero target, float amount ) {
		if (charge < chargeCap){
			partialCharge += amount / turnsPerCharge() * 10f;
			while (partialCharge >= 1f && charge < chargeCap){
				partialCharge--;
				charge++;
			}
			updateQuickslot();
		}
	}

	//extra effect each turn while equipped, for artifacts with a passive side
	protected void passiveTick( Char target ){
	}

	public class Recharge extends ArtifactBuff {
		@Override
		public boolean act() {
			if (charge < chargeCap && !isCursed() && target.buff(MagicImmune.class) == null){
				float turns = turnsPerCharge() / (1f + 0.1f*level());
				partialCharge += rechargeSpeedMultiplier(target) / turns;
				while (partialCharge >= 1f && charge < chargeCap){
					partialCharge--;
					charge++;
				}
				if (charge >= chargeCap) partialCharge = 0;
				updateQuickslot();
			}
			passiveTick(target);
			spend(TICK);
			return true;
		}
	}
}
