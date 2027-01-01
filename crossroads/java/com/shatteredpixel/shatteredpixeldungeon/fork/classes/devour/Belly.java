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

package com.shatteredpixel.shatteredpixeldungeon.fork.classes.devour;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Web;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Regeneration;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.SpellSprite;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ElmoParticle;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods.ModClasses;
import com.shatteredpixel.shatteredpixeldungeon.fork.personal.Keepsake;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.fork.skills.Skill;
import com.shatteredpixel.shatteredpixeldungeon.fork.skills.Skills;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Everything the Devourer has eaten: how many of each species (health), how many of each family (traits, which take
 * several meals to wake up and more to master), which traits are at work and the powers taken from bosses.
 * What the traits do is in Traits, the remains on the floor are Remains.
 */
public class Belly extends Buff {

	//max health: a slow start, then it is all in the food
	public static final int BORN_WEAK = 5, LOST_PER_LEVEL = 1;
	public static final float NEW_SPECIES = 2f;
	public static final int BOSS_HEALTH = 5;

	public static final int SLOTS = 4, SLOTS_CHIMERA = 6, SLOTS_GLUTTON = 3;

	public static final float HUNGER_SPEED = 1.5f, PLAIN_FOOD = 0.5f;
	public static final int FILLS = 30, FILLS_BOSS = 150;
	public static final float EATING_TIME = 2f;

	{
		type = buffType.POSITIVE;
		announced = false;
		revivePersists = true;
	}

	private final LinkedHashMap<String, Integer> species = new LinkedHashMap<>();
	private final EnumMap<Trait, Integer> meals = new EnumMap<>(Trait.class);
	private final ArrayList<Trait> active = new ArrayList<>(); //oldest first
	private final HashSet<String> bosses = new HashSet<>();

	private float health = 0; //worked out from the species, not saved
	private int sinceMeal = 1000;
	private int healing = 0;  //turns towards what the ghoul's trait gives back
	int focus = 0;            //turns until the monk's trait dodges again
	int blows = 0;            //towards the eye's
	private boolean swallowing = false;
	public final Hearing hearing = new Hearing(); //the gnoll's, not saved

	public static boolean is( Char ch ){
		return ch instanceof Hero && ((Hero) ch).heroClass == HeroClass.DEVOURER;
	}

	//null for every other class
	public static Belly of( Char ch ){
		return is(ch) ? Buff.affect(ch, Belly.class) : null;
	}

	private Hero hero(){
		return (Hero) target;
	}

	// *** what is known ***

	public int speciesEaten(){
		return species.size();
	}

	public int meals( Trait t ){
		Integer n = meals.get(t);
		return n == null ? 0 : n;
	}

	//what has been learnt, at work or not
	public int learnt( Trait t ){
		return Trait.rank(meals(t));
	}

	//0 if it isn't one of those at work
	public int rank( Trait t ){
		return active.contains(t) ? learnt(t) : 0;
	}

	//its number now, 0 if it isn't at work
	public int value( Trait t ){
		return t.value(rank(t));
	}

	public List<Trait> active(){
		return Collections.unmodifiableList(active);
	}

	public int mastered(){
		int n = 0;
		for (Trait t : Trait.values()) if (learnt(t) == Trait.MEALS.length) n++;
		return n;
	}

	public int slots(){
		HeroSubClass sub = hero().subClass;
		return sub == HeroSubClass.CHIMERA ? SLOTS_CHIMERA : sub == HeroSubClass.GLUTTON ? SLOTS_GLUTTON : SLOTS;
	}

	public boolean blends( Trait.Blend b ){
		return hero().subClass == HeroSubClass.CHIMERA && rank(b.one) > 0 && rank(b.two) > 0;
	}

	public int blends(){
		int n = 0;
		for (Trait.Blend b : Trait.Blend.values()) if (blends(b)) n++;
		return n;
	}

	boolean justAte(){
		return sinceMeal <= 15;
	}

