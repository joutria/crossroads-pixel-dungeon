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

package com.shatteredpixel.shatteredpixeldungeon.fork;

import com.shatteredpixel.shatteredpixeldungeon.fork.oaths.Oaths;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestMark;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WellWater;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.hero.DayNight;
import com.shatteredpixel.shatteredpixeldungeon.fork.hero.Lantern;
import com.shatteredpixel.shatteredpixeldungeon.fork.hero.Pressure;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.GoldPlatedStatue;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.relics.Relic;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.restored.Blinding;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.restored.Stunning;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.restored.WaterOfTransmutation;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.fork.farewell.Farewell;
import com.shatteredpixel.shatteredpixeldungeon.fork.tutorial.Tutorial;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.util.List;

/**
 * Entry points for the one-line hooks the fork places in SPD's own files.
 * Keeping the logic here means an SPD update only ever conflicts on a single line.
 */
public class ForkHooks {

	//Gold.doPickUp: returns the amount of gold actually gained
	public static int goldPickedUp( Hero hero, int quantity ){
		return com.shatteredpixel.shatteredpixeldungeon.fork.oaths.Oaths.goldMulti(quantity)
				+ GoldPlatedStatue.bonusFor(hero, quantity);
	}

	//Weapon.Enchantment.randomUncommon: adds the restored enchantments to the uncommon pool
	public static void addUncommonEnchants( List<Class<?>> enchants ){
		if (ForkSettings.on(ForkSettings.Feature.OLD_ENCHANTMENTS)){
			enchants.add(Stunning.class);
			enchants.add(Blinding.class);
		}
		if (ForkSettings.on(ForkSettings.Feature.RENEWED_ENCHANTS)){
			enchants.add(com.shatteredpixel.shatteredpixeldungeon.fork.items.weapons.Culling.class);
			enchants.add(com.shatteredpixel.shatteredpixeldungeon.fork.items.weapons.Initializing.class);
			enchants.add(com.shatteredpixel.shatteredpixeldungeon.fork.items.weapons.Binding.class);
		}
	}

	//Armor.Glyph.randomUncommon
	public static void addUncommonGlyphs( List<Class<?>> glyphs ){
		if (ForkSettings.on(ForkSettings.Feature.RENEWED_ENCHANTS)){
			glyphs.add(com.shatteredpixel.shatteredpixeldungeon.fork.items.weapons.Melding.class);
			glyphs.add(com.shatteredpixel.shatteredpixeldungeon.fork.items.weapons.Charging.class);
		}
	}

	//MagicWellRoom.paint: sometimes swaps the well for a Well of Transmutation
	public static Class<? extends WellWater> wellWater( Class<? extends WellWater> water, boolean forced ){
		if (!forced && ForkSettings.on(ForkSettings.Feature.TRANSMUTATION_WELL) && Random.Int(3) == 0){
			return WaterOfTransmutation.class;
		}
		return water;
	}

	//Dungeon.switchLevel (also runs when a saved game is loaded): makes sure the hero has the fork's trackers
	public static void levelSwitched( Hero hero ){
		if (Farewell.in()){
			Farewell.levelSwitched();
			return;
		}
		com.shatteredpixel.shatteredpixeldungeon.fork.report.RunLog.levelSwitched();
		if (Tutorial.in()){
			Tutorial.levelSwitched(hero);
			return;
		}
		if (hero.buff(Pressure.class) == null) Buff.affect(hero, Pressure.class);
		if (hero.buff(DayNight.class) == null) Buff.affect(hero, DayNight.class);
		if (hero.buff(com.shatteredpixel.shatteredpixeldungeon.fork.hero.Burden.class) == null) Buff.affect(hero, com.shatteredpixel.shatteredpixeldungeon.fork.hero.Burden.class);
		com.shatteredpixel.shatteredpixeldungeon.fork.items.bags.TokenPouch.check(hero);
		hero.viewDistance = DayNight.heroSight(hero);
		Oaths.levelSwitched();
		com.shatteredpixel.shatteredpixeldungeon.fork.allies.PetFlight.comeBack();
		com.shatteredpixel.shatteredpixeldungeon.fork.allies.AllyOrders.checkCells();
		com.shatteredpixel.shatteredpixeldungeon.fork.allies.Captive.checkFreed();
		com.shatteredpixel.shatteredpixeldungeon.fork.quests.StartGift.check(hero);
		com.shatteredpixel.shatteredpixeldungeon.fork.fate.Fame.check(hero);
		com.shatteredpixel.shatteredpixeldungeon.fork.items.Extras.levelSwitched(hero);
		com.shatteredpixel.shatteredpixeldungeon.fork.personal.Missions.levelSwitched(hero);
	}

