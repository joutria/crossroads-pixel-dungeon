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

package com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.devour.Belly;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.devour.Traits;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.time.Hours;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.time.MinuteHand;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.time.TimeSkills;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Gloves;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.WornShortsword;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.ClassArtifact;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.staffs.Staffs;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.staffs.Summon;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.staffs.SummonStaff;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.staffs.SummonedMinion;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.fork.skills.Skills;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CloakOfShadows;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HornOfPlenty;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfMindVision;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfPurity;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.items.remains.RemainsItem;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMirrorImage;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRage;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRemoveCurse;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTerror;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.Dart;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Random;
import java.util.ArrayList;

/**
 * Gnoll, Doctor and High Priest from Remixed PD, Conjurer from Summoning PD and Rat King from RKPD2.
 * Same idea as ForkClasses, which calls the hooks below. The rules are this fork's own.
 */
public class ModClasses {

	public static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.MOD_CLASSES);
	}

	public static boolean is( HeroClass cls ){
		return cls != null && cls.ordinal() >= HeroClass.GNOLL.ordinal();
	}

	private static boolean is( Hero hero, HeroClass cls ){
		return hero != null && hero.heroClass == cls;
	}

	//------------------------------------------------------------------
	// starting kit and art

	public static void initHero( Hero hero ){
		switch (hero.heroClass){
			case GNOLL: {
				(hero.belongings.weapon = new Tomahawk()).identify();
				hero.belongings.armor = null; //thick hide instead
				hero.STR++;
				WarHorn horn = new WarHorn();
				(hero.belongings.artifact = horn).identify();
				horn.activate(hero);
				Dart darts = new Dart();
				darts.quantity(8).identify().collect();
				Dungeon.quickslot.setSlot(0, horn);
				Dungeon.quickslot.setSlot(1, darts);
				new ScrollOfTerror().identify();
				new PotionOfStrength().identify();
				break;
			}
			case DOCTOR: {
				(hero.belongings.weapon = new BoneSaw()).identify();
				DoctorKit kit = new DoctorKit();
				(hero.belongings.artifact = kit).identify();
				kit.activate(hero);
				Dungeon.quickslot.setSlot(0, kit);
				new PotionOfHealing().identify();
				new PotionOfToxicGas().identify();
				new PotionOfParalyticGas().identify();
				break;
			}
			case HIGH_PRIEST: {
				(hero.belongings.weapon = new PilgrimStaff()).identify();
				Reliquary relic = new Reliquary();
				(hero.belongings.artifact = relic).identify();
				relic.activate(hero);
				Dungeon.quickslot.setSlot(0, relic);
				new ScrollOfRemoveCurse().identify();
				new PotionOfPurity().identify();
				break;
			}
			case CONJURER: {
				Staffs.Rat staff = new Staffs.Rat();
				(hero.belongings.weapon = staff).identify();
				ConjurerBook book = new ConjurerBook();
				(hero.belongings.artifact = book).identify();
				book.activate(hero);
				Dungeon.quickslot.setSlot(0, staff);
				Dungeon.quickslot.setSlot(1, book);
				new ScrollOfMirrorImage().identify();
				new PotionOfMindVision().identify();
				break;
			}
			case RAT_KING:
				RatKing.initHero(hero);
				break;
			case TIME_SHIFTER: {
				(hero.belongings.weapon = new MinuteHand()).identify();
				hero.belongings.weapon.activate(hero);
				WornShortsword sword = new WornShortsword();
				sword.identify().collect();
				TimeSkills.learn(hero);
				new PotionOfHaste().identify();
				new ScrollOfTeleportation().identify();
				break;
			}
			case DEVOURER: {
				(hero.belongings.weapon = new Gloves()).identify();
				Buff.affect(hero, Belly.class);
				Skills.learn(hero, new Belly.Look());
				hero.updateHT(true); //less than others: updateHT ran before there was a class
				hero.HP = hero.HT;
				new PotionOfHealing().identify();
				new ScrollOfRage().identify();
				break;
			}
			default:
		}
	}

	public static int classIcon( HeroClass cls ){
		switch (cls){
			case GNOLL: default: return ForkItemSprites.FORK_WAR_HORN;
			case DOCTOR:         return ForkItemSprites.FORK_DOCTOR_KIT;
			case HIGH_PRIEST:    return ForkItemSprites.FORK_RELIQUARY;
			case CONJURER:       return ForkItemSprites.FORK_CONJURER_BOOK;
			case RAT_KING:       return ForkItemSprites.FORK_ROYAL_CROWN;
			case TIME_SHIFTER:   return ForkItemSprites.FORK_REWIND;
			case DEVOURER:       return ForkItemSprites.FORK_BELLY;
		}
	}

	private static int weaponIcon( HeroClass cls ){
		switch (cls){
			case GNOLL: default: return ForkItemSprites.FORK_TOMAHAWK;
			case DOCTOR:         return ForkItemSprites.FORK_BONE_SAW;
			case HIGH_PRIEST:    return ForkItemSprites.FORK_PILGRIM_STAFF;
			case CONJURER:       return ForkItemSprites.FORK_STAFF_RAT;
			case RAT_KING:       return ItemSpriteSheet.SEAL;
			case TIME_SHIFTER:   return ForkItemSprites.FORK_MINUTE_HAND;
			case DEVOURER:       return ForkItemSprites.FORK_REMAINS_FOOD;
		}
	}

	//one for each paragraph of the class description, or WndHeroInfo fails
	public static Image[] infoIcons( HeroClass cls ){
		if (cls == HeroClass.TIME_SHIFTER){
			return new Image[]{ new ItemSprite(classIcon(cls)), new ItemSprite(weaponIcon(cls)), Icons.TALENT.get(),
					new ItemSprite(ForkItemSprites.FORK_REMAINS_WATCH), new ItemSprite(ItemSpriteSheet.SCROLL_ISAZ) };
		}
		if (cls == HeroClass.DEVOURER){
			return new Image[]{ new ItemSprite(classIcon(cls)), new ItemSprite(weaponIcon(cls)), Icons.TALENT.get(),
					new ItemSprite(ForkItemSprites.FORK_BOSS_POWERS), new ItemSprite(ItemSpriteSheet.RATION), new ItemSprite(ItemSpriteSheet.SCROLL_ISAZ) };
		}
		return new Image[]{ new ItemSprite(classIcon(cls)), new ItemSprite(weaponIcon(cls)), Icons.TALENT.get(), new ItemSprite(ItemSpriteSheet.SCROLL_ISAZ) };
	}

	public static ClassArmor classArmor( HeroClass cls ){
		switch (cls){
			case GNOLL: default: return new ModArmors.GnollArmor();
			case DOCTOR:         return new ModArmors.DoctorArmor();
			case HIGH_PRIEST:    return new ModArmors.HighPriestArmor();
			case CONJURER:       return new ModArmors.ConjurerArmor();
			case RAT_KING:       return new ModArmors.RatKingArmor();
			case TIME_SHIFTER:   return new ModArmors.TimeShifterArmor();
			case DEVOURER:       return new ModArmors.DevourerArmor();
		}
	}

	public static RemainsItem remains( HeroClass cls ){
		switch (cls){
			case GNOLL: default: return new ModRemains.BrokenHorn();
			case DOCTOR:         return new ModRemains.EmptyVial();
			case HIGH_PRIEST:    return new ModRemains.DimRelic();
			case CONJURER:       return new ModRemains.TornPages();
			case RAT_KING:       return new ModRemains.ChippedCrown();
			case TIME_SHIFTER:   return new ModRemains.StoppedWatch();
			case DEVOURER:       return new ModRemains.GnawedBone();
		}
	}

	//the vault mirror shows a stronger version of the class's starting item
	public static Item mirrorReward( HeroClass cls ){
		ClassArtifact a;
		switch (cls){
			case GNOLL: default: a = new WarHorn(); break;
			case DOCTOR:         a = new DoctorKit(); break;
			case HIGH_PRIEST:    a = new Reliquary(); break;
			case CONJURER:       a = new ConjurerBook(); break;
			case RAT_KING:       return new CloakOfShadows().upgrade(8).identify(false);
			case TIME_SHIFTER:   return new MinuteHand().upgrade(8).identify(false);
			case DEVOURER:       return new HornOfPlenty().upgrade(8).identify(false);
		}
		a.upgrade(8);
		a.identify(false);
		return a;
	}

	//------------------------------------------------------------------
	// small tools shared by the items and abilities

	public static ArrayList<Char> enemiesNear( int cell, int range ){
		return near(cell, range, Char.Alignment.ENEMY);
	}

	public static ArrayList<Char> alliesNear( int cell, int range ){
		return near(cell, range, Char.Alignment.ALLY);
	}

	private static ArrayList<Char> near( int cell, int range, Char.Alignment side ){
		ArrayList<Char> out = new ArrayList<>();
		for (Mob m : Dungeon.level.mobs){
			if (m.alignment == side && m.isAlive() && Dungeon.level.heroFOV[m.pos]
					&& Dungeon.level.distance(cell, m.pos) <= range) out.add(m);
		}
		return out;
	}

	public static boolean big( Char ch ){
		return Char.hasProp(ch, Char.Property.BOSS) || Char.hasProp(ch, Char.Property.MINIBOSS);
	}

	public static boolean unholy( Char ch ){
		return Char.hasProp(ch, Char.Property.UNDEAD) || Char.hasProp(ch, Char.Property.DEMONIC);
	}

	public static void heal( Char ch, int amount ){
		amount = Math.min(amount, ch.HT - ch.HP);
		if (amount <= 0 || !ch.isAlive()) return;
		ch.HP += amount;
		if (ch.sprite != null) ch.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(amount), FloatingText.HEALING);
	}

	//doesn't pile up: only the biggest one counts
	public static void shield( Char ch, int amount ){
		if (amount <= 0) return;
		Buff.affect(ch, Barrier.class).setShield(amount);
		if (ch.sprite != null) ch.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(amount), FloatingText.SHIELDING);
	}

	public static void curse( Char ch, float turns ){
		switch (Random.Int(4)){
			case 0: Buff.prolong(ch, Hex.class, turns); break;
			case 1: Buff.prolong(ch, Weakness.class, turns); break;
			case 2: Buff.prolong(ch, Vulnerable.class, turns); break;
			case 3: Buff.prolong(ch, Cripple.class, turns); break;
		}
	}

	private static boolean cursed( Char ch ){
		return ch.buff(Hex.class) != null || ch.buff(Weakness.class) != null || ch.buff(Vulnerable.class) != null || ch.buff(Cripple.class) != null;
	}

	//allies that leave after some turns and need no staff; returns how many came
	public static int callAllies( Hero hero, Summon kind, int amount, int turns, int extraLvl ){
		int come = 0;
		for (int i = 0; i < amount; i++){
			int cell = QuestNPC.freeNeighbour(Dungeon.level, hero.pos);
			if (cell < 0) break;
			SummonedMinion.appear(kind, hero.lvl/5 + extraLvl, cell).guest(turns);
			come++;
		}
		return come;
	}

	private static float summonsAround( Hero hero ){
		return SummonStaff.used();
	}

	//------------------------------------------------------------------
	// hooks, called from ForkClasses

	public static int attackProc( Hero hero, Char enemy, int damage ){
		KindOfWeapon wep = hero.belongings.attackingWeapon();
		boolean ranged = wep instanceof MissileWeapon;
		boolean living = !Char.hasProp(enemy, Char.Property.INORGANIC) && !Char.hasProp(enemy, Char.Property.UNDEAD);
		float multi = 1f;

		//gnoll
		if (hero.buff(Fury.class) != null && !ranged) multi += 0.25f;
		if (enemy.HP < enemy.HT) multi += 0.05f*hero.pointsInTalent(Talent.GNOLL_PACK_HUNTER);
		if (ranged) multi += 0.1f*hero.pointsInTalent(Talent.GNOLL_THROWER);
		if (hero.hasTalent(Talent.GNOLL_SKULLCRACKER) && !ranged && Random.Float() < 0.1f*hero.pointsInTalent(Talent.GNOLL_SKULLCRACKER)){
			Buff.prolong(enemy, Cripple.class, 3f);
		}
		GnollAbilities.Rite rite = hero.buff(GnollAbilities.Rite.class);
		if (rite != null){
			multi += rite.power;
			heal(hero, Math.round(Math.min(damage, enemy.HP) * rite.thirst));
		}
		if (hero.subClass == HeroSubClass.WITCHDOCTOR){
			if (cursed(enemy)) multi += 0.08f*hero.pointsInTalent(Talent.WD_SPIRITS);
			if (Random.Float() < (ranged ? 0.3f : 0.15f) + 0.1f*hero.pointsInTalent(Talent.WD_CURSE)) curse(enemy, 5f);
		}

		//doctor
		if (living) multi += 0.05f*hero.pointsInTalent(Talent.DOC_DIAGNOSIS);
		boolean helpless = enemy.paralysed > 0 || (enemy instanceof Mob && ((Mob) enemy).state == ((Mob) enemy).SLEEPING);
		if (helpless) multi += 0.2f*hero.pointsInTalent(Talent.DOC_STEADY_HANDS);
		Bleeding wound = enemy.buff(Bleeding.class);
		if (hero.subClass == HeroSubClass.SURGEON){
			if (helpless || wound != null) multi += 0.35f + 0.1f*hero.pointsInTalent(Talent.SURG_PRECISION);
			if (!ranged && hero.hasTalent(Talent.SURG_ARTERY) && Random.Float() < 0.15f*hero.pointsInTalent(Talent.SURG_ARTERY)){
				Buff.affect(enemy, Bleeding.class).set(Math.max(2, damage * 0.6f));
			}
		}
		if (wound != null && hero.hasTalent(Talent.DOC_TRANSFUSION)){
			heal(hero, Math.round(Math.min(damage, enemy.HP) * 0.05f*hero.pointsInTalent(Talent.DOC_TRANSFUSION)));
		}

		//high priest
		boolean blessed = hero.buff(Bless.class) != null;
		if (unholy(enemy)){
			if (is(hero, HeroClass.HIGH_PRIEST)) multi += 0.15f;
			multi += 0.1f*hero.pointsInTalent(Talent.HP_ZEAL);
		}
		if (blessed) multi += 0.08f*hero.pointsInTalent(Talent.HP_HOLY_FIRE);
		if (hero.subClass == HeroSubClass.EXORCIST && hero.hasTalent(Talent.EXO_BRAND) && Random.Float() < 0.1f*hero.pointsInTalent(Talent.EXO_BRAND)){
			Buff.prolong(enemy, Vulnerable.class, 4f);
		}

		//conjurer
		if (hero.subClass == HeroSubClass.REAVER && !ranged){
			multi += Math.min(6, summonsAround(hero)) * (0.08f + 0.03f*hero.pointsInTalent(Talent.REAV_FRENZY));
			if (hero.hasTalent(Talent.REAV_BLOOD)){
				for (Char ch : alliesNear(hero.pos, 4)) heal(ch, Math.max(1, Math.round(damage * 0.1f*hero.pointsInTalent(Talent.REAV_BLOOD))));
			}
		}
		damage = Hours.attackProc(hero, enemy, Math.round(damage * multi));
		Belly belly = Belly.of(hero);
		return belly == null ? damage : Traits.attack(belly, hero, enemy, damage);
	}

	public static int incomingDamage( Hero hero, int dmg, Object src ){
		boolean fromChar = src instanceof Char;
		dmg = Hours.incomingDamage(hero, dmg, src);
		Belly belly = Belly.of(hero);
		if (belly != null) dmg = Traits.hurt(belly, hero, dmg, src);
		if (fromChar){
			//the gnoll's hide
			int hide = hideMax(hero);
			if (hide > 0) dmg = Math.max(0, dmg - Random.NormalIntRange(0, hide));
			Char foe = (Char) src;
			if (hero.subClass == HeroSubClass.GUARDIAN && hero.hasTalent(Talent.GUARD_RETALIATE) && foe.isAlive()
					&& Dungeon.level.adjacent(hero.pos, foe.pos)){
				foe.damage(Math.max(1, Math.round(hide * 0.25f*hero.pointsInTalent(Talent.GUARD_RETALIATE))), hero);
			}
			if (hero.subClass == HeroSubClass.PLAGUE_DOCTOR && foe.buff(Poison.class) != null){
				dmg = Math.round(dmg * (1f - 0.1f*hero.pointsInTalent(Talent.PLAGUE_WEAKEN)));
			}
			if (hero.subClass == HeroSubClass.ORACLE && Random.Float() < 0.05f*hero.pointsInTalent(Talent.ORA_FORESIGHT)){
				if (hero.sprite != null) hero.sprite.showStatus(CharSprite.NEUTRAL, hero.defenseVerb());
				return 0;
			}
		} else if (hero.hasTalent(Talent.DOC_VACCINE)){
			dmg = Math.round(dmg * (1f - 0.15f*hero.pointsInTalent(Talent.DOC_VACCINE)));
		}
		if (hero.buff(Bless.class) != null){
			dmg = Math.round(dmg * (1f - 0.08f*hero.pointsInTalent(Talent.HP_ASYLUM)));
		}
		if (hero.hasTalent(Talent.CONJ_LINK) && summonsAround(hero) > 0){
			dmg = Math.round(dmg * (1f - 0.08f*hero.pointsInTalent(Talent.CONJ_LINK)));
		}
		PriestAbilities.Haven haven = hero.buff(PriestAbilities.Haven.class);
		if (haven != null && haven.covers(hero)) dmg = Math.round(dmg * (1f - haven.guard));
		if (hero.hasTalent(Talent.HP_FAITH) && hero.HP - dmg < hero.HT/2 && hero.buff(FaithCooldown.class) == null){
			int s = hero.pointsInTalent(Talent.HP_FAITH) * (4 + hero.lvl/4);
			int stopped = Math.min(dmg, s);
			dmg -= stopped;
			shield(hero, s - stopped);
			Buff.affect(hero, FaithCooldown.class, 60f);
		}
		return dmg;
	}

	//Char.damage for the hero's allies (through Gear.allyIncoming)
	public static int allyIncoming( Char ally, int dmg ){
		Hero hero = Dungeon.hero;
		if (hero.subClass == HeroSubClass.GUARDIAN && hero.hasTalent(Talent.GUARD_BROTHERS)
				&& Dungeon.level != null && Dungeon.level.distance(hero.pos, ally.pos) <= 3){
			dmg = Math.round(dmg * (1f - 0.1f*hero.pointsInTalent(Talent.GUARD_BROTHERS)));
		}
		PriestAbilities.Haven haven = hero.buff(PriestAbilities.Haven.class);
		if (haven != null && haven.covers(ally)) dmg = Math.round(dmg * (1f - haven.guard));
		return dmg;
	}

	public static int hideMax( Hero hero ){
		int hide = 0;
		if (is(hero, HeroClass.GNOLL)) hide = 1 + hero.lvl/4;
		hide += hero.pointsInTalent(Talent.GNOLL_THICK_HIDE) * (1 + hero.lvl/10);
		if (hero.subClass == HeroSubClass.GUARDIAN) hide *= 2;
		return hide;
	}

	public static void mobDied( Mob mob, Object cause ){
		Hero hero = Dungeon.hero;
		if (hero == null || Dungeon.level == null || !hero.isAlive()) return;
		if (mob instanceof SummonedMinion){
			minionDied(hero, (SummonedMinion) mob);
			return;
		}
		if (mob.alignment != Char.Alignment.ENEMY) return;
		Hours.mobDied(hero, mob);
		Belly belly = Belly.of(hero);
		if (belly != null){
			Traits.killed(belly, hero, mob);
			Belly.mobDied(mob, cause);
		}

		if (hero.subClass == HeroSubClass.PLAGUE_DOCTOR && mob.buff(Poison.class) != null) charge(hero, 0.1f*hero.pointsInTalent(Talent.PLAGUE_HARVEST));
		if (cause instanceof SummonedMinion && hero.subClass == HeroSubClass.OCCULTIST && hero.hasTalent(Talent.OCC_SOULS)){
			shield(hero, hero.pointsInTalent(Talent.OCC_SOULS) * (2 + hero.lvl/5));
		}
		if (cause != hero && !(cause instanceof Reliquary)) return;

		if (hero.hasTalent(Talent.GNOLL_BLOODLUST)) heal(hero, hero.pointsInTalent(Talent.GNOLL_BLOODLUST) * (1 + hero.lvl/8));
		if (hero.hasTalent(Talent.GNOLL_LOOTER) && mob.EXP > 0 && hero.lvl <= mob.maxLvl + 2 && Random.Float() < 0.08f*hero.pointsInTalent(Talent.GNOLL_LOOTER)){
			Heap h = Dungeon.level.drop(new Gold().random(), mob.pos);
			if (h.sprite != null) h.sprite.drop();
		}
		if (hero.hasTalent(Talent.DOC_AUTOPSY) && !Char.hasProp(mob, Char.Property.INORGANIC)) charge(hero, 0.1f*hero.pointsInTalent(Talent.DOC_AUTOPSY));
		if (hero.subClass == HeroSubClass.EXORCIST) charge(hero, (unholy(mob) ? 0.2f : 0.1f)*hero.pointsInTalent(Talent.EXO_WRATH));
	}

	//occultist: summons go off like a bomb
	private static void minionDied( Hero hero, SummonedMinion m ){
		if (hero.subClass == HeroSubClass.OCCULTIST){
			int dmg = Math.round(m.HT * (0.4f + 0.1f*hero.pointsInTalent(Talent.OCC_BLAST)));
			for (Char ch : enemiesNear(m.pos, 1)){
				ch.damage(Math.max(1, Random.NormalIntRange(dmg/2, dmg)), hero);
				if (ch.isAlive()) curse(ch, 4f);
			}
			if (Dungeon.level.heroFOV[m.pos]) CellEmitter.get(m.pos).burst(ShadowParticle.UP, 10);
		}
		if (hero.hasTalent(Talent.CONJ_ECHO)){
			SummonStaff s = SummonStaff.carried(hero, m.kind());
			if (s != null) s.recharge(0.15f*hero.pointsInTalent(Talent.CONJ_ECHO));
		}
	}

	//SummonedMinion.attackProc
	public static int minionHit( Char enemy, int damage ){
		Hero hero = Dungeon.hero;
		if (hero == null) return damage;
		if (hero.hasTalent(Talent.CONJ_BOND)) damage = Math.round(damage * (1f + 0.05f*hero.pointsInTalent(Talent.CONJ_BOND)));
		if (hero.subClass == HeroSubClass.OCCULTIST && Random.Float() < 0.08f*hero.pointsInTalent(Talent.OCC_HEX)) curse(enemy, 4f);
		return damage;
	}

	//SummonedMinion.strength
	public static float minionHealth(){
		Hero hero = Dungeon.hero;
		return hero == null ? 1f : 1f + 0.08f*hero.pointsInTalent(Talent.CONJ_VIGOR);
	}

	//SummonStaff.summon, for each creature called
	public static void summoned( Hero hero, SummonedMinion m ){
		if (hero.hasTalent(Talent.CONJ_HASTE)) Buff.prolong(m, Haste.class, 3f*hero.pointsInTalent(Talent.CONJ_HASTE));
		if (hero.hasTalent(Talent.CONJ_SHIELD)) shield(hero, hero.pointsInTalent(Talent.CONJ_SHIELD) * (2 + hero.lvl/5));
	}

	//SummonStaff.capacity
	public static float extraRoom( Hero hero ){
		float n = 0.5f*hero.pointsInTalent(Talent.CONJ_LEGION);
		ConjurerBook book = hero.belongings.getItem(ConjurerBook.class);
		if (book != null && book.isEquipped(hero) && !book.cursed) n += book.level() >= 10 ? 2 : 1;
		return n;
	}

	//conjurers call from the backpack too
	public static boolean callsFromBag( Hero hero ){
		return is(hero, HeroClass.CONJURER);
	}

	public static float staffRecharge( Hero hero ){
		return 1f + 0.1f*hero.pointsInTalent(Talent.CONJ_RECHARGE);
	}

	private static void charge( Hero hero, float amount ){
		if (amount > 0 && hero.belongings.artifact() instanceof ClassArtifact) ((ClassArtifact) hero.belongings.artifact()).directCharge(amount);
	}

	public static void ate( Hero hero ){
		Hours.ate(hero);
		if (hero.hasTalent(Talent.GNOLL_RAW_MEAL)) Buff.prolong(hero, Fury.class, 2f + 3f*hero.pointsInTalent(Talent.GNOLL_RAW_MEAL));
		if (hero.hasTalent(Talent.DOC_BROTH)){
			PotionOfHealing.cure(hero);
			heal(hero, hero.pointsInTalent(Talent.DOC_BROTH) * (2 + hero.lvl/6));
		}
		if (hero.hasTalent(Talent.HP_FAST_MEAL)) Buff.prolong(hero, Bless.class, 4f + 4f*hero.pointsInTalent(Talent.HP_FAST_MEAL));
		if (hero.hasTalent(Talent.CONJ_MEAL)){
			for (Mob m : Dungeon.level.mobs){
				if (m.alignment == Char.Alignment.ALLY) heal(m, Math.round(m.HT * 0.2f*hero.pointsInTalent(Talent.CONJ_MEAL)));
			}
		}
		charge(hero, 0.5f*(hero.pointsInTalent(Talent.GNOLL_FEAST) + hero.pointsInTalent(Talent.DOC_TONIC)
				+ hero.pointsInTalent(Talent.HP_COMMUNION) + hero.pointsInTalent(Talent.CONJ_STUDY_MEAL)));
	}

	public static void potionUsed( Hero hero ){
		if (hero.hasTalent(Talent.DOC_DISTILL)) shield(hero, hero.pointsInTalent(Talent.DOC_DISTILL) * (3 + hero.lvl/4));
	}

	public static void scrollRead( Hero hero ){
		if (hero.hasTalent(Talent.HP_SCRIPTURE)) heal(hero, Math.round(hero.HT * 0.03f*hero.pointsInTalent(Talent.HP_SCRIPTURE)));
	}

	//GameScene, first visit to a floor
	public static void floorEntered( Hero hero ){
		Hours.floorEntered(hero);
		if (hero != null && hero.hasTalent(Talent.HP_PILGRIM)) heal(hero, Math.round(hero.HT * 0.08f*hero.pointsInTalent(Talent.HP_PILGRIM)));
	}

	public static void itemCollected( Hero hero, Item item ){
		if ((is(hero, HeroClass.HIGH_PRIEST) || hero.pointsInTalent(Talent.GNOLL_NOSE) == 2)
				&& (item instanceof EquipableItem || item instanceof Wand)) item.cursedKnown = true;
		else if (hero.pointsInTalent(Talent.GNOLL_NOSE) == 1 && (item instanceof Weapon || item instanceof Armor)) item.cursedKnown = true;

		if (item.cursed && hero.hasTalent(Talent.HP_DISCERN) && item instanceof EquipableItem
				&& Random.Float() < 0.33f*hero.pointsInTalent(Talent.HP_DISCERN)){
			ScrollOfRemoveCurse.uncurse(hero, item);
			GLog.p(Messages.get(ModClasses.class, "purified", item.name()));
		}
		if (hero.hasTalent(Talent.CONJ_SCHOLAR) && !item.isIdentified() && (item instanceof SummonStaff || item instanceof Wand)
				&& Random.Float() < 0.5f*hero.pointsInTalent(Talent.CONJ_SCHOLAR)) item.identify();
	}

	public static float accuracyMulti( Hero hero ){
		return hero.buff(Bless.class) != null ? 1f + 0.1f*hero.pointsInTalent(Talent.HP_GUIDANCE) : 1f;
	}

	public static float stealthBonus( Hero hero ){
		return Belly.is(hero) ? Traits.stealth(hero) : 0;
	}

	public static float evasionMulti( Hero hero ){
		if (Belly.is(hero)) return Traits.evasion(hero);
		return hero.subClass == HeroSubClass.REAVER && summonsAround(hero) > 0 ? 1f + 0.08f*hero.pointsInTalent(Talent.REAV_STEP) : 1f;
	}

	public static float speedMulti( Hero hero ){
		return hero.buff(Fury.class) != null ? 1f + 0.1f*hero.pointsInTalent(Talent.GNOLL_RUNNER) : 1f;
	}

	//ClassTrait.act, once per turn
	public static void everyTurn( Hero hero ){
		Hours.of(hero); //starts counting
		Belly.of(hero);
		if (hero.hasTalent(Talent.DOC_BANDAGE) && hero.HP < hero.HT/2 && hero.visibleEnemies() == 0
				&& Random.Int(4) < hero.pointsInTalent(Talent.DOC_BANDAGE)){
			heal(hero, 1 + hero.lvl/20);
		}
	}

	//ScrollOfMetamorphosis: talents that only make sense with their own class item stay out
	public static boolean metamorphTalent( Hero hero, Talent t ){
		switch (t){
			case GNOLL_FEAST:       return is(hero, HeroClass.GNOLL);
			case DOC_TONIC: case DOC_AUTOPSY: return is(hero, HeroClass.DOCTOR);
			case HP_COMMUNION:      return is(hero, HeroClass.HIGH_PRIEST);
			case CONJ_STUDY_MEAL:   return is(hero, HeroClass.CONJURER);
			default:                return true;
		}
	}

	//------------------------------------------------------------------

	public static class Fury extends FlavourBuff {
		{
			type = buffType.POSITIVE;
			announced = true;
		}
		@Override public int icon(){ return BuffIndicator.FURY; }
		@Override public float iconFadePercent(){ return Math.max(0, (13f - visualcooldown()) / 13f); }
	}

	public static class FaithCooldown extends FlavourBuff {
		{ type = buffType.NEUTRAL; }
	}
}
