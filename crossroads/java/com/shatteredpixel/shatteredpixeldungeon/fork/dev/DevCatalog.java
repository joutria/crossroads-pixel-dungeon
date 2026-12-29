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

package com.shatteredpixel.shatteredpixeldungeon.fork.dev;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods.DoctorKit;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.mods.ModRemains;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.books.Books;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.restored.Blinding;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.restored.Stunning;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.weapons.Binding;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.weapons.Charging;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.weapons.Culling;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.weapons.Initializing;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.weapons.Melding;
import com.shatteredpixel.shatteredpixeldungeon.fork.nods.NodItems;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.LeatherArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.AntiMagic;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Brimstone;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Potential;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.RegrowthBomb;
import com.shatteredpixel.shatteredpixeldungeon.items.food.PhantomMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfPurity;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.AquaBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfDragonsBlood;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfHoneyedHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfIcyTouch;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfToxicEssence;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfCleansing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfMagicalSight;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfStormClouds;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfElements;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRemoveCurse;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfAntiMagic;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Shortsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.CleansingDart;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.HealingDart;
import com.shatteredpixel.shatteredpixeldungeon.messages.Languages;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Mageroyal;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Reflection;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;

/**
 * Everything the dev menu can create or do, as one list that can be searched.
 * Topics come from each thing's own name and description (see {@link DevTopic}), so new content
 * is found without listing it here; protect() adds the cures and immunities that the texts leave out.
 */
public class DevCatalog {

	public enum Kind {
		WEAPONS, ARMOR, THROWN, WANDS, JEWELRY, POTIONS, SCROLLS, PLANTS, FOOD, BOMBS, OTHER_ITEMS,
		ENCHANTS, ENEMIES, NPCS, ELEMENTS, ACTIONS;

		public String title(){
			return Messages.get(DevCatalog.class, "kind_" + name());
		}
	}

	/** How a result relates to the topic searched for. In the order they are shown. */
	public enum Relation {
		PROTECTS, CAUSES, IMMUNE, MENTIONS
	}

	public static abstract class Entry {
		public final Kind kind;
		public final String group;
		public final String name;
		private final String nameKey, textKey;
		private String text; //only until its topics are read

		final EnumSet<DevTopic> protects = EnumSet.noneOf(DevTopic.class);
		final EnumSet<DevTopic> causes   = EnumSet.noneOf(DevTopic.class);
		final EnumSet<DevTopic> immune   = EnumSet.noneOf(DevTopic.class);

		Entry( Kind kind, String group, String name, String text ){
			this.kind = kind;
			this.group = group;
			this.name = Messages.titleCase(name);
			nameKey = normalize(name);
			textKey = normalize(text) + normalize(group) + normalize(kind.title());
			this.text = name + ". " + text;
		}

		public abstract Image icon();

		/** Shows it, or does it. Things that need a tile call closeSearch first. */
		public abstract void pick( Runnable closeSearch );

		//a sentence with a topic's word is about causing it, unless it also talks about protection
		private void readTopics( Map<String, Integer> uses ){
			for (String s : sentences(text)){
				Integer times = uses.get(s);
				if (times != null && times >= BOILERPLATE) continue;
				boolean defends = kind != Kind.ENEMIES && kind != Kind.NPCS //a creature's defences are its own
						&& hasAny(s, defenceWords) && !hasAny(s, foeWords); //"bosses resist it"
				for (DevTopic t : DevTopic.values()){
					if (!hasAny(s, topicWords[t.ordinal()])) continue;
					if (defends && t.danger()) protects.add(t);
					else causes.add(t);
				}
			}
			text = null;
		}

		private boolean is( Relation r, DevTopic t ){
			switch (r){
				case PROTECTS: return protects.contains(t);
				case CAUSES:   return causes.contains(t) && !protects.contains(t);
				case IMMUNE:   return immune.contains(t);
				default:       return false;
			}
		}

		private boolean has( DevTopic t ){
			return protects.contains(t) || causes.contains(t) || immune.contains(t);
		}
	}

	public static class Result {
		public final Entry entry;
		public final Relation relation; //null if it was found by its name or kind
		final int score;

