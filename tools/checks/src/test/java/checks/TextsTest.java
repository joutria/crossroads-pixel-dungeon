package checks;

import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.trinkets.TrinketSkill;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.trinkets.ForkTrinkets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkProfile;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.ui.InterfaceStyle;
import com.shatteredpixel.shatteredpixeldungeon.fork.ui.TitlePlace;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.HollowRose;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.RoseEnding;
import com.shatteredpixel.shatteredpixeldungeon.fork.story.AmuletVoice;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Bard;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.SisterAsh;
import com.shatteredpixel.shatteredpixeldungeon.fork.lore.Expedition;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Cartographer;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.Region;
import com.shatteredpixel.shatteredpixeldungeon.fork.story.AmuletTalk;
import com.shatteredpixel.shatteredpixeldungeon.fork.story.Rumors;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Languages;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;

import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.LineNumberNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;
import org.objectweb.asm.tree.analysis.Analyzer;
import org.objectweb.asm.tree.analysis.Frame;
import org.objectweb.asm.tree.analysis.SourceInterpreter;
import org.objectweb.asm.tree.analysis.SourceValue;

import java.io.Reader;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.LinkedHashSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** No text the game asks for may be missing, and the fork's own texts exist in English and in Spanish. */
public class TextsTest extends Check {

	private static final String GAME = "com.shatteredpixel.shatteredpixeldungeon.";
	private static final String MESSAGES = Type.getInternalName(Messages.class);
	private static final Path CUSTOM = Paths.get("messages/custom");

	//their "this" can be anything, also what never shows its text: textsOfThings makes and asks each one instead
	private static final Set<Class<?>> BASES = new HashSet<>(Arrays.asList(
			Item.class, Wand.class, MeleeWeapon.class, Char.class, Mob.class, Buff.class, FlavourBuff.class));

	//looked at and fine
	private static final Set<String> KNOWN = new HashSet<>(Arrays.asList(
			"actors.blobs.VaultFlameTraps desc",        //SPD's vault, which is not finished
			"fork.zones.ForkPortal$Echo desc",          //EchoMirrors describes it
			"fork.zones.ForkPortal$Echo desc_locked",
			"fork.zones.ForkPortal$Rival desc_locked",  //only the zones' ways in have a lock
			"fork.zones.ForkPortal$Temple desc_locked"));

	//classes the player never meets as they are: bases of others, recipe slots, projectiles and the like
	private static final Set<String> SHELLS = new HashSet<>(Arrays.asList(
			"actors.hero.Belongings$Backpack", "actors.hero.spells.HolyLance$HolyLanceVFX", "actors.mobs.GnollGeomancer$Boulder",
			"actors.mobs.npcs.DirectableAlly", "fork.alchemy.ForkRecipes$AnyGear", "fork.alchemy.ForkRecipes$AnyPiece",
			"fork.alchemy.ForkRecipes$AnyRing", "fork.alchemy.ForkRecipes$AnyStaff", "fork.items.trinkets.TrinketSkill", "items.Item", "items.artifacts.Artifact",
			"items.bags.Bag", "items.journal.AlchemyPage", "items.journal.GuidePage", "items.wands.WandOfRegrowth$Dewcatcher$Seed", "items.wands.WandOfRegrowth$Seedpod$Seed",
			"items.weapon.melee.MeleeWeapon", "plants.Plant$Seed", "sprites.TenguSprite$TenguShuriken"));

	//buffs and the like that only make sense on someone: made on their own, their name or description fails, and the
	//player never sees them that way. Looked at one by one; a new class here needs the same look, not a quiet pass
	private static final Set<String> NEED_OWNER = new HashSet<>(Arrays.asList(
			"actors.buffs.Berserk", "actors.buffs.PrismaticGuard", "actors.hero.Talent$SeerShotCooldown",
			"actors.hero.abilities.Ratmogrify$TransmogRat", "actors.hero.spells.RecallInscription$UsedItemTracker",
			"actors.hero.spells.Stasis$StasisBuff", "actors.mobs.CrystalMimic", "fork.classes.time.Hours", "fork.classes.devour.Belly",
			"items.potions.elixirs.ElixirOfMight$HTBoost", "items.potions.exotic.ExoticPotion",
			"actors.hero.spells.BodyForm$BodyFormBuff", "actors.hero.spells.SpiritForm$SpiritFormBuff")); //SPD's: no effect, no args

	private final Set<String> faults = new TreeSet<>();

	@BeforeClass
	public static void start() throws Exception {
		Headless.start();
		Messages.setup(Languages.ENGLISH); //every other language falls back on English
	}

