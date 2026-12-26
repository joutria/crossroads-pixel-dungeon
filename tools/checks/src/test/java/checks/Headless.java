package checks;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Files;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.headless.HeadlessApplication;
import com.badlogic.gdx.backends.headless.HeadlessApplicationConfiguration;
import com.badlogic.gdx.graphics.GL20;
import com.shatteredpixel.shatteredpixeldungeon.fork.seasons.Season;
import com.shatteredpixel.shatteredpixeldungeon.utils.Holiday;
import com.watabou.noosa.Game;
import com.watabou.noosa.Scene;
import com.watabou.utils.FileUtils;
import com.watabou.utils.Random;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** The game without a screen: files and preferences work, drawing calls do nothing. */
class Headless {

	//what the game caught and would have sent as a crash report: it must count as a failure here
	static final List<Throwable> reported = new ArrayList<>();

	static void start() throws IOException, ReflectiveOperationException {
		//a negative rate means the app's own thread never runs anything: all happens on the test's thread
		HeadlessApplicationConfiguration config = new HeadlessApplicationConfiguration();
		config.updatesPerSecond = -1;
		String folder = java.nio.file.Files.createTempDirectory("crossroads-checks").toString() + "/";
		config.preferencesDirectory = folder + "prefs/";
		new HeadlessApplication(new ApplicationAdapter(){}, config);
		Gdx.app.setLogLevel(Application.LOG_NONE); //the game's own log would fill the output

		Gdx.gl = Gdx.gl20 = (GL20) Proxy.newProxyInstance(Headless.class.getClassLoader(), new Class<?>[]{GL20.class},
				(proxy, method, args) -> {
					Class<?> r = method.getReturnType();
					if (r == int.class) return 1;
					if (r == boolean.class) return false;
					if (r == float.class) return 0f;
					return r == String.class ? "" : null;
				});

		//no holidays: what the floors hold must not depend on the day either
		Field holiday = Holiday.class.getDeclaredField("cached");
		holiday.setAccessible(true);
		holiday.set(null, Holiday.NONE);
		Season.today = new GregorianCalendar(2027, Calendar.MAY, 20, 12, 0);

		//these are never used for anything but being there
		Game.version = "checks";
		Game.versionCode = 1_000_000;
		Game.width = 1080;
		Game.height = 2000;
		FileUtils.setDefaultFileProperties(Files.FileType.Absolute, folder);
		new Game(Scene.class, null){
			@Override
			protected void logException( Throwable tr ){
				reported.add(tr);
			}
		};
	}

	/** Even the game's "pure" randomness is seeded, so the same code always gives the same result. */
	static void seedRandom( long seed ) throws ReflectiveOperationException {
		//Collections.shuffle has its own; build.gradle opens java.util for this
		Field shuffle = Collections.class.getDeclaredField("r");
		shuffle.setAccessible(true);
		shuffle.set(null, new java.util.Random(seed));
		Random.fixed = new java.util.Random(seed);
		Random.resetGenerators();
	}
}
