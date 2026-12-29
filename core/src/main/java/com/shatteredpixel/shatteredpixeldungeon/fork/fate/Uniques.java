package com.shatteredpixel.shatteredpixeldungeon.fork.fate;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Lucky;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.BattleAxe;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Glaive;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Greataxe;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Longsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Sai;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.time.Hours;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.restored.Stunning;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.LeatherArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.MailArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.PlateArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ScaleArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Brimstone;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Camouflage;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Stone;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Thorns;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Blazing;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Chilling;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Eldritch;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Shocking;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Venomous;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Vorpal;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.AssassinsBlade;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Dagger;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Greatsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Mace;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Spear;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Sword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.WarHammer;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.WarScythe;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Unique items, an idea from FATE: named weapons and armors with a fixed upgrade level,
 * a fixed enchantment or glyph and one special power of their own.
 * Each one can only be found once per run: bosses and mini bosses sometimes drop one,
 * and very rarely a normal enemy does.
 */
public class Uniques {

	public static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.UNIQUES);
	}

	//the special powers
	public enum Power {
		LIFESTEAL,  //heals 15% of the damage dealt
		EXECUTE,    //+50% damage to enemies under 30% health
		BERSERK,    //up to +40% damage as the hero's health drops
		SLAYER,     //+30% damage to bosses and mini bosses
		REFLECT,    //returns 25% of melee damage to the attacker
		BULWARK,    //-25% damage taken while under half health
		DAMPEN,     //-2 damage from every hit
		CRITICAL,   //one hit in five deals double damage
		WRATH,      //every blow you take adds 10% to your next hit, up to +100%
		PYRE,       //+30% damage to burning enemies
		TIDE,       //+35% damage to enemies standing in water, and leaves water-lovers no refuge
		DRAW_IN     //every fifth hit pulls nearby enemies next to you
	}

	public interface Unique {
		Power power();
		int tier();
	}

	static String powerText( Power p ){
		return Messages.get(Uniques.class, "power", Messages.get(Uniques.class, "p_" + p.name().toLowerCase()))
				+ (p == Power.CRITICAL ? Hours.noCrit() : "");
	}

	static String uniqueName( Item item ){
		return Messages.get(item, "name");
	}

	static String uniqueDesc( Item item, Power p ){
		return Messages.get(item, "desc") + "\n\n" + Messages.get(Uniques.class, "unique") + "\n" + powerText(p);
	}

	//------------------------------------------------------------------
	// hooks

	private static Power weaponPower( Hero hero ){
		if (!on() || hero == null || hero.belongings == null) return null;
		Item w = hero.belongings.weapon();
		return w instanceof Unique ? ((Unique) w).power() : null;
	}

	private static Power armorPower( Hero hero ){
		if (!on() || hero == null || hero.belongings == null) return null;
		Item a = hero.belongings.armor();
		return a instanceof Unique ? ((Unique) a).power() : null;
	}

	public static int attackProc( Hero hero, Char enemy, int damage ){
		Power p = weaponPower(hero);
		if (p == null || enemy == null) return damage;
		switch (p){
			case LIFESTEAL:
				int heal = Math.min(Math.round(damage * 0.15f), hero.HT - hero.HP);
				if (heal > 0){
					hero.HP += heal;
					hero.sprite.emitter().burst(Speck.factory(Speck.HEALING), 1);
				}
				return damage;
			case EXECUTE:
				return enemy.HP < enemy.HT * 0.3f ? Math.round(damage * 1.5f) : damage;
			case CRITICAL:
				if (!Hours.canCrit(hero) || Random.Int(5) != 0) return damage;
				if (hero.sprite != null) hero.sprite.showStatus(CharSprite.POSITIVE, Messages.get(Uniques.class, "critical"));
				return damage * 2;
			case WRATH:
				float add = 0.1f * wrath;
				wrath = 0;
				return Math.round(damage * (1f + add));
			case PYRE:
				return enemy.buff(Burning.class) != null ? Math.round(damage * 1.3f) : damage;
			case TIDE:
				return Dungeon.level.water[enemy.pos] ? Math.round(damage * 1.35f) : damage;
			case DRAW_IN:
				if (++draws >= 5){
					draws = 0;
					drawIn(hero, enemy);
				}
				return damage;
			case BERSERK:
				float missing = 1f - hero.HP / (float) hero.HT;
				return Math.round(damage * (1f + 0.4f * missing));
			case SLAYER:
				return (Char.hasProp(enemy, Char.Property.BOSS) || Char.hasProp(enemy, Char.Property.MINIBOSS))
						? Math.round(damage * 1.3f) : damage;
			default:
				return damage;
		}
	}

	//small tallies, not saved
	private static int wrath = 0, draws = 0;

	//ForkQuests.reset: another run, or another save
	public static void reset(){
		wrath = draws = 0;
	}

	private static void drawIn( Hero hero, Char struck ){
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if (m == struck || m.alignment != Char.Alignment.ENEMY || !m.isAlive() || Char.hasProp(m, Char.Property.IMMOVABLE)
					|| Char.hasProp(m, Char.Property.BOSS) || !Dungeon.level.heroFOV[m.pos]) continue;
			int d = Dungeon.level.distance(hero.pos, m.pos);
			if (d < 2 || d > 4) continue;
			Ballistica path = new Ballistica(hero.pos, m.pos, Ballistica.PROJECTILE);
			if (path.collisionPos != m.pos || path.dist < 2) continue;
			int to = path.path.get(1);
			if (Actor.findChar(to) != null || Dungeon.level.solid[to] || Dungeon.level.pit[to]
					|| Char.hasProp(m, Char.Property.LARGE) && !Dungeon.level.openSpace[to]) continue;
			int from = m.pos;
			m.pos = to;
			if (m.sprite != null && m.sprite.parent != null) Actor.add(new Pushing(m, from, to));
			Dungeon.level.occupyCell(m);
		}
	}

	public static int incomingDamage( Hero hero, int dmg, Object src ){
		if (dmg > 0 && weaponPower(hero) == Power.WRATH && src instanceof Char && src != hero) wrath = Math.min(10, wrath + 1);
		Power p = armorPower(hero);
		if (p == null || dmg <= 0) return dmg;
		switch (p){
			case REFLECT:
				if (src instanceof Char && src != hero && ((Char) src).isAlive()
						&& Dungeon.level != null && Dungeon.level.adjacent(hero.pos, ((Char) src).pos)){
					int back = Math.max(1, Math.round(dmg * 0.25f));
					((Char) src).damage(back, hero);
				}
				return dmg;
			case BULWARK:
				return hero.HP < hero.HT / 2 ? Math.round(dmg * 0.75f) : dmg;
			case DAMPEN:
				return Math.max(0, dmg - 2);
			default:
				return dmg;
		}
	}

	//------------------------------------------------------------------
	// drops

	public static final float DROP_CHANCE = 0.003f;
	public static final float BOSS_CHANCE = 0.3f;

	public static Class<?>[] ALL = new Class<?>[]{
			RatFang.class, WinterSpear.class, DawnBlade.class, Bonebreaker.class,
			Whisper.class, Reaper.class, KingsHammer.class, YogsEdge.class,
			ThiefCloak.class, ThornMail.class, DragonScales.class, DwarvenWall.class,
			ThonothsAxe.class, LorsionsGreataxe.class, MaracarsBlades.class, NeptunesTrident.class, NahusSword.class
	};

	public static void mobDied( Mob mob ){
		if (!on() || mob.alignment != Char.Alignment.ENEMY || Dungeon.level == null) return;
		boolean boss = Char.hasProp(mob, Char.Property.BOSS) || Char.hasProp(mob, Char.Property.MINIBOSS);
		if (Random.Float() >= (boss ? BOSS_CHANCE : DROP_CHANCE)) return;
		Item u = random(Dungeon.depth);
		if (u != null) Dungeon.level.drop(u, mob.pos).sprite.drop();
	}

	//a unique not yet found this run, with a tier close to the depth's
	public static Item random( int depth ){
		int tier = Math.min(5, 1 + depth / 5);
		ArrayList<Class<?>> pool = new ArrayList<>();
		ArrayList<Class<?>> fallback = new ArrayList<>();
		for (Class<?> c : ALL){
			if (ForkQuests.get("unique_" + c.getSimpleName()) > 0) continue;
			Item it = make(c);
			if (it == null) continue;
			int t = ((Unique) it).tier();
			if (t <= tier + 1 && t >= tier - 1) pool.add(c);
			else if (t < tier) fallback.add(c);
		}
		if (pool.isEmpty()) pool = fallback;
		if (pool.isEmpty()) return null;
		Class<?> c = Random.element(pool);
		ForkQuests.set("unique_" + c.getSimpleName(), 1);
		return make(c);
	}

	private static Item make( Class<?> c ){
		try {
			return (Item) c.getDeclaredConstructor().newInstance();
		} catch (Exception e){
			return null;
		}
	}

	private static void prepare( Item item, int lvl ){
		item.level(lvl);
		item.cursed = false;
		item.cursedKnown = true;
		item.levelKnown = true;
	}

	//------------------------------------------------------------------
	// the items

	public static class RatFang extends Dagger implements Unique {
		{ image = ForkItemSprites.FORK_UNIQUE_RAT_FANG; }
		public RatFang(){ super(); prepare(this, 2); enchant(new Venomous()); }
		public Power power(){ return Power.LIFESTEAL; }
		public int tier(){ return 1; }
		@Override public String name(){ return uniqueName(this); }
		@Override public String desc(){ return uniqueDesc(this, power()); }
	}

	public static class WinterSpear extends Spear implements Unique {
		{ image = ForkItemSprites.FORK_UNIQUE_WINTER_SPEAR; }
		public WinterSpear(){ super(); prepare(this, 2); enchant(new Chilling()); }
		public Power power(){ return Power.EXECUTE; }
		public int tier(){ return 2; }
		@Override public String name(){ return uniqueName(this); }
		@Override public String desc(){ return uniqueDesc(this, power()); }
	}

	public static class DawnBlade extends Sword implements Unique {
		{ image = ForkItemSprites.FORK_UNIQUE_DAWN_BLADE; }
		public DawnBlade(){ super(); prepare(this, 2); enchant(new Blazing()); }
		public Power power(){ return Power.SLAYER; }
		public int tier(){ return 3; }
		@Override public String name(){ return uniqueName(this); }
		@Override public String desc(){ return uniqueDesc(this, power()); }
	}

	public static class Bonebreaker extends Mace implements Unique {
		{ image = ForkItemSprites.FORK_UNIQUE_BONEBREAKER; }
		public Bonebreaker(){ super(); prepare(this, 2); enchant(new Stunning()); }
		public Power power(){ return Power.BERSERK; }
		public int tier(){ return 3; }
		@Override public String name(){ return uniqueName(this); }
		@Override public String desc(){ return uniqueDesc(this, power()); }
	}

	public static class Whisper extends AssassinsBlade implements Unique {
		{ image = ForkItemSprites.FORK_UNIQUE_WHISPER; }
		public Whisper(){ super(); prepare(this, 3); enchant(new Vorpal()); }
		public Power power(){ return Power.LIFESTEAL; }
		public int tier(){ return 4; }
		@Override public String name(){ return uniqueName(this); }
		@Override public String desc(){ return uniqueDesc(this, power()); }
	}

	public static class Reaper extends WarScythe implements Unique {
		{ image = ForkItemSprites.FORK_UNIQUE_REAPER; }
		public Reaper(){ super(); prepare(this, 3); enchant(new Grim()); }
		public Power power(){ return Power.EXECUTE; }
		public int tier(){ return 5; }
		@Override public String name(){ return uniqueName(this); }
		@Override public String desc(){ return uniqueDesc(this, power()); }
	}

	public static class KingsHammer extends WarHammer implements Unique {
		{ image = ForkItemSprites.FORK_UNIQUE_KINGS_HAMMER; }
		public KingsHammer(){ super(); prepare(this, 3); enchant(new Shocking()); }
		public Power power(){ return Power.SLAYER; }
		public int tier(){ return 5; }
		@Override public String name(){ return uniqueName(this); }
		@Override public String desc(){ return uniqueDesc(this, power()); }
	}

	public static class YogsEdge extends Greatsword implements Unique {
		{ image = ForkItemSprites.FORK_UNIQUE_YOGS_EDGE; }
		public YogsEdge(){ super(); prepare(this, 3); enchant(new Eldritch()); }
		public Power power(){ return Power.BERSERK; }
		public int tier(){ return 5; }
		@Override public String name(){ return uniqueName(this); }
		@Override public String desc(){ return uniqueDesc(this, power()); }
	}

	// weapons from Cursed Pixel Dungeon
	public static class ThonothsAxe extends BattleAxe implements Unique {
		{ image = ForkItemSprites.FORK_UNIQUE_THONOTH; }
		public ThonothsAxe(){ super(); prepare(this, 2); enchant(new Vorpal()); }
		public Power power(){ return Power.CRITICAL; }
		public int tier(){ return 4; }
		@Override public String name(){ return uniqueName(this); }
		@Override public String desc(){ return uniqueDesc(this, power()); }
	}

	public static class LorsionsGreataxe extends Greataxe implements Unique {
		{ image = ForkItemSprites.FORK_UNIQUE_LORSION; }
		public LorsionsGreataxe(){ super(); prepare(this, 3); enchant(new Grim()); }
		public Power power(){ return Power.WRATH; }
		public int tier(){ return 5; }
		@Override public String name(){ return uniqueName(this); }
		@Override public String desc(){ return uniqueDesc(this, power()); }
	}

	public static class MaracarsBlades extends Sai implements Unique {
		{ image = ForkItemSprites.FORK_UNIQUE_MARACAR; }
		public MaracarsBlades(){ super(); prepare(this, 2); enchant(new Blazing()); }
		public Power power(){ return Power.PYRE; }
		public int tier(){ return 3; }
		@Override public String name(){ return uniqueName(this); }
		@Override public String desc(){ return uniqueDesc(this, power()); }
	}

	public static class NeptunesTrident extends Glaive implements Unique {
		{ image = ForkItemSprites.FORK_UNIQUE_NEPTUNE; }
		public NeptunesTrident(){ super(); prepare(this, 3); enchant(new Shocking()); }
		public Power power(){ return Power.TIDE; }
		public int tier(){ return 5; }
		@Override public String name(){ return uniqueName(this); }
		@Override public String desc(){ return uniqueDesc(this, power()); }
	}

	public static class NahusSword extends Longsword implements Unique {
		{ image = ForkItemSprites.FORK_UNIQUE_NAHU; }
		public NahusSword(){ super(); prepare(this, 2); enchant(new Lucky()); }
		public Power power(){ return Power.DRAW_IN; }
		public int tier(){ return 4; }
		@Override public String name(){ return uniqueName(this); }
		@Override public String desc(){ return uniqueDesc(this, power()); }
	}

	public static class ThiefCloak extends LeatherArmor implements Unique {
		{ image = ForkItemSprites.FORK_UNIQUE_THIEF_CLOAK; }
		public ThiefCloak(){ super(); prepare(this, 2); inscribe(new Camouflage()); }
		public Power power(){ return Power.DAMPEN; }
		public int tier(){ return 2; }
		@Override public String name(){ return uniqueName(this); }
		@Override public String desc(){ return uniqueDesc(this, power()); }
	}

	public static class ThornMail extends MailArmor implements Unique {
		{ image = ForkItemSprites.FORK_UNIQUE_THORN_MAIL; }
		public ThornMail(){ super(); prepare(this, 2); inscribe(new Thorns()); }
		public Power power(){ return Power.REFLECT; }
		public int tier(){ return 3; }
		@Override public String name(){ return uniqueName(this); }
		@Override public String desc(){ return uniqueDesc(this, power()); }
	}

	public static class DragonScales extends ScaleArmor implements Unique {
		{ image = ForkItemSprites.FORK_UNIQUE_DRAGON_SCALES; }
		public DragonScales(){ super(); prepare(this, 3); inscribe(new Brimstone()); }
		public Power power(){ return Power.BULWARK; }
		public int tier(){ return 4; }
		@Override public String name(){ return uniqueName(this); }
		@Override public String desc(){ return uniqueDesc(this, power()); }
	}

	public static class DwarvenWall extends PlateArmor implements Unique {
		{ image = ForkItemSprites.FORK_UNIQUE_DWARVEN_WALL; }
		public DwarvenWall(){ super(); prepare(this, 3); inscribe(new Stone()); }
		public Power power(){ return Power.DAMPEN; }
		public int tier(){ return 5; }
		@Override public String name(){ return uniqueName(this); }
		@Override public String desc(){ return uniqueDesc(this, power()); }
	}
}