	//GameScene.restoreWindows: the screen was remade (turned, resized). Windows made on the spot don't come back,
	//so what they were asking is offered again or given back
	public static void windowsRestored( com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene scene ){
		if (scene.choosing()) return;
		Oaths.levelSwitched();
		com.shatteredpixel.shatteredpixeldungeon.fork.living.BossLegacy.windowLost();
		com.shatteredpixel.shatteredpixeldungeon.fork.quests.PendingUse.giveBack();
		com.shatteredpixel.shatteredpixeldungeon.fork.personal.Missions.windowsRestored();
	}

	//Dungeon.saveAll, after the run and its floor are written
	public static void saved(){
		com.shatteredpixel.shatteredpixeldungeon.fork.fate.Heirloom.saved();
	}

	//GameScene, first visit to a floor: announce the fork's floor feelings
	public static void floorEntered(){
		if (Farewell.in()){
			Farewell.floorEntered();
			return;
		}
		if (Tutorial.in()){
			Tutorial.floorEntered();
			return;
		}
		com.shatteredpixel.shatteredpixeldungeon.fork.cutscene.StoryScene.floorEntered();
		ForkFeelings.announce();
		com.shatteredpixel.shatteredpixeldungeon.fork.items.Extras.floorEntered();
		com.shatteredpixel.shatteredpixeldungeon.fork.classes.ThirdSubs.slippedIn(Dungeon.hero, true);
		com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods.ModClasses.floorEntered(Dungeon.hero);
		com.shatteredpixel.shatteredpixeldungeon.fork.fate.Heirloom.announce();
		com.shatteredpixel.shatteredpixeldungeon.fork.living.Living.floorEntered();
		com.shatteredpixel.shatteredpixeldungeon.fork.personal.Keepsake.floorEntered();
	}

	//Hero.damage, after damage is applied
	public static void heroDamaged( Hero hero, int damage, Object src ){
		com.shatteredpixel.shatteredpixeldungeon.fork.report.RunLog.damaged(hero, src);
		Oaths.shieldHit(hero);
		if (damage <= 0) return;
		Oaths.heroDamaged(damage);
		Oaths.afterDamage(hero);
		com.shatteredpixel.shatteredpixeldungeon.fork.personal.Keepsake.damaged(hero);
		Pressure p = hero.buff(Pressure.class);
		if (p == null || src instanceof Pressure || src instanceof Hunger) return;
		float amount = src instanceof Char ? 1f : 0.5f;
		if (damage >= hero.HT * 0.15f) amount += 4f;
		//hit by something you couldn't see coming
		if (src instanceof Char && ((Char) src).sprite != null && !((Char) src).sprite.visible) amount += 5f;
		p.add(amount);
	}

	//Hero.attackSkill and Hero.defenseSkill: nervous heroes fight a little worse
	public static float heroCombatMulti( Hero hero ){
		Pressure p = hero.buff(Pressure.class);
		return p == null ? 1f : p.combatMulti();
	}

	//Hunger.satisfy: eating calms you down
	public static void ateFood( Char ch, float energy ){
		if (ch instanceof Hero && energy > 0) com.shatteredpixel.shatteredpixeldungeon.fork.classes.ForkClasses.ate((Hero) ch);
		if (ch instanceof Hero && energy > 0) com.shatteredpixel.shatteredpixeldungeon.fork.personal.Keepsake.ate();
		Pressure p = ch.buff(Pressure.class);
		if (p != null && energy > 0) p.add(-Math.min(20f, energy / 15f));
		if (ch instanceof Hero && energy > 0) Oaths.ate();
	}

