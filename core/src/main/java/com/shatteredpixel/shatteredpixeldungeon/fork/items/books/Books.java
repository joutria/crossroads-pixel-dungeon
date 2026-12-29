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

package com.shatteredpixel.shatteredpixeldungeon.fork.items.books;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Degrade;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Daze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barkskin;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.BlobImmunity;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corruption;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Doom;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FireImbue;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FrostImbue;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Recharging;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.effects.SpellSprite;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BloodParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.EarthParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.LeafParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMirrorImage;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfCorrosion;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfCorruption;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfDisintegration;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFireblast;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLightning;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLivingEarth;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfMagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfPrismaticLight;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfRegrowth;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfTransfusion;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfWarding;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Shocking;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Earthroot;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

/** The thirteen spellbooks, one for each of SPD's wands, and where they come from. */
public class Books {

	public static final Class<?>[] ALL = {
			OfMagic.class, OfFire.class, OfFrost.class, OfThunder.class, OfDisintegration.class, OfLight.class, OfCorrosion.class,
			OfEarth.class, OfBlast.class, OfCorruption.class, OfWarding.class, OfRegrowth.class, OfTransfusion.class };

	//the wand each one is written from, in the same order
	private static final Class<?>[] WANDS = {
			WandOfMagicMissile.class, WandOfFireblast.class, WandOfFrost.class, WandOfLightning.class, WandOfDisintegration.class,
			WandOfPrismaticLight.class, WandOfCorrosion.class, WandOfLivingEarth.class, WandOfBlastWave.class,
			WandOfCorruption.class, WandOfWarding.class, WandOfRegrowth.class, WandOfTransfusion.class };

	public static SpellBook random(){
		return (SpellBook) Reflection.newInstance(Random.element(ALL));
	}

	//null if this wand has no book
	public static SpellBook from( Item wand ){
		for (int i = 0; i < WANDS.length; i++){
			if (WANDS[i] == wand.getClass()) return (SpellBook) Reflection.newInstance(ALL[i]);
		}
		return null;
	}

	private static boolean foe( Char ch ){
		return ch != null && ch.isAlive() && ch.alignment == Char.Alignment.ENEMY && Dungeon.level.heroFOV[ch.pos];
	}

	public static class OfMagic extends SpellBook {
		@Override
		protected void price( Hero hero ){
			Buff.prolong(hero, Weakness.class, 20f);
		}

		{ image = ForkItemSprites.FORK_BOOK_MAGIC; }
		@Override protected void read( Hero hero ){
			Buff.affect(hero, Recharging.class, duration());
			SpellSprite.show(hero, SpellSprite.CHARGE);
		}
	}

	public static class OfFire extends SpellBook {
		@Override
		protected void price( Hero hero ){
			SpellBook.bleed(hero, 8);
		}

		{ image = ForkItemSprites.FORK_BOOK_FIRE; }
		@Override protected void read( Hero hero ){
			Buff.affect(hero, FireImbue.class).set(duration());
		}
	}

	public static class OfFrost extends SpellBook {
		@Override
		protected void price( Hero hero ){
			Buff.prolong(hero, Cripple.class, 6f);
		}

		{ image = ForkItemSprites.FORK_BOOK_FROST; }
		@Override protected void read( Hero hero ){
			Buff.affect(hero, FrostImbue.class, duration());
		}
	}

	public static class OfThunder extends SpellBook {
		@Override
		protected void price( Hero hero ){
			Buff.prolong(hero, Vulnerable.class, 12f);
		}

		{ image = ForkItemSprites.FORK_BOOK_THUNDER; }
		@Override protected int duration(){
			return 3 + power() / 3;
		}
		@Override protected void read( Hero hero ){
			Buff.affect(hero, ThunderImbue.class, duration());
		}
	}

	public static class OfDisintegration extends SpellBook {
		@Override
		protected void price( Hero hero ){
			Buff.prolong(hero, Hex.class, 12f);
		}

		{ image = ForkItemSprites.FORK_BOOK_DISINTEGRATION; }
		@Override protected int duration(){
			return 10;
		}
		@Override protected Object[] numbers(){
			return new Object[]{ LongReach.tiles(), duration() };
		}
		@Override protected void read( Hero hero ){
			Buff.affect(hero, LongReach.class, duration());
		}
	}

	public static class OfLight extends SpellBook {
		@Override
		protected void price( Hero hero ){
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) if (m.alignment == Char.Alignment.ENEMY) m.beckon(hero.pos);
		}

