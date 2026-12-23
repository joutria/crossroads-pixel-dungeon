package com.shatteredpixel.shatteredpixeldungeon.fork.fate;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.fork.alchemy.BladeOil;
import com.shatteredpixel.shatteredpixeldungeon.fork.report.RunLog;
import com.shatteredpixel.shatteredpixeldungeon.fork.elements.ElementWeakness;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;

/**
 * The sockets of weapons and armors, and what the gems set in them do.
 *
 * How many sockets: melee weapons and armors of tier 1-2 have 1, tier 3-4 have 2, tier 5 have 3.
 * Unique items have one more. The troll blacksmith can open one extra socket in an item.
 * Thrown weapons have none. The gauntlet of five rings has one for each kind of gem.
 *
 * Gems never touch the enchantment, glyph or upgrades of the item.
 * Two or more gems of the same kind in one item "resonate": their effect gets stronger.
 * The data rides along with the item through ForkHooks.storeItem/restoreItem, and moves
 * to the new item when the blacksmith reforges, a Scroll of Transmutation changes the item,
 * or armor becomes class armor.
 */
public class Sockets {

	public static final int MAX_EXTRA = 1;

	public static class Slot {
		public final Gem.Kind kind;
		public final int grade;
		public Slot( Gem.Kind kind, int grade ){
			this.kind = kind;
			this.grade = Math.max(1, Math.min(Gem.MAX_GRADE, grade));
		}
		public String name(){
			return Gem.name(kind, grade);
		}
	}

	private static class Data {
		int extra = 0;
		final ArrayList<Slot> gems = new ArrayList<>();
	}

	private static final WeakHashMap<Item, Data> DATA = new WeakHashMap<>();

	private static Data data( Item item, boolean create ){
		Data d = DATA.get(item);
		if (d == null && create){
			d = new Data();
			DATA.put(item, d);
		}
		return d;
	}

	//------- counts -------

	public static int baseSockets( Item item ){
		int tier;
		if (item instanceof Gauntlet.Shown) return 0;
		if (item instanceof Gauntlet) return Gauntlet.RINGS;
		if (item instanceof com.shatteredpixel.shatteredpixeldungeon.fork.nods.NodGear.BusterSword) return com.shatteredpixel.shatteredpixeldungeon.fork.nods.NodGear.BusterSword.SOCKETS;
		if (item instanceof MeleeWeapon)  tier = ((MeleeWeapon) item).tier;
		else if (item instanceof Armor)   tier = ((Armor) item).tier;
		else return 0;
		int n = tier >= 5 ? 3 : (tier >= 3 ? 2 : 1);
		if (item instanceof Uniques.Unique) n++;
		return n;
	}

	public static boolean hasSockets( Item item ){
		return item != null && baseSockets(item) > 0;
	}

	public static int extra( Item item ){
		Data d = data(item, false);
		return d == null ? 0 : d.extra;
	}

	public static int max( Item item ){
		if (!hasSockets(item)) return 0;
		return baseSockets(item) + extra(item);
	}

	public static List<Slot> gems( Item item ){
		Data d = data(item, false);
		return d == null ? new ArrayList<>() : d.gems;
	}

	public static int used( Item item ){
		return gems(item).size();
	}

	public static int free( Item item ){
		return Math.max(0, max(item) - used(item));
	}

	public static boolean canOpenExtra( Item item ){
		return hasSockets(item) && !(item instanceof Gauntlet) && extra(item) < MAX_EXTRA;
	}

	//------- changes -------

	public static void openExtra( Item item ){
		if (!canOpenExtra(item)) return;
		data(item, true).extra++;
	}

	//puts a gem in a free socket, or in place of the gem at 'replace' (which is destroyed)
	public static void set( Item item, Slot gem, int replace ){
		Data d = data(item, true);
		if (item instanceof Gauntlet) replace = Gauntlet.socketOf(item, gem.kind); //never two of a kind
		if (replace >= 0 && replace < d.gems.size()){
			d.gems.set(replace, gem);
		} else if (d.gems.size() < max(item)){
			d.gems.add(gem);
		}
	}

