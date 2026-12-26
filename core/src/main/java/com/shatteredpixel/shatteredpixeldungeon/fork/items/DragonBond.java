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

package com.shatteredpixel.shatteredpixeldungeon.fork.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.Stasis;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.allies.AllyProgress;
import com.shatteredpixel.shatteredpixeldungeon.fork.allies.Dragon;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.fork.skills.Skills;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.Arrays;

/** What ties the hero to a dragon, whether through a pendant or the five-headed ability: calling it, and what it learned. */
public class DragonBond {

	//turns before a fallen dragon can come back
	public static final int REST = 250;

	public final Dragon.Kind kind;
	int rest = 0;
	//what the dragon has learned
	int allyLvl = 1, allyXp = 0;
	private String[] learned = new String[0];
	private float health = 1f;

	DragonBond( Dragon.Kind kind ){
		this.kind = kind;
	}

	//the hero's tie to that kind of dragon, or null
	public static DragonBond of( Hero hero, Dragon.Kind kind ){
		if (kind == Dragon.Kind.FIVE){
			DragonPendant.Five five = Skills.get(hero, DragonPendant.Five.class);
			return five == null ? null : five.bond;
		}
		DragonPendant p = DragonPendant.carried(hero, kind);
		return p == null ? null : p.bond;
	}

	//the dragon on this floor, of any kind: there is only one at a time
	public static Dragon out(){
		if (Dungeon.level == null) return null;
		for (Mob m : Dungeon.level.mobs) if (m instanceof Dragon && m.isAlive()) return (Dragon) m;
		return null;
	}

	//kept in Stasis by the hero: neither here nor resting
	static boolean inStasis(){
		return Stasis.getStasisAlly() instanceof Dragon;
	}

	boolean isOut(){
		Dragon d = out();
		return d != null && d.kind() == kind;
	}

	//true if it has just finished resting
	boolean pass( int turns ){
		if (health < 1f) health = Math.min(1f, health + turns / 200f);
		if (rest <= 0) return false;
		rest = Math.max(0, rest - turns);
		return rest == 0;
	}

	/** Puts the dragon next to the hero, and any other away. It says why when it can't, unless quiet. Takes no time. */
	boolean appear( Hero hero, boolean quiet ){
		if (rest > 0){
			if (!quiet) GLog.w(Messages.get(DragonPendant.class, "resting", rest));
			return false;
		}
		if (inStasis()){
			if (!quiet) GLog.w(Messages.get(DragonPendant.class, "stasis"));
			return false;
		}
		int cell = QuestNPC.freeNeighbour(Dungeon.level, hero.pos);
		if (cell < 0){
			if (!quiet) GLog.w(Messages.get(DragonPendant.class, "no_room"));
			return false;
		}
		Dragon other = out();
		if (other != null){
			DragonBond b = of(hero, other.kind());
			if (b != null) b.putAway(hero, other);
			else other.leave();
		}
		Dragon d = Dragon.of(kind);
		d.HP = Math.max(1, Math.round(d.HT * health));
		d.pos = cell;
		GameScene.add(d, 1f);
		if (AllyProgress.on()){
			AllyProgress.AllyData data = AllyProgress.data(d);
			data.lvl = allyLvl;
			data.xp = allyXp;
			data.learned.clear();
			data.learned.addAll(Arrays.asList(learned));
		}
		Dungeon.level.occupyCell(d);
		if (d.sprite != null && d.sprite.parent != null) CellEmitter.get(cell).burst(Speck.factory(Speck.LIGHT), 8);
		Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
		Item.updateQuickslot();
		return true;
	}

	//the hero calls it: takes a turn and gives them away
	boolean call( Hero hero ){
		if (!appear(hero, false)) return false;
		if (hero.sprite != null) hero.sprite.operate(hero.pos);
		Invisibility.dispel(hero);
		hero.spendAndNext(1f);
		return true;
	}

	void recall( Hero hero ){
		putAway(hero, out());
		if (hero.sprite != null) hero.sprite.operate(hero.pos);
		hero.spendAndNext(1f);
		Item.updateQuickslot();
	}

	void putAway( Hero hero, Dragon d ){
		remember(d);
		health = Math.max(0.1f, d.HP / (float) d.HT);
		AllyProgress.AllyData data = d.buff(AllyProgress.AllyData.class);
		if (data != null) for (Item i : data.dropAll()) if (!i.collect()) Dungeon.level.drop(i, hero.pos);
		d.leave();
	}

	private void remember( Dragon d ){
		AllyProgress.AllyData data = d.buff(AllyProgress.AllyData.class);
		if (data == null) return;
		allyLvl = data.lvl;
		allyXp = data.xp;
		learned = data.learned.toArray(new String[0]);
	}

	//Dragon.die
	public void fallen( Dragon d ){
		remember(d);
		health = 1f;
		rest = REST;
		Item.updateQuickslot();
	}

	//what another dragon knew, if that is more
	void learnFrom( DragonBond b ){
		if (b.allyLvl < allyLvl || b.allyLvl == allyLvl && b.allyXp <= allyXp) return;
		allyLvl = b.allyLvl;
		allyXp = b.allyXp;
		learned = b.learned;
	}

	//the same names in the save as when all this was in the pendant
	void store( Bundle bundle ){
		bundle.put("rest", rest);
		bundle.put("ally_lvl", allyLvl);
		bundle.put("ally_xp", allyXp);
		bundle.put("learned", learned);
		bundle.put("health", health);
	}

	void restore( Bundle bundle ){
		rest = bundle.getInt("rest");
		allyLvl = Math.max(1, bundle.getInt("ally_lvl"));
		allyXp = bundle.getInt("ally_xp");
		learned = bundle.getStringArray("learned");
		health = bundle.getFloat("health");
	}
}
