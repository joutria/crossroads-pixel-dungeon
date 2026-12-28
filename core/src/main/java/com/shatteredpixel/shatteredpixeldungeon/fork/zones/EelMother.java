package com.shatteredpixel.shatteredpixeldungeon.fork.zones;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Levitation;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.fork.ai.Smart;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.relics.Relic;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.Caster;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfAquaticRejuvenation;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.PiranhaSprite;
import com.watabou.utils.BArray;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayDeque;
import java.util.ArrayList;

/**
 * The Eel Mother, mini boss of the Flooded Cisterns. She never leaves the water: she bites
 * whatever comes close, spits lightning at you from afar, and every few turns electrifies
 * the water around her. Cold hurts her more. Beating her lets you pick a wand, a ring or
 * an Elixir of Aquatic Rejuvenation.
 */
public class EelMother extends Caster implements Smart {

	{
		spriteClass = Sprite.class;
		HP = HT = 110;
		defenseSkill = 12;
		baseSpeed = 1.5f;
		EXP = 20;
		maxLvl = 10;
		zapRange = 5;
		zapCooldown = 3f;
		properties.add(Property.MINIBOSS);
		immunities.add(Electricity.class);
		immunities.add(Burning.class);
		state = SLEEPING;
	}

	private float pulseTimer = 5f;

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(4, 11);
	}

	@Override
	public int attackSkill( Char target ) {
		return 18;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 3);
	}

	@Override
	protected void onZap( Char enemy ) {
		if (hit(this, enemy, true)){
			enemy.damage(Random.NormalIntRange(3, 9), new Electricity());
			enemy.sprite.centerEmitter().burst(SparkParticle.FACTORY, 6);
			if (enemy == Dungeon.hero && !enemy.isAlive()){
				Dungeon.fail(this);
			}
		} else {
			enemy.sprite.showStatus(CharSprite.NEUTRAL, enemy.defenseVerb());
		}
	}

	@Override
	protected boolean act() {
		//like a piranha, she lives in the water. Levitating she is out of it and dies; dragged or thrown onto dry
		//ground (Ethereal Chains, a blast) she dies as she lands, in Level.occupyCell (ForkHooks.cellOccupied)
		if (flying){
			if (sprite != null && buff(Levitation.class) != null){
				sprite.emitter().burst(Speck.factory(Speck.JET), 10);
			}
			dieOnLand();
			return true;
		}
		//on dry ground with nothing having dragged her there (a floor saved by an older version, the boss rush's arena
		//up to v2.7.29, water gone from under her): she goes back to the closest water, or dies if there is none
		if (!Dungeon.level.water[pos]){
			if (!backToWater()) dieOnLand();
			return true;
		}
		if (state == HUNTING){
			pulseTimer -= 1f;
			if (pulseTimer == 1f && Dungeon.level.heroFOV[pos]){
				//one turn of warning before the water goes live
				sprite.centerEmitter().burst(SparkParticle.FACTORY, 10);
				GLog.w(Messages.get(this, "charge"));
			}
			if (pulseTimer <= 0){
				pulseTimer = 8f;
				pulse();
			}
		}
		return super.act();
	}

	public void dieOnLand(){
		die(null);
	}

	//the closest free water cell she can get to over the floor; false if there is none
	private boolean backToWater(){
		boolean[] seen = new boolean[Dungeon.level.length()];
		ArrayDeque<Integer> queue = new ArrayDeque<>();
		seen[pos] = true;
		queue.add(pos);
		int found = -1;
		while (!queue.isEmpty() && found < 0){
			int cell = queue.poll();
			for (int n : PathFinder.NEIGHBOURS8){
				int c = cell + n;
				if (!Dungeon.level.insideMap(c) || seen[c] || !Dungeon.level.passable[c]) continue; //doors are solid, but she can be put back past one
				seen[c] = true;
				if (Dungeon.level.water[c] && Actor.findChar(c) == null){
					found = c;
					break;
				}
				queue.add(c);
			}
		}
		if (found < 0) return false;
		pos = found;
		if (sprite != null){
			sprite.place(found);
			if (Dungeon.level.heroFOV[found]) CellEmitter.center(found).burst(SparkParticle.FACTORY, 6);
		}
		spend(TICK);
		return true;
	}

	//electrifies the water within 3 tiles
	private void pulse(){
		boolean seen = false;
		for (int i = 0; i < Dungeon.level.length(); i++){
			if (Dungeon.level.water[i] && Dungeon.level.distance(i, pos) <= 3 && i != pos){
				GameScene.add(Blob.seed(i, 1, Electricity.class));
				if (Dungeon.level.heroFOV[i]) seen = true;
			}
		}
		if (seen){
			CellEmitter.center(pos).burst(SparkParticle.FACTORY, 12);
			yell(Messages.get(this, "pulse"));
		}
	}

	//she stays in the water, like a piranha
	@Override
	protected boolean getCloser( int target ) {
		if (rooted) return false;
		int step = Dungeon.findStep(this, target, BArray.and(Dungeon.level.water, Dungeon.level.passable, null), fieldOfView, true);
		if (step != -1 && Actor.findChar(step) == null){
			move(step);
			return true;
		}
		return false;
	}

	@Override
	protected boolean getFurther( int target ) {
		int step = Dungeon.flee(this, target, BArray.and(Dungeon.level.water, Dungeon.level.passable, null), fieldOfView, true);
		if (step != -1 && Actor.findChar(step) == null){
			move(step);
			return true;
		}
		return false;
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (buff(Chill.class) != null || buff(Frost.class) != null){
			dmg = Math.round(dmg * 1.5f);
		}
		super.damage(dmg, src);
	}

	@Override
	public void notice() {
		super.notice();
		if (Dungeon.level.heroFOV[pos]) yell(Messages.get(this, "notice"));
	}

	@Override
	public void die( Object cause ) {
		super.die(cause);
		ArrayList<Item> rewards = new ArrayList<>();
		Wand w = (Wand) Generator.random(Generator.Category.WAND);
		w.cursed = false;
		w.upgrade();
		rewards.add(w);
		Ring r = (Ring) Generator.random(Generator.Category.RING);
		r.cursed = false;
		r.upgrade();
		rewards.add(r);
		rewards.add(new ElixirOfAquaticRejuvenation());
		rewards.add(new Relic().quantity(3));
		ZoneHelper.bossDied(this, ForkZones.Zone.CISTERNS, rewards);
	}

	//SPD's piranha sprite, recoloured dark teal and drawn bigger: custom/fork_eel_mother.png
	public static class Sprite extends PiranhaSprite {
		public Sprite(){
			super();
			texture("custom/fork_eel_mother.png");
			scale.set(1.35f);
			zap = attack.clone();
			play(idle, true);
		}

		//for still pictures: under the water she is only a shadow
		public void surface(){
			frame(attack.frames[attack.frames.length / 2]);
		}

		@Override
		public void onComplete( Animation anim ) {
			if (anim == zap) idle();
			super.onComplete(anim);
		}

		@Override
		public void zap( int cell ) {
			turnTo(ch.pos, cell);
			play(zap);
			final EelMother e = (EelMother) ch;
			MagicMissile.boltFromChar(parent, MagicMissile.SHAMAN_BLUE, this, cell, new com.watabou.utils.Callback() {
				@Override
				public void call() {
					e.onZapComplete();
				}
			});
		}
	}
}
