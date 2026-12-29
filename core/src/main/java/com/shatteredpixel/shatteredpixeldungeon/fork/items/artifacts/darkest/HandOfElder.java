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

package com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Daze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ElmoParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfAccuracy;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfArcana;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfElements;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEnergy;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEvasion;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfForce;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfFuror;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfMight;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfSharpshooting;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfTenacity;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfWealth;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.LinkedHashMap;

/**
 * Darkest PD's Hand of the Elder: points a Finger of Death that roots a foe in place.
 * Feed it rings to teach it more curses; each use adds one of the learned curses.
 * It still works while cursed, and is stronger then, but it bites its wearer.
 */
public class HandOfElder extends DarkestArtifact {

	public static final String AC_FEED = "FEED";

	private static final LinkedHashMap<Class<? extends Ring>, Class<? extends FlavourBuff>> CURSES = new LinkedHashMap<>();
	static {
		CURSES.put(RingOfAccuracy.class,      Blindness.class);
		CURSES.put(RingOfSharpshooting.class, Blindness.class);
		CURSES.put(RingOfEvasion.class,       Cripple.class);
		CURSES.put(RingOfHaste.class,         Slow.class);
		CURSES.put(RingOfForce.class,         Weakness.class);
		CURSES.put(RingOfMight.class,         Weakness.class);
		CURSES.put(RingOfFuror.class,         Daze.class);
		CURSES.put(RingOfTenacity.class,      Vulnerable.class);
		CURSES.put(RingOfElements.class,      Vulnerable.class);
		CURSES.put(RingOfEnergy.class,        Hex.class);
		CURSES.put(RingOfArcana.class,        Hex.class);
		CURSES.put(RingOfWealth.class,        Vertigo.class);
	}

	private ArrayList<Class<? extends FlavourBuff>> learned = new ArrayList<>();

	{
		image = ForkItemSprites.DARKEST_HAND_ELDER;
		levelCap = 10;
		chargeCap = 3;
		charge = chargeCap;
	}

	@Override
	protected float turnsPerCharge() {
		return 50f;
	}

	@Override
	protected boolean usableWhenCursed() {
		return true;
	}

	@Override
	protected boolean targeted() {
		return true;
	}

	public int rootTurns(){
		int t = 3 + level()/2;
		return cursed ? Math.round(t*1.5f) : t;
	}

	public int curseTurns(){
		int t = 5 + level();
		return cursed ? Math.round(t*1.5f) : t;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions(hero);
		if (isEquipped(hero)) actions.add(AC_FEED);
		return actions;
	}

	@Override
	public String actionName( String action, Hero hero ) {
		if (action.equals(AC_FEED)) return Messages.get(this, "ac_feed");
		return super.actionName(action, hero);
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute(hero, action);
		if (action.equals(AC_FEED)) {
			user = hero;
			GameScene.selectItem(ringSelector);
		}
	}

	@Override
	protected boolean use( Hero hero, Integer cell ) {
		Char target = ElderEyes.targetAt(hero, cell);
		if (target == null) return false;

		hero.sprite.zap(cell);
		Sample.INSTANCE.play(Assets.Sounds.DEBUFF);
		target.sprite.emitter().burst(ShadowParticle.CURSE, 8);
		Buff.prolong(target, Roots.class, rootTurns());
		if (!learned.isEmpty()){
			Buff.prolong(target, Random.element(learned), curseTurns());
		}
		artifactProc(target, visiblyUpgraded(), 1);

		if (cursed){
			hero.damage(Math.max(1, hero.HP/10), this);
			GLog.n( Messages.get(this, "bite") );
		}
		ElderEyes.mayActAlone(hero);
		hero.spendAndNext(1f);
		return true;
	}

	//the Elder, whole again: the eyes stared at this creature, and the hand points at it too (no charge spent)
	public void followStare( Char target ){
		if (target.sprite != null) target.sprite.emitter().burst(ShadowParticle.CURSE, 6);
		Buff.prolong(target, Roots.class, rootTurns());
		if (!learned.isEmpty()){
			Buff.prolong(target, Random.element(learned), curseTurns());
		}
	}

	protected WndBag.ItemSelector ringSelector = new WndBag.ItemSelector() {
		@Override
		public String textPrompt() {
			return Messages.get(HandOfElder.class, "feed_prompt");
		}

		@Override
		public boolean itemSelectable( Item item ) {
			return item instanceof Ring && !item.isEquipped(Dungeon.hero);
		}

		@Override
		public void onSelect( Item item ) {
			if (!(item instanceof Ring) || user == null) return;
			Class<? extends FlavourBuff> curse = CURSES.get(item.getClass());
			if (curse == null) curse = Cripple.class;
			if (!learned.contains(curse)) learned.add(curse);
			item.detach(user.belongings.backpack);
			user.sprite.operate(user.pos);
			user.sprite.emitter().burst(ElmoParticle.FACTORY, 12);
			Sample.INSTANCE.play(Assets.Sounds.BURNING);
			if (level() < levelCap) {
				upgrade(Math.min(levelCap - level(), 1 + Math.max(0, item.level())));
			}
			GLog.p( Messages.get(HandOfElder.class, "fed", Messages.titleCase(Reflection.newInstance(curse).name())) );
			user.spendAndNext(1f);
			updateQuickslot();
		}
	};

	@Override
	public String desc() {
		String desc = Messages.get(this, "desc");
		if (isIdentified()) {
			desc += "\n\n" + Messages.get(this, "stats", rootTurns(), curseTurns());
			if (learned.isEmpty()) {
				desc += "\n\n" + Messages.get(this, "none_learned");
			} else {
				StringBuilder names = new StringBuilder();
				for (Class<? extends FlavourBuff> c : learned){
					if (names.length() > 0) names.append(", ");
					names.append(Reflection.newInstance(c).name());
				}
				desc += "\n\n" + Messages.get(this, "learned", names.toString());
			}
		}
		if (cursed && cursedKnown) desc += "\n\n" + Messages.get(this, "desc_cursed");
		return desc + "\n\n" + ElderEyes.wholeDesc();
	}

	private static final String LEARNED = "learned";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(LEARNED, learned.toArray(new Class[0]));
	}

	@Override
	@SuppressWarnings("unchecked")
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		learned.clear();
		if (bundle.contains(LEARNED)){
			for (Class<?> c : bundle.getClassArray(LEARNED)){
				if (c != null && FlavourBuff.class.isAssignableFrom(c)) learned.add((Class<? extends FlavourBuff>) c);
			}
		}
	}
}
