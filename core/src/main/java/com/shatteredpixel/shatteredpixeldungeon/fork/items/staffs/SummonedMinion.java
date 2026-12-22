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

package com.shatteredpixel.shatteredpixeldungeon.fork.items.staffs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.DirectableAlly;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Chains;
import com.shatteredpixel.shatteredpixeldungeon.effects.Effects;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods.ModClasses;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CrabSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

/** Whatever a summoning staff calls. One class for all kinds: {@link Summon} says how each one differs. */
public class SummonedMinion extends DirectableAlly {

	{
		spriteClass = CrabSprite.class;
		HP = HT = 10;
		EXP = 0;
		viewDistance = 8;
	}

	private Summon kind = Summon.CRAB;
	private int staffLvl = 0;
	//-1 for those that stay
	private int life = -1;
	//turns until it can use its trick again
	private int trick = 0;
	//turns until it looks for its staff again
	private int check = 0;
	private float regen = 0;

	public static SummonedMinion make( Summon kind, int lvl ){
		SummonedMinion m = new SummonedMinion();
		m.setKind(kind);
		m.strength(lvl);
		m.HP = m.HT;
		if (kind.planted() || kind.fleeting()) m.life = kind.lifetime();
		return m;
	}

	public static SummonedMinion appear( Summon kind, int lvl, int cell ){
		SummonedMinion m = make(kind, lvl);
		m.pos = cell;
		GameScene.add(m, 1f);
		if (m.sprite != null && Dungeon.level.heroFOV[cell]) CellEmitter.get(cell).burst(Speck.factory(Speck.LIGHT), 6);
		Dungeon.level.occupyCell(m);
		return m;
	}

	private void setKind( Summon k ){
		kind = k;
		spriteClass = k.sprite;
		baseSpeed = k.speed;
		if (k.planted()) properties.add(Property.IMMOVABLE);
		switch (k){
			case SKELETON: case WRAITH: properties.add(Property.UNDEAD); properties.add(Property.INORGANIC); break;
			case IMP: case IMPLING:     properties.add(Property.DEMONIC); break;
			case ROBOT: case SENTRY:    properties.add(Property.INORGANIC); break;
			case FROST:                 properties.add(Property.ICY); break;
			case STORM:                 properties.add(Property.ELECTRIC); break;
			case SLIME: case GOO:       resistances.add(ToxicGas.class); break;
			default:
		}
		if (k == Summon.WRAITH || k == Summon.STORM || k == Summon.FROST) flying = true;
	}

	public Summon kind(){
		return kind;
	}

	public float cost(){
		return kind.cost / kind.number();
	}

	//called by something other than a staff: stays for some turns and takes no room
	private boolean guest = false;

	public SummonedMinion guest( int turns ){
		guest = true;
		life = turns;
		return this;
	}

	public float room(){
		return guest ? 0 : cost();
	}

	private void strength( int lvl ){
		Hero hero = Dungeon.hero;
		int heroLvl = hero == null ? 1 : hero.lvl;
		int before = HT;
		staffLvl = lvl;
		HT = Math.round(kind.maxHP(lvl, heroLvl) * ModClasses.minionHealth());
		HP = Math.min(HT, HP + Math.max(0, HT - before));
		defenseSkill = kind.planted() ? 0 : 5 + heroLvl;
	}

	@Override
	public String name(){
		return Messages.get(this, kind.key());
	}

	@Override
	public String description(){
		return Messages.get(this, kind.key() + "_desc") + (life >= 0 ? "\n\n" + Messages.get(this, "life", life) : "");
	}

	@Override
	public int attackSkill( Char target ){
		return 12 + (Dungeon.hero == null ? 1 : Dungeon.hero.lvl) + staffLvl;
	}

	@Override
	public float attackDelay(){
		return super.attackDelay() * kind.delay;
	}

