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

package com.shatteredpixel.shatteredpixeldungeon.fork.nods;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Beam;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.SpellSprite;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.Living;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.ForkRegions;
import com.shatteredpixel.shatteredpixeldungeon.fork.skills.Skill;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ConeAOE;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.GameMath;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Locale;

/** The things of Nods you use, eat or throw. Weapons and the helmet are in NodGear, keepsakes in NodRelics. */
public class NodItems {

	/** Something with a button that is still a thing: it can be crushed, used up or put on the floor. It may need a rest
	 * between uses. The ones that last for good are abilities (fork/skills). */
	static abstract class Gadget extends Item implements Nods.Ticking {

		public static final String AC_USE = "USE";

		protected int rest = 0;

		{
			unique = true;
			bones = false;
			defaultAction = AC_USE;
		}

		protected abstract void use( Hero hero );

		@Override
		public ArrayList<String> actions( Hero hero ){
			ArrayList<String> actions = super.actions(hero);
			actions.add(AC_USE);
			return actions;
		}

		@Override
		public void execute( Hero hero, String action ){
			super.execute(hero, action);
			if (!action.equals(AC_USE)) return;
			if (rest > 0) GLog.w(Messages.get(this, "resting", rest));
			else {
				curUser = hero;
				curItem = this;
				use(hero);
			}
		}

		@Override
		public void tick( Hero hero ){
			if (rest <= 0) return;
			rest--;
			updateQuickslot();
		}

		@Override
		public String status(){
			return rest > 0 ? Integer.toString(rest) : super.status();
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
			return 0;
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("rest", rest);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			rest = bundle.getInt("rest");
		}
	}

	/** One use and it's gone. */
	static abstract class Treat extends Gadget {

		{
			stackable = true;
			unique = false;
		}

		protected abstract void eaten( Hero hero );

		@Override
		protected void use( Hero hero ){
			detach(hero.belongings.backpack);
			eaten(hero);
			hero.sprite.operate(hero.pos);
			hero.busy();
			hero.spend(1f);
			Sample.INSTANCE.play(Assets.Sounds.EAT);
			Catalog.countUse(getClass());
		}

		@Override
		public int value(){
			return 40 * quantity;
		}

		//food also counts as a meal
		protected static void feed( Hero hero, float energy ){
			Buff.affect(hero, Hunger.class).satisfy(energy);
			SpellSprite.show(hero, SpellSprite.FOOD);
		}
	}

	//a boost shown as an icon that runs out
	static abstract class Boost extends FlavourBuff {

		{
			type = buffType.POSITIVE;
			announced = true;
		}

		protected abstract float length();
		protected abstract int colour();

		@Override
		public int icon(){
			return BuffIndicator.UPGRADE;
		}

		@Override
		public void tintIcon( Image icon ){
			icon.hardlight(colour());
		}

		@Override
		public float iconFadePercent(){
			return Math.max(0, (length() - visualcooldown()) / length());
		}
	}

	//------------------------------------------------------------------
	// level 1

	public static class Mushroom extends Treat {

		{ image = ForkItemSprites.NOD_MUSHROOM; }

		@Override
		protected void eaten( Hero hero ){
			Buff.prolong(hero, Giant.class, Giant.LENGTH);
			Buff.affect(hero, Barrier.class).setShield(Math.round(hero.HT * 0.15f));
			feed(hero, 30);
		}
	}

	/** Bigger, stronger, and easier to hit. */
	public static class Giant extends Boost {

		static final float LENGTH = 30f, DAMAGE = 0.2f, EVASION = 0.8f;

		@Override protected float length(){ return LENGTH; }
		@Override protected int colour(){ return 0xFF4433; }

		@Override
		public void fx( boolean on ){
			target.sprite.scale.set(on ? 1.25f : 1f);
			target.sprite.place(target.pos);
		}
	}

	public static class WallChicken extends Treat {

		{ image = ForkItemSprites.NOD_CHICKEN; }

