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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.fork.ui.Locks;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TimekeepersHourglass;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;

import java.util.ArrayList;

/** What the sand can be spent on. It opens from the pouch of sand and from the Minute Hand. */
public class WndSand {

	private enum Use {
		ONE, FILL, WIND, REFILL, BAG, BUILD;

		boolean shown( Hero hero ){
			switch (this){
				case REFILL: case BAG: return TimeGlass.carried(hero) != null;
				case BUILD:            return TimeGlass.canBuild(hero);
				default:               return true;
			}
		}

		boolean possible( Hero hero ){
			Hours h = Hours.of(hero);
			TimekeepersHourglass glass = TimeGlass.carried(hero);
			switch (this){
				case ONE: case FILL: default: return h.hoursFromSand() > 0;
				case WIND:   return h.canWind();
				case REFILL: return h.sand() >= TimeGlass.REFILL && !glass.cursed && !glass.isFullyCharged();
				case BAG:    return h.sand() >= TimeGlass.BAG && TimeGlass.canGrow(glass);
				case BUILD:  return h.sand() >= TimeGlass.BUILD;
			}
		}

		//why it can't be done now, and what it needs; null when it can
		String whyNot( Hero hero ){
			if (possible(hero)) return null;
			Hours h = Hours.of(hero);
			TimekeepersHourglass glass = TimeGlass.carried(hero);
			switch (this){
				case ONE: case FILL: default:
					return Messages.get(WndSand.class, h.sand() <= 0 ? "why_no_sand" : "why_full", h.max());
				case WIND:
					if (hero.belongings.getItem(MinuteHand.class) == null) return Messages.get(WndSand.class, "why_no_hand");
					return Locks.need(h.sand(), h.windingCost(), Messages.get(WndSand.class, "sand"));
				case REFILL:
					if (glass.cursed) return Messages.get(WndSand.class, "why_cursed");
					if (glass.isFullyCharged()) return Messages.get(WndSand.class, "why_charged");
					return Locks.need(h.sand(), TimeGlass.REFILL, Messages.get(WndSand.class, "sand"));
				case BAG:
					if (glass.cursed) return Messages.get(WndSand.class, "why_cursed");
					if (!TimeGlass.canGrow(glass)) return Messages.get(WndSand.class, "why_biggest");
					return Locks.need(h.sand(), TimeGlass.BAG, Messages.get(WndSand.class, "sand"));
				case BUILD:
					return Locks.need(h.sand(), TimeGlass.BUILD, Messages.get(WndSand.class, "sand"));
			}
		}

		String label( Hero hero ){
			Hours h = Hours.of(hero);
			switch (this){
				case ONE: default: return Messages.get(WndSand.class, "one");
				case FILL:   return Messages.get(WndSand.class, "fill", h.hoursFromSand());
				case WIND:   return Messages.get(WndSand.class, "wind", h.windingCost());
				case REFILL: return Messages.get(WndSand.class, "refill", TimeGlass.REFILL);
				case BAG:    return Messages.get(WndSand.class, "bag", TimeGlass.BAG);
				case BUILD:  return Messages.get(WndSand.class, "build", TimeGlass.BUILD);
			}
		}

		void spend( Hero hero ){
			Hours h = Hours.of(hero);
			switch (this){
				case ONE:    h.turnSand(1); break;
				case FILL:   h.turnSand(h.hoursFromSand()); break;
				case WIND:   h.wind(); break;
				case REFILL: TimeGlass.refill(hero); break;
				case BAG:    TimeGlass.grow(hero); break;
				case BUILD:  TimeGlass.build(hero); break;
			}
		}

		//those that are often repeated leave the window open
		boolean again(){
			return this == ONE || this == REFILL;
		}
	}

	public static void open( final Hero hero ){
		final ArrayList<Use> uses = new ArrayList<>();
		for (Use u : Use.values()) if (u.shown(hero)) uses.add(u);
		String[] labels = new String[uses.size()];
		for (int i = 0; i < labels.length; i++) labels[i] = uses.get(i).label(hero);

		GameScene.show(new WndOptions(new ItemSprite(ForkItemSprites.FORK_SAND), Messages.get(WndSand.class, "title"), text(hero), labels){
			@Override
			protected boolean enabled( int index ){
				return uses.get(index).possible(hero);
			}

			@Override
			protected String lockedReason( int index ){
				return uses.get(index).whyNot(hero);
			}

			@Override
			protected void onSelect( int index ){
				Use u = uses.get(index);
				u.spend(hero);
				if (u.again() && u.possible(hero)) open(hero);
			}
		});
	}

	private static String text( Hero hero ){
		Hours h = Hours.of(hero);
		String txt = Messages.get(WndSand.class, "text", h.sand(), h.hours(), h.max());
		if (TimeGlass.carried(hero) != null) txt += "\n\n" + Messages.get(WndSand.class, "glass");
		return txt;
	}
}
