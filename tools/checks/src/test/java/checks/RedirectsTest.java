package checks;

import org.junit.BeforeClass;
import org.junit.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeInsnNode;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Our layer's "!important" (Jose, Dec 29 2026: "we need to make sure our layer takes those function calls and redirects them
 * the right way"). Shattered's files keep Shattered's words, and the build sends the calls in tools/fork/redirects.txt to ours
 * (crossroads/redirects.gradle). This reads the game as it was compiled, not its source: whatever Shattered writes, and however the
 * game is built, the code that runs must call ours. tools/fork/test_redirects.py checks the rules themselves.
 */
public class RedirectsTest extends Check {

	private static final String SPD = "com/shatteredpixel/shatteredpixeldungeon/";
	private static final Set<String> SIX = new HashSet<>(Arrays.asList("WARRIOR", "MAGE", "ROGUE", "HUNTRESS", "DUELIST", "CLERIC"));
	//a record of a past run is not the hero playing (the exception in redirects.txt)
	private static final Set<String> OWN_CLASS_RIGHT = new HashSet<>(Arrays.asList(SPD + "scenes/RankingsScene"));

	private static List<ClassNode> shattered;

	@BeforeClass
	public static void read() throws IOException {
		Path classes = Paths.get(System.getProperty("checks.classes"));
		Path sources = Paths.get("../java"); //tests run in core/src/main/assets
		shattered = new ArrayList<>();
		List<Path> files;
		try (Stream<Path> all = Files.walk(classes)){
			files = all.filter(f -> f.toString().endsWith(".class")).sorted().collect(Collectors.toList());
		}
		for (Path f : files){
			String name = classes.relativize(f).toString().replace('\\', '/');
			String outer = name.replaceAll("\\$.*", "").replace(".class", "");
			//only what was compiled from Shattered's own files
			if (!Files.exists(sources.resolve(outer + ".java"))) continue;
			ClassNode node = new ClassNode();
			new ClassReader(Files.readAllBytes(f)).accept(node, ClassReader.SKIP_FRAMES);
			shattered.add(node);
		}
		assertTrue("Shattered's compiled classes not found", shattered.size() > 1000);
	}

	/** heroClass == HeroClass.MAGE would leave the Rat King out: Shattered's code asks heroClass.is(MAGE) once compiled. */
	@Test
	public void noHeroClassCheckOfShatteredLeavesTheRatKingOut(){
		List<String> found = new ArrayList<>();
		for (ClassNode c : shattered){
			if (OWN_CLASS_RIGHT.contains(c.name.replaceAll("\\$.*", ""))) continue;
			for (MethodNode m : c.methods){
				for (AbstractInsnNode i : m.instructions){
					if (i.getOpcode() != Opcodes.GETSTATIC) continue;
					FieldInsnNode f = (FieldInsnNode) i;
					if (!f.owner.equals(SPD + "actors/hero/HeroClass") || !SIX.contains(f.name)) continue;
					AbstractInsnNode next = i.getNext(), before = i.getPrevious();
					boolean compared = next != null && (next.getOpcode() == Opcodes.IF_ACMPEQ || next.getOpcode() == Opcodes.IF_ACMPNE);
					boolean heroClass = before instanceof FieldInsnNode && ((FieldInsnNode) before).name.equals("heroClass");
					if (compared && heroClass) found.add(c.name + "." + m.name + " compares heroClass with " + f.name);
				}
			}
		}
		assertEquals("Shattered's checks of the hero's class that the Rat King misses. Add a rule to tools/fork/redirects.txt "
				+ "(or an exception, if Shattered's own check is right there)", new ArrayList<String>(), found);
	}

	/** A trinket can also be held as an ability: Shattered's lookups of a trinket go through ForkHooks.trinket. */
	@Test
	public void trinketsAreLookedUpThroughOurs(){
		List<String> found = new ArrayList<>();
		for (ClassNode c : shattered){
			for (MethodNode m : c.methods){
				for (AbstractInsnNode i : m.instructions){
					if (!(i instanceof LdcInsnNode) || !(((LdcInsnNode) i).cst instanceof Type)) continue;
					String type = ((Type) ((LdcInsnNode) i).cst).getInternalName();
					if (!type.startsWith(SPD + "items/trinkets/") || type.endsWith("/Trinket") || type.endsWith("/TrinketCatalyst")) continue;
					AbstractInsnNode next = i.getNext();
					if (next instanceof MethodInsnNode && ((MethodInsnNode) next).name.equals("getItem")
							&& ((MethodInsnNode) next).owner.equals(SPD + "actors/hero/Belongings")){
						found.add(c.name + "." + m.name + " looks for " + type.substring(type.lastIndexOf('/') + 1) + " in the belongings");
					}
				}
			}
		}
		assertEquals("Trinket lookups that miss trinkets held as abilities. The rule of {trinket} in tools/fork/redirects.txt "
				+ "should catch them: see why it didn't", new ArrayList<String>(), found);
	}

	/** Where a piece of ours replaces one of Shattered's, Shattered's code creates ours. */
	@Test
	public void ourPiecesReplaceTheirs() throws Exception {
		String[][] replaced = {
				//class that creates it, Shattered's piece, ours
				{ "scenes/GameScene", "scenes/CellSelector", "fork/ui/HoldSelector" },
				{ "windows/WndHero", "windows/WndHero$StatsTab", "fork/hero/ForkStatsTab" },
				{ "windows/WndJournal", "windows/WndJournal$NotesTab", "fork/journal/NotesView" },
		};
		for (String[] r : replaced){
			boolean theirs = false, ours = false;
			for (ClassNode c : shattered){
				if (!c.name.equals(SPD + r[0])) continue;
				for (MethodNode m : c.methods){
					for (AbstractInsnNode i : m.instructions){
						if (i.getOpcode() != Opcodes.NEW) continue;
						String made = ((TypeInsnNode) i).desc;
						theirs |= made.equals(SPD + r[1]);
						ours |= made.equals(SPD + r[2]);
					}
				}
			}
			assertTrue(r[0] + " no longer makes " + r[2] + ": see tools/fork/redirects.txt", ours);
			assertTrue(r[0] + " makes Shattered's " + r[1] + " where ours replaces it", !theirs);
		}
		ClassLoader loader = RedirectsTest.class.getClassLoader();
		assertEquals(Class.forName("com.shatteredpixel.shatteredpixeldungeon.fork.hero.ForkStatsTab", false, loader),
				Class.forName("com.shatteredpixel.shatteredpixeldungeon.windows.WndHero", false, loader).getDeclaredField("stats").getType());
	}
}