	//enemies that only came to help another are no food, and neither are machines of a room or allies
	static boolean edible( Mob mob ){
		if (ModClasses.big(mob)) return true;
		if (mob.EXP > 0) return true;
		Trait t = Trait.of(mob);
		return t == Trait.PIRANHA || t == Trait.MIMIC || (t == Trait.GOLEM && mob instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Statue);
	}

	static boolean bad( Mob mob ){
		Trait t = Trait.of(mob);
		return t == Trait.SPIDER || t == Trait.ROOT || t == Trait.GHOUL || Char.hasProp(mob, Char.Property.ACIDIC)
				|| mob instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.FetidRat;
	}

	// *** health ***

	public int healthGained(){
		return (int) health + hero().pointsInTalent(Talent.DEV_LEGACY) * 2 * mastered();
	}

	//Hero.updateHT, through ForkHooks.healthMulti: what the meals gave, as a part of the health it is worked out from
	public static float healthMulti( Hero hero ){
		if (!is(hero)) return 1f;
		float base = 20 + 5*(hero.lvl - 1) + hero.HTBoost;
		Belly b = hero.buff(Belly.class);
		float mine = base - BORN_WEAK - LOST_PER_LEVEL*(hero.lvl - 1) + (b == null ? 0 : b.healthGained());
		return Math.max(1f, mine) / base;
	}

	private void countHealth(){
		health = BOSS_HEALTH * bosses.size();
		for (int n : species.values()){
			health += NEW_SPECIES;
			for (int i = 2; i <= n; i++) health += 1f/i;
		}
	}

	// *** dying enemies leave remains ***

	//Mob.die, through ModClasses
	public static void mobDied( Mob mob, Object cause ){
		Hero hero = Dungeon.hero;
		Belly b = of(hero);
		if (b == null || cause == Chasm.class || !edible(mob)) return;
		if (b.swallowing || hero.buff(DevourAbilities.Frenzy.class) != null && Dungeon.level.distance(hero.pos, mob.pos) <= 2){
			b.swallowing = false;
			b.eat(new Remains().of(mob), true);
			return;
		}
		if (Dungeon.level.pit[mob.pos]) return;
		Heap h = Dungeon.level.drop(new Remains().of(mob).lasting(10 + 5*hero.pointsInTalent(Talent.DEV_NOSE)), mob.pos);
		if (h != null && h.sprite != null) h.sprite.drop();
	}

	void swallow( Mob mob ){
		swallowing = true;
		mob.HP = 0;
		mob.die(hero());
		swallowing = false; //some get up again instead of dying
	}

	// *** eating ***

