package com.shatteredpixel.shatteredpixeldungeon.fork.fate;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.List;

/**
 * Gems you set into the sockets of a weapon or armor (an idea from FATE).
 * Each gem has a grade: rough (1), polished (2) or flawless (3). Three gems of the same
 * kind and grade fuse into one of the next grade. A gem in a weapon adds an effect to
 * your hits, in armor it protects you; see Sockets for numbers and socket counts.
 * Setting a gem never removes the enchantment, glyph or upgrades of the item.
 * Sprites: Darkest Pixel Dungeon's seed stones (GPL-3.0, by egoal).
 */
public abstract class Gem extends Item {

	public static final String AC_SOCKET   = "SOCKET";
	public static final String AC_FUSE     = "FUSE";
	public static final String AC_UNSOCKET = "UNSOCKET";
	public static final String AC_SOCKET_GEM = "SOCKET_GEM"; //from the weapon or armor
	public static final float DROP_CHANCE = 0.01f;
	public static final int MAX_GRADE = 3;

	public int grade = 1;

	{
		stackable = true;
		defaultAction = AC_SOCKET;
	}

	public enum Kind {
		RUBY, SAPPHIRE, EMERALD, TOPAZ, AMETHYST
	}

	public abstract Kind kind();

	public Gem grade( int g ){
		grade = Math.max(1, Math.min(MAX_GRADE, g));
		return this;
	}

	@Override
	public boolean isSimilar( Item item ){
		return super.isSimilar(item) && ((Gem) item).grade == grade;
	}

	@Override
	public String name() {
		return Messages.capitalize(name(kind(), grade));
	}