		{ image = ForkItemSprites.FORK_BOOK_LIGHT; }
		private static int blind(){
			return 2 + power() / 6;
		}
		@Override protected Object[] numbers(){
			return new Object[]{ blind(), 50 };
		}
		@Override protected void read( Hero hero ){
			Buff.prolong(hero, Light.class, 50);
			GameScene.flash(0x80FFFFFF);
			Sample.INSTANCE.play(Assets.Sounds.BLAST);
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
				if (foe(m)) Buff.prolong(m, Blindness.class, blind());
			}
		}
	}

	public static class OfCorrosion extends SpellBook {
		@Override
		protected void price( Hero hero ){
			Buff.prolong(hero, Degrade.class, 20f);
		}

		{ image = ForkItemSprites.FORK_BOOK_CORROSION; }
		private static int strength(){
			return 2 + Dungeon.scalingDepth() / 5;
		}
		@Override protected Object[] numbers(){
			return new Object[]{ strength(), 10 };
		}
		@Override protected void read( Hero hero ){
			Buff.prolong(hero, BlobImmunity.class, 10);
			GameScene.add(((CorrosiveGas) Blob.seed(hero.pos, 150, CorrosiveGas.class)).setStrength(strength()));
			Sample.INSTANCE.play(Assets.Sounds.GAS);
		}
	}

	public static class OfEarth extends SpellBook {
		@Override
		protected void price( Hero hero ){
			Buff.prolong(hero, Cripple.class, 10f);
		}

		{ image = ForkItemSprites.FORK_BOOK_EARTH; }
		@Override protected Object[] numbers(){
			return new Object[]{ armor(), power() / 2 + 1 };
		}
		private static int armor(){
			return Dungeon.hero == null ? 0 : Dungeon.hero.HT / 2;
		}
		@Override protected void read( Hero hero ){
			Buff.affect(hero, Earthroot.Armor.class).level(armor());
			Buff.affect(hero, Barkskin.class).set(power() / 2 + 1, 1);
			CellEmitter.bottom(hero.pos).start(EarthParticle.FACTORY, 0.05f, 8);
			Sample.INSTANCE.play(Assets.Sounds.ROCKS);
		}
	}

	public static class OfBlast extends SpellBook {
		@Override
		protected void price( Hero hero ){
			Buff.prolong(hero, Daze.class, 8f);
		}

		{ image = ForkItemSprites.FORK_BOOK_BLAST; }
		private static int tiles(){
			return 2 + power() / 5;
		}
		@Override protected Object[] numbers(){
			return new Object[]{ tiles() };
		}
		@Override protected void read( Hero hero ){
			for (int n : PathFinder.NEIGHBOURS8){
				Char ch = Actor.findChar(hero.pos + n);
				if (ch == null || ch.alignment != Char.Alignment.ENEMY) continue;
				Ballistica path = new Ballistica(hero.pos, ch.pos, Ballistica.STOP_TARGET);
				path = new Ballistica(path.collisionPos, path.path.get(path.path.size() - 1), Ballistica.PROJECTILE);
				WandOfBlastWave.throwChar(ch, path, tiles(), false, true, hero);
			}
			WandOfBlastWave.BlastWave.blast(hero.pos);
			Sample.INSTANCE.play(Assets.Sounds.BLAST);
		}
	}

	public static class OfCorruption extends SpellBook {
		@Override
		protected void price( Hero hero ){
			SpellBook.bleed(hero, 12);
		}

		{ image = ForkItemSprites.FORK_BOOK_CORRUPTION; }
		//an enemy at this share of its health or less may turn
		private static float bonus(){
			return 0.1f + power() * 0.005f;
		}
		@Override protected Object[] numbers(){
			return new Object[]{ Math.round(bonus() * 100) };
		}
		@Override protected void read( Hero hero ){
			for (int n : PathFinder.NEIGHBOURS8){
				int cell = hero.pos + n;
				Char ch = Actor.findChar(cell);
				CellEmitter.get(cell).burst(ShadowParticle.UP, 5);
				if (!(ch instanceof Mob) || !foe(ch)) continue;
				if (Random.Float() >= 1f - ch.HP / (float) ch.HT + bonus()) continue;
				if (ch.isImmune(Corruption.class)){
					Buff.affect(ch, Doom.class);
				} else {
					Corruption.corruptionHeal(ch);
					AllyBuff.affectAndLoot((Mob) ch, hero, Corruption.class);
				}
			}
			Sample.INSTANCE.play(Assets.Sounds.CURSED);
		}
	}

	public static class OfWarding extends SpellBook {
		@Override
		protected void price( Hero hero ){
			Buff.prolong(hero, Vulnerable.class, 12f);
		}

		{ image = ForkItemSprites.FORK_BOOK_WARDING; }
		private static int images(){
			return 1 + power() / 10;
		}
		@Override protected Object[] numbers(){
			return new Object[]{ images() };
		}
		@Override protected void read( Hero hero ){
			ScrollOfMirrorImage.spawnImages(hero, images());
		}
	}

	public static class OfRegrowth extends SpellBook {
		@Override
		protected void price( Hero hero ){
			Buff.prolong(hero, Weakness.class, 20f);
		}

		{ image = ForkItemSprites.FORK_BOOK_REGROWTH; }
		private static int plants(){
			return 1 + power() / 10;
		}
		@Override protected Object[] numbers(){
			return new Object[]{ plants() };
		}
		@Override protected void read( Hero hero ){
			ArrayList<Integer> soil = new ArrayList<>();
			PathFinder.buildDistanceMap(hero.pos, BArray.or(Dungeon.level.passable, Dungeon.level.avoid, null), 3);
			for (int i = 0; i < PathFinder.distance.length; i++){
				if (PathFinder.distance[i] == Integer.MAX_VALUE || i == hero.pos) continue;
				int t = Dungeon.level.map[i];
				if (t != Terrain.EMPTY && t != Terrain.EMBERS && t != Terrain.EMPTY_DECO && t != Terrain.GRASS
						&& t != Terrain.HIGH_GRASS && t != Terrain.FURROWED_GRASS) continue;
				if (Dungeon.level.plants.get(i) == null && Actor.findChar(i) == null) soil.add(i);
				if (t != Terrain.HIGH_GRASS && Random.Int(2) == 0){
					Level.set(i, Terrain.HIGH_GRASS);
					GameScene.updateMap(i);
				}
				CellEmitter.get(i).burst(LeafParticle.GENERAL, 3);
			}
			Random.shuffle(soil);
			for (int i = 0; i < plants() && i < soil.size(); i++){
				Dungeon.level.plant((Plant.Seed) Generator.randomUsingDefaults(Generator.Category.SEED), soil.get(i));
			}
			Dungeon.observe();
			Sample.INSTANCE.play(Assets.Sounds.PLANT);
		}
	}

	public static class OfTransfusion extends SpellBook {
		@Override
		protected void price( Hero hero ){
			Buff.affect(hero, Hunger.class).affectHunger(-60);
		}

		{ image = ForkItemSprites.FORK_BOOK_TRANSFUSION; }
		private static int radius(){
			return 3 + power() / 8;
		}
		private static int damage(){
			return 5 + Dungeon.scalingDepth() / 2;
		}
		@Override protected Object[] numbers(){
			return new Object[]{ radius(), damage(), 40 };
		}
		@Override protected void read( Hero hero ){
			int drained = 0;
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
				if (!foe(m) || Dungeon.level.distance(m.pos, hero.pos) > radius()) continue;
				boolean blood = !Char.hasProp(m, Char.Property.INORGANIC) && !Char.hasProp(m, Char.Property.UNDEAD);
				int before = m.HP;
				m.damage(damage(), this);
				if (m.sprite != null) m.sprite.emitter().burst(BloodParticle.BURST, 8);
				if (blood) drained += before - Math.max(0, m.HP);
			}
			int heal = Math.min(Math.round(drained * 0.4f), hero.HT - hero.HP);
			if (heal > 0){
				hero.HP += heal;
				hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal), FloatingText.HEALING);
			}
			Sample.INSTANCE.play(Assets.Sounds.HEALTH_CRITICAL);
		}
	}

	//------------------------------------------------------------------

	/** Hits jump to the enemies next to the target as lightning. */
	public static class ThunderImbue extends FlavourBuff {
		{
			type = buffType.POSITIVE;
			announced = true;
		}

		public static int damage(){
			return 2 + Dungeon.scalingDepth() / 3;
		}

		//ForkHooks.heroAttackProc
		public static void proc( Hero hero, Char enemy ){
			if (hero.buff(ThunderImbue.class) == null) return;
			ArrayList<Char> hit = new ArrayList<>();
			ArrayList<Lightning.Arc> arcs = new ArrayList<>();
			Shocking.arc(hero, enemy, 2, hit, arcs);
			hit.remove(enemy);
			for (Char ch : hit) ch.damage(damage(), new Electricity());
			if (!arcs.isEmpty() && hero.sprite != null && hero.sprite.parent != null){
				hero.sprite.parent.addToFront(new Lightning(arcs, null));
				Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
			}
		}

		@Override
		public int icon(){
			return BuffIndicator.IMBUE;
		}

		@Override
		public void tintIcon( Image icon ){
			icon.hardlight(1f, 1f, 0f);
		}

		@Override
		public String desc(){
			return Messages.get(this, "desc", damage(), dispTurns());
		}

		{
			immunities.add(Electricity.class);
		}
	}

	/** Melee weapons reach further. */
	public static class LongReach extends FlavourBuff {
		{
			type = buffType.POSITIVE;
			announced = true;
		}

		public static int tiles(){
			return 1 + SpellBook.power() / 6;
		}

		//Weapon.reachFactor
		public static int bonus( Char owner ){
			return owner instanceof Hero && owner.buff(LongReach.class) != null ? tiles() : 0;
		}

		@Override
		public int icon(){
			return BuffIndicator.WEAPON;
		}

		@Override
		public void tintIcon( Image icon ){
			icon.hardlight(0x8A3FE0);
		}

		@Override
		public String desc(){
			return Messages.get(this, "desc", tiles(), dispTurns());
		}
	}
}
