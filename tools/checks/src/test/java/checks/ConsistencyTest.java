package checks;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkHooks;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Recipe;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Random;

import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Work on how the code is organized must not change how the game plays (Jose, Dec 29 2026). What the game holds, how
 * strong everything is and the floors of whole runs are compared with what was recorded (see {@link Recorded}); {@link RecordedFightsTest}
 * does the same with fights. First recorded with the code as it was before it was split in layers.
 */
public class ConsistencyTest extends Check {

	private static final int RUNS = 4;

	@BeforeClass
	public static void start() throws Exception {
		Arena.start();
	}

	private static void asShipped(){
		for (ForkSettings.Feature f : ForkSettings.Feature.values()) ForkSettings.set(f, f.defaultOn);
	}

	/** A saved game names the classes of what it holds: one that is renamed or moved to another package is lost. */
	@Test
	public void savesFindTheirClasses() throws Exception {
		List<String> names = new ArrayList<>();
		for (Class<?> cls : all(Bundlable.class)) names.add(cls.getName());
		Recorded.same("saved-classes", names, true);
	}

	/** Loot and its chances, recipes, enchantments, heroes and lists. Order matters: saves keep some of these by place. */
	@Test
	public void contents() throws Exception {
		List<String> out = new ArrayList<>();
		asShipped();
		Arena.floor(HeroClass.WARRIOR, 1, 1);
		loot("as shipped", out);
		for (ForkSettings.Feature f : ForkSettings.Feature.values()) ForkSettings.set(f, false);
		Generator.fullReset();
		loot("all off", out);
		asShipped();
		Generator.fullReset();

		for (Class<?> pool : new Class<?>[]{ Weapon.Enchantment.class, Armor.Glyph.class }){
			for (String kind : new String[]{ "common", "uncommon", "rare", "curses" }){
				List<Class<?>> list = new ArrayList<>(Arrays.asList((Class<?>[]) get(pool, kind, null)));
				if (kind.equals("uncommon")){
					if (pool == Armor.Glyph.class) ForkHooks.addUncommonGlyphs(list);
					else ForkHooks.addUncommonEnchants(list);
				}
				out.add(kind + " " + pool.getSimpleName() + " = " + names(list));
			}
		}
		for (Field f : Recipe.class.getDeclaredFields()){
			if (f.getType() != Recipe[].class) continue;
			f.setAccessible(true);
			List<Class<?>> list = new ArrayList<>();
			for (Recipe r : (Recipe[]) f.get(null)) list.add(r.getClass());
			out.add(f.getName() + " = " + names(list));
		}
		for (Field f : Bomb.EnhanceBomb.class.getDeclaredFields()){
			if (!Map.class.isAssignableFrom(f.getType())) continue;
			f.setAccessible(true);
			Map<String, String> sorted = new TreeMap<>();
			for (Map.Entry<?, ?> e : ((Map<?, ?>) f.get(null)).entrySet()) sorted.put(text(e.getKey()), text(e.getValue()));
			out.add("bombs " + f.getName() + " = " + sorted);
		}
		for (Catalog c : Catalog.values()) out.add("catalog " + c.name() + " = " + names(c.items()));
		for (Bestiary b : Bestiary.values()) out.add("bestiary " + b.name() + " = " + names(b.entities()));
		out.add("badges = " + Arrays.toString(Badges.Badge.values()));
		for (ForkSettings.Feature f : ForkSettings.Feature.values()) out.add("switch " + f + " = " + f.key + " " + f.defaultOn + " " + f.group);

		for (HeroClass cls : HeroClass.values()){
			Arena.floor(cls, 1, 1);
			Hero hero = Arena.hero;
			List<String> has = new ArrayList<>();
			for (Item i : hero.belongings) has.add(describe(i));
			TreeSet<String> buffs = new TreeSet<>();
			for (Buff b : hero.buffs()) buffs.add(text(b.getClass()));
			out.add("hero " + cls + " = " + hero.HT + " health, " + hero.STR + " strength, " + has + ", " + buffs);
			ArrayList<java.util.LinkedHashMap<Talent, Integer>> talents = new ArrayList<>();
			Talent.initClassTalents(cls, talents);
			out.add("talents " + cls + " = " + talents);
			List<Class<?>> abilities = new ArrayList<>();
			for (ArmorAbility a : cls.armorAbilities()) abilities.add(a.getClass());
			out.add("abilities " + cls + " = " + names(abilities));
			for (HeroSubClass sub : cls.subClasses()){
				talents = new ArrayList<>();
				Talent.initSubclassTalents(sub, talents);
				out.add("talents " + cls + " " + sub + " = " + talents);
			}
		}
		Recorded.same("contents", out, false);
	}