		Result( Entry entry, Relation relation, int score ){
			this.entry = entry;
			this.relation = relation;
			this.score = score;
		}
	}

	//the texts never change during a game, except the language
	private static ArrayList<Entry> cached;
	private static Languages cachedLang;
	private static String[][] topicWords;
	private static String[] defenceWords, foeWords;

	//a sentence this many things share ("lighting it on fire lets you throw it", "rings can be cursed")
	//says nothing about any of them
	private static final int BOILERPLATE = 6;

	public static ArrayList<Entry> all(){
		if (cached == null || cachedLang != Messages.lang()){
			cachedLang = Messages.lang();
			topicWords = new String[DevTopic.values().length][];
			for (DevTopic t : DevTopic.values()) topicWords[t.ordinal()] = t.words();
			defenceWords = words("words_defence");
			foeWords = words("words_foes");
			cached = new ArrayList<>();
			addItems(cached);
			addEnchants(cached);
			addMobs(cached);
			addElements(cached);

			Map<String, Integer> uses = new HashMap<>();
			for (Entry e : cached){
				for (String s : new HashSet<>(sentences(e.text))){
					Integer times = uses.get(s);
					uses.put(s, times == null ? 1 : times + 1);
				}
			}
			for (Entry e : cached) e.readTopics(uses);
		}
		ArrayList<Entry> actions = new ArrayList<>();
		addActions(actions); //their labels change
		for (Entry e : actions) e.readTopics(Collections.<String, Integer>emptyMap());

		ArrayList<Entry> out = new ArrayList<>(cached);
		out.addAll(actions);
		return out;
	}

	//without numbers, so "blocks 2 damage" and "blocks 5 damage" are the same sentence
	private static ArrayList<String> sentences( String text ){
		ArrayList<String> out = new ArrayList<>();
		for (String s : text.replaceAll("[0-9]", "").split("[.!?\\n]+")) out.add(normalize(s));
		return out;
	}

	// ---- search ----

	/** Results that match every word of the query, the topic and the kind (either can be null). Best first. */
	public static ArrayList<Result> search( String query, DevTopic topic, Kind kind ){
		ArrayList<Entry> all = all();

		HashSet<String> skip    = new HashSet<>(Arrays.asList(words("words_skip")));
		HashSet<String> against = new HashSet<>(Arrays.asList(words("words_against")));
		HashSet<String> immune  = new HashSet<>(Arrays.asList(words("words_immune")));
		HashSet<String> enemies = new HashSet<>(Arrays.asList(words("words_enemies")));

		boolean wantsProtection = false, wantsImmune = false;
		ArrayList<String> tokens = new ArrayList<>();
		ArrayList<DevTopic> topics = new ArrayList<>(); //the topic each token names, or null
		boolean anyTopic = topic != null;
		for (String word : normalize(query).trim().split(" ")){
			if (word.isEmpty() || skip.contains(word)) continue;
			if (against.contains(word)){ wantsProtection = true; continue; }
			if (kind == null && enemies.contains(word)){ kind = Kind.ENEMIES; continue; }
			if (immune.contains(word)) { wantsImmune = true;     continue; }
			DevTopic t = topicOf(word);
			anyTopic |= t != null;
			tokens.add(singular(word));
			topics.add(t);
		}

		ArrayList<Result> out = new ArrayList<>();
		for (Entry e : all){
			if (kind != null && e.kind != kind) continue;

			if (topic != null && !e.has(topic)) continue;
			DevTopic by = topic; //the topic that decides which section it goes in
			boolean named = true;

			int score = 0;
			boolean ok = true;
			for (int i = 0; i < tokens.size() && ok; i++){
				String token = " " + tokens.get(i);
				if (token.length() <= 4) token += " "; //"rat" shouldn't find "rather"
				DevTopic t = topics.get(i);
				boolean tagged = t != null && e.has(t);
				if (by == null && tagged) by = t;
				if (e.nameKey.contains(token) || (e.nameKey.contains(" " + tokens.get(i)) && tokens.get(i).length() >= 3)) score += 4;
				else {
					named = false;
					if (tagged)                         score += 2;
					else if (e.textKey.contains(token)) score += 1;
					else ok = false;
				}
			}
			if (!ok) continue;

			if (!anyTopic){
				out.add(new Result(e, named ? null : Relation.MENTIONS, score));
			} else if (by == null){
				if (!wantsProtection && !wantsImmune) out.add(new Result(e, Relation.MENTIONS, score));
			} else {
				//one thing can be in two sections: a fire elemental burns, and fire doesn't hurt it
				for (Relation r : Relation.values()){
					if (!e.is(r, by)) continue;
					if ((wantsProtection || wantsImmune)
							&& !(r == Relation.PROTECTS || (wantsImmune && r == Relation.IMMUNE))) continue;
					out.add(new Result(e, r, score));
				}
			}
		}

		//stable, so equal results keep the order of the dev menu's own lists
		Collections.sort(out, new Comparator<Result>() {
			@Override
			public int compare( Result a, Result b ) {
				if (a.relation != b.relation){
					return (a.relation == null ? -1 : a.relation.ordinal()) - (b.relation == null ? -1 : b.relation.ordinal());
				}
				if (a.relation == null && a.entry.kind != b.entry.kind){
					return a.entry.kind.ordinal() - b.entry.kind.ordinal();
				}
				return b.score - a.score;
			}
		});
		return out;
	}