	/**
	 * Reads the compiled game and checks each Messages.get whose key is written out in the code. For
	 * Messages.get(this, ...) the key must exist for every class that can be "this". Keys put together
	 * while playing can't be seen here; the ones that follow a list are in textsOfLists.
	 */
	@Test
	public void textsAskedForByTheCode() throws Exception {
		//each class with the classes that extend it, itself included
		Map<String, List<Class<?>>> family = new HashMap<>();
		List<ClassNode> nodes = new ArrayList<>();
		for (Path f : compiled()){
			ClassNode node = new ClassNode();
			new ClassReader(Files.readAllBytes(f)).accept(node, ClassReader.SKIP_FRAMES);
			nodes.add(node);
			Class<?> c = load(node.name);
			if (Modifier.isAbstract(c.getModifiers())) continue;
			for (Class<?> up = c; up != null; up = up.getSuperclass()) {
				family.computeIfAbsent(Type.getInternalName(up), k -> new ArrayList<>()).add(c);
			}
		}

		int calls = 0, checked = 0;
		for (ClassNode node : nodes){
			for (MethodNode method : node.methods){
				if (!callsMessages(method)) continue;
				Frame<SourceValue>[] frames = new Analyzer<>(new SourceInterpreter()).analyze(node.name, method);
				for (int i = 0; i < frames.length; i++){
					AbstractInsnNode insn = method.instructions.get(i);
					if (!isGet(insn) || frames[i] == null) continue;
					calls++;
					Frame<SourceValue> frame = frames[i];
					int top = frame.getStackSize();
					boolean plain = Type.getArgumentTypes(((MethodInsnNode) insn).desc).length == 2;
					List<Class<?>> owners = new ArrayList<>();
					if (plain) owners.add(null);
					else for (AbstractInsnNode from : frame.getStack(top - 3).insns) owners.addAll(owners(from, node, method, family));
					boolean seen = false;
					for (AbstractInsnNode from : frame.getStack(top - 2).insns){
						if (!(from instanceof LdcInsnNode) || !(((LdcInsnNode) from).cst instanceof String)) continue;
						String key = (String) ((LdcInsnNode) from).cst;
						for (Class<?> owner : owners){
							seen = true;
							String name = owner == null ? "" : owner.getName().replace(GAME, "") + " ";
							if (missing(owner, key) && !KNOWN.contains(name + key)) faults.add(name + key
									+ "   (" + node.sourceFile + ":" + line(insn) + ")");
						}
					}
					if (seen) checked++;
				}
			}
		}
		System.out.println(checked + " of " + calls + " Messages.get calls checked");
		//if this ever stops seeing the calls it must not pass quietly
		Assert.assertTrue("only " + checked + " of " + calls + " calls could be checked", checked > 3000);
		finish("texts missing");
	}

	/** Every item, creature, trap, plant and visible buff has a name and a description. */
	@Test
	public void textsOfThings() throws Exception {
		Headless.seedRandom(1);
		GamesInProgress.selectedClass = HeroClass.WARRIOR;
		Dungeon.seed = 1;
		Dungeon.init();
		Dungeon.level = Dungeon.newLevel();

		int things = 0, needOwner = 0;
		for (Path f : compiled()){
			String file = Paths.get(System.getProperty("checks.classes")).relativize(f).toString();
			Class<?> c = load(file.substring(0, file.length() - ".class".length()).replace('\\', '/'));
			String name = c.getName().replace(GAME, "");
			if (Modifier.isAbstract(c.getModifiers()) || c.isAnonymousClass() || name.endsWith("$PlaceHolder") || SHELLS.contains(name)) continue;
			if (!Item.class.isAssignableFrom(c) && !Mob.class.isAssignableFrom(c) && !Buff.class.isAssignableFrom(c)
					&& !Trap.class.isAssignableFrom(c) && !Plant.class.isAssignableFrom(c)) continue;
			Constructor<?> make;
			try {
				make = c.getDeclaredConstructor();
			} catch (NoSuchMethodException e){
				continue; //the game can't make it by its class either
			}
			make.setAccessible(true);
			int caught = Headless.reported.size();
			try {
				Object o = make.newInstance();
				things++;
				if (o instanceof Item){ text(name, ((Item) o).name()); text(name, ((Item) o).desc()); }
				if (o instanceof Mob){ text(name, ((Mob) o).name()); text(name, ((Mob) o).description()); }
				if (o instanceof Trap){ text(name, ((Trap) o).name()); text(name, ((Trap) o).desc()); }
				if (o instanceof Plant){ text(name, ((Plant) o).name()); text(name, ((Plant) o).desc()); }
				if (o instanceof Buff && ((Buff) o).icon() != BuffIndicator.NONE){ text(name, ((Buff) o).name()); text(name, ((Buff) o).desc()); }
			} catch (Throwable t){
				Headless.reported.add(t);
			}
			if (Headless.reported.size() > caught){
				//only those named in NEED_OWNER may fail without someone carrying them: any other one is a text that breaks
				if (NEED_OWNER.contains(name)) needOwner++;
				else faults.add(name + " can't give its name or description: " + Headless.reported.get(caught));
				Headless.reported.subList(caught, Headless.reported.size()).clear();
			}
		}
		System.out.println(things + " things asked for their texts, " + needOwner + " can't answer on their own");
		Assert.assertTrue("only " + things + " things could be made", things > 1000);
		finish("texts missing");
	}

