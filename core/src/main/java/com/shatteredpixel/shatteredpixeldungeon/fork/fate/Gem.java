package com.shatteredpixel.shatteredpixeldungeon.fork.fate;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.elements.ElementWeakness;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.WeakHashMap;

/**
 * Gems you set into a weapon or armor (an idea from FATE). Every weapon and armor has one
 * socket; a gem in a weapon adds an effect to your hits, in armor it protects you.
 * Setting a new gem replaces (and destroys) the old one. Sprites: Darkest Pixel Dungeon's
 * seed stones (GPL-3.0, by egoal).
 */
public abstract class Gem extends Item {

	public static final String AC_SOCKET = "SOCKET";
	public static final float DROP_CHANCE = 0.01f;

	{
		stackable = true;
		defaultAction = AC_SOCKET;
	}

	public enum Kind {
		RUBY, SAPPHIRE, EMERALD, TOPAZ, AMETHYST
	}

	public abstract Kind kind();

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_SOCKET);
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute(hero, action);
		if (action.equals(AC_SOCKET)){
			GameScene.selectItem(selector);
		}
	}

	private final WndBag.ItemSelector selector = new WndBag.ItemSelector() {
		@Override
		public String textPrompt() {
			return Messages.get(Gem.class, "prompt");
		}

		@Override
		public boolean itemSelectable( Item item ) {
			return item instanceof Weapon || item instanceof Armor;
		}

		@Override
		public void onSelect( Item item ) {
			if (item == null) return;
			Hero hero = Dungeon.hero;
			Kind old = socketed(item);
			detach(hero.belongings.backpack);
			SOCKETS.put(item, kind());
			hero.sprite.operate(hero.pos);
			hero.spend(1f);
			hero.busy();
			Sample.INSTANCE.play(Assets.Sounds.EVOKE);
			hero.sprite.emitter().burst(Speck.factory(Speck.STAR), 6);
			if (old != null) GLog.w(Messages.get(Gem.class, "replaced", name(old)));
			GLog.p(Messages.get(Gem.class, "socketed", name(kind()), item.name()));
			updateQuickslot();
		}
	};

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public int value() {
		return 60 * quantity;
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc") + "\n\n"
				+ Messages.get(Gem.class, "weapon_effect", Messages.get(Gem.class, "w_" + kind().name().toLowerCase())) + "\n"
				+ Messages.get(Gem.class, "armor_effect", Messages.get(Gem.class, "a_" + kind().name().toLowerCase()));
	}

	public static String name( Kind k ){
		return Messages.get(Gem.class, "n_" + k.name().toLowerCase());
	}

	public static Gem randomGem(){
		switch (Random.Int(5)){
			case 0: return new Ruby();
			case 1: return new Sapphire();
			case 2: return new Emerald();
			case 3: return new Topaz();
			default: return new Amethyst();
		}
	}

	public static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.GEMS);
	}

	//------- sockets, kept per item and saved with it through ForkHooks -------

	private static final WeakHashMap<Item, Kind> SOCKETS = new WeakHashMap<>();
	private static final String SOCKET_KEY = "fork_gem";

	public static Kind socketed( Item item ){
		return item == null ? null : SOCKETS.get(item);
	}

	public static void store( Item item, Bundle bundle ){
		Kind k = SOCKETS.get(item);
		if (k != null) bundle.put(SOCKET_KEY, k.name());
	}

	public static void restore( Item item, Bundle bundle ){
		if (bundle.contains(SOCKET_KEY)){
			try {
				SOCKETS.put(item, Kind.valueOf(bundle.getString(SOCKET_KEY)));
			} catch (IllegalArgumentException e){
				//unknown gem from a newer version: drop it
			}
		}
	}

	//extra line for the weapon or armor description
	public static String info( Item item ){
		Kind k = socketed(item);
		if (k == null || !on()) return "";
		String effect = Messages.get(Gem.class, (item instanceof Armor ? "a_" : "w_") + k.name().toLowerCase());
		return "\n\n" + Messages.get(Gem.class, "info", name(k), effect);
	}

	//Hero.attackProc: weapon gems
	public static int attackProc( Hero hero, Char enemy, int damage ){
		if (!on()) return damage;
		Kind k = socketed(hero.belongings.weapon());
		if (k == null || enemy == null || !enemy.isAlive()) return damage;
		switch (k){
			case RUBY:
				if (Random.Int(7) == 0 && !Dungeon.level.water[enemy.pos]) Buff.affect(enemy, Burning.class).reignite(enemy);
				break;
			case SAPPHIRE:
				if (Random.Int(5) == 0) Buff.prolong(enemy, Chill.class, 3f);
				break;
			case EMERALD:
				if (Random.Int(5) == 0) Buff.affect(enemy, Poison.class).extend(2 + Dungeon.scalingDepth() / 3);
				break;
			case TOPAZ:
				if (Random.Int(5) == 0){
					damage += Random.NormalIntRange(1, 3 + Dungeon.scalingDepth() / 3);
					if (enemy.sprite != null) enemy.sprite.centerEmitter().burst(SparkParticle.FACTORY, 4);
				}
				break;
			case AMETHYST:
				if (Random.Int(4) == 0 && hero.HP < hero.HT){
					int heal = Math.max(1, damage / 5);
					hero.HP = Math.min(hero.HT, hero.HP + heal);
					hero.sprite.showStatus(CharSprite.POSITIVE, Integer.toString(heal));
				}
				break;
		}
		return damage;
	}

	//Hero.damage: armor gems soften one kind of harm
	public static int incomingDamage( Hero hero, int dmg, Object src ){
		if (!on() || dmg <= 0) return dmg;
		Kind k = socketed(hero.belongings.armor());
		if (k == null) return dmg;
		ElementWeakness.Element e = ElementWeakness.Element.of(src);
		switch (k){
			case RUBY:     if (e == ElementWeakness.Element.FIRE)  return Math.round(dmg * 0.7f); break;
			case SAPPHIRE: if (e == ElementWeakness.Element.FROST) return Math.round(dmg * 0.7f); break;
			case TOPAZ:    if (e == ElementWeakness.Element.SHOCK) return Math.round(dmg * 0.7f); break;
			case EMERALD:
				if (e == ElementWeakness.Element.GAS || src instanceof Poison) return Math.round(dmg * 0.7f);
				break;
			case AMETHYST:
				//shaves a little off every blow from a creature
				if (src instanceof Mob) return Math.max(0, dmg - Random.NormalIntRange(0, 2));
				break;
		}
		return dmg;
	}

	public static class Ruby extends Gem {
		{ image = ItemSpriteSheet.FORK_GEM_RUBY; }
		@Override public Kind kind() { return Kind.RUBY; }
	}

	public static class Sapphire extends Gem {
		{ image = ItemSpriteSheet.FORK_GEM_SAPPHIRE; }
		@Override public Kind kind() { return Kind.SAPPHIRE; }
	}

	public static class Emerald extends Gem {
		{ image = ItemSpriteSheet.FORK_GEM_EMERALD; }
		@Override public Kind kind() { return Kind.EMERALD; }
	}

	public static class Topaz extends Gem {
		{ image = ItemSpriteSheet.FORK_GEM_TOPAZ; }
		@Override public Kind kind() { return Kind.TOPAZ; }
	}

	public static class Amethyst extends Gem {
		{ image = ItemSpriteSheet.FORK_GEM_AMETHYST; }
		@Override public Kind kind() { return Kind.AMETHYST; }
	}
}