	//both ways round, so half a word is enough: "electr" and "electricidad" name the same topic
	private static DevTopic topicOf( String word ){
		for (DevTopic t : DevTopic.values()){
			for (String w : topicWords[t.ordinal()]){
				if (word.startsWith(w) || (word.length() >= 4 && w.startsWith(word))) return t;
			}
		}
		return null;
	}

	private static String singular( String word ){
		return word.length() > 4 && word.endsWith("s") ? word.substring(0, word.length() - 1) : word;
	}

	private static String[] words( String key ){
		return Messages.get(DevCatalog.class, key).split(",");
	}

	//lower case, no accents or punctuation, and a space around every word: " contains" finds word beginnings
	static String normalize( String text ){
		String s = Normalizer.normalize(text, Normalizer.Form.NFD).toLowerCase(Locale.ENGLISH);
		StringBuilder out = new StringBuilder(s.length() + 2).append(' ');
		for (int i = 0; i < s.length(); i++){
			char c = s.charAt(i);
			if (Character.isLetterOrDigit(c)) out.append(c);
			else if (Character.getType(c) != Character.NON_SPACING_MARK && out.charAt(out.length() - 1) != ' ') out.append(' ');
		}
		if (out.charAt(out.length() - 1) != ' ') out.append(' ');
		return out.toString();
	}

	private static boolean hasAny( String normalized, String[] beginnings ){
		for (String w : beginnings){
			if (normalized.contains(" " + w)) return true;
		}
		return false;
	}

	// ---- contents ----

	private static final Class<?>[] FORK_ENCHANTS = { Stunning.class, Blinding.class, Culling.class, Binding.class, Initializing.class };
	private static final Class<?>[] FORK_GLYPHS   = { Melding.class, Charging.class };

