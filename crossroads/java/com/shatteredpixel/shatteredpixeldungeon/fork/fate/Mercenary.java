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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.DirectableAlly;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.allies.AllyProgress;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.gear.Gear;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.ForkMobSprite;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.Dart;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;
import java.util.Locale;

/**
 * Fighters for hire. They grow with the hero, follow between floors and take orders like any other ally.
 */
public class Mercenary extends DirectableAlly {

	public enum Kind {
		//          rank  price  hp  hp/lvl  dmg  armor
		SWORDSMAN ( 0,    120,   22, 7,      1.0f, 1f ),
		ARCHER    ( 1,    150,   15, 4,      1.1f, 0.4f ),
		MAGE      ( 2,    180,   13, 4,      1.4f, 0.2f ),
		HEALER    ( 3,    200,   15, 5,      0.6f, 0.4f );

		public final int rank, price, hp, hpPerLevel;
		public final float dmg, armor;

		Kind( int rank, int price, int hp, int hpPerLevel, float dmg, float armor ){
			this.rank = rank;
			this.price = price;
			this.hp = hp;
			this.hpPerLevel = hpPerLevel;
			this.dmg = dmg;
			this.armor = armor;
		}

		public String key(){
			return name().toLowerCase(Locale.ENGLISH);
		}
	}

	{
		spriteClass = Swordsman.class;
		HP = HT = 20;
		EXP = 0;
		viewDistance = 8;
	}

	private Kind kind = Kind.SWORDSMAN;
	private int lvl = 1;
	//turns until the next shot (mage) or healing (healer)
	private float rest = 0;
	private float regen = 0;

	public static final int RANGE = 6;
	private static final float HEAL_EVERY = 20;

	public static Mercenary make( Kind kind, int lvl ){
		Mercenary m = new Mercenary();
		m.setKind(kind);
		m.grow(lvl);
		m.HP = m.HT;
		return m;
	}

	private void setKind( Kind k ){
		kind = k;
		switch (k){
			case SWORDSMAN: spriteClass = Swordsman.class; break;
			case ARCHER:    spriteClass = Archer.class; break;
			case MAGE:      spriteClass = Mage.class; break;
			case HEALER:    spriteClass = Healer.class; break;
		}
	}

	public Kind kind(){
		return kind;
	}

	private void grow( int to ){
		int before = HT;
		lvl = to;
		HT = kind.hp + kind.hpPerLevel * lvl;
		HP = Math.min(HT, HP + Math.max(0, HT - before));
		defenseSkill = 5 + lvl;
	}

	//how many can be hired at once: one more every four ranks of fame, up to three
	public static int limit(){
		return Math.min(3, 1 + Fame.rank() / 4);
	}

	public static int count(){
		int n = 0;
		if (Dungeon.level != null) for (Mob m : Dungeon.level.mobs) if (m instanceof Mercenary && m.isAlive()) n++;
		return n;
	}

	public static int price( Kind k ){
		return Fame.price(k.price + k.price / 4 * (Dungeon.scalingDepth() - 1) / 2);
	}

	@Override
	public String name(){
		return Messages.get(this, kind.key());
	}

	@Override
	public String description(){
		return Messages.get(this, kind.key() + "_desc");
	}

	@Override
	public int attackSkill( Char target ){
		return 12 + lvl;
	}

	@Override
	public int damageRoll(){
		return Math.round(kind.dmg * Random.NormalFloat(2 + lvl * 0.4f, 6 + lvl * 0.9f));
	}

	@Override
	public int drRoll(){
		return super.drRoll() + Math.round(kind.armor * Random.NormalFloat(0, 3 + lvl * 0.5f));
	}

	//------------------------------------------------------------------
	// shooting

	private boolean canShoot( Char enemy ){
		if (enemy == null || kind == Kind.SWORDSMAN || rest > 0 && kind == Kind.MAGE) return false;
		int d = Dungeon.level.distance(pos, enemy.pos);
		return d > 1 && d <= RANGE && new Ballistica(pos, enemy.pos,
				kind == Kind.ARCHER ? Ballistica.PROJECTILE : Ballistica.MAGIC_BOLT).collisionPos == enemy.pos;
	}

	@Override
	protected boolean canAttack( Char enemy ){
		return super.canAttack(enemy) || canShoot(enemy);
	}

	@Override
	protected boolean doAttack( Char enemy ){
		if (!canShoot(enemy)) return super.doAttack(enemy);
		if (sprite != null && enemy.sprite != null && (sprite.visible || enemy.sprite.visible)){
			sprite.zap(enemy.pos);
			return false;
		}
		shoot();
		return true;
	}