	@Test
	public void textsOfLists(){
		for (HeroClass c : HeroClass.values()){ text("hero " + c, c.title()); text("hero " + c, c.desc()); }
		for (HeroSubClass c : HeroSubClass.values()) if (c != HeroSubClass.NONE){ text("subclass " + c, c.title()); text("subclass " + c, c.desc()); }
		for (Talent t : Talent.values()){ text("talent " + t, t.title()); text("talent " + t, t.desc()); }
		for (ForkSettings.Feature f : ForkSettings.Feature.values()){
			text("switch " + f, Messages.get(ForkSettings.class, f.key));
			text("switch " + f, Messages.get(ForkSettings.class, f.key + "_desc"));
		}
		for (InterfaceStyle s : InterfaceStyle.values()) text("interface style " + s, s.title());
		for (TitlePlace p : TitlePlace.values()) text("menu background " + p, TitlePlace.title(p.name()));
		text("menu background", TitlePlace.title(TitlePlace.CHANGING));
		text("menu background", TitlePlace.title(TitlePlace.CLASSIC));
		//v2.3 items that join: lines put together while playing
		for (int i = 0; i < 3; i++) text("sister ash rest " + i, Messages.get(SisterAsh.class, "rested_" + i));
		text("bard verse rested", Messages.get(Bard.class, "verse_rested"));
		text("quest dwarf exile", Messages.get(ForkQuests.class, "q_dwarf_exile"));
		text("quest dwarf exile", Messages.get(ForkQuests.class, "q_dwarf_exile_desc"));
		for (ForkProfile p : ForkProfile.values()){
			text("profile " + p, Messages.get(ForkProfile.class, p.key));
			text("profile " + p, Messages.get(ForkProfile.class, p.key + "_desc"));
		}
		//the hollow soul's mumbles and forgotten orders, and the rose's fuse action ("ac_" + action)
		for (int i = 1; i <= 6; i++) text("hollow soul mumble " + i, Messages.get(HollowRose.HollowSoul.class, "mumble_" + i));
		for (int i = 1; i <= 3; i++) text("hollow soul forgot " + i, Messages.get(HollowRose.HollowSoul.class, "forgot_" + i));
		text("dried rose fuse", Messages.get(DriedRose.class, "ac_" + HollowRose.AC_FUSE));
		//the dried rose's three endings
		text("rose carried out", AmuletVoice.txt("back_" + RoseEnding.CARRIED));
		text("rose left below", AmuletVoice.txt("below_" + RoseEnding.LEFT));
		text("rose fused", AmuletVoice.txt("below_" + RoseEnding.FUSED));
		//the surveyor's log: each page, what the Cartographer says when she reads it, and what she knows by region
		for (String p : Expedition.pages()){
			text("log page " + p, Expedition.title(p));
			text("log page " + p, Expedition.text(p));
			text("log page " + p, Messages.get(Cartographer.class, "log_read_" + p));
		}
		for (Region r : Region.values()) text("log region " + r, Messages.get(Cartographer.class, "log_known_" + r.id));
		//everyone in Rumors.speaker() but the Cartographer, who has her own talk about the log
		for (String who : new String[]{ "ash", "hunter", "tamer", "alchemist", "trader" }){
			text("log rumor " + who, Messages.get(Rumors.class, "log_" + who));
		}
		for (String k : new String[]{ "opt_log", "hello_log_done", "log_none", "log_known_all", "ilsa_compass", "ilsa_compass_hint", "ilsa_compass_page", "opt_show_page" }) text("log talk " + k, Messages.get(Cartographer.class, k));
		text("bard verse expedition", Messages.get(Bard.class, "verse_expedition"));
		//what everyone says when the hero carries the Amulet
		for (String id : AmuletTalk.IDS) text("amulet talk " + id, Messages.get(AmuletTalk.class, id));
		//what each trinket gives, for the abilities menu
		Set<Class<?>> trinkets = new LinkedHashSet<>(Arrays.asList(Generator.Category.TRINKET.classes));
		trinkets.addAll(Arrays.asList(ForkTrinkets.ALL));
		trinkets.remove(ForkTrinkets.GemNecklace.class); //it says its ring
		for (Class<?> t : trinkets) text("trinket as an ability " + t.getSimpleName(), Messages.get(TrinketSkill.class, t.getSimpleName().toLowerCase(Locale.ENGLISH)));
		finish("texts missing");
	}

