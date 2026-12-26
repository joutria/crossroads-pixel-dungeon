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

package com.shatteredpixel.shatteredpixeldungeon.fork.items.trinkets;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.TrinketForge;
import com.shatteredpixel.shatteredpixeldungeon.fork.skills.Skill;
import com.shatteredpixel.shatteredpixeldungeon.fork.skills.Skills;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ShardOfOblivion;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * A fully upgraded trinket, which leaves the backpack and keeps working. One without a drawback always works. One with a
 * drawback is turned on and off, and each change needs a rest, so that it can't be dodged by switching all the time: only
 * the trinket forge takes it away, and then it always works too. The gem necklace has a button to change its ring.
 */
public class TrinketSkill extends Skill {

	public static final int LEVEL = 3;
	public static final int REST = 100;

	private Trinket trinket;
	private boolean on = true;

	//for loading
	public TrinketSkill(){
		this(new Trinket.PlaceHolder());
	}

	public TrinketSkill( Trinket trinket ){
		this.trinket = trinket;
	}

	public Trinket trinket(){
		return trinket;
	}

	//------------------------------------------------------------------
	// hooks

	//ForkHooks.trinket, asked many times a turn: an ability that is on, or else what the backpack has
	public static <T extends Trinket> T working( Class<T> type ){
		if (Dungeon.hero == null || Dungeon.hero.belongings == null) return null;
		for (Skill s : Skills.of(Dungeon.hero)){
			if (s instanceof TrinketSkill && ((TrinketSkill) s).on && type.isInstance(((TrinketSkill) s).trinket)){
				return type.cast(((TrinketSkill) s).trinket);
			}
		}
		return Dungeon.hero.belongings.getItem(type);
	}

	//every trinket that became an ability, also those turned off
	public static List<Trinket> all( Hero hero ){
		ArrayList<Trinket> all = new ArrayList<>();
		for (Skill s : Skills.of(hero)) if (s instanceof TrinketSkill) all.add(((TrinketSkill) s).trinket);
		return all;
	}

	//ForkHooks.learnTrinket: the alchemy pot, the floor, a reward, or the backpack of a save made before this
	public static boolean learn( Trinket trinket, Bag container ){
		if (trinket.trueLevel() < LEVEL || trinket.quantity() <= 0) return false;
		if (container == null || !(container.owner instanceof Hero)) return false;
		if (!Belongings.bundleRestoring){
			Badges.validateItemLevelAquired(trinket);
			Catalog.setSeen(trinket.getClass());
			Statistics.itemTypesDiscovered.add(trinket.getClass());
		}
		//its text gives the numbers of its own level only when it is known
		trinket.levelKnown = trinket.cursedKnown = true;
		Skills.learn((Hero) container.owner, new TrinketSkill(trinket));
		return true;
	}

	//ForkHooks.trinketHint
	public static String hint( Trinket trinket ){
		return trinket.trueLevel() == LEVEL - 1 ? "\n\n" + Messages.get(TrinketSkill.class, "hint") : "";
	}

	//TrinketForge.reforge: there is nothing to turn off any more
	public static void reforged( Hero hero, Trinket trinket ){
		for (Skill s : Skills.of(hero)){
			if (!(s instanceof TrinketSkill) || ((TrinketSkill) s).trinket != trinket) continue;
			((TrinketSkill) s).settle();
			Dungeon.quickslot.clearItem(s);
		}
	}

	//------------------------------------------------------------------
	// the ability

	private void settle(){
		if (kind() == Kind.TOGGLE) return;
		on = true;
		rest = 0;
	}

	@Override
	public Kind kind(){
		if (trinket instanceof ForkTrinkets.GemNecklace) return Kind.ACTIVE;
		return TrinketForge.hasDrawback(trinket) && !trinket.reforged ? Kind.TOGGLE : Kind.PASSIVE;
	}

	@Override
	public boolean isOn(){
		return on;
	}

	@Override
	public int restAfterUse(){
		return REST;
	}