	/** Damage, armor, price and strength of every item, and health and defense of every creature. */
	@Test
	public void numbers() throws Exception {
		asShipped();
		Arena.floor(HeroClass.WARRIOR, 7, 1);
		List<String> out = new ArrayList<>();
		for (Class<?> cls : all(Item.class, Mob.class)){
			if (Modifier.isAbstract(cls.getModifiers())) continue;
			Object made;
			Headless.seedRandom(1);
			try {
				made = cls.getDeclaredConstructor().newInstance();
			} catch (NoSuchMethodException | IllegalAccessException e){
				continue; //the game can't make one from its name either
			} catch (java.lang.reflect.InvocationTargetException e){
				out.add(cls.getName().replaceFirst(".*shatteredpixeldungeon\\.", "") + " = not on its own");
				continue;
			}
			String line;
			try {
				line = made instanceof Mob ? numbers((Mob) made) : numbers((Item) made);
			} catch (RuntimeException e){
				line = e.getClass().getSimpleName(); //it only works on a floor or in somebody's hands
			}
			out.add(cls.getName().replaceFirst(".*shatteredpixeldungeon\\.", "") + " = " + line);
		}
		Headless.reported.clear(); //made out of place on purpose
		Assert.assertTrue("too few things: " + out.size(), out.size() > 700);
		Recorded.same("numbers", out, true);
	}

	private static String numbers( Item i ){
		String s = "price " + i.value() + ", image " + i.image() + (i.stackable ? ", piles up" : "") + (i.isUpgradable() ? ", upgradable" : "");
		if (i instanceof MeleeWeapon) s += ", tier " + ((MeleeWeapon) i).tier;
		if (i instanceof Weapon){
			Weapon w = (Weapon) i;
			s += ", damage " + w.min(0) + "-" + w.max(0) + ", +5 " + w.min(5) + "-" + w.max(5) + ", strength " + w.STRReq(0)
					+ ", accuracy " + w.ACC + ", delay " + w.DLY + ", reach " + w.RCH;
		}
		if (i instanceof Armor){
			Armor a = (Armor) i;
			s += ", armor " + a.DRMin(0) + "-" + a.DRMax(0) + ", +5 " + a.DRMin(5) + "-" + a.DRMax(5) + ", strength " + a.STRReq(0);
		}
		return s;
	}

	private static String numbers( Mob m ) throws ReflectiveOperationException {
		String s = "health " + m.HT + ", defense " + m.defenseSkill + ", experience " + m.EXP + " to level " + m.maxLvl + ", sight " + m.viewDistance
				+ ", speed " + get(Char.class, "baseSpeed", m) + ", " + m.alignment;
		int hits = 0, armor = 0;
		for (int i = 0; i < 20; i++) hits += m.damageRoll();
		for (int i = 0; i < 20; i++) armor += m.drRoll();
		return s + ", 20 hits " + hits + ", 20 blocks " + armor + ", accuracy " + m.attackSkill(null);
	}

	/** Whole runs as the game ships, by their stairs: the walls, creatures, things, traps and plants of every floor. */
	@Test
	public void floors() throws Exception {
		asShipped();
		List<String> out = new ArrayList<>();
		HeroClass[] heroes = HeroClass.values();
		for (int run = 0; run < RUNS; run++){
			HeroClass hero = heroes[run * 4 % heroes.length];
			GamesInProgress.curSlot = 1;
			GamesInProgress.selectedClass = hero;
			Dungeon.hero = null;
			Dungeon.level = null;
			Dungeon.seed = 77_000 + run;
			Dungeon.customSeedText = "";
			Mob.clearHeldAllies();
			Headless.seedRandom(Dungeon.seed);
			Dungeon.init();
			int[] at = { 1, 0 };
			for (int floor = 0; at != null && floor < 60; floor++){
				LevelTransition down = null;
				List<LevelTransition> aside = new ArrayList<>();
				for (LevelTransition t : new ArrayList<>(floor(run + " " + hero, at[0], at[1], out).transitions)){
					if (t.type == LevelTransition.Type.REGULAR_EXIT) down = t;
					if (t.type == LevelTransition.Type.BRANCH_EXIT) aside.add(t);
				}
				for (LevelTransition t : aside) floor(run + " " + hero, t.destDepth, t.destBranch, out);
				at = down == null || at[0] >= 26 && at[1] == 0 ? null : new int[]{ down.destDepth, down.destBranch };
			}
		}
		Assert.assertTrue("too few floors: " + out.size(), out.size() > 50 * RUNS);
		Recorded.same("floors", out, false);
	}