	@Override
	public int damageRoll(){
		Hero hero = Dungeon.hero;
		int heroLvl = hero == null ? 1 : hero.lvl;
		float dmg = Random.NormalIntRange(kind.damageMin(staffLvl, heroLvl), kind.damageMax(staffLvl, heroLvl));
		//they fight better when led with a staff in hand
		if (hero != null && !guest && !(hero.belongings.weapon() instanceof SummonStaff)) dmg *= 0.6f;
		if (kind == Summon.GOO && trick <= 0) dmg *= 2;
		return Math.round(dmg);
	}

	@Override
	public int drRoll(){
		return super.drRoll() + Random.NormalIntRange(0, Math.round(kind.health * (kind.tier + staffLvl)));
	}

	@Override
	public int attackProc( Char enemy, int damage ){
		damage = ModClasses.minionHit(enemy, super.attackProc(enemy, damage));
		//the staff's enchantment works through its summons
		Hero hero = Dungeon.hero;
		if (hero != null && hero.belongings.weapon() instanceof SummonStaff && ((SummonStaff) hero.belongings.weapon()).kind() == kind){
			damage = hero.belongings.weapon().proc(this, enemy, damage);
		}
		switch (kind){
			case SLIME:
				if (Random.Int(3) == 0) Buff.prolong(enemy, Slow.class, 3f);
				break;
			case FROST:
				Buff.affect(enemy, Chill.class, 3f);
				break;
			case WIZARD:
				if (Random.Int(2) == 0) hex(enemy);
				break;
			case GOO:
				//every third blow is a heavy one
				if (trick <= 0){
					trick = 3;
					if (enemy.sprite != null && enemy.sprite.visible) enemy.sprite.burst(0xFF000000, 5);
				}
				trick--;
				break;
			case STORM:
				arc(enemy, damage);
				break;
			default:
		}
		return damage;
	}

	private void hex( Char enemy ){
		switch (Random.Int(4)){
			case 0: Buff.prolong(enemy, Weakness.class, 5f); break;
			case 1: Buff.prolong(enemy, Vulnerable.class, 5f); break;
			case 2: Buff.prolong(enemy, Cripple.class, 3f); break;
			case 3: Buff.prolong(enemy, Hex.class, 5f); break;
		}
	}

	//half the damage to everyone hostile next to the target
	private void arc( Char enemy, int damage ){
		for (int n : PathFinder.NEIGHBOURS8){
			Char other = Actor.findChar(enemy.pos + n);
			if (other == null || other.alignment != Alignment.ENEMY || !other.isAlive()) continue;
			if (sprite != null && sprite.parent != null && other.sprite != null && Dungeon.level.heroFOV[other.pos]){
				sprite.parent.add(new Lightning(enemy.sprite.center(), other.sprite.center(), null));
			}
			other.damage(Math.max(1, damage / 2), new Electricity());
		}
	}

	//------------------------------------------------------------------
	// attacks from a distance

	private boolean canShoot( Char enemy ){
		if (enemy == null || kind.range <= 1 || kind.damage == 0) return false;
		int d = Dungeon.level.distance(pos, enemy.pos);
		return d > 1 && d <= kind.range && new Ballistica(pos, enemy.pos, Ballistica.MAGIC_BOLT).collisionPos == enemy.pos;
	}

	@Override
	protected boolean canAttack( Char enemy ){
		return kind.damage > 0 && (super.canAttack(enemy) || canShoot(enemy));
	}

	private int bolt(){
		switch (kind){
			case GNOLL:  return MagicMissile.EARTH;
			case SENTRY: return MagicMissile.MAGIC_MISSILE;
			case WIZARD: return MagicMissile.SHADOW;
			case IMP:    return MagicMissile.SHAMAN_PURPLE;
			default:     return MagicMissile.ELMO;
		}
	}

	@Override
	protected boolean doAttack( final Char enemy ){
		if (!canShoot(enemy)) return super.doAttack(enemy);
		if (sprite == null || enemy.sprite == null || sprite.parent == null || !(sprite.visible || enemy.sprite.visible)){
			shoot(enemy);
			return true;
		}
		sprite.turnTo(pos, enemy.pos);
		final Callback hit = new Callback(){
			@Override
			public void call(){
				shoot(enemy);
				next();
			}
		};
		if (kind == Summon.STORM){
			sprite.parent.add(new Lightning(sprite.center(), enemy.sprite.center(), hit));
			Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
		} else {
			MagicMissile.boltFromChar(sprite.parent, bolt(), sprite, enemy.pos, hit);
			Sample.INSTANCE.play(Assets.Sounds.ZAP, 0.6f);
		}
		return false;
	}

