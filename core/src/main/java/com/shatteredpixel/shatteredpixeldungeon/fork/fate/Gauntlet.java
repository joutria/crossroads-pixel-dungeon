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

package com.shatteredpixel.shatteredpixeldungeon.fork.fate;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkHooks;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.Extras;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.DarkestArtifact;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * An artifact made from five rings, with one socket for each kind of gem (see Sockets).
 * Every gem in it works on your hits and against the damage you take at once, but weaker than in a
 * weapon or armor and without resonance. With all five, it can snap: half of the enemies in sight fall.
 * It is paid with the rings, the artifact slot, half of your health on every snap and a long recharge.
 */
public class Gauntlet extends DarkestArtifact {

	public static final int RINGS = 5, MAX_LEVEL = 10;
	//rings for the unfinished gauntlet, the pot only has room for three things
	public static final int FIRST_RINGS = 3;

	//how much of a gem's effect in a weapon or armor it gives here
	static final float BASE_SHARE = 0.5f, SHARE_PER_LEVEL = 0.05f;
	//what a snap takes from bosses and other enemies that can't be killed at once
	static final float TOUGH_SHARE = 0.1f;

	{
		image = ItemSpriteSheet.FORK_GAUNTLET;
		levelCap = MAX_LEVEL;
		chargeCap = 100;
		charge = chargeCap;
		bones = false;
	}

	public static boolean accepts( Item item ){
		return item instanceof Ring;
	}

	//the upgrades of the rings are not lost
	static int levels( ArrayList<Item> ingredients ){
		int sum = 0;
		for (Item i : ingredients){
			if (i instanceof Ring) sum += Math.max(0, i.trueLevel());
			else if (i instanceof Half) sum += ((Half) i).levels;
		}
		return sum;
	}

	public static Half half( ArrayList<Item> ingredients ){
		Half h = new Half();
		h.levels = levels(ingredients);
		return h;
	}

	public static Gauntlet of( ArrayList<Item> ingredients ){
		Gauntlet g = new Gauntlet();
		g.level(Math.min(MAX_LEVEL, levels(ingredients)));
		g.identify(false);
		return g;
	}

	//------- the gems -------

	public float share(){
		return BASE_SHARE + SHARE_PER_LEVEL * Math.min(MAX_LEVEL, level());
	}

	//the socket that already has this kind of gem, or -1
	static int socketOf( Item item, Gem.Kind kind ){
		for (int i = 0; i < Sockets.used(item); i++) if (Sockets.gems(item).get(i).kind == kind) return i;
		return -1;
	}

	public boolean complete(){
		return Sockets.used(this) >= RINGS;
	}

	private static Gauntlet working( Hero hero ){
		if (hero.buff(MagicImmune.class) != null) return null;
		Gauntlet g = Extras.worn(hero, Gauntlet.class);
		return g == null || g.cursed ? null : g;
	}

	//Gem.attackProc
	static int attackProc( Hero hero, Char enemy, int damage ){
		Gauntlet g = working(hero);
		if (g == null || enemy == null) return damage;
		for (Sockets.Slot s : Sockets.gems(g)){
			damage = Sockets.proc(hero, enemy, damage, s.kind, s.grade, false, g.share());
		}
		return damage;
	}

	//Gem.incomingDamage
	static int incomingDamage( Hero hero, int dmg, Object src ){
		Gauntlet g = working(hero);
		if (g == null) return dmg;
		for (Sockets.Slot s : Sockets.gems(g)){
			dmg = Sockets.soften(dmg, src, s.kind, s.grade, false, g.share());
		}
		return dmg;
	}

	static String effectText( Gem.Kind kind, int grade, float share ){
		return Sockets.effectText(false, kind, grade, false, share) + " "
				+ Messages.capitalize(Sockets.effectText(true, kind, grade, false, share));
	}

	//------- the snap -------

	@Override
	protected float turnsPerCharge(){
		return 6f;
	}

	@Override
	protected int useCost(){
		return chargeCap;
	}

	@Override
	protected int expToLevel(){
		return 2;
	}

	//recharging effects give less than to other artifacts
	@Override
	public void charge( Hero target, float amount ){
		super.charge(target, 0.3f * amount);
	}

	@Override
	protected boolean canUse( Hero hero ){
		if (!Gem.on() || !complete()){
			GLog.w(Messages.get(this, "incomplete"));
			return false;
		}
		if (targets().isEmpty()){
			GLog.w(Messages.get(this, "nobody"));
			return false;
		}
		return true;
	}

	private static ArrayList<Mob> targets(){
		ArrayList<Mob> out = new ArrayList<>();
		for (Mob m : Dungeon.level.mobs){
			if (m.alignment == Char.Alignment.ENEMY && m.isAlive() && m.invisible <= 0 && Dungeon.level.heroFOV[m.pos]) out.add(m);
		}
		return out;
	}

	private static boolean tough( Mob m ){
		return Char.hasProp(m, Char.Property.BOSS) || Char.hasProp(m, Char.Property.MINIBOSS) || m.isImmune(Grim.class);
	}

	@Override
	protected boolean use( Hero hero, Integer cell ){
		ArrayList<Mob> mobs = targets();
		Random.shuffle(mobs);
		int chosen = (mobs.size() + 1) / 2;

		GameScene.flash(0x80FFFFFF);
		Sample.INSTANCE.play(Assets.Sounds.CURSED);
		Invisibility.dispel();

		int cost = hero.HP / 2;
		hero.HP -= cost;
		if (cost > 0 && hero.sprite != null) hero.sprite.showStatus(CharSprite.NEGATIVE, Integer.toString(cost));

		GLog.p(Messages.get(this, "snap", chosen, mobs.size()));
		for (Mob m : mobs.subList(0, chosen)){
			if (m.sprite != null) m.sprite.emitter().burst(ShadowParticle.UP, 12);
			m.damage(tough(m) ? Math.max(1, Math.round(m.HT * TOUGH_SHARE)) : m.HP + m.shielding(), this);
		}
		hero.spendAndNext(1f);
		return true;
	}

	//------- item -------

	@Override
	public ArrayList<String> actions( Hero hero ){
		ArrayList<String> actions = super.actions(hero);
		ForkHooks.socketActions(hero, this, actions);
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ){
		super.execute(hero, action);
		ForkHooks.socketExecute(hero, this, action);
	}

	@Override
	public ItemSprite.Glowing glowing(){
		return complete() ? new ItemSprite.Glowing(0xFFE080, 1.5f) : null;
	}

	@Override
	public String desc(){
		return Messages.get(this, "desc") + "\n\n"
				+ Messages.get(this, "gems", Math.round(100 * share())) + "\n\n"
				+ Messages.get(this, "snap_desc", Math.round(100 * TOUGH_SHARE), Math.round(chargeCap * turnsPerCharge() / (1f + 0.1f * level())))
				+ Sockets.info(this);
	}

	@Override
	public int value(){
		return 400 + 40 * level();
	}

	/** Three rings hammered together. It does nothing until it gets the other two. */
	public static class Half extends Item {

		int levels = 0;

		{
			image = ItemSpriteSheet.FORK_GAUNTLET_HALF;
			unique = true;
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
		public String desc(){
			return Messages.get(this, "desc", RINGS - FIRST_RINGS, Math.min(MAX_LEVEL, levels));
		}

		@Override
		public int value(){
			return 200;
		}

		private static final String LEVELS = "levels";

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put(LEVELS, levels);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			levels = bundle.getInt(LEVELS);
		}
	}
}
