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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ui.GrowthBar;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoMob;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;

import java.util.ArrayList;

/**
 * Orders for one ally: opens when you examine (long-press / right-click) an ally,
 * or when you pick it in the command whistle's list. Everything about the ally is one tap from here:
 * orders and stances (the current ones in yellow), its level, skills, inventory and details.
 */
public class WndAllyOrders extends Window {

	static final int WIDTH = 124, GAP = 2, BTN = 18;
	private static final int PLAIN = 0xFFFFFF, DIM = 0xBBBBBB;

	private static final String[] ORDER_KEYS = {"follow", "hold", "goto", "roam", "retreat"};

	private final Mob ally;
	private final RedButton[] orders = new RedButton[ORDER_KEYS.length];
	private final RedButton[] stances = new RedButton[AllyOrders.Stance.values().length];

	public WndAllyOrders( Mob ally ){
		super();
		this.ally = ally;

		IconButton info = new IconButton(Icons.get(Icons.INFO)){
			@Override
			protected void onClick() {
				GameScene.show(new WndTitledMessage(Icons.get(Icons.INFO), txt("help"), helpText()));
			}
			@Override
			protected String hoverText() {
				return txt("help");
			}
		};
		info.setRect(WIDTH - 16, 0, 16, 16);
		add(info);

		IconTitle title = new IconTitle(ally.sprite(), Messages.titleCase(ally.name()));
		title.setRect(0, 0, WIDTH - 18, 0);
		add(title);
		float pos = title.bottom() + GAP;

		if (AllyProgress.on()){
			AllyProgress.AllyData d = AllyProgress.data(ally);
			boolean top = d.lvl >= AllyProgress.MAX_LEVEL;
			RenderedTextBlock lvl = small(txt(top ? "level_top" : "level", d.lvl), TITLE_COLOR);
			lvl.setPos(0, pos);
			RenderedTextBlock xp = small(txt("health", ally.HP, ally.HT)
					+ (top ? "" : "   " + txt("xp", d.xp, AllyProgress.xpToNext(d.lvl))), PLAIN);
			xp.setPos(WIDTH - xp.width(), pos);
			PixelScene.align(xp);
			GrowthBar bar = new GrowthBar();
			bar.setRect(0, lvl.bottom() + 2, WIDTH, 2);
			bar.value(top ? 1 : d.xp / (float) AllyProgress.xpToNext(d.lvl));
			add(bar);
			pos = bar.bottom() + GAP + 1;
		}

		ArrayList<RedButton> grid = new ArrayList<>();
		for (int i = 0; i < orders.length; i++){
			final int order = i;
			orders[i] = new RedButton(txt(ORDER_KEYS[i]), 7){
				@Override
				protected void onClick() {
					hide();
					if (WndAllyOrders.this.ally.isAlive()) give(order);
				}
			};
			grid.add(orders[i]);
		}
		grid.add(new RedButton(txt("details"), 7){
			@Override
			protected void onClick() {
				GameScene.show(new WndInfoMob(WndAllyOrders.this.ally));
			}
		});
		pos = grid(this, grid, 2, pos);

		RenderedTextBlock stance = small(txt("stance_title"), DIM);
		stance.setPos(0, pos + 1);
		pos = stance.bottom() + GAP;
		grid = new ArrayList<>();
		for (final AllyOrders.Stance s : AllyOrders.Stance.values()){
			//the window stays: a stance usually goes with an order
			stances[s.ordinal()] = new RedButton(Messages.capitalize(AllyOrders.stanceName(s)), 7){
				@Override
				protected void onClick() {
					if (!WndAllyOrders.this.ally.isAlive()) return;
					AllyOrders.stance(WndAllyOrders.this.ally, s);
					highlight();
				}
			};
			grid.add(stances[s.ordinal()]);
		}
		pos = grid(this, grid, 3, pos) + GAP;

		grid = new ArrayList<>();
		int points = AllyTree.pointsLeft(ally);
		RedButton skills = new RedButton(points > 0 ? txt("skills_points", points) : txt("skills"), 7){
			@Override
			protected void onClick() {
				hide();
				if (WndAllyOrders.this.ally.isAlive()) GameScene.show(new AllySkills.WndAllySkills(WndAllyOrders.this.ally));
			}
		};
		if (points > 0) skills.textColor(TITLE_COLOR);
		grid.add(skills);
		if (AllyProgress.on()) grid.add(new RedButton(txt("gear"), 7){
			@Override
			protected void onClick() {
				hide();
				if (WndAllyOrders.this.ally.isAlive()) GameScene.show(new WndAllyInventory(WndAllyOrders.this.ally));
			}
		});
		//with points to spend its label is longer: a row each, so the label fits
		pos = grid(this, grid, points > 0 ? 1 : grid.size(), pos);

		highlight();
		resize(WIDTH, (int) Math.ceil(pos) - 1);
	}

