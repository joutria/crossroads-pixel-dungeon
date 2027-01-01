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

package com.shatteredpixel.shatteredpixeldungeon.fork.personal;

import com.shatteredpixel.shatteredpixeldungeon.fork.skills.PassiveSkill;
import com.shatteredpixel.shatteredpixeldungeon.fork.skills.Skills;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.route.RouteMap;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.Image;
import com.watabou.utils.Random;


/**
 * What each hero brought from home. It does nothing at first and gets a little stronger with every chapter of
 * their mission: level 1 and 2 after the first two, 3 for turning the dream down. The effects are small on purpose.
 */
public class Keepsake extends PassiveSkill {

	{
		image = ItemSpriteSheet.MASTERY;
	}

	public Keepsake(){
		if (Dungeon.hero != null) image = MissionTable.keepsakeImage(Dungeon.hero.heroClass);
	}

	@Override
	public int image() {
		return Dungeon.hero == null ? image : MissionTable.keepsakeImage(Dungeon.hero.heroClass);
	}

	public Image bigIcon(){
		return new ItemSprite(image());
	}

	public static Keepsake carried(){
		return Skills.get(Dungeon.hero, Keepsake.class);
	}

	public static int strength(){
		int s = Missions.state();
		return s == Missions.REFUSED ? 3 : Math.min(2, Math.max(0, s - 1));
	}

	//0 if this hero isn't of that class, doesn't carry it or hasn't got far enough
	private static int level( HeroClass cls ){
		if (Dungeon.hero == null || Dungeon.hero.heroClass != cls || !Missions.on() || strength() == 0) return 0;
		return carried() == null ? 0 : strength();
	}

	private static int part( Hero hero, int percent ){
		return Math.max(1, Math.round(hero.HT * percent / 100f));
	}

	//3, 5 and 8, or 4, 7 and 10...
	private static int by( int level, int one, int two, int three ){
		return level == 1 ? one : level == 2 ? two : three;
	}

	private static boolean oncePerFloor(){
		if (ForkQuests.noted("keepsake_floor") == RouteMap.here()) return false;
		ForkQuests.set("keepsake_floor", RouteMap.here());
		return true;
	}

	private static void shield( Hero hero, int amount ){
		Barrier b = Buff.affect(hero, Barrier.class);
		if (b.shielding() < amount) b.setShield(amount);
	}