	private void shoot(){
		spend(attackDelay());
		if (enemy == null || !enemy.isAlive()) return;
		if (kind == Kind.MAGE){
			rest = 2;
			if (hit(this, enemy, true)){
				enemy.damage(Math.max(1, Math.round(damageRoll() * AllyProgress.damageMulti(this) * Gear.allyDamage())), new MageBolt());
				if (enemy.isAlive() && Random.Int(3) == 0) Buff.affect(enemy, Chill.class, 3f);
			} else if (enemy.sprite != null){
				enemy.sprite.showStatus(CharSprite.NEUTRAL, enemy.defenseVerb());
			}
		} else {
			attack(enemy);
		}
	}

	//magic damage, for resistances
	public static class MageBolt {}

	public void onShot(){
		shoot();
		next();
	}

	//------------------------------------------------------------------

	@Override
	protected boolean act(){
		Hero hero = Dungeon.hero;
		if (hero != null && hero.lvl > lvl) grow(hero.lvl);
		if (rest > 0) rest--;
		//slow natural healing: all of it in about 200 turns
		if (HP < HT && (regen += HT / 200f) >= 1){
			HP = Math.min(HT, HP + (int) regen);
			regen -= (int) regen;
		}
		if (kind == Kind.HEALER && rest <= 0 && hero != null) heal(hero);
		return super.act();
	}

	//the hero comes first; others only when they are close and hurt
	private void heal( Hero hero ){
		Char worst = null;
		if (hero.isAlive() && hero.HP < hero.HT * 0.7f && sees(hero)) worst = hero;
		else for (Mob m : Dungeon.level.mobs){
			if (m.alignment == Alignment.ALLY && m.HP < m.HT * 0.6f && m.isAlive() && sees(m)
					&& (worst == null || m.HP * worst.HT < worst.HP * m.HT)) worst = m;
		}
		if (worst == null) return;
		rest = HEAL_EVERY;
		int amount = Math.min(worst.HT - worst.HP, 3 + Math.round(worst.HT * 0.08f));
		worst.HP += amount;
		if (worst.sprite != null && worst.sprite.visible){
			worst.sprite.emitter().burst(Speck.factory(Speck.HEALING), 3);
			worst.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(amount), FloatingText.HEALING);
		}
	}

	private boolean sees( Char ch ){
		return ch == this || Dungeon.level.distance(pos, ch.pos) <= RANGE
				&& new Ballistica(pos, ch.pos, Ballistica.STOP_SOLID | Ballistica.STOP_TARGET).collisionPos == ch.pos;
	}

	@Override
	public void die( Object cause ){
		super.die(cause);
		GLog.n(Messages.get(this, "fallen", name()));
	}

	private static final String KIND = "kind", LVL = "lvl", REST = "rest";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle(bundle);
		bundle.put(KIND, kind);
		bundle.put(LVL, lvl);
		bundle.put(REST, rest);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		//the kind first: it decides the sprite
		setKind(bundle.getEnum(KIND, Kind.class));
		lvl = bundle.getInt(LVL);
		defenseSkill = 5 + lvl;
		super.restoreFromBundle(bundle);
		rest = bundle.getFloat(REST);
	}

	//------------------------------------------------------------------
	// sprites: Darkest PD's guard and ranger, SPD's mage and cleric in their finest

	public static class Swordsman extends ForkMobSprite {
		public Swordsman(){
			super();
			setup("custom/mods/dpd_guard.png", 12, 16, f(0, 0, 0, 1, 0, 0, 1, 1), 2, f(2, 3, 4, 5, 6, 7), f(8, 9, 10), f(11, 12, 13, 14));
		}
	}

	//one row of a hero sheet
	private static abstract class HeroLike extends ForkMobSprite {
		protected void row( String tex, int row ){
			int r = row * 21;
			setup(tex, 12, 15, f(r, r, r, r+1, r, r, r+1, r+1), 1, f(r+2, r+3, r+4, r+5, r+6, r+7), f(r+13, r+14, r+15, r), f(r+8, r+9, r+10, r+11, r+12, r+11));
		}
	}

	public static class Archer extends HeroLike {
		public Archer(){
			super();
			row("custom/mods/dpd_ranger.png", 6);
		}

		@Override
		public void zap( int cell ){
			super.zap(cell);
			((MissileSprite) parent.recycle(MissileSprite.class)).reset(this, cell, new Dart(), new Callback(){
				@Override
				public void call(){
					((Mercenary) ch).onShot();
				}
			});
		}
	}

	private static abstract class Bolt extends HeroLike {
		protected int bolt;

		@Override
		public void zap( int cell ){
			super.zap(cell);
			MagicMissile.boltFromChar(parent, bolt, this, cell, new Callback(){
				@Override
				public void call(){
					((Mercenary) ch).onShot();
				}
			});
			Sample.INSTANCE.play(Assets.Sounds.ZAP);
		}
	}

	public static class Mage extends Bolt {
		public Mage(){
			super();
			row(Assets.Sprites.MAGE, 6);
			bolt = MagicMissile.FROST;
		}
	}

	public static class Healer extends Bolt {
		public Healer(){
			super();
			row(Assets.Sprites.CLERIC, 6);
			bolt = MagicMissile.LIGHT_MISSILE;
		}
	}
}