	//Mob.die, before anything else
	public static void mobDied( Mob mob, Object cause ){
		com.shatteredpixel.shatteredpixeldungeon.fork.report.RunLog.mobDied(mob, cause);
		com.shatteredpixel.shatteredpixeldungeon.fork.allies.AllyProgress.mobDied(mob, cause);
		com.shatteredpixel.shatteredpixeldungeon.fork.classes.ForkClasses.mobDied(mob, cause);
		com.shatteredpixel.shatteredpixeldungeon.fork.classes.ThirdSubs.mobDied(mob, cause);
		com.shatteredpixel.shatteredpixeldungeon.fork.items.gear.Gear.mobDied(mob, cause);
		com.shatteredpixel.shatteredpixeldungeon.fork.fate.Fame.mobDied(mob);
		com.shatteredpixel.shatteredpixeldungeon.fork.route.RouteLog.mobDied(mob);
		com.shatteredpixel.shatteredpixeldungeon.fork.items.Extras.mobDied(mob, cause);
		com.shatteredpixel.shatteredpixeldungeon.fork.personal.Keepsake.mobDied(mob);
		Relic.onMobDeath(mob, cause);
		com.shatteredpixel.shatteredpixeldungeon.fork.mobs.SoulEater.soulReleased(mob);
		gemDrop(mob, cause);
		if (cause != com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm.class){
			com.shatteredpixel.shatteredpixeldungeon.fork.fate.Uniques.mobDied(mob);
		}
		QuestMark mark = mob.buff(QuestMark.class);
		if (mark != null) mark.onDeath();
		com.shatteredpixel.shatteredpixeldungeon.fork.zones.ZoneGates.KeyBearer bearer
				= mob.buff(com.shatteredpixel.shatteredpixeldungeon.fork.zones.ZoneGates.KeyBearer.class);
		if (bearer != null) bearer.onDeath(cause == com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm.class);
		Oaths.bossKilled(mob);
		Oaths.mobKilled(mob);
		com.shatteredpixel.shatteredpixeldungeon.fork.living.Living.mobDied(mob, cause);
		if (mob.alignment == Char.Alignment.ENEMY && Oaths.bestiaryBonus() > 0){
			com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary.countEncounter(mob.getClass());
		}
		if (mob.alignment == Char.Alignment.ENEMY && Dungeon.hero != null){
			Pressure p = Dungeon.hero.buff(Pressure.class);
			if (p != null && Dungeon.level.distance(mob.pos, Dungeon.hero.pos) <= 8) p.add(-2f);
		}
	}

	//Mob.destroy: also runs for enemies that leave without dying; both do nothing the second time
	public static void mobGone( Mob mob ){
		com.shatteredpixel.shatteredpixeldungeon.fork.allies.AllyProgress.gone(mob);
		QuestMark mark = mob.buff(QuestMark.class);
		if (mark != null) mark.onDeath();
		com.shatteredpixel.shatteredpixeldungeon.fork.zones.ZoneGates.KeyBearer bearer
				= mob.buff(com.shatteredpixel.shatteredpixeldungeon.fork.zones.ZoneGates.KeyBearer.class);
		if (bearer != null) bearer.onDeath(false);
	}

	//about 1 in 100 enemies drops a gem
	private static void gemDrop( Mob mob, Object cause ){
		if (!com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem.on() || mob.alignment != Char.Alignment.ENEMY) return;
		if (Dungeon.level == null || cause == com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm.class) return;
		if (Random.Float() < com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem.DROP_CHANCE
				|| (Char.hasProp(mob, Char.Property.MINIBOSS) && Random.Int(2) == 0)){
			boolean boss = Char.hasProp(mob, Char.Property.MINIBOSS) || Char.hasProp(mob, Char.Property.BOSS);
			Dungeon.level.drop(com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem.randomGem(
					com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem.randomGrade(boss)), mob.pos).sprite.drop();
		}
	}

	//Weapon.info and Armor.info: a line for a set gem
	public static String itemInfo( Item item ){
		return com.shatteredpixel.shatteredpixeldungeon.fork.items.weapons.ThrownMelee.info(item)
				+ com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem.info(item);
	}