	//what cures or protects without its text saying from what
	private static void protect( Entry e, Class<?> cls ){
		//PotionOfHealing.cure
		if (cls == PotionOfHealing.class || cls == ElixirOfHoneyedHealing.class || cls == PhantomMeat.class
				|| cls == HealingDart.class || cls == Mageroyal.Seed.class || cls == RegrowthBomb.class
				|| cls == NodItems.HoneyCake.class || cls == ModRemains.EmptyVial.class){
			add(e, DevTopic.POISON, DevTopic.BLEEDING, DevTopic.BLINDNESS);
		} else if (cls == DoctorKit.class){
			add(e, DevTopic.POISON, DevTopic.BLEEDING);

		//BlobImmunity
		} else if (cls == PotionOfPurity.class){
			add(e, DevTopic.GAS, DevTopic.FIRE, DevTopic.COLD, DevTopic.ELECTRICITY, DevTopic.ACID, DevTopic.PARALYSIS);
		} else if (cls == Books.OfCorrosion.class){
			add(e, DevTopic.GAS, DevTopic.ACID);

		//every harmful effect
		} else if (cls == PotionOfCleansing.class || cls == CleansingDart.class){
			add(e, DevTopic.FIRE, DevTopic.COLD, DevTopic.POISON, DevTopic.ACID, DevTopic.BLEEDING,
					DevTopic.PARALYSIS, DevTopic.BLINDNESS, DevTopic.MIND);

		} else if (cls == RingOfElements.class){
			add(e, DevTopic.FIRE, DevTopic.COLD, DevTopic.ELECTRICITY, DevTopic.POISON, DevTopic.GAS,
					DevTopic.ACID, DevTopic.PARALYSIS, DevTopic.MAGIC);
		} else if (cls == ElixirOfToxicEssence.class){
			add(e, DevTopic.POISON, DevTopic.GAS);
		} else if (cls == ElixirOfDragonsBlood.class || cls == Books.OfFire.class || cls == Brimstone.class){
			add(e, DevTopic.FIRE);
		} else if (cls == AquaBrew.class || cls == PotionOfStormClouds.class || cls == PotionOfFrost.class){
			add(e, DevTopic.FIRE); //they put it out
		} else if (cls == ElixirOfIcyTouch.class || cls == Books.OfFrost.class){
			add(e, DevTopic.COLD);
		} else if (cls == Books.OfThunder.class || cls == Potential.class){
			add(e, DevTopic.ELECTRICITY);
		} else if (cls == ScrollOfTeleportation.class){
			add(e, DevTopic.PARALYSIS); //frees from roots
		} else if (cls == PotionOfMagicalSight.class){
			add(e, DevTopic.BLINDNESS);
		} else if (cls == AntiMagic.class || cls == ScrollOfAntiMagic.class){
			add(e, DevTopic.MAGIC);
		} else if (cls == ScrollOfRemoveCurse.class){
			add(e, DevTopic.CURSES);
		}
	}

	private static void add( Entry e, DevTopic... topics ){
		e.protects.addAll(Arrays.asList(topics));
	}

	private static Kind kindOf( String group ){
		switch (group){
			case "cat_weapons": case "cat_uniques":                       return Kind.WEAPONS;
			case "cat_armor": case "cat_gear":                            return Kind.ARMOR;
			case "cat_missiles": case "cat_darts":                        return Kind.THROWN;
			case "cat_wands": case "cat_staffs":                          return Kind.WANDS;
			case "cat_rings": case "cat_artifacts": case "cat_trinkets":
			case "cat_pendants":                                          return Kind.JEWELRY;
			case "cat_potions": case "cat_elixirs":                       return Kind.POTIONS;
			case "cat_scrolls": case "cat_spells": case "cat_books":      return Kind.SCROLLS;
			case "cat_stones": case "cat_seeds":                          return Kind.PLANTS;
			case "cat_food":                                              return Kind.FOOD;
			case "cat_bombs": case "cat_mod_bombs":                       return Kind.BOMBS;
			default:                                                      return Kind.OTHER_ITEMS;
		}
	}

	private static void addItems( ArrayList<Entry> out ){
		HashSet<Class<?>> seen = new HashSet<>();
		for (Map.Entry<String, ArrayList<Class<?>>> group : WndDevItems.groups().entrySet()){
			String title = Messages.get(DevMenu.class, group.getKey());
			for (final Class<?> cls : group.getValue()){
				if (!Item.class.isAssignableFrom(cls) || !seen.add(cls)) continue;
				final Item sample = (Item) Reflection.newInstance(cls);
				if (sample == null) continue;
				Entry e = new Entry(kindOf(group.getKey()), title, WndDevItems.name(sample), WndDevItems.info(sample)){
					@Override
					public Image icon() {
						return new ItemSprite((Item) Reflection.newInstance(cls));
					}
					@Override
					public void pick( Runnable closeSearch ) {
						WndDevItems.pick(cls);
					}
				};
				protect(e, cls);
				out.add(e);
			}
		}
	}