	@Test
	public void sameTextsInEnglishAndSpanish() throws Exception {
		Map<String, String> english = read("custom.properties"), spanish = read("custom_es.properties");
		for (String k : english.keySet()) if (!spanish.containsKey(k)) faults.add("not in Spanish: " + k);
		for (String k : spanish.keySet()){
			//a Spanish text may also replace one of SPD's own
			if (!english.containsKey(k)){ if (missing(null, k)) faults.add("not in English: " + k); }
			else if (!holes(english.get(k)).equals(holes(spanish.get(k)))) {
				faults.add("%s, %d... are not the same: " + k + "  " + holes(english.get(k)) + " / " + holes(spanish.get(k)));
			}
		}
		finish("texts that differ");
	}

	private static List<Path> compiled() throws Exception {
		try (Stream<Path> all = Files.walk(Paths.get(System.getProperty("checks.classes")))){
			return all.filter(f -> f.toString().endsWith(".class")).sorted().collect(Collectors.toList());
		}
	}

	private static boolean callsMessages( MethodNode method ){
		for (AbstractInsnNode insn : method.instructions) if (isGet(insn)) return true;
		return false;
	}

	private static boolean isGet( AbstractInsnNode insn ){
		return insn instanceof MethodInsnNode && ((MethodInsnNode) insn).owner.equals(MESSAGES) && ((MethodInsnNode) insn).name.equals("get");
	}

	private static List<Class<?>> owners( AbstractInsnNode from, ClassNode node, MethodNode method, Map<String, List<Class<?>>> family ) throws Exception {
		List<Class<?>> result = new ArrayList<>();
		if (from instanceof LdcInsnNode && ((LdcInsnNode) from).cst instanceof Type) {
			result.add(load(((Type) ((LdcInsnNode) from).cst).getInternalName()));
		} else if (from instanceof VarInsnNode && ((VarInsnNode) from).var == 0 && (method.access & Opcodes.ACC_STATIC) == 0) {
			if (!BASES.contains(load(node.name))) result.addAll(family.getOrDefault(node.name, new ArrayList<>()));
		}
		return result;
	}

	private static Class<?> load( String internalName ) throws ClassNotFoundException {
		return Class.forName(internalName.replace('/', '.'), false, TextsTest.class.getClassLoader());
	}

	private static int line( AbstractInsnNode insn ){
		while (insn != null && !(insn instanceof LineNumberNode)) insn = insn.getPrevious();
		return insn == null ? 0 : ((LineNumberNode) insn).line;
	}

	private static boolean missing( Class<?> owner, String key ){
		return Messages.get(owner, key).contains(Messages.NO_TEXT_FOUND);
	}

	private void text( String what, String text ){
		if (text != null && text.contains(Messages.NO_TEXT_FOUND)) faults.add(what);
	}

	private static Map<String, String> read( String file ) throws Exception {
		Properties p = new Properties();
		try (Reader in = Files.newBufferedReader(CUSTOM.resolve(file), StandardCharsets.UTF_8)){
			p.load(in);
		}
		Map<String, String> texts = new TreeMap<>();
		for (String k : p.stringPropertyNames()) texts.put(k, p.getProperty(k));
		return texts;
	}

	private static final Pattern HOLE = Pattern.compile("%(?:(\\d+)\\$)?[-+,.0-9]*([a-zA-Z%])");

	//the values a text needs, by position: "%2$s of %1$d" and "%1$d, %2$s" need the same
	private static Map<Integer, String> holes( String text ){
		Map<Integer, String> holes = new TreeMap<>();
		int next = 1;
		Matcher m = HOLE.matcher(text);
		while (m.find()){
			if (m.group(2).equals("%")) continue;
			holes.put(m.group(1) != null ? Integer.parseInt(m.group(1)) : next++, m.group(2));
		}
		return holes;
	}

	private void finish( String what ){
		if (!faults.isEmpty()) Assert.fail(faults.size() + " " + what + ":\n  " + String.join("\n  ", faults));
	}
}
