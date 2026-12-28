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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BloodParticle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

/**
 * Darkest PD's Heart of Satan, a darker Chalice of Blood. Cut yourself on it to make it
 * stronger; while worn it slowly mends your wounds. A cursed heart drains you instead.
 */
public class HeartOfSatan extends DarkestArtifact {

	{
		image = ForkItemSprites.DARKEST_HEART_SATAN;
		levelCap = 10;
		chargeCap = 0;
	}

	private float partialHeal = 0;

	@Override
	protected int useCost() {
		return 0;
	}

	@Override
	protected boolean usableWhenCursed() {
		return false;
	}

	public int prickDamage(){
		return 4 + 2*level() + level()*level()/2;
	}

	//HP regained per turn while worn
	public float healPerTurn(){
		return 0.02f + 0.025f*level();
	}

	@Override
	protected String actionName() {
		return Messages.get(this, "ac_prick");
	}

	@Override
	protected boolean canUse( Hero hero ) {
		if (level() >= levelCap){
			GLog.i( Messages.get(this, "maxed") );
			return false;
		}
		if (hero.HP <= prickDamage()){
			GLog.w( Messages.get(this, "too_weak") );
			return false;
		}
		return true;
	}

	@Override
	protected boolean use( Hero hero, Integer cell ) {
		int dmg = prickDamage();
		hero.damage(dmg, this);
		hero.sprite.emitter().burst(BloodParticle.FACTORY, 10);
		Sample.INSTANCE.play(Assets.Sounds.CURSED);
		if (!hero.isAlive()){
			Dungeon.fail(this);
			GLog.n( Messages.get(this, "ondeath") );
			return false;
		}
		upgrade();
		GLog.p( Messages.get(this, "levelup") );
		hero.sprite.operate(hero.pos);
		hero.spendAndNext(3f);
		return true;
	}

	@Override
	protected void gainExp( int amount ) {
		//levels only through pricking
	}

	@Override
	protected void passiveTick( Char target ) {
		if (target.buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune.class) != null) return;
		if (cursed){
			partialHeal += 0.03f;
			if (partialHeal >= 1f && target.HP > 1){
				partialHeal = 0;
				target.HP--;
			}
		} else if (target.HP < target.HT){
			partialHeal += healPerTurn();
			if (partialHeal >= 1f){
				int heal = (int)partialHeal;
				partialHeal -= heal;
				target.HP = Math.min(target.HT, target.HP + heal);
				if (heal >= 2) target.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal),
						com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText.HEALING);
			}
		}
	}

	@Override
	public String desc() {
		String desc = Messages.get(this, "desc");
		if (isIdentified()) desc += "\n\n" + Messages.get(this, "stats",
				Math.round(healPerTurn()*100), prickDamage());
		if (cursed && cursedKnown) desc += "\n\n" + Messages.get(this, "desc_cursed");
		return desc;
	}
}
