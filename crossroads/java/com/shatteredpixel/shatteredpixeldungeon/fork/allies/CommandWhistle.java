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

package com.shatteredpixel.shatteredpixeldungeon.fork.allies;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.fork.fx.ForkFx;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.skills.Skill;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

/**
 * Giving orders to every ally at once, or to one picked from a list. It was a whistle in the backpack; now it is
 * an ability the hero has from their first ally on (fork/skills), and old saves turn the whistle into it when they
 * load. The class keeps its name so that those saves still read. Giving orders takes no time.
 */
public class CommandWhistle extends Skill {

	{
		image = ForkItemSprites.FORK_WHISTLE;
	}

	@Override
	protected void use( Hero hero ) {
		if (!AllyOrders.on()){
			GLog.w(Messages.get(this, "off"));
			return;
		}
		final ArrayList<Mob> allies = AllyOrders.allies();
		if (allies.isEmpty()){
			GLog.i(Messages.get(this, "no_allies"));
			return;
		}
		Sample.INSTANCE.play(Assets.Sounds.MELD, 0.6f, 1.6f);
		ForkFx.whistle(hero.sprite);
		//with one ally there is nobody to choose
		GameScene.show(allies.size() == 1 ? new WndAllyOrders(allies.get(0)) : new WndAllies(allies));
	}

	/** The whistle's window: orders for everyone, then one row per ally. */
	public static class WndAllies extends Window {

		private static final String[] ORDERS = {"follow", "hold", "attack", "roam", "retreat"};

		private final ArrayList<Mob> allies;

		public WndAllies( ArrayList<Mob> allies ){
			super();
			this.allies = allies;

			IconTitle title = new IconTitle(new ItemSprite(ForkItemSprites.FORK_WHISTLE), Messages.get(CommandWhistle.class, "wnd_title"));
			title.setRect(0, 0, WndAllyOrders.WIDTH, 0);
			add(title);

			ArrayList<RedButton> grid = new ArrayList<>();
			for (int i = 0; i < ORDERS.length; i++){
				final int order = i;
				grid.add(new RedButton(Messages.get(WndAllyOrders.class, ORDERS[i]), 7){
					@Override
					protected void onClick() {
						hide();
						all(order);
					}
				});
			}
			float pos = WndAllyOrders.grid(this, grid, 2, title.bottom() + WndAllyOrders.GAP);

			RenderedTextBlock one = PixelScene.renderTextBlock(Messages.get(CommandWhistle.class, "wnd_one"), 6);
			one.maxWidth(WndAllyOrders.WIDTH);
			one.setPos(0, pos + 1);
			add(one);
			pos = one.bottom() + WndAllyOrders.GAP;

			for (final Mob m : allies){
				RedButton b = new RedButton(Messages.get(CommandWhistle.class, "row",
						Messages.titleCase(m.name()), m.HP, m.HT, AllyOrders.orderName(m)), 6){
					@Override
					protected void onClick() {
						hide();
						if (m.isAlive()) GameScene.show(new WndAllyOrders(m));
					}
				};
				b.icon(m.sprite());
				b.multiline = b.leftJustify = true;
				b.setRect(0, pos, WndAllyOrders.WIDTH, WndAllyOrders.BTN);
				add(b);
				pos = b.bottom() + 1;
			}
			resize(WndAllyOrders.WIDTH, (int) Math.ceil(pos) - 1);
		}

		private void all( int order ){
			if (order == 2){
				WndAllyOrders.pickTarget(allies);
				return;
			}
			for (Mob m : allies){
				if (!m.isAlive()) continue;
				switch (order){
					case 0: AllyOrders.follow(m); break;
					case 1: AllyOrders.hold(m); break;
					case 3: AllyOrders.roam(m); break;
					case 4: AllyOrders.retreat(m); break;
				}
			}
		}
	}
}
