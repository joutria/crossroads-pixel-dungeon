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

package com.shatteredpixel.shatteredpixeldungeon.fork.items.spells;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Awareness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.SpellSprite;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Spell;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;

/** From ARranged Pixel Dungeon: shows every item left on the floor. */
public class XRay extends Spell {

	{
		image = ForkItemSprites.FORK_XRAY;
		usesTargeting = false;
	}

	//items on the floor, marked on the map until you take them
	public static int reveal( Hero hero ){
		int found = 0;
		for (Heap h : Dungeon.level.heaps.valueList()){
			if (!h.seen) found++;
			h.seen = true;
			for (int n : PathFinder.NEIGHBOURS9) if (Dungeon.level.discoverable[h.pos + n]) Dungeon.level.mapped[h.pos + n] = true;
		}
		Buff.prolong(hero, Awareness.class, Awareness.DURATION);
		Dungeon.observe();
		GameScene.updateFog();
		return found;
	}

	@Override
	protected void onCast( Hero hero ){
		int found = reveal(hero);
		GLog.i(Messages.get(this, found == 0 ? "none" : "found", found));
		SpellSprite.show(hero, SpellSprite.VISION);
		Sample.INSTANCE.play(Assets.Sounds.READ);
		detach(hero.belongings.backpack);
		updateQuickslot();
		Invisibility.dispel();
		hero.sprite.operate(hero.pos);
		hero.spendAndNext(1f);
		Catalog.countUse(getClass());
	}

	@Override
	public int value(){
		return 30 * quantity;
	}

	@Override
	public int energyVal(){
		return 4 * quantity;
	}
}