	private static void heal( Hero hero, int amount ){
		amount = Math.min(amount, hero.HT - hero.HP);
		if (amount <= 0 || !hero.isAlive()) return;
		hero.HP += amount;
		if (hero.sprite != null) hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, "" + amount, com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText.HEALING);
	}

	//--- called from ForkHooks ---

	public static void damaged( Hero hero ){
		int l = level(HeroClass.WARRIOR);
		if (l > 0 && hero.isAlive() && hero.HP < hero.HT * 0.3f && oncePerFloor()) shield(hero, part(hero, by(l, 5, 8, 12)));
	}

	public static void scrollRead(){
		int l = level(HeroClass.MAGE);
		if (l > 0) Dungeon.hero.belongings.charge(by(l, 15, 30, 45) / 100f);
	}

	public static void potionDrunk(){
		int l = level(HeroClass.SORCERESS);
		if (l > 0) shield(Dungeon.hero, part(Dungeon.hero, by(l, 3, 5, 8)));
	}

	public static void ate(){
		int l = level(HeroClass.DOCTOR);
		if (l > 0) heal(Dungeon.hero, part(Dungeon.hero, by(l, 4, 7, 10)));
	}

	public static void mobDied( Mob mob ){
		if (mob.alignment != Char.Alignment.ENEMY || Dungeon.hero == null || !Dungeon.hero.isAlive()) return;
		Hero hero = Dungeon.hero;
		int l;
		if ((l = level(HeroClass.ROGUE)) > 0 && oncePerFloor()){
			Buff.affect(hero, Invisibility.class, by(l, 3, 4, 5));
		} else if ((l = level(HeroClass.CLERIC)) > 0){
			if (Char.hasProp(mob, Char.Property.UNDEAD) || Char.hasProp(mob, Char.Property.DEMONIC)) heal(hero, l);
		} else if ((l = level(HeroClass.NECROMANCER)) > 0){
			ForkQuests.set("keepsake_kills", ForkQuests.noted("keepsake_kills") + 1);
			if (ForkQuests.noted("keepsake_kills") >= by(l, 10, 8, 6)){
				ForkQuests.set("keepsake_kills", 0);
				shield(hero, part(hero, 6));
			}
		} else if ((l = level(HeroClass.RAT_KING)) > 0){
			if (Random.Int(100) < by(l, 10, 15, 20) && Dungeon.level != null && !Dungeon.level.pit[mob.pos]){
				com.shatteredpixel.shatteredpixeldungeon.items.Heap h = Dungeon.level.drop(new Gold(Random.IntRange(5, 10 + Dungeon.depth)), mob.pos);
				if (h.sprite != null) h.sprite.drop();
			}
		}
	}

	public static int incomingDamage( Hero hero, int dmg, Object src ){
		int percent = 0, l;
		if ((l = level(HeroClass.HUNTRESS)) > 0){
			int t = Dungeon.level.map[hero.pos];
			if (t == Terrain.GRASS || t == Terrain.HIGH_GRASS || t == Terrain.FURROWED_GRASS) percent = by(l, 4, 7, 10);
		} else if ((l = level(HeroClass.GNOLL)) > 0){
			if (hero.visibleEnemies() >= 2) percent = by(l, 4, 7, 10);
		} else if ((l = level(HeroClass.HIGH_PRIEST)) > 0 && src instanceof Char){
			Char c = (Char) src;
			if (Char.hasProp(c, Char.Property.BOSS) || Char.hasProp(c, Char.Property.MINIBOSS) || c.buff(ChampionEnemy.class) != null) percent = by(l, 4, 7, 10);
		}
		return percent == 0 ? dmg : Math.round(dmg * (1f - percent / 100f));
	}

	public static int attackProc( Hero hero, int damage ){
		int l = level(HeroClass.EXILE);
		if (l == 0) return damage;
		for (Char c : Actor.chars()){
			if (c != hero && c.alignment == Char.Alignment.ALLY && hero.fieldOfView != null && hero.fieldOfView[c.pos]) return damage;
		}
		return Math.round(damage * (1f + by(l, 4, 7, 10) / 100f));
	}

	public static float stealth(){
		return level(HeroClass.ELF) * 0.5f;
	}

	//Hours.act: the Time Shifter's hours come back faster
	public static float hourSpeed(){
		int l = level(HeroClass.TIME_SHIFTER);
		return l == 0 ? 1f : 1f + by(l, 10, 20, 30) / 100f;
	}

	//Belly.eat: the Devourer's remains fill more
	public static float remainsFill(){
		int l = level(HeroClass.DEVOURER);
		return l == 0 ? 0 : by(l, 10, 20, 30) / 100f;
	}

	//the first time on a floor
	public static void floorEntered(){
		Hero hero = Dungeon.hero;
		if (hero == null) return;
		int l;
		if ((l = level(HeroClass.DUELIST)) > 0) Buff.affect(hero, Haste.class, by(l, 4, 7, 10));
		if ((l = level(HeroClass.CONJURER)) > 0){
			for (Char c : Actor.chars()){
				if (c != hero && c.alignment == Char.Alignment.ALLY) c.HP = Math.min(c.HT, c.HP + Math.max(1, c.HT * by(l, 10, 20, 30) / 100));
			}
		}
	}

	//--- the item ---

	static String called(){
		return Messages.get(Keepsake.class, Missions.id(Dungeon.hero.heroClass) + "_name");
	}

	@Override
	public String name() {
		return Dungeon.hero == null ? super.name() : called();
	}

	@Override
	public String desc() {
		if (Dungeon.hero == null) return super.desc();
		HeroClass cls = Dungeon.hero.heroClass;
		String id = Missions.id(cls), text = Messages.get(this, id + "_desc") + "\n\n";
		int s = strength();
		if (s == 0) return text + Messages.get(this, "asleep");
		text += Messages.get(this, id + "_power", power(cls, s));
		return s < 3 ? text + "\n\n" + Messages.get(this, "grows") : text;
	}

	//the number each one's text shows
	private static String power( HeroClass cls, int l ){
		switch (cls){
			case WARRIOR:     return "" + by(l, 5, 8, 12);
			case MAGE:        return "" + by(l, 15, 30, 45);
			case ROGUE:       return "" + by(l, 3, 4, 5);
			case CLERIC:      return "" + l;
			case SORCERESS:   return "" + by(l, 3, 5, 8);
			case NECROMANCER: return "" + by(l, 10, 8, 6);
			case ELF:         return "" + (l * 0.5f);
			case CONJURER: case TIME_SHIFTER: case DEVOURER: return "" + by(l, 10, 20, 30);
			case RAT_KING:    return "" + by(l, 10, 15, 20);
			default:          return "" + by(l, 4, 7, 10);
		}
	}

	@Override
	public String state(){
		HeroClass cls = Dungeon.hero.heroClass;
		int l = strength();
		return l == 0 ? Messages.get(this, "brief_asleep") : Messages.get(this, Missions.id(cls) + "_power", power(cls, l));
	}
}