	public static Slot remove( Item item, int index ){
		Data d = data(item, false);
		if (d == null || index < 0 || index >= d.gems.size()) return null;
		return d.gems.remove(index);
	}

	public static ArrayList<Slot> removeAll( Item item ){
		Data d = data(item, false);
		ArrayList<Slot> out = new ArrayList<>();
		if (d != null){
			out.addAll(d.gems);
			d.gems.clear();
		}
		return out;
	}

	/**
	 * Moves sockets and gems from one item to another (reforge, transmutation, class armor).
	 * The new item keeps the larger number of opened extra sockets. Gems that do not fit
	 * go back to the hero intact. Returns how many gems were given back.
	 */
	public static int transfer( Item from, Item to ){
		if (from == null || to == null || from == to) return 0;
		Data src = data(from, false);
		if (src == null) return 0;
		ArrayList<Slot> moving = new ArrayList<>(src.gems);
		int srcExtra = src.extra;
		DATA.remove(from);
		if (!hasSockets(to)){
			giveBack(moving);
			return moving.size();
		}
		Data dst = data(to, true);
		dst.extra = Math.max(dst.extra, srcExtra);
		int back = 0;
		ArrayList<Slot> leftovers = new ArrayList<>();
		for (Slot s : moving){
			if (dst.gems.size() < max(to)) dst.gems.add(s);
			else { leftovers.add(s); back++; }
		}
		giveBack(leftovers);
		return back;
	}

	public static void giveBack( List<Slot> slots ){
		Hero hero = Dungeon.hero;
		for (Slot s : slots){
			Gem g = Gem.make(s.kind, s.grade);
			if (hero == null) continue;
			if (!g.collect()){
				if (Dungeon.level != null) Dungeon.level.drop(g, hero.pos).sprite.drop();
			}
		}
		if (!slots.isEmpty() && hero != null){
			GLog.i(Messages.get(Sockets.class, "returned", slots.size()));
		}
	}

	//------- save / load -------

	private static final String OLD_KEY   = "fork_gem";
	private static final String GEMS_KEY  = "fork_gems";
	private static final String GRADE_KEY = "fork_gem_grades";
	private static final String EXTRA_KEY = "fork_sockets_extra";

	public static void store( Item item, Bundle bundle ){
		Data d = data(item, false);
		if (d == null) return;
		if (d.extra > 0) bundle.put(EXTRA_KEY, d.extra);
		if (!d.gems.isEmpty()){
			String[] kinds = new String[d.gems.size()];
			int[] grades = new int[d.gems.size()];
			for (int i = 0; i < kinds.length; i++){
				kinds[i] = d.gems.get(i).kind.name();
				grades[i] = d.gems.get(i).grade;
			}
			bundle.put(GEMS_KEY, kinds);
			bundle.put(GRADE_KEY, grades);
		}
	}

	public static void restore( Item item, Bundle bundle ){
		Data d = null;
		if (bundle.contains(EXTRA_KEY)){
			d = data(item, true);
			d.extra = Math.min(MAX_EXTRA, bundle.getInt(EXTRA_KEY));
		}
		if (bundle.contains(GEMS_KEY)){
			if (d == null) d = data(item, true);
			d.gems.clear();
			String[] kinds = bundle.getStringArray(GEMS_KEY);
			int[] grades = bundle.contains(GRADE_KEY) ? bundle.getIntArray(GRADE_KEY) : new int[0];
			for (int i = 0; i < kinds.length; i++){
				try {
					d.gems.add(new Slot(Gem.Kind.valueOf(kinds[i]), i < grades.length ? grades[i] : 1));
				} catch (IllegalArgumentException e){
					//unknown gem from a newer version: drop it
				}
			}
		} else if (bundle.contains(OLD_KEY)){
			//saves from before sockets had grades: one rough gem
			try {
				Gem.Kind k = Gem.Kind.valueOf(bundle.getString(OLD_KEY));
				if (d == null) d = data(item, true);
				d.gems.clear();
				d.gems.add(new Slot(k, 1));
			} catch (IllegalArgumentException e){
				//unknown gem
			}
		}
	}

	//------- effects -------

