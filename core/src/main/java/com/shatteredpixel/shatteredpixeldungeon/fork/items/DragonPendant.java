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

package com.shatteredpixel.shatteredpixeldungeon.fork.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.allies.AllyProgress;
import com.shatteredpixel.shatteredpixeldungeon.fork.allies.Dragon;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;

/** Calls a small dragon and remembers what it has learned. One dragon at a time. Five kinds, at most one of each per run. */
public abstract class DragonPendant extends Item {

	public static final String AC_CALL = "CALL";
	public static final String AC_FUSE = "FUSE";
	//turns before a fallen dragon can come back
	public static final int REST = 250;

	public static final Class<?>[] ALL = { Fire.class, Water.class, Poison.class, Ice.class, Shadow.class };

	private int rest = 0;
	//what the dragon has learned
	private int allyLvl = 1, allyXp = 0;
	private String[] learned = new String[0];
	private float health = 1f;

	{
		defaultAction = AC_CALL;
		unique = true;
		bones = false;
	}

	public static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.DRAGONS);
	}

	public abstract Dragon.Kind kind();

	//a pendant not yet found this run, or null
	public static DragonPendant unfound(){
		ArrayList<Class<?>> left = new ArrayList<>();
		for (Class<?> c : ALL) if (ForkQuests.get("pendant_" + c.getSimpleName()) == 0) left.add(c);
		if (left.isEmpty()) return null;
		Class<?> c = Random.element(left);
		ForkQuests.set("pendant_" + c.getSimpleName(), 1);
		return (DragonPendant) Reflection.newInstance(c);
	}

	//of finding one on a new floor: each one found this run makes the next likelier, so that the five can be gathered
	public static float chance(){
		float chance = 0.04f;
		for (Class<?> c : ALL) if (ForkQuests.get("pendant_" + c.getSimpleName()) != 0) chance += 0.02f;
		return chance;
	}

	public static DragonPendant carried( Hero hero, Dragon.Kind kind ){
		for (DragonPendant p : hero.belongings.getAllItems(DragonPendant.class)) if (p.kind() == kind) return p;
		return null;
	}

	public static Dragon out(){
		if (Dungeon.level == null) return null;
		for (Mob m : Dungeon.level.mobs) if (m instanceof Dragon && m.isAlive()) return (Dragon) m;
		return null;
	}

	//Extras.Ticker
	public static void pass( Hero hero, int turns ){
		for (DragonPendant p : hero.belongings.getAllItems(DragonPendant.class)){
			if (p.health < 1f) p.health = Math.min(1f, p.health + turns / 200f);
			if (p.rest <= 0) continue;
			p.rest = Math.max(0, p.rest - turns);
			if (p.rest == 0) GLog.p(Messages.get(DragonPendant.class, "ready", p.name()));
			updateQuickslot();
		}
	}

	@Override
	public ArrayList<String> actions( Hero hero ){
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_CALL);
		if (canFuse(hero)) actions.add(AC_FUSE);
		return actions;
	}

	@Override
	public String actionName( String action, Hero hero ){
		if (action.equals(AC_FUSE)) return Messages.get(DragonPendant.class, "ac_fuse");
		if (!action.equals(AC_CALL)) return super.actionName(action, hero);
		Dragon d = out();
		return Messages.get(DragonPendant.class, d != null && d.kind() == kind() ? "ac_recall" : "ac_call");
	}

	@Override
	public void execute( Hero hero, String action ){
		super.execute(hero, action);
		if (action.equals(AC_FUSE) && canFuse(hero)) askFuse(hero);
		if (!action.equals(AC_CALL)) return;
		Dragon d = out();
		if (d != null && d.kind() == kind()) recall(hero, d);
		else call(hero);
	}

	//the five dragons, all different, become one
	public static boolean canFuse( Hero hero ){
		for (Dragon.Kind k : Dragon.HEADS) if (carried(hero, k) == null) return false;
		return true;
	}

	private static void askFuse( final Hero hero ){
		GameScene.show(new WndOptions(new ItemSprite(ItemSpriteSheet.FORK_PENDANT_FIVE), Messages.titleCase(Messages.get(Five.class, "name")),
				Messages.get(DragonPendant.class, "fuse_ask"), Messages.get(DragonPendant.class, "fuse_yes"), Messages.get(DragonPendant.class, "fuse_no")){
			@Override
			protected void onSelect( int index ){
				if (index == 0) fuse(hero);
			}
		});
	}

	//keeps what the most experienced of the five had learned
	public static Five fuse( Hero hero ){
		if (!canFuse(hero)) return null;
		Dragon d = out();
		if (d != null){
			DragonPendant p = carried(hero, d.kind());
			if (p != null) p.putAway(hero, d);
		}
		Five five = new Five();
		DragonPendant best = null;
		int slot = -1;
		for (Dragon.Kind k : Dragon.HEADS){
			DragonPendant p = carried(hero, k);
			if (best == null || p.allyLvl > best.allyLvl || p.allyLvl == best.allyLvl && p.allyXp > best.allyXp) best = p;
			if (slot < 0) slot = Dungeon.quickslot.getSlot(p);
			p.detachAll(hero.belongings.backpack);
		}
		DragonPendant pendant = five;
		pendant.allyLvl = best.allyLvl;
		pendant.allyXp = best.allyXp;
		pendant.learned = best.learned;
		if (!five.collect()) Dungeon.level.drop(five, hero.pos);
		else if (slot >= 0) Dungeon.quickslot.setSlot(slot, five);
		GLog.p(Messages.get(DragonPendant.class, "fused"));
		if (hero.sprite != null){
			hero.sprite.operate(hero.pos);
			for (Dragon.Kind k : Dragon.HEADS) hero.sprite.burst(0xFF000000 | k.color(), 6);
		}
		Sample.INSTANCE.play(Assets.Sounds.EVOKE);
		hero.spendAndNext(1f);
		updateQuickslot();
		return five;
	}

	public boolean call( Hero hero ){
		if (rest > 0){
			GLog.w(Messages.get(DragonPendant.class, "resting", rest));
			return false;
		}
		int cell = QuestNPC.freeNeighbour(Dungeon.level, hero.pos);
		if (cell < 0){
			GLog.w(Messages.get(DragonPendant.class, "no_room"));
			return false;
		}
		Dragon other = out();
		if (other != null){
			DragonPendant p = carried(hero, other.kind());
			if (p != null) p.putAway(hero, other);
			else other.leave();
		}
		Dragon d = Dragon.of(kind());
		d.HP = Math.max(1, Math.round(d.HT * health));
		d.pos = cell;
		GameScene.add(d, 1f);
		if (AllyProgress.on()){
			AllyProgress.AllyData data = AllyProgress.data(d);
			data.lvl = allyLvl;
			data.xp = allyXp;
			data.learned.clear();
			data.learned.addAll(Arrays.asList(learned));
		}
		Dungeon.level.occupyCell(d);
		CellEmitter.get(cell).burst(Speck.factory(Speck.LIGHT), 8);
		Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
		if (hero.sprite != null) hero.sprite.operate(cell);
		Invisibility.dispel(hero);
		hero.spendAndNext(1f);
		updateQuickslot();
		return true;
	}

	private void recall( Hero hero, Dragon d ){
		putAway(hero, d);
		hero.sprite.operate(hero.pos);
		hero.spendAndNext(1f);
		updateQuickslot();
	}

	private void putAway( Hero hero, Dragon d ){
		remember(d);
		health = Math.max(0.1f, d.HP / (float) d.HT);
		AllyProgress.AllyData data = d.buff(AllyProgress.AllyData.class);
		if (data != null) for (Item i : data.dropAll()) if (!i.collect()) Dungeon.level.drop(i, hero.pos);
		d.leave();
	}

	private void remember( Dragon d ){
		AllyProgress.AllyData data = d.buff(AllyProgress.AllyData.class);
		if (data == null) return;
		allyLvl = data.lvl;
		allyXp = data.xp;
		learned = data.learned.toArray(new String[0]);
	}

	public void fallen( Dragon d ){
		remember(d);
		health = 1f;
		rest = REST;
		updateQuickslot();
	}

	@Override
	public String status(){
		return rest > 0 ? Integer.toString(rest) : null;
	}

	@Override
	public String info(){
		return Messages.get(kind() == Dragon.Kind.FIVE ? Five.class : DragonPendant.class, "desc") + "\n\n" + Messages.get(Dragon.class, "breath_" + kind().key())
				+ "\n\n" + (rest > 0 ? Messages.get(DragonPendant.class, "resting", rest) : Messages.get(DragonPendant.class, "level", allyLvl))
				+ (kind() == Dragon.Kind.FIVE ? "" : "\n\n" + Messages.get(DragonPendant.class, Dungeon.hero != null && canFuse(Dungeon.hero) ? "fuse_ready" : "fuse_hint"));
	}

	@Override
	public boolean isUpgradable(){
		return false;
	}

	@Override
	public boolean isIdentified(){
		return true;
	}

	@Override
	public int value(){
		return 150;
	}

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle(bundle);
		bundle.put("rest", rest);
		bundle.put("ally_lvl", allyLvl);
		bundle.put("ally_xp", allyXp);
		bundle.put("learned", learned);
		bundle.put("health", health);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle(bundle);
		rest = bundle.getInt("rest");
		allyLvl = Math.max(1, bundle.getInt("ally_lvl"));
		allyXp = bundle.getInt("ally_xp");
		learned = bundle.getStringArray("learned");
		health = bundle.getFloat("health");
	}

	public static class Fire extends DragonPendant {
		{ image = ItemSpriteSheet.FORK_PENDANT_FIRE; }
		@Override public Dragon.Kind kind(){ return Dragon.Kind.FIRE; }
	}
	public static class Water extends DragonPendant {
		{ image = ItemSpriteSheet.FORK_PENDANT_WATER; }
		@Override public Dragon.Kind kind(){ return Dragon.Kind.WATER; }
	}
	public static class Poison extends DragonPendant {
		{ image = ItemSpriteSheet.FORK_PENDANT_POISON; }
		@Override public Dragon.Kind kind(){ return Dragon.Kind.POISON; }
	}
	public static class Ice extends DragonPendant {
		{ image = ItemSpriteSheet.FORK_PENDANT_ICE; }
		@Override public Dragon.Kind kind(){ return Dragon.Kind.ICE; }
	}
	public static class Shadow extends DragonPendant {
		{ image = ItemSpriteSheet.FORK_PENDANT_SHADOW; }
		@Override public Dragon.Kind kind(){ return Dragon.Kind.SHADOW; }
	}

	/** The other five in one. Never found: only fused. */
	public static class Five extends DragonPendant {
		{ image = ItemSpriteSheet.FORK_PENDANT_FIVE; }
		@Override public Dragon.Kind kind(){ return Dragon.Kind.FIVE; }
		@Override public int value(){ return 5 * super.value(); }
	}
}
