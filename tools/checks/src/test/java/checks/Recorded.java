package checks;

import org.junit.Assert;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * How the game played the last time somebody recorded it: text files in src/test/resources/recorded, one line for each
 * thing, as "what it is = how it is". A line that changes means the game plays differently.
 *
 * When that is on purpose, record it again and let the pull request show which lines changed:
 * ./gradlew -p tools/checks test --tests '*ConsistencyTest*' --tests '*RecordedFightsTest*' -Precord
 */
class Recorded {

	private static final int SHOWN = 25;

	/** Lines "name = value". New names are only allowed where the game may grow without changing what it had. */
	static void same( String file, List<String> now, boolean mayGrow ) throws Exception {
		Path path = Paths.get(System.getProperty("checks.recorded"), file + ".txt");
		if (!System.getProperty("checks.record", "").isEmpty()){
			Files.createDirectories(path.getParent());
			Files.write(path, now, StandardCharsets.UTF_8);
			System.out.println("recorded " + now.size() + " lines in " + path.getFileName());
			return;
		}
		Assert.assertTrue("nothing recorded in " + path, Files.exists(path));
		Map<String, String> old = split(Files.readAllLines(path, StandardCharsets.UTF_8)), fresh = split(now);
		List<String> faults = new ArrayList<>();
		for (Map.Entry<String, String> e : old.entrySet()){
			String value = fresh.remove(e.getKey());
			if (value == null) faults.add("gone: " + e.getKey());
			else if (!value.equals(e.getValue())) faults.add(e.getKey() + "\n    was " + e.getValue() + "\n    is  " + value);
		}
		if (!mayGrow) for (String name : fresh.keySet()) faults.add("new: " + name);
		System.out.println(file + ": " + old.size() + " lines recorded, " + faults.size() + " changed");
		if (faults.isEmpty()) return;
		int total = faults.size();
		if (total > SHOWN) faults = faults.subList(0, SHOWN);
		Assert.fail("The game no longer plays as it was recorded (" + total + " changes in " + file + ".txt). If it is not on "
				+ "purpose, find what changed it; if it is, record it again (docs/fork/CHECKS.md).\n" + String.join("\n", faults));
	}

	private static Map<String, String> split( List<String> lines ){
		Map<String, String> all = new LinkedHashMap<>();
		for (String line : lines){
			int at = line.indexOf(" = ");
			String name = at < 0 ? line : line.substring(0, at);
			Assert.assertNull("twice in the record: " + name, all.put(name, at < 0 ? "" : line.substring(at + 3)));
		}
		return all;
	}
}
