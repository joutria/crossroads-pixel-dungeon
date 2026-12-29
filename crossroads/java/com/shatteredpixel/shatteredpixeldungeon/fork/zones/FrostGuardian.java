package com.shatteredpixel.shatteredpixeldungeon.fork.zones;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Freezing;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SnowParticle;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.relics.Relic;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.restored.ScrollOfMagicalInfusion;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GolemSprite;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * The Cold Guardian, mini boss of the Cold Vaults: a golem of ice that freezes the floor
 * around it as it walks, chills what it hits, and every few turns lets out a blast of cold
 * that can freeze you solid. Fire cracks it: burning, it takes double damage.
 * Beating it lets you pick a Wand of Frost, a Scroll of Magical Infusion or relics.
 */
public class FrostGuardian extends Mob {

	{
		spriteClass = Sprite.class;
		HP = HT = 280;
		defenseSkill = 22;
		baseSpeed = 0.75f;
		EXP = 40;
		maxLvl = 26;
		properties.add(Property.MINIBOSS);
		properties.add(Property.INORGANIC);
		immunities.add(Frost.class);
		immunities.add(Chill.class);
		immunities.add(Freezing.class);
		state = SLEEPING;
	}

	private float blastTimer = 6f;

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(14, 26);
	}

	@Override
	public int attackSkill( Char target ) {
		return 32;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(4, 12);
	}

	@Override
	public float attackDelay() {
		return 1.5f;
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc(enemy, damage);
		Buff.prolong(enemy, Chill.class, 4f);
		return damage;
	}

	@Override
	protected boolean act() {
		if (state == HUNTING){
			for (int n : PathFinder.NEIGHBOURS9){
				SlipperyIce.freeze(pos + n);
			}
			blastTimer -= 1f;
			if (blastTimer <= 0){
				blastTimer = 7f;
				blast();
			}
		}
		return super.act();
	}

	//freezes everything within 2 tiles
	private void blast(){
		boolean seen = false;
		for (int c = 0; c < Dungeon.level.length(); c++){
			if (Dungeon.level.distance(c, pos) > 2) continue;
			if (!Dungeon.level.insideMap(c) || Dungeon.level.solid[c]) continue;
			if (Dungeon.level.heroFOV[c]){
				CellEmitter.get(c).burst(SnowParticle.FACTORY, 6);
				seen = true;
			}
			Char ch = Actor.findChar(c);
			if (ch != null && ch != this && !ch.isImmune(Frost.class)){
				if (ch.buff(Chill.class) != null) Buff.affect(ch, Frost.class, Frost.DURATION / 2);
				else Buff.prolong(ch, Chill.class, 5f);
			}
		}
		if (seen) yell(Messages.get(this, "blast"));
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (buff(Burning.class) != null || src instanceof Burning || src instanceof Fire){
			dmg *= 2;
			if (sprite != null && sprite.visible) sprite.showStatus(CharSprite.WARNING, Messages.get(this, "cracks"));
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
		WandOfFrost w = new WandOfFrost();
		w.upgrade(2);
		w.identify();
		rewards.add(w);
		rewards.add(new ScrollOfMagicalInfusion());
		rewards.add(new Relic().quantity(3));
		ZoneHelper.bossDied(this, ForkZones.Zone.COLD, rewards);
	}

	//SPD's golem sprite, recoloured into ice: custom/fork_frost_guardian.png
	public static class Sprite extends GolemSprite {
		public Sprite(){
			super();
			texture("custom/fork_frost_guardian.png");
			play(idle, true);
		}
	}
}
