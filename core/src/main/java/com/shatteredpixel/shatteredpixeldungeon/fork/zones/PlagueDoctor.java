package com.shatteredpixel.shatteredpixeldungeon.fork.zones;

import com.shatteredpixel.shatteredpixeldungeon.fork.cutscene.StoryScene;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ConfusionGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.relics.Relic;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.Caster;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.ForkMobSprite;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

/**
 * The Plague Doctor, mini boss of the Quarantine Ward. Throws a different gas each time,
 * patches up his infected patients and calls more of them from the cells.
 * Fire hurts him more. Beating him lets you pick exotic potions, rare seeds or relics.
 * Sprite: Darkest Pixel Dungeon's plague doctor (GPL-3.0, by egoal).
 */
public class PlagueDoctor extends Caster {

	{
		spriteClass = Sprite.class;
		HP = HT = 150;
		defenseSkill = 14;
		EXP = 25;
		maxLvl = 16;
		zapRange = 6;
		zapCooldown = 3f;
		properties.add(Property.MINIBOSS);
		immunities.add(ToxicGas.class);
		immunities.add(ParalyticGas.class);
		immunities.add(ConfusionGas.class);
		immunities.add(CorrosiveGas.class);
		state = SLEEPING;
	}

	private int gasTurn = 0;
	private float careTimer = 6f;

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(4, 10);
	}

	@Override
	public int attackSkill( Char target ) {
		return 18;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 4);
	}

	@Override
	protected boolean canZap( Char enemy ) {
		return super.canZap(enemy)
				&& !com.shatteredpixel.shatteredpixeldungeon.fork.living.FriendlyFire.holdsBack(this, enemy.pos, 1, ToxicGas.class);
	}

	@Override
	protected void onZap( Char enemy ) {
		Class<? extends Blob> gas;
		switch (gasTurn++ % 4){
			case 0:  gas = ToxicGas.class; break;
			case 1:  gas = ConfusionGas.class; break;
			case 2:  gas = ToxicGas.class; break;
			default: gas = ParalyticGas.class; break;
		}
		GameScene.add(Blob.seed(enemy.pos, gas == ParalyticGas.class ? 100 : 300, gas));
		Sample.INSTANCE.play(Assets.Sounds.SHATTER);
	}

	@Override
	protected boolean act() {
		if (state == HUNTING){
			careTimer -= 1f;
			if (careTimer <= 0){
				careTimer = 7f;
				tendPatients();
			}
		}
		return super.act();
	}

	//heals the patients he can see and calls another one out
	private void tendPatients(){
		int count = 0;
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if (m instanceof InfectedPatient && m.isAlive()){
				count++;
				if (fieldOfView != null && fieldOfView[m.pos]){
					m.HP = Math.min(m.HT, m.HP + m.HT / 3);
					if (m.sprite != null) m.sprite.emitter().burst(Speck.factory(Speck.HEALING), 2);
				}
			}
		}
		if (count < 3){
			int cell = QuestNPC.freeNeighbour(Dungeon.level, pos);
			if (cell >= 0){
				InfectedPatient p = new InfectedPatient();
				p.pos = cell;
				p.state = p.HUNTING;
				GameScene.add(p, 1f);
				if (Dungeon.level.heroFOV[pos]) yell(Messages.get(this, "call"));
			}
		}
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (src instanceof Burning || src instanceof com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire){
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
		Item exotic = null;
		for (int i = 0; i < 10 && exotic == null; i++){
			Potion p = (Potion) Generator.randomUsingDefaults(Generator.Category.POTION);
			Class<? extends ExoticPotion> exo = ExoticPotion.regToExo.get(p.getClass());
			if (exo != null) exotic = Reflection.newInstance(exo);
		}
		if (exotic != null) rewards.add(exotic.quantity(2));
		rewards.add(Generator.random(Generator.Category.SEED).quantity(4));
		rewards.add(new Relic().quantity(3));
		ZoneHelper.bossDied(this, ForkZones.Zone.QUARANTINE, rewards);
		if (Dungeon.hero.isAlive()) StoryScene.APPRENTICE.play(skipped -> {});
	}

	public static class Sprite extends ForkMobSprite {
		public Sprite(){
			super();
			boltType = MagicMissile.POISON;
			setup("custom/dpd_plague_doctor.png", 12, 15, f(0, 1), 1, f(0, 1), f(1, 0, 1), f(0));
		}
	}
}
