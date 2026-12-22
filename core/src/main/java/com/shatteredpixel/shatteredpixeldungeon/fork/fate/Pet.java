package com.shatteredpixel.shatteredpixeldungeon.fork.fate;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.DirectableAlly;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.ForkMobSprite;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.Salamander;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BatSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CrabSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SpinnerSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

/**
 * The Tamer's pet (an idea from FATE): a sewer rat that fights beside you, follows you
 * between floors and grows with your level. Feed it fish to change its shape for a while:
 * a crab (tough), a bat (fast, drinks blood), a salamander (sets foes on fire) or a spider
 * (cripples foes). A golden fish makes the current shape stay for good.
 */
public class Pet extends DirectableAlly {

	public enum Form {
		RAT, CRAB, BAT, SALAMANDER, SPIDER, SNAKE
	}

	public static final int TRANSFORM_TIME = 250;

	{
		spriteClass = RatSprite.class;
		HP = HT = 20;
		defenseSkill = 5;
	}

	private Form form = Form.RAT;
	//the shape it goes back to when a fish's change wears off (a bought pet keeps its own species)
	private Form baseForm = Form.RAT;
	//turns left in the current shape; -1 means it stays
	private int formTimer = -1;
	private int lvl = 0;

	public Form form(){
		return form;
	}

	//scales with the hero's level and keeps the same share of health
	public void scale(){
		int heroLvl = Dungeon.hero == null ? 1 : Dungeon.hero.lvl;
		float ratio = HT > 0 ? HP / (float)HT : 1f;
		lvl = heroLvl;
		int ht = 15 + 4*lvl;
		if (form == Form.CRAB) ht = Math.round(ht * 1.3f);
		if (form == Form.BAT) ht = Math.round(ht * 0.8f);
		if (ht != HT){
			HT = ht;
			HP = Math.max(1, Math.round(HT * ratio));
		}
		defenseSkill = 4 + lvl + (form == Form.BAT ? 4 : 0) + (form == Form.SNAKE ? 6 : 0);
		flying = form == Form.BAT;
		baseSpeed = form == Form.BAT ? 2f : 1f;
	}

	@Override
	protected boolean act() {
		scale();
		if (formTimer > 0){
			formTimer--;
			if (formTimer == 0){
				formTimer = -1;
				setForm(baseForm, -1);
				if (Dungeon.level.heroFOV[pos]) GLog.i(Messages.get(Pet.class, "back_to", name()));
			}
		}
		return super.act();
	}

	@Override
	public int attackSkill( Char target ) {
		return 10 + lvl;
	}

	@Override
	public int damageRoll() {
		int min = 1 + lvl/3, max = 4 + lvl;
		if (form == Form.CRAB) max = Math.round(max * 0.9f);
		if (form == Form.SALAMANDER) max = Math.round(max * 1.15f);
		return Random.NormalIntRange(min, max);
	}

	@Override
	public int drRoll() {
		int dr = super.drRoll() + Random.NormalIntRange(0, lvl/5);
		if (form == Form.CRAB) dr += Random.NormalIntRange(lvl/4, lvl/2 + 1);
		return dr;
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc(enemy, damage);
		switch (form){
			case BAT:
				if (HP < HT){
					int heal = Math.max(1, damage / 3);
					HP = Math.min(HT, HP + heal);
					if (sprite != null && sprite.visible) sprite.emitter().burst(Speck.factory(Speck.HEALING), 1);
				}
				break;
			case SALAMANDER:
				if (Random.Int(3) == 0 && !Dungeon.level.water[enemy.pos]) Buff.affect(enemy, Burning.class).reignite(enemy);
				break;
			case SPIDER:
				if (Random.Int(3) == 0) Buff.prolong(enemy, Cripple.class, 3f);
				break;
			case SNAKE:
				if (Random.Int(3) == 0) Buff.affect(enemy, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison.class).set(2 + lvl/3);
				break;
			default:
		}
		return damage;
	}