	@Override
	public ItemSprite.Glowing glowing() {
		if (grade >= 3) return new ItemSprite.Glowing(Sockets.color(kind()) & 0xFFFFFF, 1.2f);
		if (grade == 2) return new ItemSprite.Glowing(0xFFFFFF, 2.5f);
		return null;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_SOCKET);
		if (quantity >= 3 && grade < MAX_GRADE) actions.add(AC_FUSE);
		return actions;
	}

	@Override
	public String actionName( String action, Hero hero ) {
		if (action.equals(AC_SOCKET)) return Messages.get(Gem.class, "ac_socket");
		if (action.equals(AC_FUSE))   return Messages.get(Gem.class, "ac_fuse");
		return super.actionName(action, hero);
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute(hero, action);
		if (action.equals(AC_SOCKET)){
			GameScene.selectItem(selector);
		} else if (action.equals(AC_FUSE)){
			fuse(hero);
		}
	}

	private void fuse( Hero hero ){
		if (quantity < 3 || grade >= MAX_GRADE) return;
		Gem result = make(kind(), grade + 1);
		quantity -= 3;
		if (quantity <= 0) detachAll(hero.belongings.backpack);
		if (!result.collect()) Dungeon.level.drop(result, hero.pos).sprite.drop();
		hero.sprite.operate(hero.pos);
		hero.spend(1f);
		hero.busy();
		Sample.INSTANCE.play(Assets.Sounds.EVOKE);
		hero.sprite.emitter().burst(Speck.factory(Speck.STAR), 8);
		GLog.p(Messages.get(Gem.class, "fused", name(kind(), grade + 1)));
		updateQuickslot();
	}

	private final WndBag.ItemSelector selector = new WndBag.ItemSelector() {
		@Override
		public String textPrompt() {
			return Messages.get(Gem.class, "prompt");
		}

		@Override
		public Class<? extends com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag> preferredBag() {
			return com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings.Backpack.class;
		}

		@Override
		public boolean itemSelectable( Item item ) {
			return Sockets.hasSockets(item);
		}

		@Override
		public void onSelect( Item item ) {
			if (item == null) return;
			showSocketWindow(item);
		}
	};

	//a weapon or armor with a free socket, and a gem to put in it
	public static boolean canSocketInto( Hero hero, Item item ){
		return on() && Sockets.free(item) > 0 && hero.belongings.contains(item)
				&& hero.belongings.getItem(Gem.class) != null;
	}

	//the same as using a gem, starting from the item: with one kind of gem there is nothing to choose
	public static void socketInto( Hero hero, final Item item ){
		ArrayList<Gem> gems = hero.belongings.getAllItems(Gem.class);
		if (gems.size() == 1){
			gems.get(0).showSocketWindow(item);
			return;
		}
		GameScene.selectItem(new WndBag.ItemSelector() {
			@Override
			public String textPrompt() {
				return Messages.get(Gem.class, "prompt_gem");
			}

			@Override
			public Class<? extends com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag> preferredBag() {
				return com.shatteredpixel.shatteredpixeldungeon.fork.items.bags.TokenPouch.class;
			}

			@Override
			public boolean itemSelectable( Item gem ) {
				return gem instanceof Gem;
			}

			@Override
			public void onSelect( Item gem ) {
				if (gem instanceof Gem) ((Gem) gem).showSocketWindow(item);
			}
		});
	}

	//the confirmation: shows sockets, says the enchantment stays, lets you choose a socket
	private void showSocketWindow( final Item item ){
		final List<Sockets.Slot> current = new ArrayList<>(Sockets.gems(item));
		//the gauntlet takes one gem of each kind: a second one can only replace the first
		final int same = item instanceof Gauntlet ? Gauntlet.socketOf(item, kind()) : -1;
		final boolean hasFree = same < 0 && Sockets.free(item) > 0;
		ArrayList<String> options = new ArrayList<>();
		if (hasFree) options.add(Messages.get(Gem.class, "opt_free"));
		else if (same >= 0) options.add(Messages.get(Gem.class, "opt_replace", current.get(same).name()));
		else for (Sockets.Slot s : current) options.add(Messages.get(Gem.class, "opt_replace", s.name()));
		options.add(Messages.get(Gem.class, "opt_cancel"));

		StringBuilder msg = new StringBuilder();
		msg.append(Messages.get(Gem.class, "win_sockets", Sockets.used(item), Sockets.max(item)));
		for (Sockets.Slot s : current) msg.append("\n- ").append(Messages.capitalize(s.name()));
		for (int i = 0; i < Sockets.free(item); i++) msg.append("\n- ").append(Messages.get(Sockets.class, "empty"));
		msg.append("\n\n").append(Messages.get(Gem.class, "win_effect",
				effectHere(item)));
		String ench = Sockets.enchantName(item);
		if (!(item instanceof Gauntlet)) msg.append("\n\n").append(ench != null
				? Messages.get(Gem.class, "win_keeps_enchant", ench)
				: Messages.get(Gem.class, "win_keeps"));
		if (same >= 0) msg.append("\n\n").append(Messages.get(Gem.class, "win_same"));
		else if (!hasFree) msg.append("\n\n").append(Messages.get(Gem.class, "win_full"));

		final int cancel = options.size() - 1;
		GameScene.show(new WndOptions(new ItemSprite(this), Messages.titleCase(item.name()), msg.toString(),
				options.toArray(new String[0])){
			@Override
			protected void onSelect( int index ) {
				if (index >= cancel) return;
				doSocket(item, same >= 0 ? same : hasFree ? -1 : index);
			}
		});
	}

	//what this gem will do in that item once set (counting gems already there)
	private String effectHere( Item item ){
		if (item instanceof Gauntlet) return Gauntlet.effectText(kind(), grade, ((Gauntlet) item).share());
		int s = Sockets.strength(item, kind()) + grade;
		boolean res = Sockets.count(item, kind()) + 1 >= 2;
		return Sockets.effectText(item instanceof com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor, kind(), s, res)
				+ (res ? " " + Messages.get(Sockets.class, "resonance") : "");
	}

	private void doSocket( Item item, int replace ){
		Hero hero = Dungeon.hero;
		if (hero == null || !hero.belongings.contains(this)) return;
		Sockets.Slot old = replace >= 0 && replace < Sockets.used(item) ? Sockets.gems(item).get(replace) : null;
		detach(hero.belongings.backpack);
		Sockets.set(item, new Sockets.Slot(kind(), grade), replace);
		hero.sprite.operate(hero.pos);
		hero.spend(1f);
		hero.busy();
		Sample.INSTANCE.play(Assets.Sounds.EVOKE);
		hero.sprite.emitter().burst(Speck.factory(Speck.STAR), 6);
		if (old != null) GLog.w(Messages.get(Gem.class, "replaced", old.name()));
		GLog.p(Messages.get(Gem.class, "socketed", name(kind(), grade), item.name(), Sockets.used(item), Sockets.max(item)));
		Item.updateQuickslot();
	}

	//------- taking gems out by hand (the blacksmith does it without damage) -------

	public static boolean canUnsocket( Hero hero, Item item ){
		return on() && Sockets.used(item) > 0 && hero.belongings.contains(item);
	}

	public static void unsocketWindow( final Item item ){
		final List<Sockets.Slot> current = new ArrayList<>(Sockets.gems(item));
		if (current.isEmpty()) return;
		ArrayList<String> options = new ArrayList<>();
		for (Sockets.Slot s : current){
			options.add(s.grade > 1
					? Messages.get(Gem.class, "opt_out", s.name(), name(s.kind, s.grade - 1))
					: Messages.get(Gem.class, "opt_out_break", s.name()));
		}
		options.add(Messages.get(Gem.class, "opt_cancel"));
		final int cancel = options.size() - 1;
		GameScene.show(new WndOptions(Messages.titleCase(item.name()), Messages.get(Gem.class, "unsocket_msg"),
				options.toArray(new String[0])){
			@Override
			protected void onSelect( int index ) {
				if (index >= cancel) return;
				Hero hero = Dungeon.hero;
				Sockets.Slot s = Sockets.remove(item, index);
				if (s == null || hero == null) return;
				hero.sprite.operate(hero.pos);
				hero.spend(1f);
				hero.busy();
				if (s.grade > 1){
					Gem g = make(s.kind, s.grade - 1);
					if (!g.collect()) Dungeon.level.drop(g, hero.pos).sprite.drop();
					GLog.i(Messages.get(Gem.class, "unsocketed", name(s.kind, s.grade - 1)));
				} else {
					GLog.w(Messages.get(Gem.class, "unsocket_broke", s.name()));
				}
				Item.updateQuickslot();
			}
		});
	}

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
		return (grade == 1 ? 60 : grade == 2 ? 200 : 650) * quantity;
	}

	@Override
	public String desc() {
		Kind k = kind();
		String s = Messages.get(this, "desc") + "\n\n"
				+ Messages.get(Gem.class, "grade_line", Messages.get(Gem.class, "grade_" + grade)) + "\n\n"
				+ Messages.get(Gem.class, "weapon_effect", Sockets.effectText(false, k, grade, false)) + "\n"
				+ Messages.get(Gem.class, "armor_effect", Sockets.effectText(true, k, grade, false));
		if (grade < MAX_GRADE) s += "\n\n" + Messages.get(Gem.class, "fuse_hint", name(k, grade + 1));
		s += "\n\n" + Messages.get(Gem.class, "guide_hint");
		return s;
	}

	private static final String GRADE = "grade";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(GRADE, grade);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		grade = bundle.contains(GRADE) ? Math.max(1, Math.min(MAX_GRADE, bundle.getInt(GRADE))) : 1;
	}

	//"rubí" (no grade) and "rubí pulido" (with grade)
	public static String name( Kind k ){
		return Messages.get(Gem.class, "n_" + k.name().toLowerCase());
	}

	public static String name( Kind k, int grade ){
		return Messages.get(Gem.class, "gn_" + k.name().toLowerCase() + "_" + grade);
	}

	public static Gem make( Kind k ){
		switch (k){
			case RUBY:     return new Ruby();
			case SAPPHIRE: return new Sapphire();
			case EMERALD:  return new Emerald();
			case TOPAZ:    return new Topaz();
			default:       return new Amethyst();
		}
	}

	public static Gem make( Kind k, int grade ){
		return make(k).grade(grade);
	}

	public static Gem randomGem(){
		return randomGem(randomGrade(false));
	}

	public static Gem randomGem( int grade ){
		return make(Random.element(Kind.values()), grade);
	}

	//deeper floors and bosses give better gems
	public static int randomGrade( boolean boss ){
		int depth = Dungeon.scalingDepth();
		float polished = Math.min(0.5f, depth / 40f) + (boss ? 0.3f : 0f);
		float flawless = boss ? Math.min(0.25f, depth / 100f) : 0f;
		float r = Random.Float();
		if (r < flawless) return 3;
		if (r < flawless + polished) return 2;
		return 1;
	}

	public static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.GEMS);
	}

	//------- kept for callers from before sockets had their own class -------

	public static String info( Item item ){
		return Sockets.info(item);
	}

	public static void store( Item item, Bundle bundle ){
		Sockets.store(item, bundle);
	}

	public static void restore( Item item, Bundle bundle ){
		Sockets.restore(item, bundle);
	}

	public static int attackProc( Hero hero, com.shatteredpixel.shatteredpixeldungeon.actors.Char enemy, int damage ){
		if (!on()) return damage;
		return Gauntlet.attackProc(hero, enemy, Sockets.attackProc(hero, enemy, damage));
	}

	public static int incomingDamage( Hero hero, int dmg, Object src ){
		if (!on()) return dmg;
		return Gauntlet.incomingDamage(hero, Sockets.incomingDamage(hero, dmg, src), src);
	}

	public static class Ruby extends Gem {
		{ image = ForkItemSprites.FORK_GEM_RUBY; }
		@Override public Kind kind() { return Kind.RUBY; }
	}

	public static class Sapphire extends Gem {
		{ image = ForkItemSprites.FORK_GEM_SAPPHIRE; }
		@Override public Kind kind() { return Kind.SAPPHIRE; }
	}

	public static class Emerald extends Gem {
		{ image = ForkItemSprites.FORK_GEM_EMERALD; }
		@Override public Kind kind() { return Kind.EMERALD; }
	}

	public static class Topaz extends Gem {
		{ image = ForkItemSprites.FORK_GEM_TOPAZ; }
		@Override public Kind kind() { return Kind.TOPAZ; }
	}

	public static class Amethyst extends Gem {
		{ image = ForkItemSprites.FORK_GEM_AMETHYST; }
		@Override public Kind kind() { return Kind.AMETHYST; }
	}
}