	private static Level floor( String run, int depth, int branch, List<String> out ) throws Exception {
		Headless.seedRandom(Dungeon.seed * 31 + depth + 1000L * branch);
		Dungeon.depth = depth;
		Dungeon.branch = branch;
		Level level = Dungeon.newLevel();
		TreeSet<String> mobs = new TreeSet<>(), things = new TreeSet<>(), rest = new TreeSet<>();
		for (Mob m : level.mobs) mobs.add(text(m.getClass()) + "@" + m.pos + " " + m.HP);
		for (Heap h : level.heaps.valueList()){
			List<String> in = new ArrayList<>();
			for (Item i : h.items) in.add(describe(i));
			things.add(h.type + "@" + h.pos + " " + in);
		}
		for (Trap t : level.traps.valueList()) rest.add(text(t.getClass()) + "@" + t.pos + t.visible);
		for (Plant p : level.plants.valueList()) rest.add(text(p.getClass()) + "@" + p.pos);
		for (LevelTransition t : level.transitions) rest.add(t.type + "@" + t.cell() + " " + t.destDepth + "/" + t.destBranch);
		out.add("run " + run + ", floor " + depth + "/" + branch + ", " + out.size() + " = " + level.getClass().getSimpleName() + " " + level.width() + "x" + level.height()
				+ " " + level.feeling + ", map " + Integer.toHexString(Arrays.hashCode(level.map))
				+ ", " + mobs.size() + " creatures " + Integer.toHexString(mobs.toString().hashCode())
				+ ", " + things.size() + " heaps " + Integer.toHexString(things.toString().hashCode())
				+ ", " + rest.size() + " traps, plants and stairs " + Integer.toHexString(rest.toString().hashCode()));
		Dungeon.switchLevel(level, level.entrance());
		return level;
	}

	private static void loot( String when, List<String> out ) throws Exception {
		out.add("kinds of loot, " + when + " = " + Arrays.toString(Generator.Category.values()));
		for (Generator.Category c : Generator.Category.values()){
			out.add("loot " + c + ", " + when + " = " + (c.classes == null ? "-" : names(Arrays.asList(c.classes)))
					+ " chances " + Arrays.toString(c.probs) + " " + Arrays.toString(c.defaultProbs) + " " + Arrays.toString(c.defaultProbs2));
		}
	}

	private static String describe( Item i ){
		return text(i.getClass()) + (i.level() != 0 ? " +" + i.level() : "") + (i.quantity() != 1 ? " x" + i.quantity() : "") + (i.cursed ? " cursed" : "");
	}

	private static String names( Collection<? extends Class<?>> list ){
		return list.stream().map(ConsistencyTest::text).collect(Collectors.joining(" "));
	}

	private static String text( Object o ){
		return o instanceof Class ? ((Class<?>) o).getName().replaceAll(".*[.]", "") : String.valueOf(o);
	}

	private static Object get( Class<?> cls, String field, Object from ) throws ReflectiveOperationException {
		Field f = cls.getDeclaredField(field);
		f.setAccessible(true);
		return f.get(from);
	}

	private static List<Class<?>> all( Class<?>... kinds ) throws Exception {
		Path root = Paths.get(System.getProperty("checks.classes"));
		List<Class<?>> found = new ArrayList<>();
		try (Stream<Path> files = Files.walk(root)){
			for (String name : files.map(f -> root.relativize(f).toString()).filter(f -> f.endsWith(".class")).sorted().collect(Collectors.toList())){
				Class<?> cls = Class.forName(name.substring(0, name.length() - 6).replace('/', '.').replace('\\', '.'), false, ConsistencyTest.class.getClassLoader());
				for (Class<?> kind : kinds) if (kind.isAssignableFrom(cls)) { found.add(cls); break; }
			}
		}
		return found;
	}
}
