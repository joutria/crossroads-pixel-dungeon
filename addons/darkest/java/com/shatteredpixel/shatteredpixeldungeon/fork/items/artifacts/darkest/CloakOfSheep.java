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
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Sheep;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.BeastBait;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CloakOfShadows;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

/**
 * Darkest PD's Cloak of Sheep: blink to a visible tile nearby and leave a sheep behind
 * to block whoever was chasing you.
 */
public class CloakOfSheep extends DarkestArtifact {

	{
		image = ForkItemSprites.DARKEST_CLOAK_SHEEP;
		levelCap = 5;
		chargeCap = 3;
		charge = chargeCap;
	}

	public int range(){
		return 3 + level();
	}

	@Override
	protected float turnsPerCharge() {
		return 60f;
	}

	@Override
	protected boolean targeted() {
		return true;
	}

	@Override
	protected boolean use( Hero hero, Integer cell ) {
		if (!Dungeon.level.heroFOV[cell]
				|| Dungeon.level.distance(hero.pos, cell) > range()
				|| !Dungeon.level.passable[cell]
				|| Actor.findChar(cell) != null){
			GLog.w( Messages.get(this, "bad_target") );
			return false;
		}

		int from = hero.pos;
		if (!ScrollOfTeleportation.teleportToLocation(hero, cell)) return false;

		Sheep sheep = new Sheep();
		sheep.initialize(5 + 2*level());
		sheep.pos = from;
		GameScene.add(sheep);
		Dungeon.level.occupyCell(sheep);
		CellEmitter.get(from).burst(Speck.factory(Speck.WOOL), 4);
		Sample.INSTANCE.play(Assets.Sounds.PUFF);
		wolfInSheepsClothing(hero, from);
		hero.spendAndNext(1f);
		return true;
	}

	//------------------------------------------------------------------
	// a wolf in sheep's clothing: with the cloak of shadows worn too, used while invisible

	public static final float AMBUSH_BONUS = 0.5f;

	public static boolean withShadows( Hero hero ){
		return hero.belongings.artifact() instanceof CloakOfShadows && !hero.belongings.artifact().cursed
				|| hero.belongings.misc() instanceof CloakOfShadows && !hero.belongings.misc().cursed;
	}

	//the hunters go after the sheep left where the hero stood, and the hero's next blow from hiding hits harder.
	//Beasts are not fooled (animals never are): they come for the hero
	private static void wolfInSheepsClothing( Hero hero, int from ){
		if (hero.invisible <= 0 || !withShadows(hero)) return;
		boolean beasts = false;
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if (m.alignment != Char.Alignment.ENEMY || m.state != m.HUNTING
					|| Dungeon.level.distance(m.pos, from) > 8) continue;
			if (BeastBait.isBeast(m)){
				m.aggro(hero);
				m.beckon(hero.pos);
				beasts = true;
			} else {
				m.state = m.WANDERING;
				m.beckon(from);
			}
		}
		Buff.prolong(hero, Ambush.class, Ambush.DURATION);
		GLog.p( Messages.get(CloakOfSheep.class, "wolf") );
		if (beasts) GLog.w( Messages.get(CloakOfSheep.class, "beasts") );
	}

	//ForkHooks.heroAttackProc: the first blow from hiding after the swap
	public static int ambush( Hero hero, int damage ){
		Ambush a = hero.buff(Ambush.class);
		if (a == null) return damage;
		a.detach();
		if (hero.invisible <= 0) return damage;
		hero.sprite.showStatus(CharSprite.NEGATIVE, Messages.get(CloakOfSheep.class, "ambush"));
		return Math.round(damage * (1f + AMBUSH_BONUS));
	}

	public static class Ambush extends FlavourBuff {
		public static final float DURATION = 6f;
		{
			type = buffType.POSITIVE;
		}
	}

	@Override
	public String desc() {
		String desc = Messages.get(this, "desc");
		if (isIdentified()) desc += "\n\n" + Messages.get(this, "stats", range(), 5 + 2*level());
		return desc + "\n\n" + Messages.get(this, "wolf_desc", Math.round(AMBUSH_BONUS * 100));
	}
}