	@Override
	protected void use( Hero hero ){
		if (kind() == Kind.ACTIVE){
			trinket.execute(hero, ForkTrinkets.GemNecklace.AC_INSERT);
			return;
		}
		if (rest() > 0){
			GLog.w(Messages.get(Skill.class, "resting", rest()));
			return;
		}
		on = !on;
		rested();
		Sample.INSTANCE.play(Assets.Sounds.EVOKE, on ? 0.6f : 0.3f);
		GLog.i(Messages.get(this, on ? "turned_on" : "turned_off", Messages.titleCase(trinket.name())));
		Dungeon.observe(); //some change what the hero sees
		hero.spendAndNext(1f);
	}

	@Override
	public String state(){
		if (trinket instanceof ForkTrinkets.GemNecklace){
			ForkTrinkets.GemNecklace necklace = (ForkTrinkets.GemNecklace) trinket;
			return necklace.ring() == null ? Messages.get(this, "no_ring") : Messages.titleCase(necklace.ring().name());
		}
		if (trinket.reforged && TrinketForge.hasDrawback(trinket)) return Messages.get(this, "reforged");
		String gives = Messages.get(this, trinket.getClass().getSimpleName().toLowerCase(Locale.ENGLISH));
		if (kind() == Kind.PASSIVE) return gives;
		return Messages.get(this, on ? "on" : "off", rest() > 0 ? Messages.get(this, "switch_in", rest()) : gives);
	}

	//rarely switched, so they don't fill the quickslots by themselves
	@Override
	protected boolean wantsSlot(){
		return false;
	}

	@Override
	protected boolean same( Skill other ){
		return other instanceof TrinketSkill && ((TrinketSkill) other).trinket.getClass() == trinket.getClass();
	}

	@Override
	protected void absorb( Skill other ){
		Trinket t = ((TrinketSkill) other).trinket;
		if (t.reforged) trinket.reforged = true;
		if (t instanceof ForkTrinkets.GemNecklace){
			((ForkTrinkets.GemNecklace) trinket).takeRing(Dungeon.hero, (ForkTrinkets.GemNecklace) t);
		}
		settle();
	}

	//the shard of oblivion has a button of its own
	private boolean identifies(){
		return trinket instanceof ShardOfOblivion && ShardOfOblivion.passiveIDDisabled();
	}

	@Override
	public ArrayList<String> actions( Hero hero ){
		ArrayList<String> actions = super.actions(hero);
		if (identifies()) actions.add(ShardOfOblivion.AC_IDENTIFY);
		return actions;
	}

	@Override
	public String actionName( String action, Hero hero ){
		if (action.equals(ShardOfOblivion.AC_IDENTIFY)) return trinket.actionName(action, hero);
		if (action.equals(AC_USE) && kind() == Kind.ACTIVE) return trinket.actionName(ForkTrinkets.GemNecklace.AC_INSERT, hero);
		return super.actionName(action, hero);
	}

	@Override
	public void execute( Hero hero, String action ){
		if (action.equals(ShardOfOblivion.AC_IDENTIFY)) trinket.execute(hero, action);
		else super.execute(hero, action);
	}

	@Override
	public String name(){
		return trinket.name();
	}

	@Override
	public String title(){
		return trinket.title();
	}

	@Override
	public String desc(){
		return trinket.desc();
	}

	@Override
	public String info(){
		String info = trinket.info() + "\n\n";
		if (kind() == Kind.ACTIVE) return info + Messages.get(this, "known_necklace");
		if (kind() == Kind.TOGGLE) return info + Messages.get(Skill.class, "known_toggle") + "\n\n" + Messages.get(this, "drawback", REST);
		return info + Messages.get(Skill.class, "known_passive");
	}

	@Override
	public int image(){
		return trinket.image();
	}

	@Override
	public ItemSprite.Glowing glowing(){
		return trinket.glowing();
	}

	private static final String TRINKET = "trinket", ON = "on";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle(bundle);
		bundle.put(TRINKET, trinket);
		bundle.put(ON, on);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle(bundle);
		if (bundle.get(TRINKET) instanceof Trinket) trinket = (Trinket) bundle.get(TRINKET);
		on = bundle.getBoolean(ON);
		settle();
	}
}
