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

package com.shatteredpixel.shatteredpixeldungeon.fork.items.restored;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WellWater;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTransmutation;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.TippedDart;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

/**
 * The Well of Transmutation from SPD before v0.7.0: throw an item in and it comes back
 * changed into another item of the same kind. Drinking from it does nothing.
 */
public class WaterOfTransmutation extends WellWater {

	@Override
	protected boolean affectHero( Hero hero ) {
		return false;
	}

	@Override
	protected Item affectItem( Item item, int pos ) {
		if (!ScrollOfTransmutation.canChange(item)) {
			GLog.w(Messages.get(this, "refused", item.name()));
			return null;
		}
		Item result = ScrollOfTransmutation.changeItem(item);
		if (result == null) {
			GLog.w(Messages.get(this, "refused", item.name()));
			return null;
		}
		//a set of thrown weapons changes as a whole, WellWater must not leave part of the old one behind
		if (result != item && item instanceof MissileWeapon && !(item instanceof TippedDart)) {
			item.quantity(1);
		}
		if (result.isIdentified()) {
			Catalog.setSeen(result.getClass());
			Statistics.itemTypesDiscovered.add(result.getClass());
		}
		Sample.INSTANCE.play(Assets.Sounds.DRINK);
		CellEmitter.get(pos).start(Speck.factory(Speck.CHANGE), 0.2f, 10);
		GLog.p(Messages.get(this, "procced", result.title()));
		return result;
	}

	@Override
	public Notes.Landmark landmark() {
		return null;
	}

	@Override
	public void use( BlobEmitter emitter ) {
		super.use(emitter);
		emitter.start(Speck.factory(Speck.CHANGE), 0.2f, 0);
	}

	@Override
	public String tileDesc() {
		return Messages.get(this, "desc");
	}
}
