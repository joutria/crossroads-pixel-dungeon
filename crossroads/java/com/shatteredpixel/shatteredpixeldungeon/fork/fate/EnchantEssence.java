package com.shatteredpixel.shatteredpixeldungeon.fork.fate;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Enchanting;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

/**
 * The enchantment (or glyph) of a weapon or armor melted in the alchemy pot, kept so it can be
 * put on another weapon (or armor). It replaces whatever enchantment the new piece had.
 * Sprite: SPD's stone of enchantment, glowing in the enchantment's color.
 */
public class EnchantEssence extends Item {

	public static final String AC_APPLY = "APPLY";

	//a Weapon.Enchantment or an Armor.Glyph
	private Bundlable magic;

	{
		image = ItemSpriteSheet.STONE_ENCHANT;
		stackable = false;
		defaultAction = AC_APPLY;
		unique = false;
	}

	public EnchantEssence(){ }

	public EnchantEssence( Weapon.Enchantment e ){ magic = e; }

	public EnchantEssence( Armor.Glyph g ){ magic = g; }

	//the essence a melted piece leaves, or null if it has none (or only a curse)
	public static EnchantEssence of( Item item ){
		if (item instanceof Weapon && ((Weapon) item).hasGoodEnchant()){
			return new EnchantEssence(((Weapon) item).enchantment);
		} else if (item instanceof Armor && ((Armor) item).hasGoodGlyph()){
			return new EnchantEssence(((Armor) item).glyph);
		}
		return null;
	}

	public boolean forArmor(){
		return magic instanceof Armor.Glyph;
	}

	public String magicName(){
		if (magic instanceof Weapon.Enchantment) return ((Weapon.Enchantment) magic).name();
		if (magic instanceof Armor.Glyph) return ((Armor.Glyph) magic).name();
		return "?";
	}

	public boolean fits( Item item ){
		if (magic == null || item == null) return false;
		return forArmor() ? item instanceof Armor : item instanceof Weapon;
	}

	//"runa flameante", "runa de espinas": the enchantment's own name around the word rune
	@Override
	public String name() {
		String word = Messages.get(EnchantEssence.class, "rune");
		if (magic instanceof Weapon.Enchantment) return ((Weapon.Enchantment) magic).name(word);
		if (magic instanceof Armor.Glyph) return ((Armor.Glyph) magic).name(word);
		return word;
	}

	@Override
	public String desc() {
		String desc = magic instanceof Weapon.Enchantment ? ((Weapon.Enchantment) magic).desc()
				: magic instanceof Armor.Glyph ? ((Armor.Glyph) magic).desc() : "";
		return Messages.get(EnchantEssence.class, forArmor() ? "desc_glyph" : "desc_ench", magicName())
				+ "\n\n" + desc;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		if (magic instanceof Weapon.Enchantment) return ((Weapon.Enchantment) magic).glowing();
		if (magic instanceof Armor.Glyph) return ((Armor.Glyph) magic).glowing();
		return null;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_APPLY);
		return actions;
	}

	@Override
	public String actionName( String action, Hero hero ) {
		if (action.equals(AC_APPLY)) return Messages.get(EnchantEssence.class, "ac_apply");
		return super.actionName(action, hero);
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute(hero, action);
		if (action.equals(AC_APPLY)) GameScene.selectItem(selector);
	}

	private final WndBag.ItemSelector selector = new WndBag.ItemSelector() {
		@Override
		public String textPrompt() {
			return Messages.get(EnchantEssence.class, forArmor() ? "prompt_armor" : "prompt_weapon");
		}

		@Override
		public Class<? extends com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag> preferredBag() {
			return com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings.Backpack.class;
		}

		@Override
		public boolean itemSelectable( Item item ) {
			return fits(item);
		}

		@Override
		public void onSelect( final Item item ) {
			if (item == null || !fits(item)) return;
			String old = Sockets.enchantName(item);
			boolean oldCurse = (item instanceof Weapon && ((Weapon) item).hasCurseEnchant())
					|| (item instanceof Armor && ((Armor) item).hasCurseGlyph());
			String msg = old == null ? Messages.get(EnchantEssence.class, "confirm_none", magicName())
					: Messages.get(EnchantEssence.class, oldCurse ? "confirm_curse" : "confirm_replace", magicName(), old);
			GameScene.show(new WndOptions(new ItemSprite(EnchantEssence.this), Messages.titleCase(item.name()), msg,
					Messages.get(EnchantEssence.class, "yes"), Messages.get(Gem.class, "opt_cancel")){
				@Override
				protected void onSelect( int index ) {
					if (index == 0) apply(item);
				}
			});
		}
	};

	public void apply( Item item ){
		Hero hero = Dungeon.hero;
		if (hero == null || !fits(item) || !hero.belongings.contains(this)) return;
		applyTo(item);
		detach(hero.belongings.backpack);
		hero.sprite.operate(hero.pos);
		hero.spend(1f);
		hero.busy();
		Sample.INSTANCE.play(Assets.Sounds.EVOKE);
		Enchanting.show(hero, item);
		GLog.p(Messages.get(EnchantEssence.class, "applied", magicName(), item.name()));
		Item.updateQuickslot();
	}

	//puts the magic on the piece; the piece loses any hardening (the new magic is not hardened)
	public void applyTo( Item item ){
		if (magic instanceof Weapon.Enchantment && item instanceof Weapon){
			((Weapon) item).enchant((Weapon.Enchantment) magic);
			((Weapon) item).enchantHardened = false;
		} else if (magic instanceof Armor.Glyph && item instanceof Armor){
			((Armor) item).inscribe((Armor.Glyph) magic);
			((Armor) item).glyphHardened = false;
		}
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
		return 150 * quantity;
	}

	private static final String MAGIC = "magic";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		if (magic != null) bundle.put(MAGIC, magic);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		magic = bundle.contains(MAGIC) ? bundle.get(MAGIC) : null;
	}
}
