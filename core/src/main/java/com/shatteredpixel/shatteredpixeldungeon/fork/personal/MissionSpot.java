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

package com.shatteredpixel.shatteredpixeldungeon.fork.personal;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.hero.Pressure;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.ForkRegions;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfHoneyedHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/** Who or what a chapter or an errand waits for on a floor. What it asks for depends on its task. */
public class MissionSpot extends QuestNPC {

	//how close the hero has to stay in a VIGIL or a CALM
	private static final int NEAR = 3;
	private static final int WAVE = 8;

	public String taskId = "";

	private boolean running;     //a vigil or a calm wait has started
	private int left;            //turns to go: of the wait, or until the attackers win
	private int given;           //items handed over so far
	private int question;        //answers right so far
	private int[] foes = {};     //attackers of a rescue or guards of a box

	public MissionSpot(){}

	public MissionSpot( String taskId ){
		this.taskId = taskId;
	}

	private Task task(){
		return MissionTable.byId(taskId);
	}

	//no spriteClass: the route map leaves out characters it can't draw by class, and these change with the mission
	@Override
	public CharSprite sprite() {
		Task t = task();
		return t == null ? new com.shatteredpixel.shatteredpixeldungeon.fork.quests.NpcSprites.Echo() : t.sprite();
	}

	@Override
	public boolean isObject() {
		Task t = task();
		return t != null && t.isThing();
	}

	@Override
	public String name() {
		Task t = task();
		return t == null ? super.name() : t.text("name");
	}

	@Override
	public String description() {
		Task t = task();
		return t == null ? super.description() : t.text("desc");
	}

	private static String line( String key, Object... args ){
		return Messages.get(MissionSpot.class, key, args);
	}

	//--- arriving ---

	//right after it is put on the floor the hero comes into
	void placed( Level level ){
		Task t = task();
		if (t.kind == Task.Kind.BOX || t.kind == Task.Kind.RESCUE) addFoes(level, 2);
		if (t.kind == Task.Kind.RESCUE){
			PathFinder.buildDistanceMap(pos, com.watabou.utils.BArray.or(level.passable, level.avoid, null));
			int way = PathFinder.distance[Dungeon.hero.pos];
			left = 50 + 3 * Math.min(way, 100);
			GLog.w(t.text("cry"));
			GLog.h(line("direction", direction(level), left));
		}
	}

	//"to the north-east", as seen from the hero
	private String direction( Level level ){
		int dx = pos % level.width() - Dungeon.hero.pos % level.width();
		int dy = pos / level.width() - Dungeon.hero.pos / level.width();
		String ns = Math.abs(dy) * 2 < Math.abs(dx) ? "" : dy < 0 ? "n" : "s";
		String ew = Math.abs(dx) * 2 < Math.abs(dy) ? "" : dx < 0 ? "w" : "e";
		return line("dir_" + (ns + ew));
	}

	private void addFoes( Level level, int count ){
		ArrayList<Integer> ids = new ArrayList<>();
		for (int i = 0; i < count; i++){
			int cell = QuestNPC.freeNeighbour(level, pos);
			Mob m = cell < 0 ? null : level.createMob();
			if (m == null) continue;
			m.pos = cell;
			m.state = m.WANDERING;
			level.mobs.add(m);
			Actor.add(m);
			ids.add(m.id());
		}
		foes = new int[ids.size()];
		for (int i = 0; i < foes.length; i++) foes[i] = ids.get(i);
	}

	private ArrayList<Mob> foes(){
		ArrayList<Mob> all = new ArrayList<>();
		for (int id : foes){
			Actor a = Actor.findById(id);
			if (a instanceof Mob && Task.hostile((Mob) a)) all.add((Mob) a);
		}
		return all;
	}

	//--- every turn ---

	@Override
	protected boolean act() {
		Task t = Missions.active(taskId);
		if (t != null && Dungeon.hero != null && Dungeon.hero.isAlive()){
			if (t.kind == Task.Kind.BOX || t.kind == Task.Kind.RESCUE) circle();
			if (t.kind == Task.Kind.RESCUE && !attacked(t)){
				spend(TICK);
				return true;
			}
			if (running && t.kind == Task.Kind.VIGIL) vigil(t);
			if (running && t.kind == Task.Kind.CALM) calm(t);
			if (!isAlive() || !Dungeon.level.mobs.contains(this)){
				spend(TICK);
				return true;
			}
		}
		return super.act();
	}

