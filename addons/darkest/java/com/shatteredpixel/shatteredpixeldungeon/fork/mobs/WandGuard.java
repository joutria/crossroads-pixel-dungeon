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

package com.shatteredpixel.shatteredpixeldungeon.fork.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Warlock;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFireblast;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLightning;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfMagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

/**
 * Darkest PD's Wand Guard: a sentinel rooted in place that guards a room and fires one
 * kind of wand at intruders. Wands don't hurt it at all.
 */
public class WandGuard extends Warlock {

	public static final int MISSILE = 0, FIRE = 1, FROST = 2, LIGHTNING = 3;

	public int wandType = MISSILE;

	{
		spriteClass = Sprite.class;
		properties.clear();
		properties.add(Property.IMMOVABLE);
		properties.add(Property.INORGANIC);
		immunities.add(Wand.class);
		EXP = 6;
		maxLvl = 16;
		loot = Generator.Category.WAND;
		lootChance = 0.2f;
		state = WANDERING;
	}

	public void setup( int depth, int type ){
		wandType = type;
		HP = HT = 20 + 4*depth;
		defenseSkill = 4 + depth;
	}

	@Override
	public int attackSkill( Char target ) {
		return 10 + Dungeon.scalingDepth();
	}

	@Override
	public int damageRoll() {
		int d = Dungeon.scalingDepth();
		return Random.NormalIntRange(1 + d/3, 4 + d/2);
	}

	@Override
	public int drRoll() {
		return Random.NormalIntRange(0, 2 + Dungeon.scalingDepth()/3);
	}

	@Override
	protected boolean getCloser( int target ) {
		return false;
	}

	@Override
	protected boolean getFurther( int target ) {
		return false;
	}

	@Override
	protected void zap() {
		spend(1f);
		Invisibility.dispel(this);
		Char enemy = this.enemy;
		if (enemy == null) return;
		if (hit(this, enemy, true)) {
			int dmg = damageRoll();
			Object src;
			switch (wandType) {
				case FIRE:
					src = new WandOfFireblast();
					Buff.affect(enemy, Burning.class).reignite(enemy, 4f);
					break;
				case FROST:
					src = new WandOfFrost();
					Buff.prolong(enemy, Chill.class, 4f);
					break;
				case LIGHTNING:
					src = new WandOfLightning();
					if (Dungeon.level.water[enemy.pos]) dmg = Math.round(dmg * 1.5f);
					break;
				default:
					src = new WandOfMagicMissile();
			}
			enemy.damage(dmg, src);
			if (enemy == Dungeon.hero && !enemy.isAlive()) {
				Dungeon.fail(this);
				GLog.n( Messages.get(this, "bolt_kill") );
			}
		} else {
			enemy.sprite.showStatus(CharSprite.NEUTRAL, enemy.defenseVerb());
		}
		Sample.INSTANCE.play(Assets.Sounds.ZAP);
	}

	@Override
	public com.shatteredpixel.shatteredpixeldungeon.items.Item createLoot() {
		return Generator.randomUsingDefaults(Generator.Category.WAND);
	}

	@Override
	public String description() {
		return Messages.get(this, "desc") + "\n\n" + Messages.get(this, "wand_" + wandType);
	}

	private static final String TYPE = "wand_type";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(TYPE, wandType);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		wandType = bundle.getInt(TYPE);
	}

	//Darkest Pixel Dungeon's original wand guard sprite (GPL-3.0), custom/dpd_wand_guard.png
	public static class Sprite extends com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite {
		public Sprite(){
			super();
			texture("custom/dpd_wand_guard.png");
			com.watabou.noosa.TextureFilm frames = new com.watabou.noosa.TextureFilm(texture, 16, 16);
			idle = new Animation(10, true);
			idle.frames(frames, 0);
			run = idle.clone();
			attack = new Animation(15, false);
			attack.frames(frames, 0, 0, 0);
			zap = attack.clone();
			die = new Animation(10, false);
			die.frames(frames, 0);
			play(idle);
		}

		@Override
		public void zap( int cell ) {
			super.zap(cell);
			int bolt = com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile.MAGIC_MISSILE;
			if (ch instanceof WandGuard){
				switch (((WandGuard) ch).wandType){
					case FIRE: bolt = com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile.FIRE; break;
					case FROST: bolt = com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile.FROST; break;
					case LIGHTNING: bolt = com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile.SHAMAN_BLUE; break;
				}
			}
			com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile.boltFromChar(parent, bolt, this, cell,
					new com.watabou.utils.Callback() {
						@Override
						public void call() {
							((Warlock) ch).onZapComplete();
						}
					});
			Sample.INSTANCE.play(Assets.Sounds.ZAP);
		}

		@Override
		public void onComplete( Animation anim ) {
			if (anim == zap) idle();
			if (anim == die) emitter().burst(com.shatteredpixel.shatteredpixeldungeon.effects.particles.ElmoParticle.FACTORY, 4);
			super.onComplete(anim);
		}
	}
}
