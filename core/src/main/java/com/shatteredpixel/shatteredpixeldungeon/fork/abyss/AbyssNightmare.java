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

package com.shatteredpixel.shatteredpixeldungeon.fork.abyss;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.relics.Relic;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.RewardParcel;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.mobs.RegionBoss;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;
import java.util.ArrayList;

/** Guards the stairs of every fifth floor of the Abyss: slow, huge, heals in the dark and sheds phantoms. */
public class AbyssNightmare extends RegionBoss {

	private static final int MAX_PHANTOMS = 3;

	{
		spriteClass = Sprites.Nightmare.class;
		HP = HT = 520;
		defenseSkill = 30;
		acc = 60;
		dmgMin = 38; dmgMax = 58;
		armor = 18;
		EXP = 80;
		maxLvl = Hero.MAX_LEVEL;
		baseSpeed = 0.75f;
		flying = true;
		specialCooldown = 8f;
		properties.add(Property.UNDEAD);
		properties.add(Property.DEMONIC);
		properties.add(Property.LARGE);
	}

	@Override
	protected boolean act(){
		//light keeps its wounds open
		if (HP < HT && (Dungeon.hero == null || Dungeon.hero.buff(Light.class) == null)) HP = Math.min(HT, HP + Math.max(1, HT/150));
		return super.act();
	}

	@Override
	protected boolean special( Char enemy ){
		if (count(AbyssMobs.Phantom.class) >= MAX_PHANTOMS) return false;
		if (summon(AbyssMobs.Phantom.class, pos) == null) return false;
		if (sprite != null) sprite.showStatus(CharSprite.NEGATIVE, Messages.get(this, "sheds"));
		spend(TICK);
		return true;
	}

	@Override
	public void die( Object cause ){
		super.die(cause);
		GLog.p(Messages.get(this, "defeated"));
		int power = 2 + Abyss.floor()/10;
		Dungeon.level.drop(new Gold(400 + 20*Abyss.floor()), pos).sprite.drop();
		Dungeon.level.drop(new Relic().quantity(2), pos).sprite.drop();
		final ArrayList<Item> rewards = new ArrayList<>();
		rewards.add(prize(Generator.Category.WAND, power));
		rewards.add(prize(Generator.Category.RING, power));
		rewards.add(prize(Random.Int(2) == 0 ? Generator.Category.WEP_T5 : Generator.Category.ARMOR, power));
		final AbyssNightmare boss = this;
		final String name = Messages.titleCase(name()), text = Messages.get(RegionBoss.class, "reward");
		Game.runOnRenderThread(new Callback(){
			@Override
			public void call(){
				RewardParcel.offer(boss.sprite(), name, text, rewards);
			}
		});
	}

	private static Item prize( Generator.Category cat, int power ){
		Item i = Generator.random(cat);
		if (i == null) i = Generator.random(Generator.Category.WAND);
		i.cursed = false;
		i.level(power);
		i.identify();
		return i;
	}
}