		@Override
		protected void eaten( Hero hero ){
			int heal = Math.min(hero.HT - hero.HP, Math.round(hero.HT * 0.3f));
			hero.HP += heal;
			if (heal > 0) hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal), FloatingText.HEALING);
			feed(hero, Hunger.HUNGRY / 2f);
		}
	}

	public static class Cola extends Treat {

		{ image = ForkItemSprites.NOD_COLA; }

		@Override
		protected void eaten( Hero hero ){
			feed(hero, 100);
			Buff.prolong(hero, Haste.class, 10f);
			Buff.prolong(hero, Light.class, 50f);
			Sample.INSTANCE.play(Assets.Sounds.DRINK);
		}
	}

	/** What the cola machine takes. */
	public static class Cap extends Item {

		{
			image = ForkItemSprites.NOD_CAP;
			stackable = true;
			bones = false;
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
			return 5 * quantity;
		}
	}

	public static class MonsterBall extends Item {

		//how little health it must have left
		public static final float WEAK = 0.25f;

		{
			image = ForkItemSprites.NOD_BALL;
			stackable = true;
			defaultAction = AC_THROW;
			usesTargeting = true;
			bones = false;
		}

		@Override
		protected void onThrow( int cell ){
			Char ch = Actor.findChar(cell);
			if (!(ch instanceof Mob) || ch.alignment != Char.Alignment.ENEMY){
				super.onThrow(cell);
				return;
			}
			Mob mob = (Mob) ch;
			boolean strong = mob instanceof NodMobs.Foe || Char.hasProp(mob, Char.Property.BOSS) || Char.hasProp(mob, Char.Property.MINIBOSS)
					|| Char.hasProp(mob, Char.Property.IMMOVABLE) || Char.hasProp(mob, Char.Property.OBJECT);
			if (strong || mob.HP >= mob.HT * WEAK){
				GLog.w(Messages.get(this, strong ? "never" : "not_yet"));
				super.onThrow(cell);
				return;
			}
			Buff.affect(mob, Captured.class);
			mob.HP = Math.max(mob.HP, mob.HT / 2);
			mob.state = mob.WANDERING;
			CellEmitter.get(cell).burst(Speck.factory(Speck.LIGHT), 8);
			Sample.INSTANCE.play(Assets.Sounds.MASTERY);
			GLog.p(Messages.get(this, "caught", mob.name()));
			ForkQuests.log(Nods.Nod.BALL.key(), ForkRegions.noteDepth());
			ForkQuests.finish(Nods.Nod.BALL.key());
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
			return 60 * quantity;
		}
	}

	/** Fights for the hero, but belongs to its floor: it never follows down the stairs (see AllyOrders.followsHero). */
	public static class Captured extends AllyBuff {

		{ type = buffType.NEUTRAL; }

		@Override
		public boolean act(){
			spend(TICK);
			return true;
		}

		@Override
		public int icon(){
			return BuffIndicator.HEART;
		}
	}

	public static class KneeArrow extends MissileWeapon {

		{
			image = ForkItemSprites.NOD_ARROW;
			hitSound = Assets.Sounds.HIT_ARROW;
			tier = 2;
			baseUses = 5;
			bones = false;
		}

		@Override
		public int max( int lvl ){
			return 4 * tier + tier * lvl;
		}

		@Override
		public int proc( Char attacker, Char defender, int damage ){
			Buff.prolong(defender, Cripple.class, 15f);
			return super.proc(attacker, defender, damage);
		}
	}

	//------------------------------------------------------------------
	// level 2

	public static class CardboardBox extends Gadget {

		{ image = ForkItemSprites.NOD_BOX; }

		//lifting it from under its guards' noses is the whole challenge
		@Override
		public boolean doPickUp( Hero hero, int pos ){
			if (!super.doPickUp(hero, pos)) return false;
			if (Nods.Nod.BOX.open()) Nods.won(Nods.Nod.BOX);
			return true;
		}

		@Override
		protected void use( Hero hero ){
			if (hero.buff(Boxed.class) != null){
				hero.buff(Boxed.class).detach();
				return;
			}
			if (hero.rooted || beside(hero)){
				GLog.w(Messages.get(this, "seen"));
				return;
			}
			Buff.affect(hero, Boxed.class).box = this;
			hero.sprite.operate(hero.pos);
			Sample.INSTANCE.play(Assets.Sounds.PUFF);
			hero.spendAndNext(1f);
		}
	}

	private static boolean beside( Hero hero ){
		for (Mob m : Nods.foes(hero)) if (Dungeon.level.adjacent(m.pos, hero.pos)) return true;
		return false;
	}

	/** Nobody looks twice at a box, as long as it doesn't walk. */
	public static class Boxed extends Invisibility {

		CardboardBox box;
		private int cell = -1;

		@Override
		public boolean attachTo( Char target ){
			if (!super.attachTo(target)) return false;
			if (cell < 0) cell = target.pos;
			return true;
		}

		@Override
		public boolean act(){
			if (target.pos != cell) detach();
			else spend(TICK);
			return true;
		}

		//a blow finds you anyway: the box is done for
		void crush(){
			detach();
			CardboardBox worn = box != null ? box : Dungeon.hero.belongings.getItem(CardboardBox.class);
			if (worn != null){
				worn.detachAll(Dungeon.hero.belongings.backpack);
				GLog.n(Messages.get(CardboardBox.class, "crushed"));
			}
		}

		@Override
		public float iconFadePercent(){
			return 0;
		}

		@Override
		public String iconTextDisplay(){
			return "";
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("cell", cell);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			cell = bundle.getInt("cell");
		}
	}

	public static class LongPiece extends Gadget {

		private int left = 3;

		{
			image = ForkItemSprites.NOD_PIECE;
			usesTargeting = true;
		}

		@Override
		protected void use( Hero hero ){
			GameScene.selectCell(aim);
		}

		@Override
		public String status(){
			return Integer.toString(left);
		}

		//the piece falls across the target's whole row, from wall to wall
		private void drop( Hero hero, int target ){
			int w = Dungeon.level.width();
			ArrayList<Integer> row = new ArrayList<>();
			for (int c = target; Dungeon.level.insideMap(c) && !Dungeon.level.solid[c]; c--) row.add(c);
			for (int c = target + 1; Dungeon.level.insideMap(c) && c / w == target / w && !Dungeon.level.solid[c]; c++) row.add(c);
			Sample.INSTANCE.play(Assets.Sounds.BLAST, 0.6f, 1.3f);
			PixelScene.shake(2, 0.4f);
			int depth = Dungeon.scalingDepth();
			for (int c : row){
				if (Dungeon.level.heroFOV[c]) CellEmitter.get(c).burst(Speck.factory(Speck.LIGHT), 3);
				Char ch = Actor.findChar(c);
				if (ch == null || ch.alignment != Char.Alignment.ENEMY) continue;
				ch.damage(Math.max(1, Random.NormalIntRange(8 + 2*depth, 16 + 4*depth) - ch.drRoll()), this);
				if (ch.isAlive()) Buff.prolong(ch, Paralysis.class, 2f);
			}
			Invisibility.dispel(hero);
			if (--left <= 0) detach(hero.belongings.backpack);
			updateQuickslot();
			hero.sprite.zap(target);
			hero.spendAndNext(1f);
		}

		private final CellSelector.Listener aim = new CellSelector.Listener(){
			@Override
			public void onSelect( Integer cell ){
				if (cell == null) return;
				if (!Dungeon.level.heroFOV[cell] || Dungeon.level.solid[cell]) GLog.w(Messages.get(LongPiece.class, "no_room"));
				else drop(Dungeon.hero, cell);
			}

			@Override
			public String prompt(){
				return Messages.get(LongPiece.class, "prompt");
			}
		};

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("left", left);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			left = bundle.getInt("left");
		}
	}

	public static class DotPill extends Treat {

		{ image = ForkItemSprites.NOD_PILL; }

		@Override
		protected void eaten( Hero hero ){
			Buff.prolong(hero, Hungry.class, Hungry.LENGTH);
		}
	}

	/** Everyone runs from you, and the weak ones are lunch. */
	public static class Hungry extends Boost {

		static final float LENGTH = 12f, WEAK = 0.3f;

		@Override protected float length(){ return LENGTH; }
		@Override protected int colour(){ return 0xFFEE33; }

		void scare( Hero hero ){
			for (Mob m : Nods.foes(hero)){
				if (!Char.hasProp(m, Char.Property.BOSS)) Buff.prolong(m, Terror.class, 2f).object = hero.id();
			}
		}

		int bite( Char enemy, int dmg ){
			if (enemy.HP > enemy.HT * WEAK || Char.hasProp(enemy, Char.Property.BOSS) || Char.hasProp(enemy, Char.Property.MINIBOSS)) return dmg;
			int heal = Math.min(target.HT - target.HP, Math.max(1, target.HT / 20));
			target.HP += heal;
			if (heal > 0) target.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal), FloatingText.HEALING);
			Sample.INSTANCE.play(Assets.Sounds.EAT);
			return Math.max(dmg, enemy.HP * 3 + 20);
		}
	}

	public static class CompanionCube extends Gadget {

		float health = 1f;

		{ image = ForkItemSprites.NOD_CUBE; }

		@Override
		protected void use( Hero hero ){
			int cell = QuestNPC.freeNeighbour(Dungeon.level, hero.pos);
			if (cell < 0){
				GLog.w(Messages.get(this, "no_room"));
				return;
			}
			detach(hero.belongings.backpack);
			NodProps.Cube cube = new NodProps.Cube();
			cube.pos = cell;
			cube.HP = Math.max(1, Math.round(cube.HT * health));
			GameScene.add(cube);
			Sample.INSTANCE.play(Assets.Sounds.ROCKS, 0.4f, 1.4f);
			hero.spendAndNext(1f);
		}

		@Override
		public String status(){
			return Math.round(health * 100) + "%";
		}

		//it mends in the pack, a point of every hundred each three turns
		@Override
		public void tick( Hero hero ){
			if (health < 1f) health = Math.min(1f, health + 0.0034f);
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("health", health);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			health = bundle.getFloat("health");
		}
	}

	public static class ImpostorPass extends Skill {

		{ image = ForkItemSprites.NOD_PASS; }

		@Override
		public boolean ready(){
			return !usedHere();
		}

		@Override
		public String state(){
			return usedHere() ? Messages.get(Skill.class, "state_floor") : super.state();
		}

		@Override
		protected void use( Hero hero ){
			if (usedHere()){
				GLog.w(Messages.get(Skill.class, "once"));
				return;
			}
			useHere();
			Buff.affect(hero, Disguise.class, Disguise.LENGTH);
			hero.sprite.operate(hero.pos);
			Sample.INSTANCE.play(Assets.Sounds.MELD);
			hero.spendAndNext(1f);
		}
	}

	/** They take you for one of their own until you attack. */
	public static class Disguise extends Invisibility {

		static final float LENGTH = 15f;

		@Override
		public float iconFadePercent(){
			return Math.max(0, (LENGTH - visualcooldown()) / LENGTH);
		}

		@Override
		public void tintIcon( Image icon ){
			icon.hardlight(0xFF5555);
		}
	}

	//------------------------------------------------------------------
	// level 3

	public static class Flask extends Skill {

		public static final int SIPS = 3;
		private int sips = SIPS;

		{ image = ForkItemSprites.NOD_FLASK; }

		@Override
		public int image(){
			return sips > 0 ? ForkItemSprites.NOD_FLASK : ForkItemSprites.NOD_FLASK_EMPTY;
		}

		@Override
		protected void use( Hero hero ){
			if (sips <= 0){
				GLog.w(Messages.get(this, "empty"));
				return;
			}
			if (hero.HP >= hero.HT){
				GLog.w(Messages.get(this, "healthy"));
				return;
			}
			sips--;
			int heal = Math.min(hero.HT - hero.HP, Math.round(hero.HT * 0.2f));
			hero.HP += heal;
			hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal), FloatingText.HEALING);
			hero.sprite.operate(hero.pos);
			Sample.INSTANCE.play(Assets.Sounds.DRINK);
			updateQuickslot();
			hero.busy();
			hero.spend(1f);
		}

		@Override
		public boolean ready(){
			return sips > 0;
		}

		@Override
		public String state(){
			return Messages.get(this, "state", sips, SIPS);
		}

		boolean refill(){
			if (sips >= SIPS) return false;
			sips = SIPS;
			updateQuickslot();
			return true;
		}

		@Override
		public String status(){
			return Integer.toString(sips);
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("sips", sips);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			sips = bundle.getInt("sips");
		}
	}

	public static class HoneyCake extends Treat {

		{ image = ForkItemSprites.NOD_CAKE; }

		@Override
		protected void eaten( Hero hero ){
			hero.HP = hero.HT;
			hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(hero.HT), FloatingText.HEALING);
			PotionOfHealing.cure(hero);
			feed(hero, Hunger.STARVING);
		}

		@Override
		public int value(){
			return 150 * quantity;
		}
	}

	/** Learnt from the three word walls: an ability the hero knows, not an item (fork/skills). Old saves that
	 * hold it in the backpack hand it over to the hero's abilities when they load (Skill.collect). */
	public static class WarCry extends Skill {

		public static final int REST = 80, RANGE = 5;

		{
			image = ForkItemSprites.NOD_SHOUT;
			usesTargeting = true;
		}

		@Override
		public int restAfterUse(){
			return REST;
		}

		@Override
		protected void use( Hero hero ){
			GameScene.selectCell(aim);
		}

		private void shout( Hero hero, int target ){
			Ballistica line = new Ballistica(hero.pos, target, Ballistica.WONT_STOP);
			ConeAOE cone = new ConeAOE(line, RANGE, 60, Ballistica.STOP_SOLID);
			GameScene.flash(0x40AACCFF);
			PixelScene.shake(3, 0.5f);
			Sample.INSTANCE.play(Assets.Sounds.CHALLENGE);
			hero.sprite.showStatus(CharSprite.WARNING, Messages.get(this, "words"));
			ArrayList<Char> hit = new ArrayList<>();
			for (int c : cone.cells){
				CellEmitter.get(c).burst(Speck.factory(Speck.WOOL), 1);
				Char ch = Actor.findChar(c);
				if (ch != null && ch.alignment == Char.Alignment.ENEMY && !Char.hasProp(ch, Char.Property.IMMOVABLE)) hit.add(ch);
			}
			for (Char ch : hit){
				Ballistica push = new Ballistica(hero.pos, ch.pos, Ballistica.MAGIC_BOLT);
				push = new Ballistica(ch.pos, push.path.get(push.path.size() - 1), Ballistica.MAGIC_BOLT);
				Buff.prolong(ch, Paralysis.class, Char.hasProp(ch, Char.Property.BOSS) ? 1f : 3f);
				if (push.dist > 0) WandOfBlastWave.throwChar(ch, push, 4, true, true, hero);
			}
			Invisibility.dispel(hero);
			rested();
			hero.sprite.zap(target);
			hero.spendAndNext(1f);
		}

		private final CellSelector.Listener aim = new CellSelector.Listener(){
			@Override
			public void onSelect( Integer cell ){
				if (cell != null && cell != Dungeon.hero.pos) shout(Dungeon.hero, cell);
			}

			@Override
			public String prompt(){
				return Messages.get(WarCry.class, "prompt");
			}
		};
	}

	//------------------------------------------------------------------
	// level 4

	public static class Cannon extends Skill {

		public static final int SHOTS = 3, EVERY = 40;

		//what it learnt from the last boss that fell
		private enum Power { NONE, OOZE, BLIND, SHOCK, WEAK, FIRE, FROST }

		private int shots = SHOTS, timer = 0;

		{
			image = ForkItemSprites.NOD_CANNON;
			usesTargeting = true;
		}

		private static Power power(){
			return Power.values()[(int) GameMath.gate(0, ForkQuests.get("cannon_power"), Power.values().length - 1)];
		}

		//Nods.mobDied: any boss, whoever holds the cannon
		static void bossDied(){
			ForkQuests.set("cannon_power", 1 + Living.region() % (Power.values().length - 1));
		}

		@Override
		protected void use( Hero hero ){
			if (shots <= 0) GLog.w(Messages.get(this, "resting", EVERY - timer));
			else GameScene.selectCell(aim);
		}

		@Override
		public boolean ready(){
			return shots > 0;
		}

		@Override
		public String state(){
			return Messages.get(this, "state", shots, SHOTS);
		}

		@Override
		protected void tick( Hero hero ){
			if (shots >= SHOTS || ++timer < EVERY) return;
			timer = 0;
			shots++;
			updateQuickslot();
		}

		@Override
		public String status(){
			return shots + "/" + SHOTS;
		}

		@Override
		public String desc(){
			return super.desc() + "\n\n" + Messages.get(this, "power_" + power().name().toLowerCase(Locale.ENGLISH));
		}

		private void shoot( final Hero hero, int target ){
			final Ballistica line = new Ballistica(hero.pos, target, Ballistica.MAGIC_BOLT);
			shots--;
			updateQuickslot();
			hero.busy();
			hero.sprite.zap(line.collisionPos);
			Sample.INSTANCE.play(Assets.Sounds.ZAP);
			Invisibility.dispel(hero);
			MagicMissile.boltFromChar(hero.sprite.parent, MagicMissile.MAGIC_MISSILE, hero.sprite, line.collisionPos, () -> {
				Char ch = Actor.findChar(line.collisionPos);
				if (ch != null && ch != hero) hit(ch);
				hero.spendAndNext(1f);
			});
		}

		void hit( Char ch ){
			int depth = Dungeon.scalingDepth();
			ch.sprite.burst(0xFFFFE070, 6);
			ch.damage(Random.NormalIntRange(6 + depth, 14 + 3*depth), this);
			if (!ch.isAlive()) return;
			switch (power()){
				case OOZE:  Buff.affect(ch, Ooze.class).set(Ooze.DURATION); break;
				case BLIND: Buff.prolong(ch, Blindness.class, 5f); break;
				case SHOCK: Buff.prolong(ch, Paralysis.class, 2f); break;
				case WEAK:  Buff.prolong(ch, Vulnerable.class, 8f); break;
				case FIRE:  Buff.affect(ch, Burning.class).reignite(ch); break;
				case FROST: Buff.affect(ch, Chill.class, 6f); break;
				default:
			}
		}

		private final CellSelector.Listener aim = new CellSelector.Listener(){
			@Override
			public void onSelect( Integer cell ){
				if (cell != null && cell != Dungeon.hero.pos) shoot(Dungeon.hero, cell);
			}

			@Override
			public String prompt(){
				return Messages.get(Cannon.class, "prompt");
			}
		};

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("shots", shots);
			bundle.put("timer", timer);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			shots = bundle.getInt("shots");
			timer = bundle.getInt("timer");
		}
	}

	public static class Gfb extends Skill {

		public static final int KILLS = 25;
		private int kills = KILLS;

		{ image = ForkItemSprites.NOD_GFB; }

		@Override
		public boolean ready(){
			return kills >= KILLS;
		}

		@Override
		public String state(){
			return ready() ? super.state() : Messages.get(this, "state", kills, KILLS);
		}

		void kill(){
			if (kills >= KILLS) return;
			kills++;
			if (kills == KILLS) GLog.p(Messages.get(this, "ready"));
			updateQuickslot();
		}

		@Override
		public String status(){
			return kills >= KILLS ? null : kills + "/" + KILLS;
		}

		@Override
		protected void use( Hero hero ){
			if (kills < KILLS){
				GLog.w(Messages.get(this, "charging", KILLS - kills));
				return;
			}
			ArrayList<Mob> foes = Nods.foes(hero);
			if (foes.isEmpty()){
				GLog.w(Messages.get(this, "nobody"));
				return;
			}
			kills = 0;
			updateQuickslot();
			GameScene.flash(0x8033FF33);
			PixelScene.shake(5, 0.8f);
			Sample.INSTANCE.play(Assets.Sounds.BLAST);
			Sample.INSTANCE.play(Assets.Sounds.RAY);
			int depth = Dungeon.scalingDepth();
			for (Mob m : foes){
				hero.sprite.parent.add(new Beam.DeathRay(hero.sprite.center(), m.sprite.center()));
				m.damage(Random.NormalIntRange(30 + 4*depth, 60 + 7*depth), this);
			}
			Invisibility.dispel(hero);
			hero.sprite.zap(foes.get(0).pos);
			hero.spendAndNext(1f);
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("kills", kills);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			kills = bundle.getInt("kills");
		}
	}

}
