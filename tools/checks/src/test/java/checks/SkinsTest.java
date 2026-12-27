package checks;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkUi;
import com.shatteredpixel.shatteredpixeldungeon.fork.fx.ForkFx;
import com.shatteredpixel.shatteredpixeldungeon.fork.workshop.LooksStrip;
import com.shatteredpixel.shatteredpixeldungeon.fork.workshop.Skins;

import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;

import java.awt.image.BufferedImage;
import java.io.File;

import javax.imageio.ImageIO;

/**
 * The hero looks (fork/workshop/Skins) and the animations' drawings (fork/fx): each look's sheet has the same frames
 * as its hero's own, each look's picture is pixel art like the borrowed heroes' places, the looks screen asks the
 * hero for its own drawing without the look, and each animation's strip is whole square frames.
 */
public class SkinsTest extends Check {

	private static final int P = ForkUi.SPLASH_PIXEL;

	@BeforeClass
	public static void start() throws Exception {
		Headless.start();
	}

	private static BufferedImage read( String art ) throws Exception {
		return ImageIO.read(new File(art));
	}

	@Test
	public void eachLookHasTheFramesOfItsHero() throws Exception {
		for (Skins.Skin s : Skins.Skin.values()){
			BufferedImage look = read(s.sheet), own = read(Skins.ownSheet(s.cls));
			Assert.assertEquals(s + " width", own.getWidth(), look.getWidth());
			Assert.assertEquals(s + " height", own.getHeight(), look.getHeight());
			//no frame the hero draws is empty in the look
			for (int row = 0; row < 7; row++) for (int col = 0; col < 21; col++){
				boolean ownHas = false, lookHas = false;
				for (int y = 0; y < 15; y++) for (int x = 0; x < 12; x++){
					ownHas |= (own.getRGB(col * 12 + x, row * 15 + y) >>> 24) != 0;
					lookHas |= (look.getRGB(col * 12 + x, row * 15 + y) >>> 24) != 0;
				}
				Assert.assertEquals(s + " frame " + col + " of row " + row, ownHas, lookHas);
			}
		}
	}

	@Test
	public void eachLooksPictureIsPixelArtLikeTheOthers() throws Exception {
		for (Skins.Skin s : Skins.Skin.values()){
			Assert.assertTrue(s + " picture", s.splash.startsWith("splashes/fork_"));
			BufferedImage img = read(s.splash);
			Assert.assertEquals(s + " picture size", 960, img.getWidth());
			Assert.assertEquals(s + " picture size", 540, img.getHeight());
			for (int y = 0; y < img.getHeight(); y++) for (int x = 0; x < img.getWidth(); x++)
				Assert.assertEquals(s + " at " + x + "," + y, img.getRGB(x - x % P, y - y % P), img.getRGB(x, y));
		}
	}

	@Test
	public void theLooksScreenSeesEachHerosOwnDrawing(){
		for (Skins.Skin s : Skins.Skin.values()){
			Skins.wear(s.cls, s);
			Assert.assertNotEquals(s.splash, Skins.ownSplash(s.cls));
			Assert.assertNotEquals(s.sheet, Skins.ownSheet(s.cls));
			Assert.assertTrue(Skins.heroes().contains(s.cls));
			Assert.assertTrue(Skins.of(s.cls).contains(s));
			float p = s.progress();
			Assert.assertTrue(s + " progress " + p, p >= 0 && p <= 1);
			Skins.wear(s.cls, null);
		}
	}

	@Test
	public void theHeroScreenShowsAHerosLooksOnlyWhenItHasOthers(){
		for (com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass cls : com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass.values()){
			java.util.List<Skins.Skin> looks = LooksStrip.looks(cls);
			if (Skins.of(cls).isEmpty()){
				Assert.assertTrue(cls + " shows looks it doesn't have", looks.isEmpty());
			} else {
				Assert.assertNull(cls + ": the usual look comes first", looks.get(0));
				Assert.assertEquals(cls + " looks", Skins.of(cls).size() + 1, looks.size());
				//the row fits a phone held upright at its smallest
				Assert.assertTrue(cls + " row too wide", LooksStrip.widthFor(looks.size()) <= 128);
			}
		}
	}

	@Test
	public void eachLookHasAPortraitLikeTheHeroes() throws Exception {
		BufferedImage sheet = read(Skins.PORTRAITS);
		for (Skins.Skin s : Skins.Skin.values()){
			Assert.assertTrue(s + " portrait outside the sheet", (s.portrait + 1) * 24 <= sheet.getWidth() && sheet.getHeight() >= 32);
			int filled = 0;
			for (int y = 0; y < 32; y++) for (int x = 0; x < 24; x++) if ((sheet.getRGB(s.portrait * 24 + x, y) >>> 24) != 0) filled++;
			Assert.assertTrue(s + " portrait is empty", filled > 200);
		}
	}

	@Test
	public void eachAnimationStripIsWholeSquareFrames() throws Exception {
		String[][] strips = {{ForkFx.Strip.CRESCENT, "4"}, {ForkFx.Strip.CLOCK, "5"}, {ForkFx.Strip.LANTERN, "4"}};
		for (String[] s : strips){
			BufferedImage img = read(s[0]);
			Assert.assertEquals(s[0], img.getHeight() * Integer.parseInt(s[1]), img.getWidth());
		}
	}
}