	//Char.stealth: terrain, darkness and lanterns change how easily the hero is noticed
	public static float stealth( Char ch, float stealth ){
		if (ch instanceof Hero) stealth += com.shatteredpixel.shatteredpixeldungeon.fork.classes.ForkClasses.stealthBonus((Hero) ch);
		if (ch instanceof Hero) stealth += com.shatteredpixel.shatteredpixeldungeon.fork.personal.Keepsake.stealth();
		if (!(ch instanceof Hero) || Dungeon.level == null || ch.pos < 0) return stealth;
		stealth += com.shatteredpixel.shatteredpixeldungeon.fork.living.FloorWeather.stealth() + com.shatteredpixel.shatteredpixeldungeon.fork.living.LightSpots.stealth(ch);
		if (!ForkSettings.on(ForkSettings.Feature.STEALTH_LANTERN)) return stealth;
		int t = Dungeon.level.map[ch.pos];
		if (t == Terrain.HIGH_GRASS || t == Terrain.FURROWED_GRASS) stealth += 2;
		boolean lit = Lantern.lit(ch) || ch.buff(Light.class) != null || com.shatteredpixel.shatteredpixeldungeon.fork.living.LightSpots.lit(ch);
		if (Lantern.lit(ch)) stealth -= 3;
		else if (!lit && DayNight.isNight()) stealth += 1;
		stealth += Oaths.stealth(lit);
		return stealth;
	}

	//Hero.attackProc: the third blessing makes weapons holy
	public static int heroAttackProc( Hero hero, Char enemy, int damage ){
		damage = Relic.holyBonus(hero, enemy, damage);
		damage = com.shatteredpixel.shatteredpixeldungeon.fork.items.gear.Gear.attackProc(hero, enemy, damage);
		damage = com.shatteredpixel.shatteredpixeldungeon.fork.living.Masteries.attackProc(hero, enemy, damage);
		damage = Oaths.riposte(hero, damage);
		damage = com.shatteredpixel.shatteredpixeldungeon.fork.classes.ForkClasses.attackProc(hero, enemy, damage);
		damage = com.shatteredpixel.shatteredpixeldungeon.fork.classes.ThirdSubs.attackProc(hero, enemy, damage);
		damage = com.shatteredpixel.shatteredpixeldungeon.fork.fate.Uniques.attackProc(hero, enemy, damage);
		damage = com.shatteredpixel.shatteredpixeldungeon.fork.items.Extras.attackProc(hero, enemy, damage);
		damage = com.shatteredpixel.shatteredpixeldungeon.fork.personal.Keepsake.attackProc(hero, damage);
		return com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem.attackProc(hero, enemy, damage);
	}

	//Hero.damage, before anything is applied: perks that soften damage
	public static int heroIncomingDamage( Hero hero, int dmg, Object src ){
		com.shatteredpixel.shatteredpixeldungeon.fork.report.RunLog.beforeDamage(hero);
		Oaths.beforeHit(hero);
		dmg = Oaths.incomingDamage(hero, dmg, src);
		dmg = com.shatteredpixel.shatteredpixeldungeon.fork.items.gear.Gear.incomingDamage(hero, dmg, src);
		dmg = com.shatteredpixel.shatteredpixeldungeon.fork.living.Masteries.incomingDamage(hero, dmg, src);
		dmg = com.shatteredpixel.shatteredpixeldungeon.fork.classes.ForkClasses.incomingDamage(hero, dmg, src);
		dmg = com.shatteredpixel.shatteredpixeldungeon.fork.classes.ThirdSubs.incomingDamage(hero, dmg);
		dmg = com.shatteredpixel.shatteredpixeldungeon.fork.fate.Uniques.incomingDamage(hero, dmg, src);
		dmg = com.shatteredpixel.shatteredpixeldungeon.fork.items.Extras.incomingDamage(hero, dmg, src);
		dmg = com.shatteredpixel.shatteredpixeldungeon.fork.personal.Keepsake.incomingDamage(hero, dmg, src);
		return com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem.incomingDamage(hero, dmg, src);
	}

	//Hero.rest
	public static void heroRested( Hero hero ){
		Oaths.rested(hero);
		com.shatteredpixel.shatteredpixeldungeon.fork.classes.ForkClasses.rested(hero);
		com.shatteredpixel.shatteredpixeldungeon.fork.allies.AllyOrders.heroRested(hero);
	}

