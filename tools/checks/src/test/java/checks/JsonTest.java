package checks;

import com.watabou.utils.Bundle;

import org.junit.BeforeClass;
import org.junit.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.ZipFile;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * org.json, which reads and writes every save. The PC version carries its own, the current one; phones use the one
 * inside Android, which has fewer methods. The checks run with the one of the PC version.
 */
public class JsonTest extends Check {

	@BeforeClass
	public static void start() throws Exception {
		Headless.start();
	}

	//the org.json of 2017 ran out of stack here, an Error that nothing catches
	@Test
	public void aFileNestedWithoutEndIsRefused() throws Exception {
		for (String open : new String[]{ "[", "{\"a\":" }) {
			StringBuilder json = new StringBuilder();
			for (int i = 0; i < 100_000; i++) json.append(open);
			try {
				Bundle.read(new ByteArrayInputStream(json.toString().getBytes("UTF-8")));
				fail("read a file nested 100000 times");
			} catch (IOException expected) {
				//what the game shows as a damaged save. It also reports it, which is right here
				assertFalse(Headless.reported.isEmpty());
				Headless.reported.clear();
			}
		}
	}

	@Test
	public void theDesktopVersionTakesTheSameLibrary() throws Exception {
		//tests run in core/src/main/assets
		String build = new String(Files.readAllBytes(new File("../../../../desktop/build.gradle").toPath()), "UTF-8");
		assertTrue(build.contains("runtimeOnly \"org.json:json:$pcJsonVersion\""));
	}

	@Test
	public void valuesComeBackAsTheyWere() throws Exception {
		Bundle saved = new Bundle();
		saved.put("int", -3);
		saved.put("long", 1L << 60);
		saved.put("float", 0.1f);
		saved.put("large", 1e10f);
		saved.put("text", "ñ </a> \" \\ \n \u2028 €");
		saved.put("floats", new float[]{ 1f, 0.1f, -2.5f });
		saved.put("yes", true);
		ByteArrayOutputStream file = new ByteArrayOutputStream();
		assertTrue(Bundle.write(saved, file));
		Bundle read = Bundle.read(new ByteArrayInputStream(file.toByteArray()));
		assertEquals(-3, read.getInt("int"));
		assertEquals(1L << 60, read.getLong("long"));
		assertEquals(0.1f, read.getFloat("float"), 0f);
		assertEquals(1e10f, read.getFloat("large"), 0f);
		assertEquals("ñ </a> \" \\ \n \u2028 €", read.getString("text"));
		assertArrayEquals(new float[]{ 1f, 0.1f, -2.5f }, read.getFloatArray("floats"), 0f);
		assertTrue(read.getBoolean("yes"));
	}

	//compiled with a later org.json, Bundle.put(String, float) calls a method no Android has, and no run can be saved
	@Test
	public void onlyMethodsThatAndroidHasAreCalled() throws Exception {
		Set<String> android = new HashSet<>();
		try (ZipFile jar = new ZipFile(System.getProperty("checks.androidJson"))) {
			for (String name : new String[]{ "JSONObject", "JSONArray", "JSONTokener", "JSONException", "JSONStringer" }) {
				try (InputStream in = jar.getInputStream(jar.getEntry("org/json/" + name + ".class"))) {
					ClassNode cls = read(in.readAllBytes());
					for (MethodNode m : cls.methods) android.add(cls.name + "." + m.name + m.desc);
				}
			}
		}
		int calls = 0;
		Set<String> missing = new HashSet<>();
		for (String root : new String[]{ "checks.engine", "checks.classes" }) {
			List<Path> classes;
			try (Stream<Path> files = Files.walk(new File(System.getProperty(root)).toPath())) {
				classes = files.filter(f -> f.toString().endsWith(".class")).collect(Collectors.toList());
			}
			for (Path file : classes) {
				for (MethodNode m : read(Files.readAllBytes(file)).methods) {
					for (AbstractInsnNode i : m.instructions) {
						if (!(i instanceof MethodInsnNode) || !((MethodInsnNode) i).owner.startsWith("org/json/")) continue;
						MethodInsnNode call = (MethodInsnNode) i;
						calls++;
						if (!android.contains(call.owner + "." + call.name + call.desc)) missing.add(call.owner + "." + call.name + call.desc);
					}
				}
			}
		}
		assertTrue(calls > 20);
		assertTrue("Android doesn't have " + missing, missing.isEmpty());
	}

	private static ClassNode read(byte[] file) {
		ClassNode cls = new ClassNode();
		new ClassReader(file).accept(cls, 0);
		return cls;
	}
}
