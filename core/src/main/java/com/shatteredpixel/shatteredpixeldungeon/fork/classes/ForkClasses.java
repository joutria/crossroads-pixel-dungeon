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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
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

	public static boolean isForkClass( HeroClass cls ){
		return cls == HeroClass.SORCERESS || cls == HeroClass.EXILE
				|| cls == HeroClass.NECROMANCER || cls == HeroClass.ELF;
	}

	//talents taken from SPD's own classes show their "for other heroes" text
	public static boolean reusedTalent( Talent talent ){
		if (talent.ordinal() >= Talent.SORC_HERBAL_MEAL.ordinal()) return false;
		HeroClass cls;
		if (Dungeon.hero != null && Game.scene() instanceof GameScene){
			cls = Dungeon.hero.heroClass;
		} else {
			cls = GamesInProgress.selectedClass;
		}
		return cls != null && isForkClass(cls);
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
				return;
		}
		Buff.affect(hero, ClassTrait.class);
	}

	public static int classIcon( HeroClass cls ){
		switch (cls){
			case SORCERESS: default: return ItemSpriteSheet.FORK_FLASK;
			case EXILE:              return ItemSpriteSheet.FORK_GOURD;
			case NECROMANCER:        return ItemSpriteSheet.FORK_GRIMOIRE;
			case ELF:                return ItemSpriteSheet.FORK_ELVEN_BOW;
		}
	}

	//one icon per paragraph of the class description (4 paragraphs)
	public static Image[] infoIcons( HeroClass cls ){
		switch (cls){
			case SORCERESS: default:
				return new Image[]{ new ItemSprite(ItemSpriteSheet.FORK_FLASK),
						new ItemSprite(ItemSpriteSheet.FORK_SORCERESS_STAFF),
						new ItemSprite(ItemSpriteSheet.FORK_SALT),
						new ItemSprite(ItemSpriteSheet.SCROLL_ISAZ)};
			case EXILE:
				return new Image[]{ new ItemSprite(ItemSpriteSheet.FORK_GOURD),
						new ItemSprite(ItemSpriteSheet.FORK_SHORT_SPEAR),
						new ItemSprite(ItemSpriteSheet.FORK_FLY_CUTTER),
						new ItemSprite(ItemSpriteSheet.SCROLL_ISAZ)};
			case NECROMANCER:
				return new Image[]{ new ItemSprite(ItemSpriteSheet.FORK_GRIMOIRE),
						new ItemSprite(ItemSpriteSheet.DAGGER),
						Icons.TALENT.get(),
						new ItemSprite(ItemSpriteSheet.SCROLL_ISAZ)};
			case ELF:
				return new Image[]{ new ItemSprite(ItemSpriteSheet.FORK_ELVEN_BOW),
						Icons.GRASS.get(),
						new ItemSprite(ItemSpriteSheet.FORK_ELVEN_DAGGER),
						new ItemSprite(ItemSpriteSheet.SCROLL_ISAZ)};
		}
	}

	public static ClassArmor classArmor( HeroClass cls ){
		switch (cls){
			case SORCERESS: default: return new SorceressArmor();
			case EXILE:              return new ExileArmor();
			case NECROMANCER:        return new NecromancerArmor();
			case ELF:                return new ElfArmor();
		}
	}

	//the vault mirror shows a stronger version of the class's starting item
	public static Item mirrorReward( HeroClass cls ){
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
		float multi = 1f;
		if (hero.buff(com.shatteredpixel.shatteredpixeldungeon.fork.classes.abilities.LastDrink.FirmStance.class) != null){
			multi *= 100f; //firm stance: never misses
		}
		if (wep instanceof SpiritBow.SpiritArrow){
			multi *= 1f + 0.1f*hero.pointsInTalent(Talent.ELF_KEEN_EYES);
			if (hero.subClass == HeroSubClass.SCOUT && hero.buff(ClassTrait.Stride.class) != null){
				multi *= 1.2f;
			}
		}
		if (hero.buff(Gourd.Drunk.class) != null && hero.subClass != HeroSubClass.DRUNKARD
				&& !(wep instanceof MissileWeapon)){
			multi *= 0.8f;
		}
		return multi;
	}

	//Hero.defenseSkill
	public static float evasionMulti( Hero hero ){
		float multi = 1f;
		if (hero.hasTalent(Talent.ELF_FOREST_GRACE) && onGrass(hero)){
			multi *= 1f + 0.15f*hero.pointsInTalent(Talent.ELF_FOREST_GRACE);
		}
		if (hero.subClass == HeroSubClass.DRUNKARD && hero.buff(Gourd.Drunk.class) != null){
			multi *= 1.25f;
		}
		return multi;
	}

	//Hero.speed
	public static float speedMulti( Hero hero ){
		if (hero.subClass == HeroSubClass.SCOUT && hero.hasTalent(Talent.SCOUT_TRAILBLAZER)
				&& hero.visibleEnemies() == 0){
			return 1f + 0.1f*hero.pointsInTalent(Talent.SCOUT_TRAILBLAZER);
		}
		return 1f;
	}

	//Hero.attackProc (through ForkHooks)
	public static int attackProc( Hero hero, Char enemy, int damage ){
		if (!isForkClass(hero.heroClass) && hero.metamorphedTalents.isEmpty()) return damage;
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
			if (hero.subClass == HeroSubClass.LANCER){
				pierce(hero, enemy, damage);
			}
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
	}

	//Hero.damage before anything is applied (through ForkHooks)
	public static int incomingDamage( Hero hero, int dmg, Object src ){
		if (dmg <= 0 || !isForkClass(hero.heroClass)) return dmg;
		if (hero.buff(com.shatteredpixel.shatteredpixeldungeon.fork.classes.abilities.LastDrink.StoneDrunk.class) != null){
			dmg = Math.round(dmg * 0.5f);
		}
		if (hero.heroClass == HeroClass.EXILE && src != null && AntiMagic.RESISTS.contains(src.getClass())){
			dmg = Math.round(dmg * 1.15f);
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
		if (hero != null && Dungeon.level != null){
			com.shatteredpixel.shatteredpixeldungeon.fork.classes.abilities.Malediction.Mark mark = mob.buff(com.shatteredpixel.shatteredpixeldungeon.fork.classes.abilities.Malediction.Mark.class);
			if (mark != null) mark.onDeath(hero);
		}
		if (hero == null || mob.alignment != Char.Alignment.ENEMY || mob instanceof BoneMinion) return;
		Grimoire grimoire = hero.belongings.getItem(Grimoire.class);
		if (grimoire != null && grimoire.isEquipped(hero)){
			grimoire.directCharge(0.1f * (1f + 0.5f*hero.pointsInTalent(Talent.NECRO_SOUL_HARVEST)));
		}
	}

	//Hunger.satisfy (through ForkHooks)
	public static void ate( Hero hero ){
		if (hero.hasTalent(Talent.SORC_HERBAL_MEAL)){
			ExtractionFlask flask = hero.belongings.getItem(ExtractionFlask.class);
			if (flask != null) flask.directCharge(0.5f*hero.pointsInTalent(Talent.SORC_HERBAL_MEAL));
		}
	}

	//Talent.onItemCollected
	public static void itemCollected( Hero hero, Item item ){
		if (item instanceof Potion && !item.isIdentified() && hero.hasTalent(Talent.SORC_ALCHEMIST_EYE)
				&& Random.Float() < 0.33f*hero.pointsInTalent(Talent.SORC_ALCHEMIST_EYE)){
			((Potion) item).identify();
		}
	}

	//RemainsItem.get: what a fallen hero of a borrowed class leaves in its bones
	public static com.shatteredpixel.shatteredpixeldungeon.items.remains.RemainsItem remains( HeroClass cls ){
		switch (cls){
			case SORCERESS: return new CrackedFlask();
			case EXILE:     return new CrackedGourd();
			case NECROMANCER: return new GrimoirePage();
			case ELF:       return new ElvenBowShard();
			default:        return new com.shatteredpixel.shatteredpixeldungeon.items.remains.SealShard();
		}
	}

	//ScrollOfMetamorphosis: borrowed classes only offer talents while the switch is on, and never
	//talents that only work with their own class item
	public static boolean metamorphClass( HeroClass cls ){
		return !isForkClass(cls) || on();
	}

	public static boolean metamorphTalent( Hero hero, Talent talent ){
		switch (talent){
			case SORC_HERBAL_MEAL:
				return hero.heroClass == HeroClass.SORCERESS;
			case EXILE_HARD_DRINKER:
				return hero.heroClass == HeroClass.EXILE;
			case NECRO_SOUL_HARVEST: case NECRO_BONE_ARMOR: case NECRO_HARDY_MINIONS:
				return hero.heroClass == HeroClass.NECROMANCER;
			default:
				return true;
		}
	}

	//SurfaceScene avatar art for the borrowed classes, from their own forks
	public static com.watabou.noosa.Image avatar( HeroClass cls ){
		com.watabou.noosa.Image img = new com.watabou.noosa.Image(com.shatteredpixel.shatteredpixeldungeon.Assets.Custom.FORK_AVATARS);
		img.frame(new com.watabou.noosa.TextureFilm(img.texture, 24, 32).get(cls.ordinal() - HeroClass.SORCERESS.ordinal()));
		return img;
	}
}