	/** Walking onto the remains, or swallowing somebody whole. Returns the turns it takes. */
	float eat( Remains food, boolean whole ){
		Hero hero = hero();
		boolean fresh = !species.containsKey(food.species);
		int rankBefore = 0;
		Trait trait = food.trait;

		if (food.poison && !hero.isImmune(Poison.class)){
			int dose = 3 + Dungeon.depth/4;
			dose = dose * (2 - hero.pointsInTalent(Talent.DEV_IRON_GUT)) / 2;
			if (dose > 0){
				Buff.affect(hero, Poison.class).extend(dose);
				GLog.n(Messages.get(this, "bad_meal"));
			}
		}

		if (food.boss != null){
			bosses.add(food.species);
			BossPower.learn(hero, food.boss);
		} else {
			Integer n = species.get(food.species);
			species.put(food.species, n == null ? 1 : n + 1);
			rankBefore = learnt(trait);
			meals.put(trait, meals(trait) + food.worth);
		}
		int before = hero.HT;
		countHealth();
		hero.updateHT(true);

		float filling = food.boss != null ? FILLS_BOSS : FILLS;
		filling *= 1f + 0.25f*hero.pointsInTalent(Talent.DEV_LEFTOVERS) + Keepsake.remainsFill();
		if (Dungeon.isChallenged(Challenges.NO_FOOD)) filling /= 3f;
		Buff.affect(hero, Hunger.class).affectHunger(filling);

		//what eating gives
		float heal = value(Trait.RAT) / 100f;
		if (blends(Trait.Blend.BANQUET)) heal *= 2;
		if (fresh) heal += (hero.pointsInTalent(Talent.DEV_TASTER) == 0 ? 0 : 0.01f + 0.07f*hero.pointsInTalent(Talent.DEV_TASTER));
		if (whole) heal += 0.05f*hero.pointsInTalent(Talent.GLUT_ACID);
		ModClasses.heal(hero, Math.round(hero.HT * heal));
		if (hero.hasTalent(Talent.DEV_SNACK)) ModClasses.shield(hero, hero.pointsInTalent(Talent.DEV_SNACK) * (2 + hero.lvl/5));
		if (hero.hasTalent(Talent.CHIM_ADAPT)) Buff.prolong(hero, Adapted.class, 6f);
		if (hero.subClass == HeroSubClass.GLUTTON) Buff.affect(hero, Bulk.class).grow(whole ? 2 : 1);
		if (Random.Int(100) < value(Trait.MIMIC) * (blends(Trait.Blend.TREASURE) ? 2 : 1)){
			Item i = Generator.random();
			if (i != null){
				GLog.p(Messages.get(this, "found_inside", i.title()));
				//never on top of the remains: the hero is still picking those up
				if (!i.collect()){
					int cell = QuestNPC.freeNeighbour(Dungeon.level, hero.pos);
					Dungeon.level.drop(i, cell < 0 ? hero.pos : cell);
				}
			}
		}
		sinceMeal = 0;

		if (hero.HT > before && hero.sprite != null) hero.sprite.showStatus(CharSprite.POSITIVE, Messages.get(this, "max_health", hero.HT - before));
		if (fresh) GLog.p(Messages.get(this, "new_species", food.prey()));
		if (hero.sprite != null){
			if (!whole) hero.sprite.operate(hero.pos);
			SpellSprite.show(hero, SpellSprite.FOOD);
			CellEmitter.get(hero.pos).burst(Speck.factory(Speck.BONE), 3);
		}
		Sample.INSTANCE.play(Assets.Sounds.EAT);

		if (food.boss == null) digest(trait, rankBefore);
		BuffIndicator.refreshHero();
		if (whole) return 0;
		return Random.Int(2) < hero.pointsInTalent(Talent.DEV_GULP) ? 1f : EATING_TIME;
	}

	//a trait wakes up or grows, and finds its place among the others
	private void digest( Trait t, int before ){
		int now = learnt(t);
		if (now > before){
			GLog.p(Messages.get(this, now == 1 ? "learnt" : now == Trait.MEALS.length ? "mastered" : "stronger", t.title()));
			if (target.sprite != null) target.sprite.emitter().burst(ElmoParticle.FACTORY, 12);
		}
		if (now == 0 || active.contains(t)) return;
		if (active.size() < slots()){
			active.add(t);
			if (now == before) GLog.p(Messages.get(this, "back", t.title()));
		} else if (now > before){
			//the player says which one goes. Until then, and if they say nothing, nothing changes
			Game.runOnRenderThread(() -> WndBelly.replace(hero(), t));
		}
	}

	/** Puts a learnt trait to work in place of another one. */
	public void replace( Trait out, Trait in ){
		int i = active.indexOf(out);
		if (i < 0 || active.contains(in) || learnt(in) == 0) return;
		active.set(i, in);
		GLog.p(Messages.get(this, "replaced", in.title(), out.title()));
		BuffIndicator.refreshHero();
	}

	/** One that is known takes a free place. */
	public void take( Trait t ){
		if (active.contains(t) || learnt(t) == 0 || active.size() >= slots()) return;
		active.add(t);
		GLog.p(Messages.get(this, "back", t.title()));
		BuffIndicator.refreshHero();
	}

