package com.shatteredpixel.shatteredpixeldungeon.fork.zones;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.relics.Relic;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.ForkMobSprite;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.Shade;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEvasion;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * The Lord of Shadows, mini boss of the Veil. Away from light you can't see it at all;
 * it puts out the braziers near it and calls shades out of the dark. Light it up to fight it.
 * Beating it lets you pick an artifact, a Ring of Evasion or relics.
 * Sprite: Darkest Pixel Dungeon's devil ghost (GPL-3.0, by egoal).
 */
public class ShadowLord extends Mob {

	{
		spriteClass = Sprite.class;
		HP = HT = 320;
		defenseSkill = 30;
		EXP = 50;
		maxLvl = 30;
		properties.add(Property.MINIBOSS);
		properties.add(Property.DEMONIC);
		state = SLEEPING;
	}

	private float summonTimer = 8f;

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(18, 30);
	}

	@Override
	public int attackSkill( Char target ) {
		return 40;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 10);
	}

	@Override
	protected boolean act() {
		Shade.hideInDark(this);
		if (state == HUNTING){
			for (int i = 0; i < Dungeon.level.length(); i++){
				if (Dungeon.level.distance(i, pos) <= 2) Brazier.douse(i);
			}
			summonTimer -= 1f;
			if (summonTimer <= 0){
				summonTimer = 9f;
				int shades = 0;
				for (Mob m : Dungeon.level.mobs) if (m instanceof Shade) shades++;
				for (int i = 0; i < 2 && shades < 4; i++){
					int cell = QuestNPC.freeNeighbour(Dungeon.level, pos);
					if (cell < 0) break;
					Shade s = new Shade();
					s.pos = cell;
					s.state = s.HUNTING;
					GameScene.add(s, 1f);
					shades++;
				}
				if (Dungeon.level.heroFOV[pos] || Brazier.isLit(pos)) yell(Messages.get(this, "summon"));
			}
		}
		return super.act();
	}

	@Override
	public void notice() {
		super.notice();
		yell(Messages.get(this, "notice"));
	}

	@Override
	public void die( Object cause ) {
		super.die(cause);
		ArrayList<Item> rewards = new ArrayList<>();
		Item art = Generator.random(Generator.Category.ARTIFACT);
		if (art != null){
			art.cursed = false;
			rewards.add(art);
		}
		RingOfEvasion r = new RingOfEvasion();
		r.upgrade(2);
		r.identify();
		rewards.add(r);
		rewards.add(new Relic().quantity(3));
		ZoneHelper.bossDied(this, ForkZones.Zone.VEIL, rewards);
	}

	public static class Sprite extends ForkMobSprite {
		public Sprite(){
			super();
			setup("custom/dpd_devil_ghost.png", 14, 24, f(0), 10, f(0), f(0, 0, 0), f(0));
		}
	}
}
