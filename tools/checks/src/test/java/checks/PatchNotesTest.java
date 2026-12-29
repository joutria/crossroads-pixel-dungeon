package checks;

import com.badlogic.gdx.Gdx;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkAssets;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkChanges;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;

import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

/** The patch notes name their pictures: a name nobody has shows a generic icon in the changes screen, with no error. */
public class PatchNotesTest extends Check {

	@BeforeClass
	public static void start() throws Exception {
		Headless.start();
	}

	@Test
	public void everyPictureExists() {
		List<String> missing = new ArrayList<>();
		int pictures = 0;
		for (String line : Gdx.files.internal(ForkAssets.Custom.PATCH_NOTES).readString("UTF-8").split("\\r?\\n")) {
			if (!line.startsWith("ITEM ") && !line.startsWith("ICON ")) continue;
			pictures++;
			String name = line.substring(5).split("\\|")[0].trim();
			try {
				if (line.startsWith("ITEM ")) ForkChanges.itemImage(name);
				else Icons.valueOf(name);
			} catch (ReflectiveOperationException | IllegalArgumentException e) {
				missing.add(line.substring(0, 5) + name);
			}
		}
		Assert.assertTrue("no pictures read from the patch notes", pictures > 50);
		Assert.assertTrue("patch notes with a picture that doesn't exist: " + missing, missing.isEmpty());
	}
}
