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
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.DirectableAlly;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.DragonBond;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.ForkMobSprite;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

/**
 * A small dragon called with its pendant (from Cursed Pixel Dungeon). It breathes its element from up to four tiles,
 * grows with the hero and, like any ally, takes orders, earns levels and has a skill tree.
 */
public class Dragon extends DirectableAlly {

	public enum Kind {
		FIRE   (0, MagicMissile.FIRE,       0xFF8020),
		WATER  (7, MagicMissile.FROST,      0x3E8FC8),
		POISON (3, MagicMissile.POISON,     0x60C040),
		ICE    (1, MagicMissile.FROST_CONE, 0x9CE8F0),
		SHADOW (6, MagicMissile.SHADOW,     0x8020B0),
		FIVE   (0, MagicMissile.FIRE,       0xF4CC5C); //the other five fused: breathes with each head in turn

		final int row, bolt, color;

		Kind( int row, int bolt, int color ){
			this.row = row;
			this.bolt = bolt;
			this.color = color;
		}

		public int color(){
			return color;
		}

		public String key(){
			return name().toLowerCase(java.util.Locale.ENGLISH);
		}

		public Class<? extends CharSprite> sprite(){
			switch (this){
				case WATER:  return Sprites.Water.class;
				case POISON: return Sprites.Poison.class;
				case ICE:    return Sprites.Ice.class;
				case SHADOW: return Sprites.Shadow.class;
				case FIVE:   return Sprites.Five.class;
				default:     return Sprites.Fire.class;
			}
		}
	}

	public static final int RANGE = 4;
	//in the order they breathe
	public static final Kind[] HEADS = { Kind.FIRE, Kind.WATER, Kind.POISON, Kind.ICE, Kind.SHADOW };

	private Kind kind = Kind.FIRE;
	private int lvl = 1;
	//turns until it can breathe again
	private int breath = 0;
	private int check = 0;
	//which of the five heads breathes next
	private int head = 0;

	{
		spriteClass = Sprites.Fire.class;
		HP = HT = 15;
		viewDistance = 8;
	}

	public static Dragon of( Kind kind ){
		Dragon d = new Dragon();
		d.setKind(kind);
		d.scale();
		d.HP = d.HT;
		return d;
	}

	public Kind kind(){
		return kind;
	}

	private void setKind( Kind k ){
		kind = k;
		spriteClass = k.sprite();
		switch (k){
			case FIRE:   properties.add(Property.FIERY); break;
			case ICE:    properties.add(Property.ICY); break;
			case POISON: immunities.add(ToxicGas.class); immunities.add(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison.class); break;
			case WATER:  immunities.add(Burning.class); break;
			case SHADOW: immunities.add(Blindness.class); break;
			case FIVE:
				immunities.addAll(java.util.Arrays.asList(Burning.class, ToxicGas.class, Chill.class, Frost.class, Blindness.class,
						com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison.class));
				break;
		}
	}

	//grows with the hero without a cap and keeps the same share of health
	private void scale(){
		lvl = Dungeon.hero == null ? 1 : Dungeon.hero.lvl;
		int ht = 14 + 7 * lvl / 2;
		if (kind == Kind.FIVE) ht *= 2;
		if (ht != HT){
			float ratio = HT > 0 ? HP / (float) HT : 1f;
			HT = ht;
			HP = Math.max(1, Math.round(HT * ratio));
		}
		defenseSkill = 5 + lvl;
	}

	@Override
	protected boolean act(){
		scale();
		if (breath > 0) breath--;
		if (check-- <= 0){
			check = 10;
			Hero hero = Dungeon.hero;
			//called again on another floor while this one stayed behind: one pendant, one dragon
			for (Mob m : Dungeon.level.mobs){
				if (m == this || !(m instanceof Dragon) || !m.isAlive() || ((Dragon) m).kind != kind || m.id() < id()) continue;
				leave();
				return true;
			}
			if (hero != null && !hero.belongings.lostInventory() && DragonBond.of(hero, kind) == null){
				GLog.i(Messages.get(this, "no_pendant", name()));
				leave();
				return true;
			}
		}
		return super.act();
	}

	//goes back to its pendant; not a death
	public void leave(){
		destroy();
		if (sprite != null){
			if (sprite.parent != null && sprite.visible) CellEmitter.get(pos).burst(Speck.factory(Speck.LIGHT), 6);
			sprite.killAndErase();
		}
	}

	@Override
	public String name(){
		return Messages.get(this, "name_" + kind.key());
	}

	@Override
	public String description(){
		return Messages.get(this, kind == Kind.FIVE ? "desc_five" : "desc") + "\n\n" + Messages.get(this, "breath_" + kind.key());
	}

	@Override
	public int attackSkill( Char target ){
		return 11 + lvl;
	}

	@Override
	public int damageRoll(){
		int dmg = Random.NormalIntRange(1 + lvl / 3, 4 + lvl * 9 / 10);
		return kind == Kind.FIVE ? Math.round(dmg * 1.5f) : dmg;
	}

	@Override
	public int drRoll(){
		return super.drRoll() + Random.NormalIntRange(0, 1 + lvl / 4);
	}

	//like the card it nods to, elemental creatures can hardly beat it
	@Override
	public void damage( int dmg, Object src ){
		if (kind == Kind.FIVE && dmg > 1 && src instanceof Char && elemental((Char) src)) dmg = (dmg + 1) / 2;
		super.damage(dmg, src);
	}

	private static boolean elemental( Char ch ){
		return Char.hasProp(ch, Property.FIERY) || Char.hasProp(ch, Property.ICY)
				|| Char.hasProp(ch, Property.ELECTRIC) || Char.hasProp(ch, Property.ACIDIC);
	}

