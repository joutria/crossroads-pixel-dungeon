package com.shatteredpixel.shatteredpixeldungeon.fork.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.ai.Smart;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

/**
 * Gargoyle (dwarven city): looks like a statue and can't be hurt while it is stone.
 * It wakes up when you come close; badly hurt and with nobody next to it, it turns back
 * to stone to heal. Shock hurts it more.
 * Sprite: Darkest Pixel Dungeon's statue (GPL-3.0, by egoal), recoloured darker.
 */
public class Gargoyle extends Mob implements Smart {

	{
		spriteClass = Sprite.class;
		HP = HT = 75;
		defenseSkill = 20;
		EXP = 13;
		maxLvl = 25;
		properties.add(Property.INORGANIC);
		loot = Generator.Category.STONE;
		lootChance = 0.2f;
		state = PASSIVE;
	}

	private boolean stone = true;

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(10, 20);
	}

	@Override
	public int attackSkill( Char target ) {
		return 28;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 8);
	}

	public boolean isStone(){
		return stone;
	}

	@Override
	public boolean isInvulnerable( Class effect ) {
		return stone || super.isInvulnerable(effect);
	}

	@Override
	protected boolean act() {
		if (stone){
			if (HP < HT) HP = Math.min(HT, HP + HT / 20);
			boolean close = Dungeon.hero != null && Dungeon.level.distance(pos, Dungeon.hero.pos) <= 2
					&& Dungeon.level.heroFOV[pos];
			if (close && (HP >= HT / 2 || Dungeon.level.adjacent(pos, Dungeon.hero.pos))){
				wake();
			} else {
				enemySeen = false;
				spend(TICK);
				return true;
			}
		} else if (HP < HT * 0.35f && !enemyAdjacent() && Random.Int(3) == 0){
			petrify();
			spend(TICK);
			return true;
		}
		return super.act();
	}

	private boolean enemyAdjacent(){
		for (int n : com.watabou.utils.PathFinder.NEIGHBOURS8){
			Char c = com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar(pos + n);
			if (c != null && c.alignment != alignment) return true;
		}
		return false;
	}

	private void wake(){
		stone = false;
		state = HUNTING;
		if (sprite != null){
			((Sprite) sprite).stone(false);
			if (sprite.visible){
				CellEmitter.get(pos).burst(Speck.factory(Speck.ROCK), 4);
				sprite.showStatus(CharSprite.WARNING, Messages.get(this, "wakes"));
			}
		}
	}

	private void petrify(){
		stone = true;
		state = PASSIVE;
		if (sprite != null){
			((Sprite) sprite).stone(true);
			if (sprite.visible) sprite.showStatus(CharSprite.NEUTRAL, Messages.get(this, "petrifies"));
		}
	}

	@Override
	public void beckon( int cell ) {
		//stone doesn't come when called
		if (!stone) super.beckon(cell);
	}

	@Override
	public String description() {
		return super.description() + (stone ? "\n\n" + Messages.get(this, "is_stone") : "");
	}

	@Override
	public CharSprite sprite() {
		CharSprite s = super.sprite();
		((Sprite) s).stone(stone);
		return s;
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put("stone", stone);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		stone = bundle.getBoolean("stone");
	}

	public static class Sprite extends ForkMobSprite {
		public Sprite(){
			super();
			setup("custom/fork_gargoyle.png", 12, 15, f(0, 0, 0, 0, 0, 1, 1), 5, f(2, 3, 4, 5, 6, 7), f(8, 9, 10), f(11, 12, 13, 14, 15, 15));
		}

		//a sleeping gargoyle is grey and doesn't move
		public void stone( boolean on ){
			if (on){
				tint(0.55f, 0.55f, 0.6f, 0.45f);
				idle.delay = 1000f;
			} else {
				resetColor();
				idle.delay = 1f / 5;
			}
		}
	}
}