	//those around it come back unless they are after the hero
	private void circle(){
		for (Mob m : foes()){
			if (m.state != m.HUNTING && m.state != m.FLEEING && Dungeon.level.distance(m.pos, pos) > 2 && Random.Int(3) == 0) m.beckon(pos);
		}
	}

	//false if they did not make it
	private boolean attacked( Task t ){
		if (foes().isEmpty()) return true;
		left--;
		if (left > 0){
			if (left % 25 == 0) GLog.w(line("hurry", name(), left));
			else if (sprite != null && sprite.visible && Random.Int(4) == 0) sprite.flash();
			return true;
		}
		GLog.n(t.text("late"));
		t.leaveFloor();
		Pressure p = Dungeon.hero.buff(Pressure.class);
		if (p != null) p.add(10f);
		Dungeon.hero.interrupt();
		leave();
		return false;
	}

	private boolean heroNear(){
		return Dungeon.level.distance(pos, Dungeon.hero.pos) <= NEAR && Dungeon.level.heroFOV[pos];
	}

	private void count(){
		if (sprite != null && (left % 5 == 0 || left <= 3)) sprite.showStatus(CharSprite.NEUTRAL, "" + left);
	}

	private void vigil( Task t ){
		if (!heroNear()){
			running = false;
			GLog.w(line("too_far", name()));
			return;
		}
		left--;
		if (left <= 0){
			finish(t);
			return;
		}
		count();
		int gone = t.amount - left;
		if (gone % WAVE == 1 && left > 4) wave();
	}

	private void wave(){
		Level level = Dungeon.level;
		PathFinder.buildDistanceMap(pos, level.passable, 8);
		ArrayList<Integer> cells = new ArrayList<>();
		for (int i = 0; i < level.length(); i++){
			if (PathFinder.distance[i] >= 4 && PathFinder.distance[i] != Integer.MAX_VALUE && Actor.findChar(i) == null
					&& !level.avoid[i] && !level.solid[i] && !QuestNPC.onTransition(level, i)) cells.add(i);
		}
		Mob m = cells.isEmpty() ? null : level.createMob();
		if (m == null) return;
		m.pos = Random.element(cells);
		m.state = m.HUNTING;
		GameScene.add(m, 1f);
		m.beckon(Dungeon.hero.pos);
		if (m.sprite != null) ScrollOfTeleportation.appear(m, m.pos);
	}

	private void calm( Task t ){
		if (!heroNear()){
			running = false;
			GLog.w(line("too_far", name()));
			return;
		}
		for (Mob m : Dungeon.level.mobs){
			if (Task.hostile(m) && m.state != m.SLEEPING && m.state != m.PASSIVE && Dungeon.level.heroFOV[m.pos]) return; //it waits until they are gone
		}
		left--;
		if (left <= 0) finish(t);
		else count();
	}

	//--- talking ---

	@Override
	public boolean interact( Char c ) {
		if (Missions.active(taskId) == null) return true;
		return super.interact(c);
	}

	@Override
	protected void talk() {
		final Task t = Missions.active(taskId);
		if (t == null) return;
		if (running){
			GLog.i(line("waiting", left));
			return;
		}
		switch (t.kind){
			case RESCUE:
				for (Mob m : foes()){
					if (Dungeon.level.distance(m.pos, pos) <= 4){
						GLog.w(t.text("danger"));
						return;
					}
				}
				finish(t);
				break;
			case BOX:
				ask(t.text("intro"), index -> { if (index == 0) open(t); }, t.text("do"), line("leave"));
				break;
			case VIGIL: case CALM:
				ask(t.text("intro") + "\n\n" + line(t.kind == Task.Kind.VIGIL ? "rule_vigil" : "rule_calm", t.amount, NEAR),
						index -> {
							if (index != 0) return;
							running = true;
							left = t.amount;
							GLog.i(line("begin"));
						}, t.text("do"), line("leave"));
				break;
			case OFFER:
				offer(t);
				break;
			case RIDDLE:
				riddle(t);
				break;
			default:
		}
	}

	private void open( Task t ){
		if (Missions.active(taskId) == null) return;
		if (Dungeon.hero.invisible <= 0){
			for (Mob m : Dungeon.level.mobs){
				if (Task.hostile(m) && m.state != m.SLEEPING && m.state != m.PASSIVE
						&& m.fieldOfView != null && m.fieldOfView.length == Dungeon.level.length() && m.fieldOfView[Dungeon.hero.pos]){
					GLog.w(line("watched", m.name()));
					return;
				}
			}
		}
		finish(t);
	}

	//--- handing things over ---

	private int gold(){
		return 50 + 20 * ForkRegions.displayDepth();
	}

