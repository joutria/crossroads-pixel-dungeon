package com.shatteredpixel.shatteredpixeldungeon.fork.alchemy;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.Gem;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.Sockets;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import java.util.ArrayList;

/** A gem dissolved in goo: for some hits, your melee weapon has that gem's effect without using a socket. */
public class BladeOil extends Item {

	public static final String AC_APPLY = "APPLY";
	public static final int HITS = 50;
	//works like a polished gem
	public static final int STRENGTH = 2;

	private Gem.Kind kind = Gem.Kind.RUBY;

	{
		image = ForkItemSprites.FORK_BLADE_OIL;
		stackable = true;
		defaultAction = AC_APPLY;
	}

	public static BladeOil of( Gem.Kind kind ){
		BladeOil oil = new BladeOil();
		oil.kind(kind);
		return oil;
	}

	private void kind( Gem.Kind k ){
		kind = k;
		image = ForkItemSprites.FORK_BLADE_OIL + k.ordinal();
	}

	public Gem.Kind kind(){
		return kind;
	}

	@Override
	public ArrayList<String> actions( Hero hero ){
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_APPLY);
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ){
		super.execute(hero, action);
		if (!action.equals(AC_APPLY)) return;
		if (!(hero.belongings.weapon() instanceof MeleeWeapon)){
			GLog.w(Messages.get(this, "no_weapon"));
			return;
		}
		//the weapon already does this, the oil would be wasted
		if (Sockets.strength(hero.belongings.weapon(), kind) > 0){
			GLog.w(Messages.get(this, "has_gem", Gem.name(kind)));
			return;
		}
		detach(hero.belongings.backpack);
		Buff.affect(hero, Oiled.class).set(kind);
		GLog.p(Messages.get(this, "applied", hero.belongings.weapon().name()));
		Sample.INSTANCE.play(Assets.Sounds.DRINK);
		hero.sprite.operate(hero.pos);
		hero.spendAndNext(1f);
	}

	//Sockets.attackProc: after the weapon's own gems
	public static int attackProc( Hero hero, Char enemy, int damage ){
		Oiled oil = hero.buff(Oiled.class);
		if (oil == null || !(hero.belongings.weapon() instanceof MeleeWeapon)
				|| hero.belongings.attackingWeapon() != hero.belongings.weapon()) return damage;
		//never on top of a gem of the same kind
		if (Sockets.strength(hero.belongings.weapon(), oil.kind) == 0){
			damage = Sockets.proc(hero, enemy, damage, oil.kind, STRENGTH, false);
		}
		oil.hit();
		return damage;
	}

	@Override
	public boolean isSimilar( Item item ){
		return super.isSimilar(item) && ((BladeOil) item).kind == kind;
	}

	@Override
	public boolean isUpgradable(){
		return false;
	}

	@Override
	public boolean isIdentified(){
		return true;
	}

	@Override
	public String name(){
		return Messages.get(this, "name_of", Gem.name(kind));
	}

	@Override
	public String desc(){
		return Messages.get(this, "desc", HITS) + "\n\n" + Messages.capitalize(Sockets.effectText(false, kind, STRENGTH, false));
	}

	@Override
	public int value(){
		return 30 * quantity;
	}

	private static final String KIND = "kind";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle(bundle);
		bundle.put(KIND, kind);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle(bundle);
		if (bundle.contains(KIND)) kind(bundle.getEnum(KIND, Gem.Kind.class));
	}

	/** The oil on the hero's weapon. A new one replaces it. */
	public static class Oiled extends Buff {

		Gem.Kind kind = Gem.Kind.RUBY;
		int left = HITS;

		{
			type = buffType.POSITIVE;
			announced = true;
		}

		void set( Gem.Kind k ){
			kind = k;
			left = HITS;
		}

		void hit(){
			if (--left <= 0){
				detach();
				GLog.i(Messages.get(this, "over"));
			}
			BuffIndicator.refreshHero();
		}

		public int left(){
			return left;
		}

		@Override
		public boolean act(){
			spend(TICK);
			return true;
		}

		@Override
		public int icon(){
			return BuffIndicator.WEAPON;
		}

		@Override
		public void tintIcon( Image icon ){
			icon.hardlight(Sockets.color(kind) & 0xFFFFFF);
		}

		@Override
		public float iconFadePercent(){
			return 1f - left / (float) HITS;
		}

		@Override
		public String iconTextDisplay(){
			return Integer.toString(left);
		}

		@Override
		public String desc(){
			return Messages.get(this, "desc", Sockets.effectText(false, kind, STRENGTH, false), left);
		}

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put(KIND, kind);
			bundle.put("left", left);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			kind = bundle.getEnum(KIND, Gem.Kind.class);
			left = bundle.getInt("left");
		}
	}
}