	/** Makes room. It comes back with the next meal of its kind. */
	public void letGo( Trait t ){
		if (active.remove(t)) GLog.i(Messages.get(this, "let_go", t.title()));
		BuffIndicator.refreshHero();
	}

	// *** every turn ***

	@Override
	public boolean act(){
		if (target.isAlive() && Dungeon.level != null){
			Hero hero = hero();
			if (sinceMeal < 1000) sinceMeal++;
			if (focus > 0) focus--;
			//the subclass may hold fewer: the least known go first
			while (active.size() > slots()){
				Trait least = active.get(0);
				for (Trait t : active) if (meals(t) < meals(least)) least = t;
				letGo(least);
			}
			if (hero.subClass == HeroSubClass.GLUTTON && Skills.get(hero, Swallow.class) == null) Skills.learn(hero, new Swallow());

			if (rank(Trait.GHOUL) > 0 && hero.HP < hero.HT && Regeneration.regenOn()){
				if (++healing >= value(Trait.GHOUL)){
					healing = 0;
					hero.HP = Math.min(hero.HT, hero.HP + 1 + hero.HT/100);
				}
			}
			hearing.listen(hero, value(Trait.GNOLL));
			for (Heap h : Dungeon.level.heaps.valueList()){
				for (Item i : h.items.toArray(new Item[0])){
					if (i instanceof Remains && ((Remains) i).rot()) h.remove(i);
				}
			}
		}
		spend(TICK);
		return true;
	}

	@Override
	public HashSet<Class> immunities(){
		HashSet<Class> imm = super.immunities();
		if (rank(Trait.FIRE) > 0){
			imm.add(Burning.class);
			imm.add(Fire.class);
		}
		if (rank(Trait.FROST) > 0){
			imm.add(Chill.class);
			imm.add(Frost.class);
		}
		if (rank(Trait.SPIDER) > 1) imm.add(Web.class);
		if (rank(Trait.SPIDER) > 2) imm.add(Poison.class);
		if (rank(Trait.ROOT) > 0) imm.add(ToxicGas.class);
		return imm;
	}

	// *** icon ***

	@Override
	public int icon(){
		return BuffIndicator.WELL_FED;
	}

	@Override
	public void tintIcon( Image icon ){
		icon.hardlight(1f, 0.35f, 0.35f);
	}

	@Override
	public String iconTextDisplay(){
		return Integer.toString(species.size());
	}

	@Override
	public String desc(){
		StringBuilder txt = new StringBuilder(Messages.get(this, "desc", species.size(), healthGained(), active.size(), slots()));
		for (Trait t : active) txt.append("\n_").append(t.title()).append("_ ").append(roman(learnt(t)));
		return txt.toString();
	}

	public static String roman( int rank ){
		return rank <= 1 ? "I" : rank == 2 ? "II" : "III";
	}

