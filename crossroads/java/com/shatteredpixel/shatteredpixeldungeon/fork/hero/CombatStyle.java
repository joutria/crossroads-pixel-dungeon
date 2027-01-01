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
package com.shatteredpixel.shatteredpixeldungeon.fork.hero;

import com.shatteredpixel.shatteredpixeldungeon.fork.classes.time.Hours;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Daze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.mage.WildMagic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.BoneMinion;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfForce;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Crossbow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Flail;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.GameSettings;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;
import java.util.Locale;

/**
 * Combat styles: every class has one special way to attack, with a price and a recharge.
 * The player readies it with the button over the toolbar (StyleIndicator) and the next regular attack,
 * bow shot or spell uses it. If it misses, or its condition is not met, the attack is a normal one
 * and the style stays ready.
 * This buff holds the hero's state. It only exists once the player has touched the button, so runs that
 * started before the styles need nothing special.
 */
public class CombatStyle extends Buff {

	public enum Style {
		CHARGED   ( HeroClass.WARRIOR,     15, HeroIcon.SHOCKWAVE ),
		OVERLOAD  ( HeroClass.MAGE,        15, HeroIcon.ELEMENTAL_BLAST ),
		RETREAT   ( HeroClass.ROGUE,       10, HeroIcon.MOMENTUM ),
		TWIN_SHOT ( HeroClass.HUNTRESS,    10, HeroIcon.NATURES_POWER ),
		DOUBLE    ( HeroClass.DUELIST,      6, HeroIcon.CHAMPION ),
		HOLY      ( HeroClass.CLERIC,      15, HeroIcon.LAY_ON_HANDS ),
		VENOM     ( HeroClass.SORCERESS,   12, HeroIcon.CUST + 37 ),
		SWEEP     ( HeroClass.EXILE,       12, HeroIcon.CUST + 11 ),
		BONE      ( HeroClass.NECROMANCER, 12, HeroIcon.CUST + 5 ),
		PIERCE    ( HeroClass.ELF,         10, HeroIcon.CUST + 6 ),
		RECKLESS  ( HeroClass.GNOLL,       12, HeroIcon.CUST + 34 ),
		SURGICAL  ( HeroClass.DOCTOR,      12, HeroIcon.CUST + 36 ),
		DAZZLE    ( HeroClass.HIGH_PRIEST, 15, HeroIcon.CUST + 39 ),
		COMMAND   ( HeroClass.CONJURER,    15, HeroIcon.CUST + 43 ),
		SECOND    ( HeroClass.TIME_SHIFTER, 10, HeroIcon.CUST + 48 ),
		BITE      ( HeroClass.DEVOURER,    12, HeroIcon.CUST + 54 );

		public final HeroClass cls;
		public final int recharge; //in turns
		private final int icon;

		Style( HeroClass cls, int recharge, int icon ){
			this.cls = cls;
			this.recharge = recharge;
			this.icon = icon;
		}

		public Image icon(){
			return new HeroIcon(icon);
		}

		private String key(){
			return name().toLowerCase(Locale.ENGLISH);
		}

		public String title(){
			return Messages.get(CombatStyle.class, key());
		}

		public String desc(){
			return Messages.get(CombatStyle.class, key() + "_desc");
		}

		//readying the charged blow takes a turn, so it is never done for the player
		public boolean canBeAutomatic(){
			return this != CHARGED;
		}
	}

	//damage of each attack, 1 being a normal one
	public static final float CHARGED_POWER   = 1.75f;
	public static final float RETREAT_POWER   = 0.70f;
	public static final float SECOND_ARROW    = 0.50f;
	public static final float SECOND_WEAPON   = 0.50f;
	public static final float SAME_WEAPON     = 0.30f;
	public static final float LIGHT_POWER     = 0.75f; //styles whose value is in their effect
	public static final float SWEEP_POWER     = 0.80f;
	public static final float SWEEP_OTHERS    = 0.50f;
	public static final float BONE_POWER      = 1.60f;
	public static final float BONE_PRICE      = 0.25f; //of the skeleton's health
	public static final float PIERCED         = 0.60f;
	public static final float RECKLESS_POWER  = 1.50f;
	public static final float ALLY_POWER      = 0.75f;

