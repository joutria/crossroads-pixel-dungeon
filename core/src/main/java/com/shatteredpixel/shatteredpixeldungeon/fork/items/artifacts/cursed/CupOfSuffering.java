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

package com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.cursed;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BloodParticle;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.Extras;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.DarkestArtifact;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.ChaliceOfBlood;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.WeakHashMap;

/** From Cursed Pixel Dungeon: gathers the blood of what you wound, and gives it back as health. */
public class CupOfSuffering extends DarkestArtifact {

	private float blood = 0;
	//once poured into a chalice of blood, the cup fills only from the hero's own wounds
	private boolean poured = false;

	public static final String AC_POUR = "POUR";

	{
		image = ForkItemSprites.FORK_CUP_SUFFERING;
		levelCap = 10;
		charge = 0;
		chargeCap = 100;
	}

	//the cup never holds more than part of the hero's health, so it stays useful but never replaces potions
	private int room(){
		int ht = Dungeon.hero == null ? 20 : Dungeon.hero.HT;
		return Math.round(ht * (0.15f + 0.025f * level()));
	}

	private int share(){
		return 10 + level();
	}

	//filled by fighting, not by time
	@Override
	public void charge( Hero target, float amount ){
		fill(amount * room() / 50f);
	}

	@Override protected float turnsPerCharge(){ return 1_000_000f; }
	@Override protected int useCost(){ return 20; }

	private void fill( float amount ){
		blood = Math.min(room(), blood + amount);
		charge = Math.min(100, Math.round(100 * blood / room()));
		updateQuickslot();
	}

	//Extras.attackProc
	public static void wounded( Hero hero, Char enemy, int damage ){
		if (damage <= 0 || Char.hasProp(enemy, Char.Property.INORGANIC) || Char.hasProp(enemy, Char.Property.UNDEAD)) return;
		CupOfSuffering cup = Extras.worn(hero, CupOfSuffering.class);
		if (cup != null && !cup.poured) cup.fill(Math.min(damage, enemy.HP) * cup.share() / 100f);
	}

	//ForkHooks.heroDamaged: a cup that was poured into the chalice fills from the hero's own wounds
	public static void ownWounds( Hero hero, int damage ){
		if (damage <= 0) return;
		CupOfSuffering cup = Extras.worn(hero, CupOfSuffering.class);
		if (cup != null && cup.poured) cup.fill(damage * cup.share() / 100f);
	}

	//------------------------------------------------------------------
	// pouring the cup: the blood pays the chalice of blood's next upgrade instead of the hero's health

	private static ChaliceOfBlood chalice( Hero hero ){
		for (Item i : new Item[]{ hero.belongings.artifact(), hero.belongings.misc() }){
			if (i instanceof ChaliceOfBlood && !i.cursed && i.level() < ((ChaliceOfBlood) i).levelCap()) return (ChaliceOfBlood) i;
		}
		return null;
	}

	//what a prick of the chalice costs at a level, on average (ChaliceOfBlood's own numbers)
	public static int prickCost( int lvl ){
		int min = (int) Math.ceil(3 + 2.5f * (lvl * lvl));
		int max = (int) Math.floor(7 + 3.5f * (lvl * lvl));
		return (min + max) / 2;
	}

	@Override
	public ArrayList<String> actions( Hero hero ){
		ArrayList<String> actions = super.actions(hero);
		if (isEquipped(hero) && blood >= 1 && chalice(hero) != null && hero.buff(MagicImmune.class) == null) actions.add(AC_POUR);
		return actions;
	}

	@Override
	public String actionName( String action, Hero hero ){
		if (action.equals(AC_POUR)) return Messages.get(this, "ac_pour");
		return super.actionName(action, hero);
	}

	@Override
	public void execute( Hero hero, String action ){
		super.execute(hero, action);
		if (action.equals(AC_POUR)) pour(hero);
	}

	public boolean pour( Hero hero ){
		ChaliceOfBlood chalice = chalice(hero);
		if (chalice == null || !isEquipped(hero) || blood < 1) return false;
		int cost = prickCost(chalice.level());
		int rest = Math.max(0, cost - Math.round(blood));
		if (rest >= hero.HP){
			GLog.w(Messages.get(this, "pour_short", Math.round(blood), cost));
			return false;
		}
		blood = Math.max(0, blood - cost);
		poured = true;
		fill(0);
		if (rest > 0) hero.damage(rest, chalice);
		chalice.upgrade();
		bind(chalice);
		if (hero.sprite != null){
			hero.sprite.operate(hero.pos);
			hero.sprite.emitter().burst(BloodParticle.BURST, 12);
		}
		Sample.INSTANCE.play(Assets.Sounds.CURSED);
		GLog.n(Messages.get(this, "poured", chalice.name()));
		hero.spendAndNext(1f);
		updateQuickslot();
		return true;
	}

	//a chalice that drank from the cup can't be taken off. Kept per item and saved with it through ForkHooks
	private static final WeakHashMap<Item, Boolean> BOUND = new WeakHashMap<>();
	private static final String BOUND_KEY = "fork_bloodbound";

	public static void bind( Item item ){
		BOUND.put(item, true);
	}

	public static boolean bound( Item item ){
		return BOUND.containsKey(item);
	}

	public static void store( Item item, Bundle bundle ){
		if (bound(item)) bundle.put(BOUND_KEY, true);
	}

	public static void restore( Item item, Bundle bundle ){
		if (bundle.contains(BOUND_KEY) && bundle.getBoolean(BOUND_KEY)) bind(item);
	}

	//EquipableItem.doUnequip: true if the item stays on, as a cursed one does
	public static boolean staysOn( Hero hero, Item item ){
		if (!bound(item) || hero.buff(MagicImmune.class) != null || hero.belongings.lostInventory()) return false;
		GLog.w(Messages.get(CupOfSuffering.class, "bound"));
		return true;
	}

	@Override
	protected boolean use( Hero hero, Integer cell ){
		if (hero.HP >= hero.HT){
			GLog.w(Messages.get(this, "healthy"));
			return false;
		}
		int heal = Math.min(Math.max(1, Math.round(blood)), hero.HT - hero.HP);
		hero.HP += heal;
		hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal), FloatingText.HEALING);
		hero.sprite.emitter().burst(BloodParticle.BURST, 8);
		Sample.INSTANCE.play(Assets.Sounds.DRINK);
		blood = 0;
		hero.sprite.operate(hero.pos);
		hero.spendAndNext(1f);
		return true;
	}

	@Override
	protected void spendCharge(){
		super.spendCharge();
		charge = 0;
	}

	@Override
	public String desc(){
		String desc = Messages.get(this, "desc") + "\n\n" + Messages.get(this, "stats", Math.round(blood), room(), share());
		return desc + "\n\n" + Messages.get(this, poured ? "desc_poured" : "desc_pour");
	}

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle(bundle);
		bundle.put("blood", blood);
		if (poured) bundle.put("poured", true);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle(bundle);
		blood = bundle.getFloat("blood");
		poured = bundle.getBoolean("poured");
	}
}
