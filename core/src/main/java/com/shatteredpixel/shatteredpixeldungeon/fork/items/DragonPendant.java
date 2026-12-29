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

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.allies.Dragon;
import com.shatteredpixel.shatteredpixeldungeon.fork.skills.Skill;
import com.shatteredpixel.shatteredpixeldungeon.fork.skills.Skills;
import com.shatteredpixel.shatteredpixeldungeon.levels.VaultLevel;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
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

/** Calls a small dragon and remembers what it has learned (DragonBond). One dragon at a time. Five kinds, at most one of
 * each per run. The five fused are no longer a pendant but an ability of the hero, which keeps its old class name. */
public abstract class DragonPendant extends Item {

	public static final String AC_CALL = "CALL";
	public static final String AC_FUSE = "FUSE";
	public static final Class<?>[] ALL = { Fire.class, Water.class, Poison.class, Ice.class, Shadow.class };

	final DragonBond bond = new DragonBond(kind());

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

	//Extras.Ticker
	public static void pass( Hero hero, int turns ){
		for (DragonPendant p : hero.belongings.getAllItems(DragonPendant.class)){
			if (p.bond.rest <= 0){
				p.bond.pass(turns);
				continue;
			}
			if (p.bond.pass(turns)) GLog.p(Messages.get(DragonPendant.class, "ready", p.name()));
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
		return Messages.get(DragonPendant.class, bond.isOut() ? "ac_recall" : "ac_call");
	}

	@Override
	public void execute( Hero hero, String action ){
		super.execute(hero, action);
		if (action.equals(AC_FUSE) && canFuse(hero)) askFuse(hero);
		if (!action.equals(AC_CALL)) return;
		if (bond.isOut()) bond.recall(hero);
		else bond.call(hero);
	}

	//the five dragons, all different, become one
	public static boolean canFuse( Hero hero ){
		for (Dragon.Kind k : Dragon.HEADS) if (carried(hero, k) == null) return false;
		return true;
	}

	private static void askFuse( final Hero hero ){
		GameScene.show(new WndOptions(new ItemSprite(ForkItemSprites.FORK_PENDANT_FIVE), Messages.titleCase(Messages.get(Five.class, "name")),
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
		Dragon d = DragonBond.out();
		if (d != null){
			DragonPendant p = carried(hero, d.kind());
			if (p != null) p.bond.putAway(hero, d);
		}
		Five five = new Five();
		int slot = -1;
		for (Dragon.Kind k : Dragon.HEADS){
			DragonPendant p = carried(hero, k);
			five.bond.learnFrom(p.bond);
			if (slot < 0) slot = Dungeon.quickslot.getSlot(p);
			p.detachAll(hero.belongings.backpack);
		}
		if (slot >= 0) Dungeon.quickslot.setSlot(slot, five);
		GLog.p(Messages.get(DragonPendant.class, "fused"));
		Skills.learn(hero, five);
		if (hero.sprite != null){
			hero.sprite.operate(hero.pos);
			for (Dragon.Kind k : Dragon.HEADS) hero.sprite.burst(0xFF000000 | k.color(), 6);
		}
		Sample.INSTANCE.play(Assets.Sounds.EVOKE);
		hero.spendAndNext(1f);
		updateQuickslot();
		return five;
	}

	@Override
	public String status(){
		return bond.rest > 0 ? Integer.toString(bond.rest) : null;
	}

	@Override
	public String info(){
		return about(DragonPendant.class, bond) + "\n\n"
				+ Messages.get(DragonPendant.class, Dungeon.hero != null && canFuse(Dungeon.hero) ? "fuse_ready" : "fuse_hint");
	}

	private static String about( Class<?> cls, DragonBond bond ){
		return Messages.get(cls, "desc") + "\n\n" + Messages.get(Dragon.class, "breath_" + bond.kind.key()) + "\n\n"
				+ (bond.rest > 0 ? Messages.get(cls, "resting", bond.rest) : Messages.get(DragonPendant.class, "level", bond.allyLvl));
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
		bond.store(bundle);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle(bundle);
		bond.restore(bundle);
	}

	public static class Fire extends DragonPendant {
		{ image = ForkItemSprites.FORK_PENDANT_FIRE; }
		@Override public Dragon.Kind kind(){ return Dragon.Kind.FIRE; }
	}
	public static class Water extends DragonPendant {
		{ image = ForkItemSprites.FORK_PENDANT_WATER; }
		@Override public Dragon.Kind kind(){ return Dragon.Kind.WATER; }
	}
	public static class Poison extends DragonPendant {
		{ image = ForkItemSprites.FORK_PENDANT_POISON; }
		@Override public Dragon.Kind kind(){ return Dragon.Kind.POISON; }
	}
	public static class Ice extends DragonPendant {
		{ image = ForkItemSprites.FORK_PENDANT_ICE; }
		@Override public Dragon.Kind kind(){ return Dragon.Kind.ICE; }
	}
	public static class Shadow extends DragonPendant {
		{ image = ForkItemSprites.FORK_PENDANT_SHADOW; }
		@Override public Dragon.Kind kind(){ return Dragon.Kind.SHADOW; }
	}

	/**
	 * The five in one, an ability that is on or off. While it is on the dragon is with the hero: if it falls, it comes
	 * back by itself once it has rested. Turning it on or off takes a turn, coming back takes none.
	 */
	public static class Five extends Skill {

		final DragonBond bond = new DragonBond(Dragon.Kind.FIVE);
		private boolean on = false;
		//from a save where it was a pendant: whether it was on is seen on the first turn
		private boolean unsure = false;

		{ image = ForkItemSprites.FORK_PENDANT_FIVE; }

		@Override
		public Kind kind(){
			return Kind.TOGGLE;
		}

		@Override
		public boolean isOn(){
			return on || unsure && bond.isOut();
		}

		@Override
		public int rest(){
			return bond.rest;
		}

		//it can be turned on or off while the dragon rests
		@Override
		public boolean ready(){
			return true;
		}

		@Override
		public String state(){
			return isOn() && bond.rest > 0 ? Messages.get(this, "back_in", bond.rest) : super.state();
		}

		@Override
		protected void use( Hero hero ){
			boolean was = isOn();
			unsure = false;
			if (was){
				on = false;
				if (bond.isOut()) bond.recall(hero);
			} else if (bond.rest > 0){
				on = true;
				GLog.i(Messages.get(this, "resting", bond.rest));
			} else {
				on = bond.call(hero);
			}
			updateQuickslot();
		}

		@Override
		protected void tick( Hero hero ){
			if (unsure){
				on = bond.isOut();
				unsure = false;
			}
			int before = bond.rest;
			bond.pass(1);
			if (before > 0 && (bond.rest == 0 || bond.rest % 5 == 0)) updateQuickslot();
			Dragon out = DragonBond.out();
			//back from Stasis, where it can't be sent away
			if (!on && out != null && out.kind() == Dragon.Kind.FIVE){
				on = true;
				updateQuickslot();
			}
			if (!on || bond.rest > 0) return;
			if (out != null){
				//another pendant's dragon took its place
				if (out.kind() != Dragon.Kind.FIVE){
					on = false;
					updateQuickslot();
				}
				return;
			}
			//it doesn't give away a hidden hero, and the vaults let no ally in
			if (hero.invisible > 0 || hero.belongings.lostInventory() || Dungeon.level instanceof VaultLevel) return;
			if (bond.appear(hero, true)) GLog.p(Messages.get(this, "back"));
		}

		@Override
		public ItemSprite.Glowing glowing(){
			return isOn() ? new ItemSprite.Glowing(0xF4CC5C, 1f) : null;
		}

		@Override
		public String desc(){
			return about(Five.class, bond);
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bond.store(bundle);
			bundle.put("on", isOn());
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			rest = 0; //the bond has its own, saved under the same name
			bond.restore(bundle);
			on = bundle.getBoolean("on");
			unsure = !bundle.contains("on");
		}
	}
}