	private static final int PIERCE_CELLS = 4;
	private static final int TWIN_CELLS   = 3;
	private static final int MAX_COMMANDED = 2;

	{
		revivePersists = true;
	}

	private Style chosen; //only the Rat King chooses
	private boolean armed;
	private boolean automatic;
	private boolean held; //put away by hand: "ready it when recharged" leaves it alone until it is readied by hand again
	private int cooldown;

	// *** state ***

	//the style of a class. The Rat King has the six original ones to pick from
	public static Style of( HeroClass cls ){
		for (Style s : Style.values()) if (s.cls == cls) return s;
		return Style.CHARGED;
	}

	public static Style[] choices( Hero hero ){
		if (hero.heroClass != HeroClass.RAT_KING) return new Style[]{ of(hero.heroClass) };
		ArrayList<Style> list = new ArrayList<>();
		for (Style s : Style.values()) if (hero.heroClass.is(s.cls)) list.add(s);
		return list.toArray(new Style[0]);
	}

	public static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.COMBAT_STYLES);
	}

	public static Style style( Hero hero ){
		CombatStyle s = hero.buff(CombatStyle.class);
		return s != null && s.chosen != null ? s.chosen : of(hero.heroClass);
	}

	public static boolean armed( Hero hero ){
		CombatStyle s = hero.buff(CombatStyle.class);
		return on() && s != null && s.armed;
	}

	private static boolean armed( Hero hero, Style style ){
		return armed(hero) && style(hero) == style;
	}

	public static boolean automatic( Hero hero ){
		CombatStyle s = hero.buff(CombatStyle.class);
		return s != null && s.automatic && style(hero).canBeAutomatic();
	}

	//turns left until it can be used again
	public static int cooldown( Hero hero ){
		CombatStyle s = hero.buff(CombatStyle.class);
		return s == null ? 0 : s.cooldown;
	}

	public static void choose( Hero hero, Style style ){
		CombatStyle s = Buff.affect(hero, CombatStyle.class);
		s.chosen = style;
		s.held = false;
		s.armed = s.cooldown == 0 && automatic(hero);
	}

	public static void automatic( Hero hero, boolean value ){
		CombatStyle s = Buff.affect(hero, CombatStyle.class);
		s.automatic = value;
		s.held = false;
		s.armed = s.cooldown == 0 && automatic(hero);
	}

	//the button: readies the style or puts it away
	public static void toggle( Hero hero ){
		CombatStyle s = Buff.affect(hero, CombatStyle.class);
		Style style = style(hero);
		if (s.cooldown > 0){
			GLog.i(Messages.get(CombatStyle.class, "recharging", style.title(), s.cooldown));
			return;
		}
		s.armed = !s.armed;
		s.held = !s.armed;
		if (!s.armed) return;

		Sample.INSTANCE.play(Assets.Sounds.MISS, 1f, 0.8f);
		if (style == Style.CHARGED){
			hero.sprite.showStatus(CharSprite.WARNING, Messages.get(CombatStyle.class, "charging"));
			hero.spend(Actor.TICK);
			hero.busy();
			hero.sprite.operate(hero.pos);
		}
	}

	//the explanation opens by itself the first time each style is used
	public static boolean explained( Style style ){
		return GameSettings.getBoolean("fork_style_seen_" + style.key(), false);
	}

	public static void setExplained( Style style ){
		GameSettings.put("fork_style_seen_" + style.key(), true);
	}

	private void used(){
		armed = false;
		cooldown = style((Hero) target).recharge;
	}

	@Override
	public boolean act() {
		if (cooldown > 0){
			if (--cooldown == 0) armed = target instanceof Hero && automatic((Hero) target);
		//ready and not put away by hand, but not armed: a run saved before "held" existed, when the explanation's button
		//could put away what ticking "ready it when recharged" had just readied, and nothing ever readied it again
		} else if (!armed && !held && target instanceof Hero && automatic((Hero) target)){
			armed = true;
		}
		spend(TICK);
		return true;
	}

	private static final String CHOSEN    = "chosen";
	private static final String ARMED     = "armed";
	private static final String AUTOMATIC = "automatic";
	private static final String HELD      = "held";
	private static final String COOLDOWN  = "cooldown";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		if (chosen != null) bundle.put(CHOSEN, chosen);
		bundle.put(ARMED, armed);
		bundle.put(AUTOMATIC, automatic);
		bundle.put(HELD, held);
		bundle.put(COOLDOWN, cooldown);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		chosen = bundle.contains(CHOSEN) ? bundle.getEnum(CHOSEN, Style.class) : null;
		armed = bundle.getBoolean(ARMED);
		automatic = bundle.getBoolean(AUTOMATIC);
		held = bundle.getBoolean(HELD);
		cooldown = bundle.getInt(COOLDOWN);
	}

	// *** blows ***

	//power of the additional blow being dealt, 0 outside of one
	private static float extra = 0;

	//Hero.damageRoll: one-hit damage bonuses are kept for the main blow
	public static boolean extraBlow(){
		return extra > 0;
	}

	//Weapon.Enchantment.genericProcChanceMultiplier: enchantments are weakened like the damage
	public static float procMulti( Char attacker ){
		return extra > 0 && attacker == Dungeon.hero ? extra : 1f;
	}

	private static boolean strikeAgain( Hero hero, Char enemy, float power ){
		extra = power;
		try {
			return hero.attack(enemy, power, 0, 1f);
		} finally {
			extra = 0;
		}
	}

	private static boolean strikeAgain( Hero hero, Char enemy, float power, KindOfWeapon second ){
		KindOfWeapon before = hero.belongings.abilityWeapon;
		hero.belongings.abilityWeapon = second;
		try {
			return strikeAgain(hero, enemy, power);
		} finally {
			hero.belongings.abilityWeapon = before;
		}
	}

	private static boolean shootAgain( Hero hero, Char enemy, float power, MissileWeapon arrow ){
		KindOfWeapon before = hero.belongings.thrownWeapon;
		hero.belongings.thrownWeapon = arrow;
		try {
			return strikeAgain(hero, enemy, power);
		} finally {
			hero.belongings.thrownWeapon = before;
		}
	}

	//the main blow may have ended the fight or turned the enemy into an ally
	private static boolean stillFighting( Hero hero, Char enemy ){
		return hero.isAlive() && enemy.isAlive() && enemy.alignment != Char.Alignment.ALLY;
	}

	private static boolean foe( Char ch ){
		return ch.isAlive() && ch.alignment == Char.Alignment.ENEMY && Dungeon.level.heroFOV[ch.pos];
	}

	//Hero.onAttackComplete: a regular melee attack, returns whether it hit
	public static boolean attack( Hero hero, Char enemy ){
		if (!armed(hero)) return hero.attack(enemy);
		CombatStyle state = hero.buff(CombatStyle.class);
		boolean hit;

		switch (style(hero)){
			case CHARGED:
				hit = hero.attack(enemy, CHARGED_POWER, 0, 1f);
				if (hit){
					state.used();
					Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG);
					if (stillFighting(hero, enemy)) push(hero, enemy);
				}
				return hit;

			case RETREAT: {
				int cell = retreatCell(hero, enemy);
				if (cell == -1) break;
				hit = hero.attack(enemy, RETREAT_POWER, 0, 1f);
				if (hit){
					state.used();
					//the blow itself may have moved someone there
					if (hero.isAlive() && Actor.findChar(cell) == null) stepBack(hero, cell);
				}
				return hit;
			}

			case DOUBLE: {
				hit = hero.attack(enemy);
				if (hit && stillFighting(hero, enemy)){
					state.used();
					KindOfWeapon second = secondWeapon(hero, enemy);
					if (second != null) strikeAgain(hero, enemy, SECOND_WEAPON, second);
					else if (hero.canAttack(enemy)) strikeAgain(hero, enemy, SAME_WEAPON);
				}
				return hit;
			}

			case HOLY: {
				Char hurt = mostHurt(hero);
				if (hurt == null) break;
				hit = hero.attack(enemy, LIGHT_POWER, 0, 1f);
				if (hit){
					state.used();
					if (hurt.isAlive()) heal(hurt, 3 + hero.lvl/4);
				}
				return hit;
			}

			case VENOM: {
				Poison poison = enemy.buff(Poison.class);
				if (poison == null) break;
				int venom = poison.totalIncomingDMG();
				int before = enemy.HP + enemy.shielding();
				hit = hero.attack(enemy, LIGHT_POWER, 0, 1f);
				if (hit){
					state.used();
					//no stronger than a full blow
					int blow = Math.round((before - enemy.HP - enemy.shielding()) / LIGHT_POWER);
					if (stillFighting(hero, enemy) && blow > 0){
						if (enemy.sprite != null) enemy.sprite.centerEmitter().burst(Speck.factory(Speck.TOXIC), 5);
						enemy.damage(Math.min(venom, blow), poison);
					}
				}
				return hit;
			}

			case SWEEP: {
				ArrayList<Char> others = new ArrayList<>();
				for (Mob m : Dungeon.level.mobs) if (m != enemy && foe(m) && hero.canAttack(m)) others.add(m);
				if (others.isEmpty()) break;
				hit = hero.attack(enemy, SWEEP_POWER, 0, 1f);
				for (Char ch : others){
					if (hero.isAlive() && foe(ch)) hit |= strikeAgain(hero, ch, SWEEP_OTHERS);
				}
				if (hit) state.used();
				return hit;
			}

			case BONE: {
				BoneMinion minion = nearestMinion(hero);
				if (minion == null) break;
				hit = hero.attack(enemy, BONE_POWER, 0, 1f);
				if (hit){
					state.used();
					int price = bonePrice(minion);
					if (minion.isAlive() && minion.HP > price){
						minion.HP -= price;
						if (minion.sprite != null) minion.sprite.showStatusWithIcon(CharSprite.NEGATIVE, Integer.toString(price), FloatingText.PHYS_DMG);
					}
					Sample.INSTANCE.play(Assets.Sounds.BONES);
				}
				return hit;
			}

			case RECKLESS:
				hit = hero.attack(enemy, RECKLESS_POWER, 0, 1f);
				if (hit){
					state.used();
					Buff.prolong(hero, Vulnerable.class, 3f);
				}
				return hit;

			case SECOND:
				hit = hero.attack(enemy);
				if (hit){
					state.used();
					Hours.of(hero).stealSecond();
				}
				return hit;

			case BITE:
				hit = hero.attack(enemy, LIGHT_POWER, 0, 1f);
				if (hit){
					state.used();
					heal(hero, 2 + hero.lvl/3);
					Buff.affect(hero, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger.class).affectHunger(8f);
					Sample.INSTANCE.play(Assets.Sounds.EAT);
				}
				return hit;

			case SURGICAL:
				hit = hero.attack(enemy, LIGHT_POWER, 0, 1f);
				if (hit){
					state.used();
					if (stillFighting(hero, enemy)) Buff.prolong(enemy, Weakness.class, 5f);
				}
				return hit;

			case DAZZLE:
				hit = hero.attack(enemy, LIGHT_POWER, 0, 1f);
				if (hit){
					state.used();
					Sample.INSTANCE.play(Assets.Sounds.RAY);
					for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
						if (foe(m) && Dungeon.level.distance(m.pos, enemy.pos) <= 1) Buff.prolong(m, Daze.class, 4f);
					}
				}
				return hit;

			case COMMAND: {
				ArrayList<Mob> allies = commanded(enemy);
				if (allies.isEmpty()) break;
				hit = hero.attack(enemy, LIGHT_POWER, 0, 1f);
				if (hit){
					state.used();
					for (Mob ally : allies) if (ally.isAlive() && stillFighting(hero, enemy)) commandBlow(ally, enemy);
				}
				return hit;
			}
		}
		//styles for bows and wands, and those with nothing to work on
		return hero.attack(enemy);
	}

	private static void push( Hero hero, Char enemy ){
		Ballistica line = new Ballistica(hero.pos, enemy.pos, Ballistica.STOP_TARGET);
		line = new Ballistica(line.collisionPos, line.path.get(line.path.size()-1), Ballistica.PROJECTILE);
		WandOfBlastWave.throwChar(enemy, line, 2, false, false, hero);
	}

	//a safe free cell further from the enemy, the furthest one there is
	private static int retreatCell( Hero hero, Char enemy ){
		if (hero.rooted) return -1;
		int best = -1;
		float bestDist = Dungeon.level.trueDistance(hero.pos, enemy.pos);
		int steps = Dungeon.level.distance(hero.pos, enemy.pos);
		for (int n : PathFinder.NEIGHBOURS8){
			int cell = hero.pos + n;
			if (!Dungeon.level.insideMap(cell) || !Dungeon.level.passable[cell] || Dungeon.level.avoid[cell]
					|| Actor.findChar(cell) != null || Dungeon.level.distance(cell, enemy.pos) <= steps) continue;
			float dist = Dungeon.level.trueDistance(cell, enemy.pos);
			if (dist > bestDist){
				best = cell;
				bestDist = dist;
			}
		}
		return best;
	}

	private static void stepBack( Hero hero, int cell ){
		Actor.add(new Pushing(hero, hero.pos, cell));
		hero.pos = cell;
		Dungeon.level.occupyCell(hero);
		Dungeon.observe();
		GameScene.updateFog();
	}

	//the Champion strikes again with her other weapon, null for everyone else
	private static KindOfWeapon secondWeapon( Hero hero, Char enemy ){
		if (hero.subClass != HeroSubClass.CHAMPION || RingOfForce.fightingUnarmed(hero)) return null;
		KindOfWeapon second = hero.belongings.secondWep();
		if (hero.belongings.weapon() == null || second == null || !second.canReach(hero, enemy.pos)) return null;
		//these abilities empower the next blow, which is not wasted on one that deals half damage
		if (second instanceof Flail && hero.buff(Flail.SpinAbilityTracker.class) != null) return null;
		if (second instanceof Crossbow && hero.buff(Crossbow.ChargedShot.class) != null) return null;
		return second;
	}

	private static Char mostHurt( Hero hero ){
		Char worst = hero.HP < hero.HT ? hero : null;
		for (Mob m : Dungeon.level.mobs){
			if (m.alignment != Char.Alignment.ALLY || !m.isAlive() || m.HP >= m.HT || !Dungeon.level.heroFOV[m.pos]) continue;
			if (worst == null || m.HP / (float) m.HT < worst.HP / (float) worst.HT) worst = m;
		}
		return worst;
	}

	private static void heal( Char ch, int amount ){
		amount = Math.min(amount, ch.HT - ch.HP);
		if (amount <= 0) return;
		ch.HP += amount;
		if (ch.sprite == null) return;
		ch.sprite.emitter().start(Speck.factory(Speck.HEALING), 0.4f, 3);
		ch.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(amount), FloatingText.HEALING);
	}

	private static int bonePrice( BoneMinion minion ){
		return Math.max(1, Math.round(minion.HT * BONE_PRICE));
	}

	//the nearest skeleton that can pay without falling apart
	private static BoneMinion nearestMinion( Hero hero ){
		BoneMinion best = null;
		for (Mob m : Dungeon.level.mobs){
			if (!(m instanceof BoneMinion) || !m.isAlive() || m.HP <= bonePrice((BoneMinion) m) || !Dungeon.level.heroFOV[m.pos]) continue;
			if (best == null || Dungeon.level.distance(hero.pos, m.pos) < Dungeon.level.distance(hero.pos, best.pos)) best = (BoneMinion) m;
		}
		return best;
	}

	//allies next to the enemy that are able to fight
	private static ArrayList<Mob> commanded( Char enemy ){
		ArrayList<Mob> list = new ArrayList<>();
		for (Mob m : Dungeon.level.mobs){
			if (list.size() < MAX_COMMANDED && m.alignment == Char.Alignment.ALLY && m != enemy && m.isAlive()
					&& m.paralysed == 0 && !(m instanceof QuestNPC) && !Char.hasProp(m, Char.Property.IMMOVABLE)
					&& Dungeon.level.adjacent(m.pos, enemy.pos)) list.add(m);
		}
		return list;
	}

	private static void commandBlow( final Mob ally, Char enemy ){
		if (ally.sprite != null && ally.sprite.visible){
			//only the animation: the blow lands now and does not use the ally's turn
			ally.sprite.attack(enemy.pos, new Callback() {
				@Override
				public void call() {
					ally.sprite.idle();
				}
			});
		}
		ally.attack(enemy, ALLY_POWER, 0, 1f);
	}

	// *** bows ***

	//SpiritBow.SpiritArrow.onThrow, after an arrow reaches an enemy that stood in that cell
	public static void arrowLanded( Hero hero, Char first, int cell, MissileWeapon arrow ){
		ArrayList<Char> targets = new ArrayList<>();
		float power;

		if (armed(hero, Style.TWIN_SHOT)){
			power = SECOND_ARROW;
			Char near = null;
			for (Mob m : Dungeon.level.mobs){
				if (m == first || !foe(m) || Dungeon.level.distance(cell, m.pos) > TWIN_CELLS) continue;
				if (near != null && Dungeon.level.distance(cell, m.pos) >= Dungeon.level.distance(cell, near.pos)) continue;
				//only walls stop it, so enemies in a row can be shot too
				if (new Ballistica(hero.pos, m.pos, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID).collisionPos == m.pos) near = m;
			}
			if (near != null) targets.add(near);

		} else if (armed(hero, Style.PIERCE)){
			power = PIERCED;
			Ballistica line = new Ballistica(hero.pos, cell, Ballistica.STOP_SOLID);
			int from = line.path.indexOf(cell);
			for (int i = from + 1; from != -1 && i <= Math.min(line.dist, from + PIERCE_CELLS); i++){
				Char ch = Actor.findChar(line.path.get(i));
				if (ch != null && ch != first && foe(ch)) targets.add(ch);
			}

		} else return;

		if (targets.isEmpty()) return;
		hero.buff(CombatStyle.class).used();
		boolean twin = style(hero) == Style.TWIN_SHOT;
		int end = targets.get(targets.size()-1).pos;
		if (hero.sprite != null && hero.sprite.visible && hero.sprite.parent != null){
			((MissileSprite) hero.sprite.parent.recycle(MissileSprite.class)).reset(twin ? hero.pos : cell, end, arrow, null);
		}
		for (Char ch : targets) if (hero.isAlive() && foe(ch)) shootAgain(hero, ch, power, arrow);
	}

	// *** wands ***

	//the wand that is casting an overloaded spell right now
	private static Wand overloaded;

	//Wand's zapper: the spell is about to be cast. spare: whether the wand has one more charge than it needs
	public static void startZap( Hero hero, Wand wand, boolean spare ){
		overloaded = null;
		if (!armed(hero, Style.OVERLOAD) || wand.cursed || hero.buff(WildMagic.WildMagicTracker.class) != null) return;
		if (spare) overloaded = wand;
		else GLog.i(Messages.get(CombatStyle.class, "no_charges"));
	}

	//Wand.buffedLvl: wand damage grows in a line from about 5 to 1.5 more per level, so this is close to 150%
	public static int overloadLevels( Wand wand, int lvl ){
		return wand == overloaded ? 2 + Math.max(0, lvl)/2 : 0;
	}

	//Wand.wandUsed: additional charges spent by the spell that was just cast
	public static int endZap( Hero hero, Wand wand ){
		if (wand != overloaded) return 0;
		overloaded = null;
		CombatStyle state = hero.buff(CombatStyle.class);
		if (state != null) state.used();
		return 1;
	}

	//WandOfMagicMissile.MagicCharge: the next wand does not inherit the overload
	public static int plainLevel( Wand wand ){
		Wand before = overloaded;
		overloaded = null;
		try {
			return wand.buffedLvl();
		} finally {
			overloaded = before;
		}
	}

	// *** texts ***

	//HeroSubClass descriptions
	public static String subclassInfo( HeroSubClass sub ){
		return sub == HeroSubClass.CHAMPION && on() ? Messages.get(CombatStyle.class, "champion") : "";
	}

	//one more paragraph and icon in the class description
	public static String classInfo( HeroClass cls ){
		if (!on()) return "";
		if (cls == HeroClass.RAT_KING) return "\n\n" + Messages.get(CombatStyle.class, "class_king");
		Style s = of(cls);
		return "\n\n" + Messages.get(CombatStyle.class, "class_info", s.title(), s.desc().replace("\n\n", " "));
	}

	public static Image[] withIcon( HeroClass cls, Image[] icons ){
		if (!on()) return icons;
		Image[] more = java.util.Arrays.copyOf(icons, icons.length + 1);
		more[icons.length] = of(cls).icon();
		return more;
	}
}
