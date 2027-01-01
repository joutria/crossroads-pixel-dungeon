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

package com.shatteredpixel.shatteredpixeldungeon.fork.quests;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.Fame;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.Mercenary;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.audio.Sample;

/** Hires out mercenaries for gold, on the third floor of each of SPD's regions. */
public class Recruiter extends QuestNPC {

	{
		spriteClass = Sprite.class;
	}

	//ForkFloor.decorate
	public static void place( Level level ){
		if (!ForkSettings.on(ForkSettings.Feature.MERCENARIES) || Dungeon.branch != 0
				|| Dungeon.depth % 5 != 3 || Dungeon.depth > 25) return;
		int cell = freeCell(level, level.entrance(), 3);
		if (cell < 0) return;
		Recruiter r = new Recruiter();
		r.pos = cell;
		level.mobs.add(r);
	}

	@Override
	protected void talk(){
		final Mercenary.Kind[] kinds = Mercenary.Kind.values();
		String[] opts = new String[kinds.length + 1];
		final boolean[] can = new boolean[kinds.length];
		for (int i = 0; i < kinds.length; i++){
			String name = Messages.titleCase(Messages.get(Mercenary.class, kinds[i].key()));
			opts[i] = kinds[i].rank > Fame.rank() && Fame.on()
					? txt("locked", name, Fame.title(kinds[i].rank))
					: txt("offer", name, Mercenary.price(kinds[i]));
		}
		opts[kinds.length] = txt("bye");
		for (int i = 0; i < kinds.length; i++){
			can[i] = (!Fame.on() || kinds[i].rank <= Fame.rank()) && Mercenary.count() < Mercenary.limit() && Dungeon.gold >= Mercenary.price(kinds[i]);
		}
		GameScene.show(new WndOptions(sprite(), Messages.titleCase(name()),
				opening(txt("intro")) + "\n\n" + txt("terms", Mercenary.count(), Mercenary.limit(), Dungeon.gold), opts){
			//called while the window is being made: may only use captured variables
			@Override
			protected boolean enabled( int index ){
				return index >= can.length || can[index];
			}

			@Override
			protected String lockedReason( int index ){
				Mercenary.Kind k = kinds[index];
				return com.shatteredpixel.shatteredpixeldungeon.fork.ui.Locks.first(Fame.on() && k.rank > Fame.rank() ? txt("no_fame", Fame.title(k.rank)) : null,
						Mercenary.count() >= Mercenary.limit() ? txt(Mercenary.limit() >= 3 ? "too_many_max" : "too_many") : null,
						com.shatteredpixel.shatteredpixeldungeon.fork.ui.Locks.gold(Mercenary.price(k)));
			}

			@Override
			protected boolean hasInfo( int index ){
				return index < Mercenary.Kind.values().length;
			}

			@Override
			protected void onInfo( int index ){
				GameScene.show(new WndOptions(Messages.titleCase(Messages.get(Mercenary.class, kinds[index].key())),
						Messages.get(Mercenary.class, kinds[index].key() + "_desc")));
			}

			@Override
			protected void onSelect( int index ){
				if (index < kinds.length) hire(kinds[index]);
			}
		});
	}

	//null if it can't be done
	public Mercenary hire( Mercenary.Kind kind ){
		if (Fame.on() && kind.rank > Fame.rank()){
			GLog.w(txt("no_fame", Fame.title(kind.rank)));
			return null;
		}
		if (Mercenary.count() >= Mercenary.limit()){
			GLog.w(txt(Mercenary.limit() < 3 ? "too_many" : "too_many_max"));
			return null;
		}
		int price = Mercenary.price(kind);
		if (Dungeon.gold < price){
			GLog.w(txt("no_gold"));
			return null;
		}
		int cell = freeNeighbour(Dungeon.level, Dungeon.hero.pos);
		if (cell < 0) cell = freeNeighbour(Dungeon.level, pos);
		if (cell < 0){
			GLog.w(txt("no_room"));
			return null;
		}
		Dungeon.gold -= price;
		Mercenary m = Mercenary.make(kind, Dungeon.hero.lvl);
		m.pos = cell;
		GameScene.add(m);
		m.yell(Messages.get(m, "hired"));
		Sample.INSTANCE.play(Assets.Sounds.GOLD);
		return m;
	}

	//Darkest PD's minstrel
	public static class Sprite extends NpcSprites.Npc {
		public Sprite(){
			super();
			setup("custom/mods/dpd_minstrel.png", 12, 15, 2, 0, 0, 0, 1);
		}
	}
}
