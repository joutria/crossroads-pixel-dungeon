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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

/**
 * A whistle to give orders to every ally at once, or to pick one from a list.
 * Shouting orders takes no time. Put it in a quickslot.
 */
public class CommandWhistle extends Item {

	public static final String AC_COMMAND = "COMMAND";

	{
		image = ItemSpriteSheet.FORK_WHISTLE;
		defaultAction = AC_COMMAND;
		unique = true;
		bones = false;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_COMMAND);
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute(hero, action);
		if (action.equals(AC_COMMAND)){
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
			GameScene.show(new WndAllies(allies));
		}
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	/** The whistle's window: orders for everyone, then one row per ally. */
	public static class WndAllies extends WndOptions {

		private static final int ALL = 5;
		private ArrayList<Mob> allies;
		//WndOptions builds its buttons inside its constructor, before our fields are set,
		//so the overridden checks below read the values stashed while building the options
		private static ArrayList<Mob> building;

		private ArrayList<Mob> list(){
			return allies != null ? allies : building;
		}

		public WndAllies( ArrayList<Mob> allies ){
			super(new com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite(ItemSpriteSheet.FORK_WHISTLE), Messages.get(CommandWhistle.class, "wnd_title"),
					Messages.get(CommandWhistle.class, "wnd_body", allies.size()), options(allies));
			this.allies = allies;
		}

		private static String[] options( ArrayList<Mob> allies ){
			building = allies;
			String[] opts = new String[ALL + allies.size()];
			opts[0] = Messages.get(CommandWhistle.class, "all_follow");
			opts[1] = Messages.get(CommandWhistle.class, "all_hold");
			opts[2] = Messages.get(CommandWhistle.class, "all_attack");
			opts[3] = Messages.get(CommandWhistle.class, "all_roam");
			opts[4] = Messages.get(CommandWhistle.class, "all_retreat");
			for (int i = 0; i < allies.size(); i++){
				Mob m = allies.get(i);
				opts[ALL + i] = Messages.titleCase(m.name()) + " " + m.HP + "/" + m.HT + " - " + AllyOrders.orderName(m);
			}
			return opts;
		}

		@Override
		protected boolean hasIcon( int index ) {
			return index >= ALL;
		}

		@Override
		protected Image getIcon( int index ) {
			return index >= ALL ? list().get(index - ALL).sprite() : null;
		}

		@Override
		protected void onSelect( int index ) {
			switch (index){
				case 0: for (Mob m : allies) if (m.isAlive()) AllyOrders.follow(m); break;
				case 1: for (Mob m : allies) if (m.isAlive()) AllyOrders.hold(m); break;
				case 2: WndAllyOrders.pickTarget(allies); break;
				case 3: for (Mob m : allies) if (m.isAlive()) AllyOrders.roam(m); break;
				case 4: for (Mob m : allies) if (m.isAlive()) AllyOrders.retreat(m); break;
				default:
					Mob m = allies.get(index - ALL);
					if (m.isAlive()) GameScene.show(new WndAllyOrders(m));
			}
		}
	}
}