	private static boolean wanted( Task.Want want, Item i ){
		switch (want){
			case FOOD:    return i instanceof Food;
			case SEED:    return i instanceof Plant.Seed;
			case SCROLL:  return i instanceof Scroll;
			case HEALING: return i instanceof ElixirOfHoneyedHealing || i instanceof PotionOfHealing && i.isIdentified();
			default:      return false;
		}
	}

	private void offer( final Task t ){
		boolean can;
		String rule;
		if (t.want == Task.Want.GOLD){
			can = Dungeon.gold >= gold();
			rule = line("rule_gold", gold());
		} else {
			can = false;
			for (Item i : Dungeon.hero.belongings) can |= wanted(t.want, i);
			String what = line("want_" + t.want.name().toLowerCase(java.util.Locale.ENGLISH));
			rule = t.amount - given > 1 ? line("rule_offer_many", t.amount - given, what) : line("rule_offer", what);
		}
		lockIf(com.shatteredpixel.shatteredpixeldungeon.fork.ui.Locks.unless(can, rule));
		ask(t.text("intro") + "\n\n" + rule, index -> {
			if (index != 0 || Missions.active(taskId) == null) return;
			if (t.want == Task.Want.GOLD){
				if (Dungeon.gold < gold()) return;
				Dungeon.gold -= gold();
				finish(t);
			} else {
				GameScene.selectItem(selector);
			}
		}, t.text("do"), line("leave"));
	}

	private final WndBag.ItemSelector selector = new WndBag.ItemSelector() {
		@Override
		public String textPrompt() {
			return line("prompt");
		}

		@Override
		public boolean itemSelectable( Item item ) {
			Task t = task();
			return t != null && t.want != null && wanted(t.want, item);
		}

		@Override
		public void onSelect( Item item ) {
			Task t = Missions.active(taskId);
			if (t == null || item == null || !wanted(t.want, item)) return;
			hand(t, item);
		}
	};

	void hand( Task t, Item item ){
		if (item.detach(Dungeon.hero.belongings.backpack) == null) return;
		Item.updateQuickslot();
		given++;
		if (given >= t.amount) finish(t);
		else talk();
	}

	//--- questions ---

	private void riddle( final Task t ){
		final int q = t.count() * t.amount + question + 1;
		//always in the same order for a run, so reading it again helps
		final ArrayList<Integer> order = new ArrayList<>();
		for (int i = 0; i < 3; i++) order.add(i);
		Random.pushGenerator(Dungeon.seed + taskId.hashCode() + q);
		Random.shuffle(order);
		Random.popGenerator();
		String[] options = new String[3];
		for (int i = 0; i < 3; i++) options[i] = t.text("q" + q + "_" + "abc".charAt(order.get(i)));
		String text = question == 0 && t.times == 1 ? t.text("intro") + "\n\n" : "";
		ask(text + t.text("q" + q), index -> {
			if (Missions.active(taskId) != null) answer(t, order.get(index) == 0);
		}, options);
	}

	void answer( Task t, boolean right ){
		if (!right){
			question = 0;
			Hero hero = Dungeon.hero;
			//never deadly: it only takes from what is above a quarter of your health
			int harm = Math.min(hero.HT / 10, hero.HP - hero.HT / 4);
			if (harm > 0 && hero.buff(Barrier.class) == null){
				hero.HP -= harm;
				if (hero.sprite != null) hero.sprite.showStatus(CharSprite.NEGATIVE, "" + harm);
			}
			GameScene.show(new com.shatteredpixel.shatteredpixeldungeon.windows.WndQuest(this, t.text("wrong")));
			return;
		}
		question++;
		if (question >= t.amount) finish(t);
		else talk();
	}

	//--- done ---

	private void finish( Task t ){
		running = false;
		Image icon = t.image >= 0 ? new com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite(t.image) : t.sprite();
		Missions.complete(t, icon);
		leave();
	}

	private static final String TASK = "task", RUNNING = "running", LEFT = "left", GIVEN = "given", QUESTION = "question", FOES = "foes";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(TASK, taskId);
		bundle.put(RUNNING, running);
		bundle.put(LEFT, left);
		bundle.put(GIVEN, given);
		bundle.put(QUESTION, question);
		bundle.put(FOES, foes);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		taskId = bundle.getString(TASK);
		running = bundle.getBoolean(RUNNING);
		left = bundle.getInt(LEFT);
		given = bundle.getInt(GIVEN);
		question = bundle.getInt(QUESTION);
		int[] f = bundle.getIntArray(FOES);
		foes = f == null ? new int[0] : f;
	}
}