	//sum of grades of one kind in an item, and whether they resonate
	public static int strength( Item item, Gem.Kind k ){
		int s = 0;
		for (Slot g : gems(item)) if (g.kind == k) s += g.grade;
		return s;
	}

	public static int count( Item item, Gem.Kind k ){
		int c = 0;
		for (Slot g : gems(item)) if (g.kind == k) c++;
		return c;
	}

	public static boolean resonates( Item item, Gem.Kind k ){
		return count(item, k) >= 2;
	}

	//weapon: chance that a gem kind triggers on a hit
	public static int procChance( int strength ){
		//per grade point 10%, plus 5% base; capped at 60%
		return Math.min(60, 5 + 10 * strength);
	}

	//armor: % less damage of the gem's element
	public static int resistPct( int strength, boolean resonance ){
		return Math.min(80, 10 * strength + 5 + (resonance ? 15 : 0));
	}

	//weapon: how much of the damage an amethyst gives back when it triggers
	public static int healPct( int strength, boolean resonance ){
		return Math.min(25, 5 * strength * (resonance ? 2 : 1));
	}

	public static int attackProc( Hero hero, Char enemy, int damage ){
		if (enemy == null) return damage;
		Item w = hero.belongings.weapon();
		if (w instanceof Weapon && !gems(w).isEmpty()){
			for (Gem.Kind k : Gem.Kind.values()){
				int s = strength(w, k);
				if (s > 0) damage = proc(hero, enemy, damage, k, s, resonates(w, k));
			}
		}
		return BladeOil.attackProc(hero, enemy, damage);
	}

	//one gem effect's chance on a hit, for the hero's weapon, blade oils and allies' collars
	public static int proc( Char attacker, Char enemy, int damage, Gem.Kind k, int s, boolean resonance ){
		return proc(attacker, enemy, damage, k, s, resonance, 1f);
	}

	//share: part of the usual chance, for the gauntlet
	static int proc( Char attacker, Char enemy, int damage, Gem.Kind k, int s, boolean resonance, float share ){
		if (!enemy.isAlive() || Random.Int(100) >= Math.round(procChance(s) * share)) return damage;
		float mult = resonance ? 2f : 1f;
		int depthBonus = Dungeon.scalingDepth() / 3;
		switch (k){
			case RUBY:
				if (!Dungeon.level.water[enemy.pos]) Buff.affect(enemy, Burning.class).reignite(enemy);
				if (mult > 1f) enemy.damage(Random.NormalIntRange(1, 2 + depthBonus), new Burning());
				break;
			case SAPPHIRE:
				Buff.prolong(enemy, Chill.class, (1 + 2 * s) * mult);
				break;
			case EMERALD:
				Buff.affect(enemy, Poison.class).extend((1 + s + depthBonus) * mult);
				break;
			case TOPAZ:
				damage += Math.round(Random.NormalIntRange(1, 2 + s + depthBonus) * mult);
				if (enemy.sprite != null) enemy.sprite.centerEmitter().burst(SparkParticle.FACTORY, 4);
				break;
			case AMETHYST:
				if (attacker.HP < attacker.HT){
					int heal = Math.max(1, Math.round(damage * healPct(s, resonance) / 100f));
					int before = attacker.HP;
					attacker.HP = Math.min(attacker.HT, attacker.HP + heal);
					RunLog.healed(attacker, "amethyst", attacker.HP - before);
					if (attacker.sprite != null) attacker.sprite.showStatus(CharSprite.POSITIVE, Integer.toString(heal));
				}
				break;
		}
		return damage;
	}

	public static int incomingDamage( Hero hero, int dmg, Object src ){
		Item a = hero.belongings.armor();
		if (a == null || dmg <= 0 || gems(a).isEmpty()) return dmg;
		for (Gem.Kind k : Gem.Kind.values()){
			int s = strength(a, k);
			if (s > 0) dmg = soften(dmg, src, k, s, resonates(a, k), 1f);
		}
		return dmg;
	}

