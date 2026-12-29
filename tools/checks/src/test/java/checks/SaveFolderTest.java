package checks;

import static org.junit.Assert.assertEquals;

import com.shatteredpixel.shatteredpixeldungeon.fork.spd.DesktopLauncherFork;

import org.junit.Test;

/** The PC version went by another name once: its saves stay in the folder they were in. */
public class SaveFolderTest extends Check {

	@Test
	public void theOldNamesFolder() {
		assertEquals("AppData/Roaming/.shatteredpixel/Shattered Pixel Dungeon INDEV/",
				DesktopLauncherFork.saveFolder("AppData/Roaming/.shatteredpixel/Crossroads Pixel Dungeon INDEV/"));
		assertEquals("Library/Application Support/Shattered Pixel Dungeon INDEV/",
				DesktopLauncherFork.saveFolder("Library/Application Support/Crossroads Pixel Dungeon INDEV/"));
		assertEquals("/home/x/.local/share/.shatteredpixel/shattered-pixel-dungeon-indev/",
				DesktopLauncherFork.saveFolder("/home/x/.local/share/.shatteredpixel/crossroads-pixel-dungeon-indev/"));
	}

	@Test
	public void anyOtherNameKeepsItsOwn() {
		for (String folder : new String[]{ "AppData/Roaming/.shatteredpixel/Crossroads Pixel Dungeon/",
				"/home/x/.local/share/.shatteredpixel/crossroads-pixel-dungeon/" }) {
			assertEquals(folder, DesktopLauncherFork.saveFolder(folder));
		}
	}
}
