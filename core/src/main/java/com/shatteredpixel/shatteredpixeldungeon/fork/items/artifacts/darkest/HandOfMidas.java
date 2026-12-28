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
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ElmoParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.noosa.audio.Sample;

/**
 * Darkest PD's Hand of Midas: touch an item to turn it into gold, worth more than a
 * shopkeeper would pay. Better hands pay better.
 */
public class HandOfMidas extends DarkestArtifact {

	{
		image = ForkItemSprites.DARKEST_HAND_MIDAS;
		levelCap = 5;
		chargeCap = 2;
		charge = chargeCap;
	}

	@Override
	protected float turnsPerCharge() {
		return 100f;
	}

	public float rate(){
		return 1.25f + 0.15f*level();
	}

	@Override
	protected String actionName() {
		return Messages.get(this, "ac_touch");
	}

	@Override
	protected boolean canUse( Hero hero ) {
		GameScene.selectItem(selector);
		return false;
	}

	@Override
	protected boolean use( Hero hero, Integer cell ) {
		return false;
	}

	private final WndBag.ItemSelector selector = new WndBag.ItemSelector() {
		@Override
		public String textPrompt() {
			return Messages.get(HandOfMidas.class, "prompt");
		}

		@Override
		public boolean itemSelectable( Item item ) {
			return item != HandOfMidas.this && !item.unique && !item.isEquipped(Dungeon.hero)
					&& item.value() > 0 && !(item instanceof Gold);
		}

		@Override
		public void onSelect( Item item ) {
			if (item == null || user == null || charge < useCost()) return;
			int gold = Math.max(1, Math.round(item.value() * rate()));
			item.detachAll(user.belongings.backpack);
			MidasSet.handGold(user, gold);
			Sample.INSTANCE.play(Assets.Sounds.GOLD);
			user.sprite.emitter().burst(ElmoParticle.FACTORY, 8);
			GLog.p( Messages.get(HandOfMidas.class, "turned", item.name(), gold) );
			spendCharge();
			user.sprite.operate(user.pos);
			user.spendAndNext(1f);
		}
	};

	@Override
	public String desc() {
		String desc = Messages.get(this, "desc");
		if (isIdentified()) desc += "\n\n" + Messages.get(this, "stats", Math.round(rate()*100));
		return desc + "\n\n" + MidasSet.desc();
	}
}