	//what one kind of gem takes off a hit; share: part of the usual effect, for the gauntlet
	static int soften( int dmg, Object src, Gem.Kind k, int s, boolean res, float share ){
		if (dmg <= 0) return dmg;
		ElementWeakness.Element e = ElementWeakness.Element.of(src);
		boolean match;
		switch (k){
			case RUBY:     match = e == ElementWeakness.Element.FIRE; break;
			case SAPPHIRE: match = e == ElementWeakness.Element.FROST; break;
			case TOPAZ:    match = e == ElementWeakness.Element.SHOCK; break;
			case EMERALD:  match = e == ElementWeakness.Element.GAS || src instanceof Poison; break;
			default:       match = false;
		}
		if (match){
			return Math.round(dmg * (100 - Math.round(resistPct(s, res) * share)) / 100f);
		} else if (k == Gem.Kind.AMETHYST && (src instanceof Char)){
			return Math.max(0, dmg - Math.round(Random.NormalIntRange(s / 2, s + (res ? 2 : 0)) * share));
		}
		return dmg;
	}

	//------- text -------

	//what one kind does in this item, with its numbers
	public static String effectText( Item item, Gem.Kind k ){
		int s = strength(item, k);
		boolean res = resonates(item, k);
		if (item instanceof Gauntlet) return Gauntlet.effectText(k, s, ((Gauntlet) item).share());
		boolean armor = item instanceof Armor;
		return effectText(armor, k, s, res);
	}

	public static String effectText( boolean armor, Gem.Kind k, int s, boolean res ){
		return effectText(armor, k, s, res, 1f);
	}

	static String effectText( boolean armor, Gem.Kind k, int s, boolean res, float share ){
		String key = (armor ? "a_" : "w_") + k.name().toLowerCase();
		if (armor){
			if (k == Gem.Kind.AMETHYST){
				return Messages.get(Sockets.class, key, Math.round(s / 2 * share), Math.round((s + (res ? 2 : 0)) * share));
			}
			return Messages.get(Sockets.class, key, Math.round(resistPct(s, res) * share));
		}
		int mult = res ? 2 : 1;
		int chance = Math.round(procChance(s) * share);
		switch (k){
			case SAPPHIRE: return Messages.get(Sockets.class, key, chance, (1 + 2 * s) * mult);
			case AMETHYST: return Messages.get(Sockets.class, key, chance, healPct(s, res));
			//resonance adds something of its own to these, told only when it applies
			default:       return Messages.get(Sockets.class, res ? key + "_res" : key, chance);
		}
	}

	//block for the weapon or armor description
	public static String info( Item item ){
		if (!Gem.on() || !hasSockets(item)) return "";
		StringBuilder sb = new StringBuilder("\n\n");
		sb.append(Messages.get(Sockets.class, "header", used(item), max(item)));
		for (Slot g : gems(item)){
			sb.append("\n- ").append(Messages.capitalize(g.name()));
		}
		for (int i = 0; i < free(item); i++){
			sb.append("\n- ").append(Messages.get(Sockets.class, "empty"));
		}
		for (Gem.Kind k : Gem.Kind.values()){
			if (strength(item, k) == 0) continue;
			sb.append("\n").append(Messages.get(Sockets.class, "effect_line",
					Messages.capitalize(Gem.name(k)), effectText(item, k)));
			if (resonates(item, k)) sb.append(" ").append(Messages.get(Sockets.class, "resonance"));
		}
		if (canOpenExtra(item)){
			sb.append("\n").append(Messages.get(Sockets.class, "can_open"));
		}
		if (!(item instanceof Gauntlet)) sb.append("\n").append(Messages.get(Sockets.class, "keeps_enchant"));
		return sb.toString();
	}

	//for the gem slot marks in the inventory
	public static int color( Gem.Kind k ){
		switch (k){
			case RUBY:     return 0xFFE03A3A;
			case SAPPHIRE: return 0xFF3A78F0;
			case EMERALD:  return 0xFF36C85A;
			case TOPAZ:    return 0xFFF2C426;
			default:       return 0xFFB04CE8;
		}
	}

	public static String enchantName( Item item ){
		if (item instanceof Weapon && ((Weapon) item).enchantment != null){
			return ((Weapon) item).enchantment.name();
		} else if (item instanceof Armor && ((Armor) item).glyph != null){
			return ((Armor) item).glyph.name();
		}
		return null;
	}
}
