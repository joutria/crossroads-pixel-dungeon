package checks;

import com.badlogic.gdx.Gdx;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.RectF;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Every item that the game can make draws a picture of its own: its image number has a rectangle on its sprite
 * sheet, inside the sheet, and that rectangle is not empty. Every screen that shows an item (the backpack, the
 * changes screen, the journal, the shops) draws it by that number, so a number that lost its rectangle when the
 * numbers moved between files shows the generic icon or nothing at all (Dec 29 2026: PR 160 showed the generic
 * icon on the changes screen; ConsistencyTest keeps the numbers, this keeps the pictures behind them).
 */
public class ItemPicturesTest extends Check {

	@BeforeClass
	public static void start() throws Exception {
		Headless.start();
	}

	private static final int FILM_W = ItemSpriteSheet.TX_WIDTH, FILM_H = 512;

	private static final Map<String, BufferedImage> sheets = new HashMap<>();

	private static BufferedImage sheet( String path ) throws Exception {
		if (!sheets.containsKey(path)){
			try (InputStream in = Gdx.files.internal(path).read()){
				sheets.put(path, ImageIO.read(in));
			}
		}
		return sheets.get(path);
	}

	/** Why the picture of this number can't be drawn, or null when it can. */
	static String fault( int image ) throws Exception {
		RectF frame = ItemSpriteSheet.getFrame(image);
		if (frame == null) return "no rectangle on its sheet";
		BufferedImage img = sheet(ItemSpriteSheet.getTex(image));
		//the film keeps the rectangle in parts of the size it was told (256x512 for both sheets), and the screen
		//takes those parts of the real picture: a picture of another size puts every item in the wrong place
		if (img.getWidth() != FILM_W || img.getHeight() != FILM_H){
			return ItemSpriteSheet.getTex(image) + " is " + img.getWidth() + "x" + img.getHeight() + ", its film expects " + FILM_W + "x" + FILM_H;
		}
		int x0 = Math.round(frame.left * FILM_W), y0 = Math.round(frame.top * FILM_H);
		int x1 = Math.round(frame.right * FILM_W), y1 = Math.round(frame.bottom * FILM_H);
		if (x0 < 0 || y0 < 0 || x1 > img.getWidth() || y1 > img.getHeight() || x1 <= x0 || y1 <= y0){
			return "rectangle " + x0 + "," + y0 + " to " + x1 + "," + y1 + " outside its sheet " + img.getWidth() + "x" + img.getHeight();
		}
		for (int y = y0; y < y1; y++) for (int x = x0; x < x1; x++){
			if ((img.getRGB(x, y) >>> 24) != 0) return null;
		}
		return "empty rectangle at " + x0 + "," + y0 + " of " + ItemSpriteSheet.getTex(image);
	}

	@Test
	public void everyItemHasAPicture() throws Exception {
		Arena.floor(HeroClass.WARRIOR, 7, 1);
		List<String> faults = new ArrayList<>();
		int checked = 0;
		for (Class<?> cls : items()){
			if (Modifier.isAbstract(cls.getModifiers())) continue;
			Item item;
			try {
				item = (Item) cls.getDeclaredConstructor().newInstance();
			} catch (ReflectiveOperationException | RuntimeException e){
				continue; //made only by other things, which ConsistencyTest names
			}
			int image;
			try {
				image = item.image();
			} catch (RuntimeException e){
				continue; //it only knows its picture on a floor or in somebody's hands
			}
			checked++;
			String why = fault(image);
			if (why != null) faults.add(cls.getName().replaceFirst(".*shatteredpixeldungeon\\.", "") + " (image " + image + "): " + why);
		}
		System.out.println(checked + " items, each with a picture of its own");
		Headless.reported.clear(); //some are made out of place on purpose
		Assert.assertTrue("too few items: " + checked, checked > 500);
		Assert.assertTrue(faults.size() + " items without a picture:\n" + String.join("\n", faults), faults.isEmpty());
	}

	private static List<Class<?>> items() throws Exception {
		Path root = Paths.get(System.getProperty("checks.classes"));
		List<Class<?>> found = new ArrayList<>();
		try (Stream<Path> files = Files.walk(root)){
			for (String name : files.map(f -> root.relativize(f).toString()).filter(f -> f.endsWith(".class")).sorted().collect(Collectors.toList())){
				Class<?> cls = Class.forName(name.substring(0, name.length() - 6).replace('/', '.').replace('\\', '.'), false, ItemPicturesTest.class.getClassLoader());
				if (Item.class.isAssignableFrom(cls)) found.add(cls);
			}
		}
		return found;
	}
}