	private static void addEnchants( ArrayList<Entry> out ){
		String enchants = Messages.get(DevCatalog.class, "enchants"), glyphs = Messages.get(DevCatalog.class, "glyphs");
		for (Class<?>[] group : new Class<?>[][]{ Weapon.Enchantment.common, Weapon.Enchantment.uncommon,
				Weapon.Enchantment.rare, FORK_ENCHANTS, Weapon.Enchantment.curses }){
			for (final Class<?> cls : group){
				final Weapon.Enchantment ench = (Weapon.Enchantment) Reflection.newInstance(cls);
				if (ench == null) continue;
				addOnItem(out, cls, enchants, ench.name(), ench.desc(), ench.curse(), new Maker() {
					@Override
					public Item make() {
						return new Shortsword().enchant((Weapon.Enchantment) Reflection.newInstance(cls));
					}
				});
			}
		}
		for (Class<?>[] group : new Class<?>[][]{ Armor.Glyph.common, Armor.Glyph.uncommon,
				Armor.Glyph.rare, FORK_GLYPHS, Armor.Glyph.curses }){
			for (final Class<?> cls : group){
				final Armor.Glyph glyph = (Armor.Glyph) Reflection.newInstance(cls);
				if (glyph == null) continue;
				addOnItem(out, cls, glyphs, glyph.name(), glyph.desc(), glyph.curse(), new Maker() {
					@Override
					public Item make() {
						return new LeatherArmor().inscribe((Armor.Glyph) Reflection.newInstance(cls));
					}
				});
			}
		}
	}

	private interface Maker {
		Item make();
	}

	//enchantments and glyphs are given on a plain sword or armor
	private static void addOnItem( ArrayList<Entry> out, Class<?> cls, String group, String name, final String desc,
	                               final boolean curse, final Maker maker ){
		Entry e = new Entry(Kind.ENCHANTS, group, name, desc){
			@Override
			public Image icon() {
				return new ItemSprite(maker.make());
			}
			@Override
			public void pick( Runnable closeSearch ) {
				WndDevPick.show(icon(), this.name, desc, Messages.get(DevMenu.class, "take"), new Runnable() {
					@Override
					public void run() {
						Sample.INSTANCE.play(Assets.Sounds.ITEM);
						Item item = maker.make();
						item.cursed = curse;
						DevMenu.giveItem(item);
					}
				}, null);
			}
		};
		protect(e, cls);
		out.add(e);
	}

	private static void addMobs( ArrayList<Entry> out ){
		for (int g = 0; g < WndDevMobs.GROUPS.length; g++){
			String title = Messages.get(DevMenu.class, WndDevMobs.GROUP_KEYS[g]);
			for (final Class<? extends Mob> cls : WndDevMobs.GROUPS[g]){
				final Mob sample = Reflection.newInstance(cls);
				if (sample == null) continue;
				Entry e = new Entry(sample instanceof NPC ? Kind.NPCS : Kind.ENEMIES, title, sample.name(), sample.description()){
					@Override
					public Image icon() {
						return sample.sprite();
					}
					@Override
					public void pick( Runnable closeSearch ) {
						WndDevMobs.pick(sample, closeSearch);
					}
				};
				for (DevTopic t : DevTopic.values()){
					for (Class<?> effect : t.effects){
						if (sample.isImmune(effect) || sample.resist(effect) < 1f) e.immune.add(t);
					}
				}
				out.add(e);
			}
		}
	}

	private static void addElements( ArrayList<Entry> out ){
		String title = Messages.get(DevMenu.class, "elements");
		for (final DevMenu.Element el : DevMenu.Element.values()){
			out.add(new Entry(Kind.ELEMENTS, title, el.title(), ""){
				@Override
				public Image icon() {
					return Icons.TARGET.get();
				}
				@Override
				public void pick( Runnable closeSearch ) {
					closeSearch.run();
					WndDevElements.pickCell(el);
				}
			});
		}
	}

	private static void addActions( ArrayList<Entry> out ){
		String section = "";
		for (final WndDevMenu.Entry action : WndDevMenu.entries()){
			if (action.action == null){
				section = action.title();
				continue;
			}
			out.add(new Entry(Kind.ACTIONS, section, action.title(), action.desc()){
				@Override
				public Image icon() {
					return Icons.PREFS.get();
				}
				@Override
				public void pick( Runnable closeSearch ) {
					closeSearch.run();
					WndDevMenu.run(action, new Runnable() {
						@Override
						public void run() {
							WndDevSearch.open();
						}
					});
				}
			});
		}
	}
}
