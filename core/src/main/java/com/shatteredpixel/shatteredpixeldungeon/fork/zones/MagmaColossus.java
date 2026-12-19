package com.shatteredpixel.shatteredpixeldungeon.fork.zones;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Freezing;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.relics.Relic;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.WndChooseReward;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Brimstone;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Blazing;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GolemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * The Magma Colossus, mini boss of the Volcanic Rifts. Slow and tough, it leaves lava
 * where it walks. Cold weakens it: chilled or frozen, it takes double damage.
 * Beating it lets you pick a fire weapon, a fire armor, or relics for blessings.
 */
public class MagmaColossus extends Mob {

	{
		spriteClass = Sprite.class;
		HP = HT = 220;
		defenseSkill = 14;
		EXP = 30;
		maxLvl = 24;
		baseSpeed = 0.5f;
		properties.add(Property.MINIBOSS);
		properties.add(Property.INORGANIC);
		properties.add(Property.FIERY);
		immunities.add(Fire.class);
		immunities.add(Burning.class);
		state = SLEEPING;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(12, 26);
	}

	@Override
	public int attackSkill( Char target ) {
		return 26;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(4, 10);
	}

	@Override
	public float attackDelay() {
		return 1.5f;
	}

	@Override
	public void move( int step, boolean travelling ) {
		int from = pos;
		super.move(step, travelling);
		if (Dungeon.level.map[from] != com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.WATER
				&& Dungeon.level.getTransition(from) == null && Random.Int(2) == 0){
			Lava.pour(from, Dungeon.level);
		}
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (buff(Chill.class) != null || buff(Frost.class) != null || src instanceof Freezing){
			dmg *= 2;
			if (sprite != null && sprite.visible) sprite.showStatus(com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite.WARNING,
					Messages.get(this, "cracks"));
		}
		super.damage(dmg, src);
	}

	@Override
	public void notice() {
		super.notice();
		if (!(state == SLEEPING)) yell(Messages.get(this, "notice"));
	}

	@Override
	public void die( Object cause ) {
		super.die(cause);
		ForkQuests.set("volcanic", 2);
		ForkQuests.finish("volcanic");
		Dungeon.level.drop(new Relic().quantity(2), pos).sprite.drop();
		GLog.p(Messages.get(this, "defeated"));
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				offerReward();
			}
		});
	}

	public static void offerReward(){
		ArrayList<Item> rewards = new ArrayList<>();
		MeleeWeapon w = Generator.randomWeapon(3);
		w.cursed = false;
		w.enchant(new Blazing());
		w.upgrade();
		rewards.add(w);
		Armor a = Generator.randomArmor(3);
		a.cursed = false;
		a.inscribe(new Brimstone());
		a.upgrade();
		rewards.add(a);
		rewards.add(new Relic().quantity(3));
		GameScene.show(new WndChooseReward(new Sprite(), Messages.titleCase(Messages.get(MagmaColossus.class, "name")),
				Messages.get(MagmaColossus.class, "reward"), rewards, new WndChooseReward.Listener() {
			@Override
			public void onChosen( Item item ) {
				WndChooseReward.grant(item);
			}
		}));
	}

	public static class Sprite extends GolemSprite {
		//SPD's own sprite, recoloured: custom/fork_magma_colossus.png
		public Sprite(){
			super();
			texture("custom/fork_magma_colossus.png");
			play(idle, true);
		}
	}
}