	// *** saving ***

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle(bundle);
		bundle.put("species", species.keySet().toArray(new String[0]));
		bundle.put("eaten", toInts(species.values()));
		ArrayList<String> names = new ArrayList<>();
		for (Trait t : meals.keySet()) names.add(t.name());
		bundle.put("traits", names.toArray(new String[0]));
		bundle.put("meals", toInts(meals.values()));
		names.clear();
		for (Trait t : active) names.add(t.name());
		bundle.put("active", names.toArray(new String[0]));
		bundle.put("bosses", bosses.toArray(new String[0]));
		bundle.put("since_meal", sinceMeal);
		bundle.put("healing", healing);
		bundle.put("focus", focus);
		bundle.put("blows", blows);
	}

	private static int[] toInts( java.util.Collection<Integer> all ){
		int[] out = new int[all.size()];
		int i = 0;
		for (int n : all) out[i++] = n;
		return out;
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle(bundle);
		species.clear();
		meals.clear();
		active.clear();
		bosses.clear();
		String[] names = bundle.getStringArray("species");
		int[] n = bundle.getIntArray("eaten");
		for (int i = 0; i < names.length; i++) species.put(names[i], n[i]);
		names = bundle.getStringArray("traits");
		n = bundle.getIntArray("meals");
		for (int i = 0; i < names.length; i++) if (trait(names[i]) != null) meals.put(trait(names[i]), n[i]);
		for (String s : bundle.getStringArray("active")) if (trait(s) != null) active.add(trait(s));
		bosses.addAll(Arrays.asList(bundle.getStringArray("bosses")));
		sinceMeal = bundle.getInt("since_meal");
		healing = bundle.getInt("healing");
		focus = bundle.getInt("focus");
		blows = bundle.getInt("blows");
		countHealth();
	}

	//null if a later version took it out
	private static Trait trait( String name ){
		for (Trait t : Trait.values()) if (t.name().equals(name)) return t;
		return null;
	}

	/** Chimera: less damage for a few turns after eating. */
	public static class Adapted extends FlavourBuff {
		{
			type = buffType.POSITIVE;
			announced = true;
		}

		@Override
		public int icon(){
			return BuffIndicator.ARMOR;
		}

		@Override
		public void tintIcon( Image icon ){
			icon.hardlight(0.6f, 1f, 0.5f);
		}
	}

	/** Glutton: each meal makes them bigger for a while. */
	public static class Bulk extends Buff {

		public static final int MOST = 10, TURNS = 40;
		public static final float POWER = 0.03f;

		private int size = 0, left = TURNS;

		{
			type = buffType.POSITIVE;
			announced = true;
		}

		public int size(){
			return size;
		}

		public void grow( int by ){
			size = Math.min(MOST, size + by);
			left = TURNS;
			look();
			BuffIndicator.refreshHero();
		}

		//what Spew throws up
		int empty(){
			int was = size;
			detach();
			return was;
		}

		private void look(){
			if (target == null || target.sprite == null) return;
			float s = 1f + 0.03f*size;
			if (target.sprite.scale.x == s) return;
			target.sprite.scale.set(s);
			if (!target.sprite.isMoving) target.sprite.point(target.sprite.worldToCamera(target.pos));
		}

		@Override
		public void fx( boolean on ){
			if (!on) size = 0;
			look();
		}

		@Override
		public boolean act(){
			if (--left <= 0){
				left = TURNS;
				if (--size <= 0){
					detach();
					return true;
				}
				BuffIndicator.refreshHero();
			}
			look();
			spend(TICK);
			return true;
		}

		@Override
		public int icon(){
			return BuffIndicator.FURY;
		}

		@Override
		public void tintIcon( Image icon ){
			icon.hardlight(1f, 0.6f, 0.3f);
		}

		@Override
		public float iconFadePercent(){
			return Math.max(0, (TURNS - left) / (float) TURNS);
		}

		@Override
		public String iconTextDisplay(){
			return Integer.toString(size);
		}

		@Override
		public String desc(){
			return Messages.get(this, "desc", size, MOST, Math.round(size*POWER*100), left);
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put("size", size);
			bundle.put("left", left);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			size = bundle.getInt("size");
			left = bundle.getInt("left");
		}
	}

	/** Opens the list of what has been eaten and which traits are at work. */
	public static class Look extends Skill {

		{
			image = com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites.FORK_BELLY;
		}

		@Override
		public String state(){
			Belly b = Dungeon.hero == null ? null : Dungeon.hero.buff(Belly.class);
			return b == null ? super.state() : Messages.get(this, "state", b.active.size(), b.slots());
		}

		@Override
		public String status(){
			Belly b = Dungeon.hero == null ? null : Dungeon.hero.buff(Belly.class);
			return b == null ? null : Integer.toString(b.species.size());
		}

		@Override
		protected void use( Hero hero ){
			if (is(hero)) com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.show(new WndBelly(hero));
		}
	}
}