	//Potion.drink, Scroll.execute (read) and Wand.wandUsed: oaths that forbid them
	public static void potionDrunk( Item potion ){
		if (potion instanceof PotionOfHealing) Oaths.drankHealing();
		com.shatteredpixel.shatteredpixeldungeon.fork.personal.Keepsake.potionDrunk();
	}

	public static void scrollRead( Item scroll ){
		Oaths.readScroll();
		if (Dungeon.hero != null) com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods.ModClasses.scrollRead(Dungeon.hero);
		com.shatteredpixel.shatteredpixeldungeon.fork.classes.ThirdSubs.scrollRead(scroll);
		com.shatteredpixel.shatteredpixeldungeon.fork.personal.Keepsake.scrollRead();
	}

	public static void wandZapped( Item wand ){
		Oaths.zappedWand();
	}

	//Item.storeInBundle / restoreFromBundle: fork data that rides along with an item
	public static void storeItem( Item item, Bundle bundle ){
		Relic.store(item, bundle);
		com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem.store(item, bundle);
		com.shatteredpixel.shatteredpixeldungeon.fork.fate.Heirloom.store(item, bundle);
	}

	public static void restoreItem( Item item, Bundle bundle ){
		Relic.restore(item, bundle);
		com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem.restore(item, bundle);
		com.shatteredpixel.shatteredpixeldungeon.fork.fate.Heirloom.restore(item, bundle);
	}

	//MeleeWeapon/Armor actions and execute: take a gem out by hand
	public static void socketActions( Hero hero, Item item, java.util.ArrayList<String> actions ){
		if (com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem.canUnsocket(hero, item)){
			actions.add(com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem.AC_UNSOCKET);
		}
		if (com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem.canSocketInto(hero, item)){
			actions.add(com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem.AC_SOCKET_GEM);
		}
	}

	public static void socketExecute( Hero hero, Item item, String action ){
		if (action.equals(com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem.AC_SOCKET_GEM)
				&& com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem.canSocketInto(hero, item)){
			com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem.socketInto(hero, item);
		}
		if (action.equals(com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem.AC_UNSOCKET)
				&& com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem.canUnsocket(hero, item)){
			com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem.unsocketWindow(item);
		}
	}

	//ScrollOfTransmutation.changeItem (also the Water of Transmutation): gems follow the item
	public static void transmuted( Item from, Item to ){
		if (to != null && to != from) com.shatteredpixel.shatteredpixeldungeon.fork.fate.Sockets.transfer(from, to);
		if (from instanceof com.shatteredpixel.shatteredpixeldungeon.fork.items.staffs.SummonStaff && to instanceof com.shatteredpixel.shatteredpixeldungeon.fork.items.staffs.SummonStaff){
			((com.shatteredpixel.shatteredpixeldungeon.fork.items.staffs.SummonStaff) to).copySap((com.shatteredpixel.shatteredpixeldungeon.fork.items.staffs.SummonStaff) from);
		}
	}

	//a transmuted gem becomes another kind of the same grade
	public static Item transmuteGem( Item item ){
		com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem g = (com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem) item;
		com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem.Kind k;
		do {
			k = Random.element(com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem.Kind.values());
		} while (k == g.kind());
		return com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem.make(k, g.grade);
	}

	//WndBlacksmith reforge: the destroyed item's gems and opened socket move to the kept one
	public static void reforged( Item kept, Item destroyed ){
		int back = com.shatteredpixel.shatteredpixeldungeon.fork.fate.Sockets.transfer(destroyed, kept);
		if (com.shatteredpixel.shatteredpixeldungeon.fork.fate.Sockets.used(kept) > 0 && back == 0
				&& com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem.on()){
			GLog.i(Messages.get(com.shatteredpixel.shatteredpixeldungeon.fork.fate.Sockets.class, "reforged"));
		}
	}

	//Belongings.Backpack.capacity: slots past the free ones slow the hero down, see Burden
	public static int extraBackpackSlots(){
		return com.shatteredpixel.shatteredpixeldungeon.fork.hero.Burden.on() ? com.shatteredpixel.shatteredpixeldungeon.fork.hero.Burden.EXTRA_SLOTS : 0;
	}
}
