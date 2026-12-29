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
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ShieldBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

/**
 * Darkest PD's Riemannian Manifold Shield: every so often it wraps you in a ward that
 * swallows one whole hit. Each blocked hit teaches it to ward you sooner.
 */
public class ManifoldShield extends Artifact {

	{
		image = ForkItemSprites.DARKEST_MANIFOLD_SHIELD;
		levelCap = 10;
		chargeCap = 100;
		charge = 0;
		defaultAction = "NONE";
	}

	public int wardInterval(){
		return 60 - 4*level();
	}

	@Override
	protected ArtifactBuff passiveBuff() {
		return new Warding();
	}

	@Override
	public void charge( Hero target, float amount ) {
		if (charge < chargeCap){
			charge = Math.min(chargeCap, charge + Math.round(amount * 100f / wardInterval()));
			updateQuickslot();
		}
	}

	void blocked(){
		exp++;
		if (exp >= 2 + level() && level() < levelCap){
			exp = 0;
			upgrade();
			GLog.p( Messages.get(DarkestArtifact.class, "levelup", name()) );
		}
		updateQuickslot();
	}

	@Override
	public String desc() {
		String desc = Messages.get(this, "desc");
		if (isIdentified()) desc += "\n\n" + Messages.get(this, "stats", wardInterval());
		return desc;
	}

	public class Warding extends ArtifactBuff {
		private float partial = 0;

		@Override
		public boolean act() {
			if (!isCursed() && target.buff(MagicImmune.class) == null && target.buff(Ward.class) == null){
				partial += 100f * rechargeSpeedMultiplier(target) / wardInterval();
				while (partial >= 1f && charge < chargeCap){
					partial--;
					charge++;
				}
				if (charge >= chargeCap){
					charge = 0;
					partial = 0;
					Ward w = Buff.affect(target, Ward.class);
					w.setShield(Math.max(1, target.HT/4));
					target.sprite.showStatus(CharSprite.POSITIVE, Messages.get(ManifoldShield.class, "warded"));
				}
				updateQuickslot();
			}
			spend(TICK);
			return true;
		}
	}

	//absorbs one whole hit, however large, and then breaks
	public static class Ward extends ShieldBuff {
		{
			type = buffType.POSITIVE;
			shieldUsePriority = 3;
		}

		@Override
		public int absorbDamage( int dmg ) {
			if (dmg <= 0) return dmg;
			Sample.INSTANCE.play(Assets.Sounds.HIT_PARRY);
			if (target != null) {
				target.sprite.showStatus(CharSprite.NEUTRAL, Messages.get(ManifoldShield.class, "blocked"));
				if (target instanceof Hero){
					Hero h = (Hero) target;
					if (h.belongings.artifact instanceof ManifoldShield) ((ManifoldShield) h.belongings.artifact).blocked();
					else if (h.belongings.misc instanceof ManifoldShield) ((ManifoldShield) h.belongings.misc).blocked();
				}
			}
			detach();
			return 0;
		}

		@Override
		public int icon() {
			return BuffIndicator.ARMOR;
		}

		@Override
		public void tintIcon( com.watabou.noosa.Image icon ) {
			icon.hardlight(0.6f, 0.4f, 1f);
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc");
		}
	}
}