	private void shoot( Char enemy ){
		spend(attackDelay());
		if (enemy.isAlive()) attack(enemy);
	}

	//------------------------------------------------------------------
	// every turn

	@Override
	protected boolean act(){
		Hero hero = Dungeon.hero;
		if (life >= 0 && life-- == 0){
			fade();
			return true;
		}
		if (life < 0 && hero != null && check-- <= 0){
			check = 10;
			SummonStaff staff = SummonStaff.carried(hero, kind);
			if (staff == null && !hero.belongings.lostInventory()){
				GLog.i(Messages.get(this, "no_staff", name()));
				fade();
				return true;
			}
			if (staff != null) strength(staff.buffedLvl());
		}
		//all of it back in about 150 turns
		if (life < 0 && HP < HT && (regen += HT / 150f) >= 1){
			HP = Math.min(HT, HP + (int) regen);
			regen -= (int) regen;
		}
		if (kind != Summon.GOO){
			if (trick > 0) trick--;
			else if (paralysed <= 0 && trick()) return true;
		}
		return super.act();
	}

	//true if the trick took its turn
	private boolean trick(){
		switch (kind){
			case SHEEP: {
				//bleats: nearby enemies come for it
				trick = 4;
				boolean any = false;
				for (Mob m : Dungeon.level.mobs){
					if (m.alignment == Alignment.ENEMY && m.state != m.SLEEPING && m.state != m.PASSIVE
							&& Dungeon.level.distance(pos, m.pos) <= 4 && fieldOfView != null && fieldOfView[m.pos]){
						m.aggro(this);
						any = true;
					}
				}
				if (any && sprite != null && sprite.visible) sprite.showStatus(CharSprite.NEUTRAL, Messages.get(this, "bleat"));
				return false;
			}
			case ROSE: {
				if (nearestEnemy(kind.range) == null || others(Summon.WRAITH) >= 3) return false;
				int cell = QuestNPC.freeNeighbour(Dungeon.level, pos);
				if (cell < 0) return false;
				trick = 6;
				appear(Summon.WRAITH, staffLvl, cell);
				spend(TICK);
				return true;
			}
			case ROBOT: {
				Char foe = nearestEnemy(5);
				if (foe == null || Dungeon.level.adjacent(pos, foe.pos) || !pull(foe)) return false;
				trick = 8;
				spend(TICK);
				return true;
			}
			case IMP: {
				if (others(Summon.IMPLING) >= 2) return false;
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
					if (m.alignment != Alignment.ENEMY || m.HP * 3 > m.HT || !m.isAlive()
							|| Char.hasProp(m, Property.BOSS) || Char.hasProp(m, Property.MINIBOSS) || Char.hasProp(m, Property.IMMOVABLE)
							|| Dungeon.level.distance(pos, m.pos) > kind.range || fieldOfView == null || !fieldOfView[m.pos]) continue;
					trick = 15;
					int cell = m.pos;
					m.die(this);
					if (Actor.findChar(cell) == null) appear(Summon.IMPLING, staffLvl, cell);
					if (Dungeon.level.heroFOV[cell]) CellEmitter.get(cell).burst(ShadowParticle.UP, 10);
					spend(TICK);
					return true;
				}
				return false;
			}
			default:
				return false;
		}
	}

	private int others( Summon k ){
		int n = 0;
		for (Mob m : Dungeon.level.mobs) if (m instanceof SummonedMinion && ((SummonedMinion) m).kind == k && m.isAlive()) n++;
		return n;
	}

	private Char nearestEnemy( int range ){
		Char best = null;
		int dist = range + 1;
		for (Mob m : Dungeon.level.mobs){
			if (m.alignment != Alignment.ENEMY || m.state == m.PASSIVE || !m.isAlive() || m.invisible > 0
					|| fieldOfView == null || !fieldOfView[m.pos]) continue;
			int d = Dungeon.level.distance(pos, m.pos);
			if (d < dist){
				dist = d;
				best = m;
			}
		}
		return best;
	}

	//drags an enemy next to this one, like the prison guards do
	private boolean pull( final Char foe ){
		if (Char.hasProp(foe, Property.IMMOVABLE) || Char.hasProp(foe, Property.BOSS)) return false;
		Ballistica chain = new Ballistica(pos, foe.pos, Ballistica.PROJECTILE);
		if (chain.collisionPos != foe.pos || chain.dist < 2) return false;
		final int to = chain.path.get(1);
		if (Dungeon.level.solid[to] || Dungeon.level.pit[to] || Actor.findChar(to) != null
				|| Char.hasProp(foe, Property.LARGE) && !Dungeon.level.openSpace[to]) return false;
		final int from = foe.pos;
		if (sprite != null && sprite.parent != null && foe.sprite != null && (sprite.visible || foe.sprite.visible)){
			sprite.parent.add(new Chains(sprite.center(), foe.sprite.destinationCenter(), Effects.Type.CHAIN, null));
			Sample.INSTANCE.play(Assets.Sounds.CHAINS);
			Actor.add(new Pushing(foe, from, to));
		} else if (foe.sprite != null){
			foe.sprite.place(to);
		}
		foe.pos = to;
		Dungeon.level.occupyCell(foe);
		if (foe instanceof Mob) ((Mob) foe).aggro(this);
		Buff.prolong(foe, Cripple.class, 2f);
		return true;
	}

	@Override
	protected boolean getCloser( int target ){
		return !kind.planted() && super.getCloser(target);
	}

	@Override
	protected boolean getFurther( int target ){
		return !kind.planted() && super.getFurther(target);
	}

	//tapping a planted one takes it back, so that it never blocks a corridor
	@Override
	public boolean interact( Char c ){
		if (!kind.planted() || c != Dungeon.hero) return super.interact(c);
		GLog.i(Messages.get(this, "taken_back", name()));
		fade();
		return true;
	}

	//leaves without counting as a death
	public void fade(){
		destroy();
		if (sprite != null){
			if (sprite.parent != null && sprite.visible) CellEmitter.get(pos).burst(Speck.factory(Speck.WOOL), 5);
			sprite.killAndErase();
		}
	}

	@Override
	public void die( Object cause ){
		if (kind == Summon.SKELETON && Dungeon.level != null){
			//bursts like SPD's skeletons do, but only hurts enemies
			int heroLvl = Dungeon.hero == null ? 1 : Dungeon.hero.lvl;
			for (int n : PathFinder.NEIGHBOURS8){
				Char ch = Actor.findChar(pos + n);
				if (ch != null && ch.alignment == Alignment.ENEMY && ch.isAlive()){
					ch.damage(Math.max(0, kind.damageMax(staffLvl, heroLvl) - ch.drRoll()), this);
				}
			}
			if (Dungeon.level.heroFOV[pos]) Sample.INSTANCE.play(Assets.Sounds.BONES);
		}
		super.die(cause);
	}

	private static final String KIND = "kind", LVL = "staff_lvl", LIFE = "life", TRICK = "trick", GUEST = "guest";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle(bundle);
		bundle.put(KIND, kind);
		bundle.put(LVL, staffLvl);
		bundle.put(LIFE, life);
		bundle.put(TRICK, trick);
		bundle.put(GUEST, guest);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		setKind(bundle.getEnum(KIND, Summon.class));
		super.restoreFromBundle(bundle);
		staffLvl = bundle.getInt(LVL);
		defenseSkill = kind.planted() || Dungeon.hero == null ? 0 : 5 + Dungeon.hero.lvl;
		life = bundle.getInt(LIFE);
		trick = bundle.getInt(TRICK);
		guest = bundle.getBoolean(GUEST);
	}
}
