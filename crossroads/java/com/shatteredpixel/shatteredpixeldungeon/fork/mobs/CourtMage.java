package com.shatteredpixel.shatteredpixeldungeon.fork.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.ai.Smart;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

/**
 * Court mage (dwarven city): a dwarf sorcerer who stays back, shoots arcane bolts, wraps his
 * allies in magic shields, and blinks away when you get next to him. Stun or silence him
 * (paralysis, magic sleep) to stop his spells.
 */
public class CourtMage extends Caster implements Smart {

	{
		spriteClass = Sprite.class;
		HP = HT = 60;
		defenseSkill = 18;
		EXP = 12;
		maxLvl = 25;
		zapRange = 7;
		zapCooldown = 2f;
		loot = Generator.Category.SCROLL;
		lootChance = 0.3f;
	}

	private float shieldTimer = 4f;
	private float blinkTimer = 0f;

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(6, 12);
	}

	@Override
	public int attackSkill( Char target ) {
		return 26;
	}

	@Override
	protected void onZap( Char enemy ) {
		if (hit(this, enemy, true)){
			enemy.damage(Random.NormalIntRange(8, 15), this);
			if (enemy == Dungeon.hero && !enemy.isAlive()) Dungeon.fail(this);
		} else {
			enemy.sprite.showStatus(CharSprite.NEUTRAL, enemy.defenseVerb());
		}
	}

	@Override
	protected boolean act() {
		if (state == HUNTING && paralysed <= 0){
			shieldTimer -= 1f;
			blinkTimer -= 1f;
			if (shieldTimer <= 0){
				shieldTimer = 8f;
				int shielded = 0;
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
					if (m.alignment == alignment && m.isAlive() && fieldOfView != null && fieldOfView[m.pos]
							&& Dungeon.level.distance(m.pos, pos) <= 5){
						Buff.affect(m, Barrier.class).setShield(12 + Dungeon.depth / 2);
						if (m.sprite != null && m.sprite.visible) m.sprite.emitter().burst(Speck.factory(Speck.LIGHT), 4);
						shielded++;
					}
				}
				if (shielded > 0 && sprite != null && sprite.visible){
					sprite.showStatus(CharSprite.NEUTRAL, Messages.get(this, "shields"));
				}
			}
			if (blinkTimer <= 0 && enemy != null && Dungeon.level.adjacent(pos, enemy.pos)){
				int cell = blinkCell();
				if (cell >= 0){
					blinkTimer = 10f;
					CellEmitter.get(pos).burst(Speck.factory(Speck.WOOL), 5);
					ScrollOfTeleportation.appear(this, cell);
					spend(TICK);
					return true;
				}
			}
		}
		return super.act();
	}

	//a free cell 3-5 tiles away that still has a view of the hero
	private int blinkCell(){
		for (int tries = 0; tries < 40; tries++){
			int cell = Dungeon.level.randomRespawnCell(this);
			if (cell < 0) continue;
			int d = Dungeon.level.distance(cell, pos);
			if (d >= 3 && d <= 5 && fieldOfView != null && fieldOfView[cell]) return cell;
		}
		return -1;
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put("shield_timer", shieldTimer);
		bundle.put("blink_timer", blinkTimer);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		shieldTimer = bundle.getFloat("shield_timer");
		blinkTimer = bundle.getFloat("blink_timer");
	}

	//SPD's warlock sprite, recoloured blue and gold: custom/fork_court_mage.png
	public static class Sprite extends ForkMobSprite {
		public Sprite(){
			super();
			boltType = MagicMissile.MAGIC_MISSILE;
			setup("custom/fork_court_mage.png", 12, 15, f(0, 0, 0, 1, 0, 0, 1, 1), 2, f(0, 2, 3, 4), f(0, 5, 6), f(0, 7, 8, 8, 9, 10));
		}
	}
}
