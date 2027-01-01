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

package com.shatteredpixel.shatteredpixeldungeon.fork.classes;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkAssets;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.items.food.SmallRation;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.watabou.utils.PathFinder;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods.ModClasses;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.AntiMagic;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLevitation;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRage;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRecharging;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTerror;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Dagger;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.Random;

/**
 * Playable classes borrowed from other Pixel Dungeon versions:
 * Sorceress and Exile from Darkest Pixel Dungeon, Necromancer and Elf from Remixed Pixel Dungeon.
 * The art is theirs (both GPL-3.0); the rules are rewritten for SPD's talent system.
 * Core classes only call the small hooks below.
 */
public class ForkClasses {

	public static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.FORK_CLASSES);
	}

	//each group of classes has its own switch
	public static boolean on( HeroClass cls ){
		return ModClasses.is(cls) ? ModClasses.on() : on();
	}

	public static boolean isForkClass( HeroClass cls ){
		return ModClasses.is(cls) || cls == HeroClass.SORCERESS || cls == HeroClass.EXILE
				|| cls == HeroClass.NECROMANCER || cls == HeroClass.ELF;
	}

	public static void initHero( Hero hero ){
		switch (hero.heroClass){
			case SORCERESS: {
				(hero.belongings.weapon = new SorceressStaff()).identify();
				ExtractionFlask flask = new ExtractionFlask();
				(hero.belongings.artifact = flask).identify();
				flask.activate(hero);
				Salt salt = new Salt();
				salt.quantity(6).identify().collect();
				Dungeon.quickslot.setSlot(0, flask);
				Dungeon.quickslot.setSlot(1, salt);
				new PotionOfToxicGas().identify();
				new ScrollOfRecharging().identify();
				break;
			}
			case EXILE: {
				(hero.belongings.weapon = new ShortSpear()).identify();
				Gourd gourd = new Gourd();
				(hero.belongings.artifact = gourd).identify();
				gourd.activate(hero);
				FlyCutter cutters = new FlyCutter();
				cutters.quantity(3).identify().collect();
				Dungeon.quickslot.setSlot(0, gourd);
				Dungeon.quickslot.setSlot(1, cutters);
				new ScrollOfRage().identify();
				new PotionOfParalyticGas().identify();
				break;
			}
			case NECROMANCER: {
				(hero.belongings.weapon = new Dagger()).identify();
				Grimoire grimoire = new Grimoire();
				(hero.belongings.artifact = grimoire).identify();
				grimoire.activate(hero);
				Dungeon.quickslot.setSlot(0, grimoire);
				new ScrollOfTerror().identify();
				new PotionOfFrost().identify();
				break;
			}
			case ELF: {
				(hero.belongings.weapon = new ElvenDagger()).identify();
				ElvenBow bow = new ElvenBow();
				bow.identify().collect();
				Dungeon.quickslot.setSlot(0, bow);
				new PotionOfLevitation().identify();
				new ScrollOfTeleportation().identify();
				break;
			}
			default:
				if (!ModClasses.is(hero.heroClass)) return;
				ModClasses.initHero(hero);
		}
		Buff.affect(hero, ClassTrait.class);
	}

	public static int classIcon( HeroClass cls ){
		if (ModClasses.is(cls)) return ModClasses.classIcon(cls);
		switch (cls){
			case SORCERESS: default: return ForkItemSprites.FORK_FLASK;
			case EXILE:              return ForkItemSprites.FORK_GOURD;
			case NECROMANCER:        return ForkItemSprites.FORK_GRIMOIRE;
			case ELF:                return ForkItemSprites.FORK_ELVEN_BOW;
		}
	}

	//one icon per paragraph of the class description (4 paragraphs)
	public static Image[] infoIcons( HeroClass cls ){
		if (ModClasses.is(cls)) return ModClasses.infoIcons(cls);
		switch (cls){
			case SORCERESS: default:
				return new Image[]{ new ItemSprite(ForkItemSprites.FORK_FLASK),
						new ItemSprite(ForkItemSprites.FORK_SORCERESS_STAFF),
						new ItemSprite(ForkItemSprites.FORK_SALT),
						new ItemSprite(ItemSpriteSheet.SCROLL_ISAZ)};
			case EXILE:
				return new Image[]{ new ItemSprite(ForkItemSprites.FORK_GOURD),
						new ItemSprite(ForkItemSprites.FORK_SHORT_SPEAR),
						new ItemSprite(ForkItemSprites.FORK_FLY_CUTTER),
						new ItemSprite(ItemSpriteSheet.SCROLL_ISAZ)};
			case NECROMANCER:
				return new Image[]{ new ItemSprite(ForkItemSprites.FORK_GRIMOIRE),
						new ItemSprite(ItemSpriteSheet.DAGGER),
						Icons.TALENT.get(),
						new ItemSprite(ItemSpriteSheet.SCROLL_ISAZ)};
			case ELF:
				return new Image[]{ new ItemSprite(ForkItemSprites.FORK_ELVEN_BOW),
						Icons.GRASS.get(),
						new ItemSprite(ForkItemSprites.FORK_ELVEN_DAGGER),
						new ItemSprite(ItemSpriteSheet.SCROLL_ISAZ)};
		}
	}

	public static ClassArmor classArmor( HeroClass cls ){
		if (ModClasses.is(cls)) return ModClasses.classArmor(cls);
		switch (cls){
			case SORCERESS: default: return new SorceressArmor();
			case EXILE:              return new ExileArmor();
			case NECROMANCER:        return new NecromancerArmor();
			case ELF:                return new ElfArmor();
		}
	}

	//the vault mirror shows a stronger version of the class's starting item
	public static Item mirrorReward( HeroClass cls ){
		if (ModClasses.is(cls)) return ModClasses.mirrorReward(cls);
		switch (cls){
			case SORCERESS: default:
				ExtractionFlask flask = new ExtractionFlask();
				flask.upgrade(8);
				flask.identify(false);
				return flask;
			case EXILE:
				Gourd gourd = new Gourd();
				gourd.upgrade(8);
				gourd.identify(false);
				return gourd;
			case NECROMANCER:
				Grimoire grimoire = new Grimoire();
				grimoire.upgrade(8);
				grimoire.identify(false);
				return grimoire;
			case ELF:
				ElvenBow bow = new ElvenBow();
				bow.identify(false);
				bow.enchant();
				return bow;
		}
	}

	private static boolean onGrass( Hero hero ){
		if (Dungeon.level == null || hero.pos < 0) return false;
		int t = Dungeon.level.map[hero.pos];
		return t == Terrain.GRASS || t == Terrain.HIGH_GRASS || t == Terrain.FURROWED_GRASS;
	}

	private static boolean reachWeapon( Hero hero, KindOfWeapon wep ){
		return wep instanceof MeleeWeapon && wep.reachFactor(hero) > 1;
	}

	//Hero.attackSkill
	public static float accuracyMulti( Hero hero, Char target, KindOfWeapon wep ){
		float multi = ModClasses.accuracyMulti(hero);
		if (hero.buff(com.shatteredpixel.shatteredpixeldungeon.fork.classes.abilities.LastDrink.FirmStance.class) != null){
			multi *= 100f; //firm stance: never misses
		}
		if (wep instanceof SpiritBow.SpiritArrow){
			multi *= 1f + 0.1f*hero.pointsInTalent(Talent.ELF_KEEN_EYES);
			if (hero.subClass == HeroSubClass.SCOUT && hero.buff(ClassTrait.Stride.class) != null){
				multi *= 1.2f;
			}
		}
		if (wep instanceof MissileWeapon && !(wep instanceof SpiritBow.SpiritArrow)){
			multi *= 1f + 0.1f*hero.pointsInTalent(Talent.ELF_THROWER);
		}
		if (hero.buff(Gourd.Drunk.class) != null && hero.subClass != HeroSubClass.DRUNKARD
				&& !(wep instanceof MissileWeapon)){
			multi *= 0.8f;
		}
		return multi;
	}

	//Hero.defenseSkill
	public static float evasionMulti( Hero hero ){
		float multi = ModClasses.evasionMulti(hero);
		if (hero.hasTalent(Talent.ELF_FOREST_GRACE) && onGrass(hero)){
			multi *= 1f + 0.15f*hero.pointsInTalent(Talent.ELF_FOREST_GRACE);
		}
		if (hero.subClass == HeroSubClass.DRUNKARD && hero.buff(Gourd.Drunk.class) != null){
			multi *= 1.25f;
		}
		if (hero.hasTalent(Talent.SORC_MIASMA_WALKER) && inGas(hero.pos)){
			multi *= 1f + 0.2f*hero.pointsInTalent(Talent.SORC_MIASMA_WALKER);
		}
		if (hero.buff(Footwork.class) != null){
			multi *= 1f + 0.2f*hero.pointsInTalent(Talent.ELF_FOOTWORK);
		}
		return multi;
	}

	//Hero.speed
	public static float speedMulti( Hero hero ){
		if (hero.subClass == HeroSubClass.SCOUT && hero.hasTalent(Talent.SCOUT_TRAILBLAZER)
				&& hero.visibleEnemies() == 0){
			return 1f + 0.1f*hero.pointsInTalent(Talent.SCOUT_TRAILBLAZER);
		}
		return ThirdSubs.speedMulti(hero) * ModClasses.speedMulti(hero);
	}

	//Hero.attackProc (through ForkHooks)
	public static int attackProc( Hero hero, Char enemy, int damage ){
		if (!isForkClass(hero.heroClass) && hero.metamorphedTalents.isEmpty()) return damage;
		damage = ModClasses.attackProc(hero, enemy, damage);
		KindOfWeapon wep = hero.belongings.attackingWeapon();
		boolean melee = !(wep instanceof MissileWeapon);

		//armor abilities
		com.shatteredpixel.shatteredpixeldungeon.fork.classes.abilities.LastDrink.FirmStance stance = hero.buff(com.shatteredpixel.shatteredpixeldungeon.fork.classes.abilities.LastDrink.FirmStance.class);
		if (stance != null){
			damage = Math.round(damage * 1.5f);
			stance.use();
		}
		com.shatteredpixel.shatteredpixeldungeon.fork.classes.abilities.WindStep.Tailwind wind = hero.buff(com.shatteredpixel.shatteredpixeldungeon.fork.classes.abilities.WindStep.Tailwind.class);
		if (wind != null){
			damage = Math.round(damage * (1f + wind.power));
			wind.detach();
		}
		if (hero.hasTalent(Talent.HEX_LEECH) && enemy.buff(com.shatteredpixel.shatteredpixeldungeon.fork.classes.abilities.Malediction.Mark.class) != null
				&& hero.HP < hero.HT){
			int heal = Math.min(hero.pointsInTalent(Talent.HEX_LEECH), hero.HT - hero.HP);
			hero.HP += heal;
			hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal), FloatingText.HEALING);
		}

		//sorceress
		if (melee && hero.hasTalent(Talent.SORC_TOXIC_TOUCH)
				&& Random.Float() < 0.15f*hero.pointsInTalent(Talent.SORC_TOXIC_TOUCH)){
			Buff.affect(enemy, Poison.class).set(3 + hero.lvl/3);
		}
		VenomResidue residue = hero.buff(VenomResidue.class);
		if (melee && residue != null){
			Buff.affect(enemy, Poison.class).set(3 + hero.lvl/3);
			residue.use();
		}
		if (hero.hasTalent(Talent.SORC_ACRID_STRIKE) && enemy.buff(Poison.class) != null){
			damage = Math.round(damage * (1f + 0.1f*hero.pointsInTalent(Talent.SORC_ACRID_STRIKE)));
		}

		//exile and lancer
		if (reachWeapon(hero, wep)){
			if (hero.heroClass == HeroClass.EXILE) damage = Math.round(damage * 1.15f);
			if (hero.hasTalent(Talent.EXILE_POLEARM_GRIP)
					&& Random.Float() < 0.15f*hero.pointsInTalent(Talent.EXILE_POLEARM_GRIP)){
				Buff.prolong(enemy, Cripple.class, 2f);
			}
			if (hero.hasTalent(Talent.EXILE_LONG_REACH) && !Dungeon.level.adjacent(hero.pos, enemy.pos)){
				damage = Math.round(damage * (1f + 0.1f*hero.pointsInTalent(Talent.EXILE_LONG_REACH)));
			}
			if (hero.hasTalent(Talent.EXILE_SUNDER)
					&& Random.Float() < 0.1f*hero.pointsInTalent(Talent.EXILE_SUNDER)){
				Buff.prolong(enemy, Vulnerable.class, 3f);
			}
			if (hero.subClass == HeroSubClass.LANCER){
				pierce(hero, enemy, damage);
			}
			if (hero.hasTalent(Talent.EXILE_KEEP_BACK) && !Dungeon.level.adjacent(hero.pos, enemy.pos)
					&& !Char.hasProp(enemy, Char.Property.IMMOVABLE)
					&& Random.Float() < 0.2f*hero.pointsInTalent(Talent.EXILE_KEEP_BACK)){
				Ballistica push = new Ballistica(enemy.pos, 2*enemy.pos - hero.pos, Ballistica.MAGIC_BOLT);
				if (push.path.size() > 1) WandOfBlastWave.throwChar(enemy, push, 1, false, false, hero);
			}
		}
		if (melee && hero.subClass == HeroSubClass.DRUNKARD && hero.buff(Gourd.Drunk.class) != null
				&& Random.Float() < 0.1f*hero.pointsInTalent(Talent.DRUNK_STAGGER)){
			Buff.prolong(enemy, Vertigo.class, 2f);
		}
		if (melee && hero.buff(Gourd.Drunk.class) != null){
			float bonus = 0.2f;
			if (hero.subClass == HeroSubClass.DRUNKARD) bonus += 0.1f*hero.pointsInTalent(Talent.DRUNK_BRAWLER);
			damage = Math.round(damage * (1f + bonus));
		}

		//lich
		if (melee && hero.subClass == HeroSubClass.LICH && enemy.alignment == Char.Alignment.ENEMY
				&& !Char.hasProp(enemy, Char.Property.INORGANIC)){
			float drain = 0.15f + 0.1f*hero.pointsInTalent(Talent.LICH_LIFE_DRAIN);
			int heal = Math.min(Math.round(Math.min(damage, enemy.HP) * drain), hero.HT - hero.HP);
			if (heal > 0){
				hero.HP += heal;
				hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal), FloatingText.HEALING);
			}
		}
		if (melee && hero.hasTalent(Talent.LICH_COLD_TOUCH)
				&& Random.Float() < 0.15f*hero.pointsInTalent(Talent.LICH_COLD_TOUCH)){
			Buff.prolong(enemy, Chill.class, 3f);
		}

		//elf, scout and shaman
		if (wep instanceof SpiritBow.SpiritArrow){
			if (hero.hasTalent(Talent.ELF_FIRST_SHOT) && enemy.HP >= enemy.HT){
				damage = Math.round(damage * (1f + 0.15f*hero.pointsInTalent(Talent.ELF_FIRST_SHOT)));
			}
			if (hero.hasTalent(Talent.ELF_FOOTWORK)){
				Buff.prolong(hero, Footwork.class, 2f);
			}
			if (hero.hasTalent(Talent.ELF_THORN_ARROW) && onGrass(enemy.pos)
					&& Random.Float() < 0.25f*hero.pointsInTalent(Talent.ELF_THORN_ARROW)){
				Buff.prolong(enemy, Roots.class, 2f);
			}
			if (hero.subClass == HeroSubClass.SCOUT && hero.hasTalent(Talent.SCOUT_HIT_AND_RUN)
					&& Random.Float() < 0.15f*hero.pointsInTalent(Talent.SCOUT_HIT_AND_RUN)){
				Buff.prolong(hero, Haste.class, 2f);
			}
			if (hero.hasTalent(Talent.ELF_TRUE_SHOT) && Dungeon.level.distance(hero.pos, enemy.pos) >= 3){
				damage = Math.round(damage * (1f + 0.1f*hero.pointsInTalent(Talent.ELF_TRUE_SHOT)));
			}
			ClassTrait.Stride stride = hero.buff(ClassTrait.Stride.class);
			if (hero.subClass == HeroSubClass.SCOUT && stride != null){
				damage = Math.round(damage * (1.2f + 0.15f*hero.pointsInTalent(Talent.SCOUT_SWIFT)));
				stride.detach();
			}
			if (hero.subClass == HeroSubClass.SHAMAN
					&& Random.Float() < 0.2f + 0.15f*hero.pointsInTalent(Talent.SHAMAN_STORM)){
				int bolt = Random.NormalIntRange(2, 4 + hero.lvl/2);
				damage += bolt;
				if (enemy.sprite != null) enemy.sprite.centerEmitter().burst(SparkParticle.FACTORY, 6);
				chainBolt(hero, enemy, bolt);
				int mend = hero.pointsInTalent(Talent.SHAMAN_SPIRIT_MEND);
				if (mend > 0 && hero.HP < hero.HT){
					int heal = Math.min(mend, hero.HT - hero.HP);
					hero.HP += heal;
					hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal), FloatingText.HEALING);
				}
			}
		}
		return damage;
	}

	//lancer: the polearm goes through and hits whoever stands behind the target
	private static void pierce( Hero hero, Char enemy, int damage ){
		Ballistica path = new Ballistica(hero.pos, enemy.pos, Ballistica.PROJECTILE);
		int idx = path.path.indexOf(enemy.pos);
		if (idx < 0 || idx + 1 >= path.path.size()) return;
		int behind = path.path.get(idx + 1);
		Char other = Actor.findChar(behind);
		if (other == null || other == hero || other.alignment != Char.Alignment.ENEMY) return;
		float pct = 0.5f + 0.25f*hero.pointsInTalent(Talent.LANCER_PIERCE);
		int dmg = Math.max(1, Math.round(damage * pct) - other.drRoll());
		other.damage(dmg, hero);
		if (other.sprite != null) other.sprite.bloodBurstA(hero.sprite.center(), dmg);
		if (other.isAlive() && hero.hasTalent(Talent.LANCER_IMPALE)){
			Buff.prolong(other, Cripple.class, hero.pointsInTalent(Talent.LANCER_IMPALE));
		}
	}

	//shaman: the storm bolt jumps to one more enemy close to the target
	private static void chainBolt( Hero hero, Char enemy, int bolt ){
		int pts = hero.pointsInTalent(Talent.SHAMAN_CHAIN);
		if (pts == 0) return;
		for (Char ch : Actor.chars()){
			if (ch != enemy && ch.alignment == Char.Alignment.ENEMY && ch.isAlive()
					&& Dungeon.level.distance(ch.pos, enemy.pos) <= 2 && Dungeon.level.heroFOV[ch.pos]){
				int dmg = Math.max(1, Math.round(bolt * pts / 3f));
				ch.damage(dmg, hero);
				if (ch.sprite != null){
					ch.sprite.centerEmitter().burst(SparkParticle.FACTORY, 6);
					if (enemy.sprite != null) ch.sprite.parent.add(new com.shatteredpixel.shatteredpixeldungeon.effects.Lightning(enemy.sprite.center(), ch.sprite.center(), null));
				}
				return;
			}
		}
	}

	//Hero.damage before anything is applied (through ForkHooks)
	public static int incomingDamage( Hero hero, int dmg, Object src ){
		if (dmg <= 0 || (!isForkClass(hero.heroClass) && hero.metamorphedTalents.isEmpty())) return dmg;
		dmg = ModClasses.incomingDamage(hero, dmg, src);
		if (dmg <= 0) return dmg;
		if (hero.buff(com.shatteredpixel.shatteredpixeldungeon.fork.classes.abilities.LastDrink.StoneDrunk.class) != null){
			dmg = Math.round(dmg * 0.5f);
		}
		if (hero.heroClass == HeroClass.EXILE && src != null && AntiMagic.RESISTS.contains(src.getClass())){
			dmg = Math.round(dmg * (1.15f - 0.125f*hero.pointsInTalent(Talent.EXILE_MAGIC_SCORN)));
		}
		if (hero.hasTalent(Talent.EXILE_SURVIVOR) && hero.HP < hero.HT*0.3f){
			dmg = Math.round(dmg * (1f - 0.1f*hero.pointsInTalent(Talent.EXILE_SURVIVOR)));
		}
		if (src instanceof Char && ((Char) src).isAlive() && Dungeon.level.adjacent(hero.pos, ((Char) src).pos)
				&& ((Char) src).alignment == Char.Alignment.ENEMY){
			Char attacker = (Char) src;
			if (hero.hasTalent(Talent.SORC_NOXIOUS_AURA)
					&& Random.Float() < 0.1f*hero.pointsInTalent(Talent.SORC_NOXIOUS_AURA)){
				Buff.affect(attacker, Poison.class).set(3 + hero.lvl/3);
			}
			if (hero.hasTalent(Talent.NECRO_BONE_SPIKES)){
				attacker.damage(Random.IntRange(1, 2*hero.pointsInTalent(Talent.NECRO_BONE_SPIKES)), hero);
			}
		}
		if (hero.subClass == HeroSubClass.LICH && hero.hasTalent(Talent.LICH_GRAVE_WARD)
				&& hero.HP - dmg < hero.HT*0.3f && hero.buff(GraveWardCooldown.class) == null){
			int shield = 4*hero.pointsInTalent(Talent.LICH_GRAVE_WARD);
			Buff.affect(hero, Barrier.class).incShield(shield);
			hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(shield), FloatingText.SHIELDING);
			Buff.affect(hero, GraveWardCooldown.class, 50f);
		}
		if (src instanceof Char){
			if (hero.subClass == HeroSubClass.LANCER && reachWeapon(hero, hero.belongings.weapon())){
				dmg = Math.max(0, dmg - hero.pointsInTalent(Talent.LANCER_BRACE));
			}
			if (hero.hasTalent(Talent.NECRO_BONE_ARMOR) && Grimoire.minionCount() > 0){
				dmg = Math.max(0, dmg - hero.pointsInTalent(Talent.NECRO_BONE_ARMOR));
			}
		}
		return dmg;
	}

	//Mob.die (through ForkHooks): souls feed the grimoire
	public static void mobDied( Mob mob, Object cause ){
		Hero hero = Dungeon.hero;
		ModClasses.mobDied(mob, cause);
		if (hero != null && Dungeon.level != null){
			com.shatteredpixel.shatteredpixeldungeon.fork.classes.abilities.Malediction.Mark mark = mob.buff(com.shatteredpixel.shatteredpixeldungeon.fork.classes.abilities.Malediction.Mark.class);
			if (mark != null) mark.onDeath(hero);
		}
		if (hero == null || mob.alignment != Char.Alignment.ENEMY || mob instanceof BoneMinion) return;
		Grimoire grimoire = hero.belongings.getItem(Grimoire.class);
		if (grimoire != null && grimoire.isEquipped(hero)){
			grimoire.directCharge(0.1f * (1f + 0.5f*hero.pointsInTalent(Talent.NECRO_SOUL_HARVEST)));
		}
		if (hero.subClass == HeroSubClass.WITCH && hero.hasTalent(Talent.WITCH_CURSED_BLOOD)
				&& mob.buff(Poison.class) != null && Dungeon.level != null){
			GameScene.add(Blob.seed(mob.pos, 30*hero.pointsInTalent(Talent.WITCH_CURSED_BLOOD), ToxicGas.class));
		}
		boolean byHero = cause == hero || cause instanceof BoneMinion
				|| (cause instanceof Item && Dungeon.level.heroFOV[mob.pos]);
		if (!byHero || Dungeon.level == null) return;
		if (hero.hasTalent(Talent.NECRO_DEATH_SENSE) && hero.isAlive() && hero.HP < hero.HT){
			int heal = Math.min(hero.pointsInTalent(Talent.NECRO_DEATH_SENSE), hero.HT - hero.HP);
			hero.HP += heal;
			hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal), FloatingText.HEALING);
		}
		if (hero.hasTalent(Talent.EXILE_SCAVENGER)
				&& Random.Float() < 0.05f*hero.pointsInTalent(Talent.EXILE_SCAVENGER)){
			Dungeon.level.drop(new SmallRation(), mob.pos).sprite.drop();
		}
		if (hero.hasTalent(Talent.NECRO_CORPSE_BLIGHT)
				&& Random.Float() < 0.15f*hero.pointsInTalent(Talent.NECRO_CORPSE_BLIGHT)){
			for (int n : PathFinder.NEIGHBOURS8){
				Char ch = Actor.findChar(mob.pos + n);
				if (ch != null && ch.alignment == Char.Alignment.ENEMY && ch != mob){
					Buff.prolong(ch, Hex.class, 3f);
				}
			}
			if (mob.sprite != null && mob.sprite.visible){
				mob.sprite.emitter().burst(com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle.UP, 8);
			}
		}
	}

	//Hunger.satisfy (through ForkHooks)
	public static void ate( Hero hero ){
		ModClasses.ate(hero);
		if (hero.hasTalent(Talent.SORC_HERBAL_MEAL)){
			ExtractionFlask flask = hero.belongings.getItem(ExtractionFlask.class);
			if (flask != null) flask.directCharge(0.5f*hero.pointsInTalent(Talent.SORC_HERBAL_MEAL));
		}
		if (hero.hasTalent(Talent.SORC_TONIC_MEAL)){
			Buff.detach(hero, Poison.class);
			heal(hero, 1 + 2*hero.pointsInTalent(Talent.SORC_TONIC_MEAL));
		}
		if (hero.hasTalent(Talent.EXILE_SALTED_MEAL)){
			int shield = 1 + 2*hero.pointsInTalent(Talent.EXILE_SALTED_MEAL);
			Buff.affect(hero, Barrier.class).incShield(shield);
			hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(shield), FloatingText.SHIELDING);
		}
		if (hero.hasTalent(Talent.EXILE_CAMP_MEAL)){
			Gourd gourd = hero.belongings.getItem(Gourd.class);
			if (gourd != null) gourd.directCharge(0.5f*hero.pointsInTalent(Talent.EXILE_CAMP_MEAL));
		}
		if (hero.hasTalent(Talent.NECRO_GRAVE_MEAL)){
			for (Char ch : Actor.chars()){
				if (ch instanceof BoneMinion && ch.HP < ch.HT){
					int heal = Math.min(5*hero.pointsInTalent(Talent.NECRO_GRAVE_MEAL), ch.HT - ch.HP);
					ch.HP += heal;
					if (ch.sprite != null) ch.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal), FloatingText.HEALING);
				}
			}
		}
		if (hero.hasTalent(Talent.NECRO_MARROW_MEAL)){
			int shield = (1 + hero.pointsInTalent(Talent.NECRO_MARROW_MEAL)) * Math.max(1, Grimoire.minionCount());
			Buff.affect(hero, Barrier.class).incShield(shield);
			hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(shield), FloatingText.SHIELDING);
		}
		if (hero.hasTalent(Talent.ELF_LIGHT_MEAL)){
			Buff.prolong(hero, Haste.class, 1 + hero.pointsInTalent(Talent.ELF_LIGHT_MEAL));
		}
		if (hero.hasTalent(Talent.ELF_MOON_MEAL)){
			Buff.prolong(hero, Bless.class, 2 + 2*hero.pointsInTalent(Talent.ELF_MOON_MEAL));
		}
	}

	private static void heal( Hero hero, int amount ){
		amount = Math.min(amount, hero.HT - hero.HP);
		if (amount <= 0) return;
		hero.HP += amount;
		hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(amount), FloatingText.HEALING);
	}

	//Talent.onPotionUsed: drinking or throwing a potion coats the next melee hits in poison
	public static void potionUsed( Hero hero ){
		ModClasses.potionUsed(hero);
		if (hero.hasTalent(Talent.SORC_VENOM_RESIDUE)){
			Buff.affect(hero, VenomResidue.class).set(hero.pointsInTalent(Talent.SORC_VENOM_RESIDUE));
		}
	}

	//Hero.rest (through ForkHooks)
	public static void rested( Hero hero ){
		if (hero.hasTalent(Talent.EXILE_GRIT) && hero.HP < hero.HT
				&& Random.Float() < 0.15f*hero.pointsInTalent(Talent.EXILE_GRIT)){
			heal(hero, 1);
		}
	}

	//Char.stealth (through ForkHooks)
	public static float stealthBonus( Hero hero ){
		float bonus = hero.pointsInTalent(Talent.NECRO_GRAVE_SILENCE);
		bonus += ThirdSubs.stealthBonus(hero);
		bonus += ModClasses.stealthBonus(hero);
		if (onGrass(hero.pos)) bonus += hero.pointsInTalent(Talent.ELF_SYLVAN_VEIL);
		return bonus;
	}

	//HighGrass.trample: the sorceress finds more seeds
	public static float grassSeedMulti( Char ch ){
		if (ch instanceof Hero) return 1f + 0.5f*((Hero) ch).pointsInTalent(Talent.SORC_SEED_HARVEST);
		return 1f;
	}

	//ClassTrait.act, once per turn: the elf heals slowly while standing on grass
	public static void natureTouch( Hero hero ){
		ModClasses.everyTurn(hero);
		if (hero.hasTalent(Talent.ELF_NATURE_TOUCH) && hero.HP < hero.HT && onGrass(hero.pos)
				&& Random.Float() < 0.1f*hero.pointsInTalent(Talent.ELF_NATURE_TOUCH)){
			heal(hero, 1);
		}
	}

	private static boolean onGrass( int pos ){
		if (Dungeon.level == null || pos < 0) return false;
		int t = Dungeon.level.map[pos];
		return t == Terrain.GRASS || t == Terrain.HIGH_GRASS || t == Terrain.FURROWED_GRASS;
	}

	//any harmful or obscuring gas on the cell
	private static boolean inGas( int pos ){
		if (Dungeon.level == null || pos < 0) return false;
		for (Blob b : Dungeon.level.blobs.values()){
			if (b instanceof com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire
					|| b instanceof com.shatteredpixel.shatteredpixeldungeon.fork.zones.Current) continue;
			if (com.shatteredpixel.shatteredpixeldungeon.fork.elements.ForkBlobs.at(b, pos) > 0
					&& b.getClass().getSimpleName().endsWith("Gas")) return true;
			if (com.shatteredpixel.shatteredpixeldungeon.fork.elements.ForkBlobs.at(b, pos) > 0 && b instanceof com.shatteredpixel.shatteredpixeldungeon.actors.blobs.SmokeScreen) return true;
		}
		return false;
	}

	//sorceress: melee hits left coated in poison after using a potion
	public static class VenomResidue extends Buff {
		{ type = buffType.POSITIVE; }
		private int left;
		public void set( int hits ){ left = Math.max(left, hits); }
		public void use(){ if (--left <= 0) detach(); }
		@Override public int icon(){ return com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator.POISON; }
		@Override public void tintIcon( Image icon ){ icon.hardlight(0.4f, 1f, 0.4f); }
		@Override public String iconTextDisplay(){ return Integer.toString(left); }
		@Override public String desc(){ return com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(this, "desc", left); }
		@Override public void storeInBundle( com.watabou.utils.Bundle b ){ super.storeInBundle(b); b.put("left", left); }
		@Override public void restoreFromBundle( com.watabou.utils.Bundle b ){ super.restoreFromBundle(b); left = b.getInt("left"); }
	}

	//elf: short evasion boost after a bow hit
	public static class Footwork extends FlavourBuff {
		{ type = buffType.POSITIVE; }
	}

	//lich: grave ward can't trigger again for a while
	public static class GraveWardCooldown extends FlavourBuff {
		{ type = buffType.NEUTRAL; }
	}

	//Talent.onItemCollected
	public static void itemCollected( Hero hero, Item item ){
		ModClasses.itemCollected(hero, item);
		if (item instanceof Potion && !item.isIdentified() && hero.hasTalent(Talent.SORC_ALCHEMIST_EYE)
				&& Random.Float() < 0.33f*hero.pointsInTalent(Talent.SORC_ALCHEMIST_EYE)){
			((Potion) item).identify();
		}
	}

	//RemainsItem.get: what a fallen hero of a borrowed class leaves in its bones
	public static com.shatteredpixel.shatteredpixeldungeon.items.remains.RemainsItem remains( HeroClass cls ){
		if (ModClasses.is(cls)) return ModClasses.remains(cls);
		switch (cls){
			case SORCERESS: return new CrackedFlask();
			case EXILE:     return new CrackedGourd();
			case NECROMANCER: return new GrimoirePage();
			case ELF:       return new ElvenBowShard();
			default:        return new com.shatteredpixel.shatteredpixeldungeon.items.remains.SealShard();
		}
	}

	//ScrollOfMetamorphosis: borrowed classes only offer talents while the switch is on, and never
	//talents that only work with their own class item. All of the Time Shifter's need his hours or his aging weapons, and the
	//Devourer's need a belly
	public static boolean metamorphClass( HeroClass cls ){
		return cls != HeroClass.RAT_KING && cls != HeroClass.TIME_SHIFTER && cls != HeroClass.DEVOURER && (!isForkClass(cls) || on(cls));
	}

	public static boolean metamorphTalent( Hero hero, Talent talent ){
		switch (talent){
			case SORC_HERBAL_MEAL: case SORC_QUICK_BREW: case SORC_FUME_BURST:
				return hero.heroClass == HeroClass.SORCERESS;
			case EXILE_HARD_DRINKER: case EXILE_CAMP_MEAL: case EXILE_MAGIC_SCORN:
				return hero.heroClass == HeroClass.EXILE;
			case NECRO_SOUL_HARVEST: case NECRO_BONE_ARMOR: case NECRO_HARDY_MINIONS:
			case NECRO_GRAVE_MEAL: case NECRO_MARROW_MEAL: case NECRO_COMMANDER: case NECRO_DARK_PACT:
				return hero.heroClass == HeroClass.NECROMANCER;
			case ELF_KEEN_EYES: case ELF_FIRST_SHOT: case ELF_FOOTWORK: case ELF_THORN_ARROW:
				return hero.heroClass == HeroClass.ELF || hero.heroClass == HeroClass.HUNTRESS;
			default:
				return ModClasses.metamorphTalent(hero, talent);
		}
	}

	//SurfaceScene avatar art for the borrowed classes, from their own forks
	public static com.watabou.noosa.Image avatar( HeroClass cls ){
		com.watabou.noosa.Image img = new com.watabou.noosa.Image(com.shatteredpixel.shatteredpixeldungeon.fork.ForkAssets.Custom.FORK_AVATARS);
		img.frame(new com.watabou.noosa.TextureFilm(img.texture, 24, 32).get(cls.ordinal() - HeroClass.SORCERESS.ordinal()));
		return img;
	}
}