	private boolean canBreathe( Char enemy ){
		return enemy != null && breath <= 0 && Dungeon.level.distance(pos, enemy.pos) <= RANGE
				&& new Ballistica(pos, enemy.pos, Ballistica.MAGIC_BOLT).collisionPos == enemy.pos;
	}

	@Override
	protected boolean canAttack( Char enemy ){
		return super.canAttack(enemy) || canBreathe(enemy);
	}

	@Override
	protected boolean doAttack( final Char enemy ){
		if (!canBreathe(enemy)) return super.doAttack(enemy);
		breath = kind == Kind.FIVE ? 3 : 5;
		final Kind element = kind == Kind.FIVE ? HEADS[head++ % HEADS.length] : kind;
		if (sprite == null || sprite.parent == null || enemy.sprite == null || !(sprite.visible || enemy.sprite.visible)){
			breathe(enemy, element);
			return true;
		}
		sprite.zap(enemy.pos);
		MagicMissile.boltFromChar(sprite.parent, element.bolt, sprite, enemy.pos, new Callback(){
			@Override
			public void call(){
				breathe(enemy, element);
				next();
			}
		});
		Sample.INSTANCE.play(Assets.Sounds.ZAP, 0.7f);
		return false;
	}

	private void breathe( Char enemy, Kind element ){
		spend(attackDelay());
		if (kind == Kind.FIVE){
			//big enough to catch whoever stands next to the target
			for (int n : PathFinder.NEIGHBOURS8){
				Char near = Actor.findChar(enemy.pos + n);
				if (near != null && near != this && near.alignment == Alignment.ENEMY) burn(near, element, 0.5f);
			}
		}
		if (enemy.isAlive()) burn(enemy, element, 1f);
	}

	private void burn( Char enemy, Kind element, float power ){
		if (!hit(this, enemy, true)){
			if (enemy.sprite != null) enemy.sprite.showStatus(CharSprite.NEUTRAL, enemy.defenseVerb());
			return;
		}
		float multi = power * AllyProgress.damageMulti(this) * com.shatteredpixel.shatteredpixeldungeon.fork.items.gear.Gear.allyDamage();
		enemy.damage(Math.max(1, Math.round(damageRoll() * multi)), this);
		if (enemy.sprite != null && enemy.sprite.visible) enemy.sprite.burst(0xFF000000 | element.color, 6);
		if (!enemy.isAlive()) return;
		switch (element){
			case FIRE:
				if (!Dungeon.level.water[enemy.pos]) Buff.affect(enemy, Burning.class).reignite(enemy, 4f);
				break;
			case WATER:
				Buff.prolong(enemy, Slow.class, 2f);
				if (enemy.buff(Burning.class) != null) enemy.buff(Burning.class).detach();
				if (!Char.hasProp(enemy, Property.IMMOVABLE)){
					Ballistica path = new Ballistica(pos, enemy.pos, Ballistica.STOP_TARGET);
					path = new Ballistica(enemy.pos, path.path.get(path.path.size() - 1), Ballistica.PROJECTILE);
					WandOfBlastWave.throwChar(enemy, path, 2, false, false, this);
				}
				break;
			case POISON:
				Buff.affect(enemy, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison.class).set(4 + lvl / 4f);
				break;
			case ICE:
				Buff.affect(enemy, Chill.class, 5f);
				break;
			case SHADOW:
				Buff.prolong(enemy, Blindness.class, 3f);
				Buff.prolong(enemy, Weakness.class, 6f);
				break;
		}
	}

	@Override
	public void die( Object cause ){
		//the pendant keeps what it learned; its gear falls to the floor like any ally's
		DragonBond b = Dungeon.hero == null ? null : DragonBond.of(Dungeon.hero, kind);
		if (b != null) b.fallen(this);
		super.die(cause);
		GLog.n(Messages.get(this, kind == Kind.FIVE ? "fell_five" : "fell", name(), DragonBond.REST));
	}

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle(bundle);
		bundle.put("kind", kind);
		bundle.put("breath", breath);
		bundle.put("head", head % HEADS.length);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		setKind(bundle.getEnum("kind", Kind.class));
		super.restoreFromBundle(bundle);
		breath = bundle.getInt("breath");
		head = bundle.getInt("head");
		lvl = Dungeon.hero == null ? 1 : Dungeon.hero.lvl;
		defenseSkill = 5 + lvl;
	}

	/** One sheet, a row for each dragon. */
	public static class Sprites {

		private static abstract class Base extends ForkMobSprite {
			Base( Kind k ){
				super();
				int o = 16 * k.row;
				setup("custom/mods/dragons.png", 16, 16, f(o, o, o, o + 1), 3, f(o + 5, o + 6, o + 7, o + 4), f(o + 8, o + 9, o + 10, o + 11), f(o + 12, o + 13, o + 14, o + 15));
			}
		}

		public static class Fire extends Base { public Fire(){ super(Kind.FIRE); } }
		public static class Water extends Base { public Water(){ super(Kind.WATER); } }
		public static class Poison extends Base { public Poison(){ super(Kind.POISON); } }
		public static class Ice extends Base { public Ice(){ super(Kind.ICE); } }
		public static class Shadow extends Base { public Shadow(){ super(Kind.SHADOW); } }

		public static class Five extends ForkMobSprite {
			public Five(){
				super();
				setup("custom/mods/dragon_five.png", 32, 26, f(0, 0, 1, 1), 4, f(2, 3, 4, 3), f(5, 6, 7, 0), f(8, 9, 10, 11));
				tallTop = 14/26f; //the five heads and their necks
			}
		}
	}
}