	private void highlight(){
		int now;
		switch (AllyOrders.orderOf(ally)){
			case HOLD:              now = 1; break;
			case GOTO: case ATTACK: now = 2; break;
			case ROAM:              now = 3; break;
			case RETREAT:           now = 4; break;
			default:                now = 0;
		}
		for (int i = 0; i < orders.length; i++) orders[i].textColor(i == now ? TITLE_COLOR : PLAIN);
		int s = AllyOrders.stanceOf(ally).ordinal();
		for (int i = 0; i < stances.length; i++) stances[i].textColor(i == s ? TITLE_COLOR : PLAIN);
	}

	private void give( int order ){
		switch (order){
			case 0: AllyOrders.follow(ally); break;
			case 1: AllyOrders.hold(ally); break;
			case 2:
				ArrayList<Mob> one = new ArrayList<>();
				one.add(ally);
				pickCell(one);
				break;
			case 3: AllyOrders.roam(ally); break;
			case 4: AllyOrders.retreat(ally); break;
		}
	}

	private String helpText(){
		StringBuilder s = new StringBuilder();
		if (AllyProgress.on()) s.append(AllyProgress.perks(ally)).append("\n\n");
		for (String k : ORDER_KEYS) s.append("_").append(txt(k)).append(":_ ").append(txt(k + "_info")).append("\n\n");
		return s.append(txt("stance_info")).toString();
	}

	private RenderedTextBlock small( String text, int color ){
		RenderedTextBlock t = PixelScene.renderTextBlock(text, 6);
		t.hardlight(color);
		add(t);
		return t;
	}

	private static String txt( String key, Object... args ){
		return Messages.get(WndAllyOrders.class, key, args);
	}

	//rows of equal buttons; returns where the next thing goes. Shared with the whistle
	static float grid( Window w, ArrayList<RedButton> buttons, int cols, float pos ){
		float width = (WIDTH - (cols - 1)) / (float) cols;
		for (int i = 0; i < buttons.size(); i++){
			RedButton b = buttons.get(i);
			b.multiline = true;
			b.setRect((i % cols) * (width + 1), pos + (i / cols) * (BTN + 1), width, BTN);
			w.add(b);
		}
		return pos + ((buttons.size() + cols - 1) / cols) * (BTN + 1);
	}

	//shared with the whistle: send these allies to a spot
	static void pickCell( final ArrayList<Mob> allies ){
		GameScene.selectCell(new CellSelector.Listener() {
			@Override
			public void onSelect( Integer cell ) {
				if (cell == null) return;
				if (!Dungeon.level.passable[cell] && !Dungeon.level.avoid[cell]){
					GLog.w(Messages.get(WndAllyOrders.class, "bad_cell"));
					return;
				}
				Char ch = Actor.findChar(cell);
				if (ch != null && ch.alignment == Char.Alignment.ENEMY){
					for (Mob m : allies) AllyOrders.attack(m, ch);
					return;
				}
				for (Mob m : allies) AllyOrders.goTo(m, cell);
			}
			@Override
			public String prompt() {
				return Messages.get(WndAllyOrders.class, "goto_prompt");
			}
		});
	}

	//shared with the whistle: pick an enemy for these allies
	static void pickTarget( final ArrayList<Mob> allies ){
		GameScene.selectCell(new CellSelector.Listener() {
			@Override
			public void onSelect( Integer cell ) {
				if (cell == null) return;
				Char ch = Actor.findChar(cell);
				if (ch == null || ch.alignment != Char.Alignment.ENEMY || !Dungeon.level.heroFOV[cell]){
					GLog.w(Messages.get(WndAllyOrders.class, "no_target"));
					return;
				}
				for (Mob m : allies) AllyOrders.attack(m, ch);
			}
			@Override
			public String prompt() {
				return Messages.get(WndAllyOrders.class, "attack_prompt");
			}
		});
	}
}