	@Override
	public boolean isImmune( Class effect ) {
		if (form == Form.SALAMANDER && (effect == Burning.class || effect == Fire.class)) return true;
		return super.isImmune(effect);
	}

	//changes shape; turns = -1 keeps it for good
	public void setForm( Form f, int turns ){
		form = f;
		if (turns < 0) baseForm = f;
		formTimer = turns;
		spriteClass = spriteFor(f);
		scale();
		if (sprite != null && sprite.parent != null){
			CharSprite old = sprite;
			old.killAndErase();
			sprite = null;
			GameScene.addSprite(this);
			if (sprite != null){
				sprite.emitter().burst(Speck.factory(Speck.STAR), 8);
			}
		}
	}

	public static Class<? extends CharSprite> spriteFor( Form f ){
		switch (f){
			case CRAB:       return CrabSprite.class;
			case BAT:        return BatSprite.class;
			case SALAMANDER: return Salamander.Sprite.class;
			case SPIDER:     return SpinnerSprite.class;
			case SNAKE:      return com.shatteredpixel.shatteredpixeldungeon.sprites.SnakeSprite.class;
			case RAT: default: return RatSprite.class;
		}
	}

	//pets on this floor (you can have up to two: the Tamer's rat and one bought from her)
	public static int count(){
		int n = 0;
		if (Dungeon.level == null) return 0;
		for (Mob m : Dungeon.level.mobs) if (m instanceof Pet && m.isAlive()) n++;
		return n + com.shatteredpixel.shatteredpixeldungeon.fork.allies.PetFlight.fledCount();
	}

	//a pet bought from the Tamer: born in its own shape, for good
	public static Pet ofSpecies( Form f ){
		Pet p = new Pet();
		p.setForm(f, -1);
		p.scale();
		p.HP = p.HT;
		return p;
	}

	//the pet on this floor, or null
	public static Pet find(){
		if (Dungeon.level == null) return null;
		for (Mob m : Dungeon.level.mobs){
			if (m instanceof Pet && m.isAlive()) return (Pet) m;
		}
		return null;
	}

	@Override
	public String name() {
		return Messages.get(Pet.class, "name_" + form.name().toLowerCase());
	}

	@Override
	public String description() {
		String d = Messages.get(Pet.class, "desc_" + form.name().toLowerCase());
		if (form != baseForm || form != Form.RAT){
			d += "\n\n" + (formTimer < 0 ? Messages.get(Pet.class, "for_good")
					: Messages.get(Pet.class, "turns_left", formTimer));
		}
		return d;
	}

	@Override
	public void die( Object cause ) {
		if (com.shatteredpixel.shatteredpixeldungeon.fork.allies.PetFlight.tryFlee(this, cause)) return; //fork: seasoned pets run away instead
		super.die(cause);
		GLog.n(Messages.get(Pet.class, "died"));
	}

	private static final String FORM = "form", TIMER = "form_timer", LVL = "lvl";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(FORM, form.name());
		bundle.put(TIMER, formTimer);
		bundle.put(LVL, lvl);
		bundle.put("base_form", baseForm.name());
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		try {
			form = Form.valueOf(bundle.getString(FORM));
		} catch (Exception e){
			form = Form.RAT;
		}
		formTimer = bundle.getInt(TIMER);
		try {
			baseForm = bundle.contains("base_form") ? Form.valueOf(bundle.getString("base_form")) : Form.RAT;
		} catch (Exception e){
			baseForm = Form.RAT;
		}
		lvl = bundle.getInt(LVL);
		spriteClass = spriteFor(form);
		flying = form == Form.BAT;
	}

	//Darkest Pixel Dungeon's pet rat (GPL-3.0, by egoal)
	public static class RatSprite extends ForkMobSprite {
		public RatSprite(){
			super();
			setup("custom/dpd_pet.png", 16, 16, f(0, 1, 2, 1), 3, f(3, 4, 5, 6), f(3, 4, 0), f(0));
		}
	}
}
