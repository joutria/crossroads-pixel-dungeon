package checks;

import com.shatteredpixel.shatteredpixeldungeon.fork.fx.ForkFx;
import com.shatteredpixel.shatteredpixeldungeon.fork.fx.FxQueue;

import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntPredicate;
import java.util.function.Supplier;

/**
 * The animation queue (fork/fx/FxQueue): animations only start on a frame, one tile plays one at a time and in order,
 * a full tile or queue leaves the extra ones out, nothing old or out of sight plays, and an animation that fails is
 * dropped without stopping the others. Many threads asking at once while frames run must never break it.
 */
public class FxQueueTest extends Check {

	private static Object floor = new Object();
	private static boolean[] seen = new boolean[100];

	@BeforeClass
	public static void start() throws Exception {
		Headless.start();
		set("seen", (IntPredicate) cell -> cell >= 0 && cell < seen.length && seen[cell]);
		set("floor", (Supplier<Object>) () -> floor);
	}

	@Before
	public void empty(){
		FxQueue.reset();
		Arrays.fill(seen, true);
		floor = new Object();
		//the clock goes past anything a tile still played from an earlier test
		FxQueue.frame(100);
	}

	private static void set( String field, Object value ) throws Exception {
		Field f = FxQueue.class.getDeclaredField(field);
		f.setAccessible(true);
		f.set(null, value);
	}

	@Test
	public void nothingStartsUntilTheNextFrame(){
		List<String> played = new ArrayList<>();
		Assert.assertTrue(FxQueue.play(5, "a", 0.3f, () -> played.add("a")));
		Assert.assertTrue("it started while it was asked for", played.isEmpty());
		FxQueue.frame(0.016f);
		Assert.assertEquals(Collections.singletonList("a"), played);
		Assert.assertEquals(0, FxQueue.waiting());
	}

	@Test
	public void oneTilePlaysOneAtATimeInOrder(){
		List<String> played = new ArrayList<>();
		FxQueue.play(5, "a", 0.3f, () -> played.add("a"));
		FxQueue.play(5, "b", 0.3f, () -> played.add("b"));
		FxQueue.play(5, "c", 0.3f, () -> played.add("c"));
		FxQueue.play(6, "d", 0.3f, () -> played.add("d"));
		FxQueue.frame(0.016f);
		Assert.assertEquals("another tile must not wait", Arrays.asList("a", "d"), played);
		FxQueue.frame(0.1f);
		Assert.assertEquals("b started while a still played", Arrays.asList("a", "d"), played);
		FxQueue.frame(0.25f);
		Assert.assertEquals(Arrays.asList("a", "d", "b"), played);
		FxQueue.frame(0.31f);
		Assert.assertEquals(Arrays.asList("a", "d", "b", "c"), played);
	}

	@Test
	public void theSameAnimationOnATileIsNotAskedTwice(){
		AtomicInteger n = new AtomicInteger();
		for (int i = 0; i < 5; i++) FxQueue.play(7, "same", 0.2f, n::incrementAndGet);
		Assert.assertEquals(1, FxQueue.waiting());
		FxQueue.frame(0.016f);
		Assert.assertEquals(1, n.get());
	}

	@Test
	public void aFullTileOrQueueLeavesTheRestOut(){
		for (int i = 0; i < FxQueue.PER_TILE; i++) Assert.assertTrue(FxQueue.play(3, "k" + i, 1, () -> {}));
		Assert.assertFalse("a tile took more than it holds", FxQueue.play(3, "more", 1, () -> {}));
		FxQueue.reset();
		int asked = 0;
		for (int cell = 0; cell < 100 && asked < FxQueue.MAX; cell++, asked++) FxQueue.play(cell, "x", 1, () -> {});
		Assert.assertEquals(FxQueue.MAX, FxQueue.waiting());
		Assert.assertFalse("the queue took more than it holds", FxQueue.play(99, "y", 1, () -> {}));
	}

	@Test
	public void onlyAFewStartEachFrame(){
		AtomicInteger n = new AtomicInteger();
		for (int cell = 0; cell < 20; cell++) FxQueue.play(cell, "x", 0, n::incrementAndGet);
		FxQueue.frame(0.016f);
		Assert.assertEquals(FxQueue.STARTS_PER_FRAME, n.get());
		for (int i = 0; i < 5; i++) FxQueue.frame(0.016f);
		Assert.assertEquals(20, n.get());
	}

	@Test
	public void oldOnesOutOfSightOnesAndThoseOfAnotherFloorDoNotPlay(){
		AtomicInteger n = new AtomicInteger();
		//waits behind a long one until it is too late to belong to what happened
		FxQueue.play(1, "long", FxQueue.STALE * 2, () -> {});
		FxQueue.play(1, "late", 0, n::incrementAndGet);
		FxQueue.frame(0.016f);
		FxQueue.frame(FxQueue.STALE * 2);
		Assert.assertEquals(0, n.get());

		seen[2] = false;
		FxQueue.play(2, "hidden", 0, n::incrementAndGet);
		FxQueue.frame(0.016f);
		Assert.assertEquals(0, n.get());

		FxQueue.play(4, "left behind", 0, n::incrementAndGet);
		floor = new Object();
		FxQueue.frame(0.016f);
		Assert.assertEquals(0, n.get());
		Assert.assertEquals(0, FxQueue.waiting());
	}

	@Test
	public void oneThatFailsIsDroppedAndTheOthersPlay(){
		AtomicInteger n = new AtomicInteger();
		int failed = FxQueue.failed();
		FxQueue.play(8, "bad", 0, () -> { throw new IllegalStateException("broken animation"); });
		FxQueue.play(9, "good", 0, n::incrementAndGet);
		FxQueue.play(FxQueue.NO_TILE, "good too", 0, n::incrementAndGet);
		FxQueue.frame(0.016f);
		Assert.assertEquals(2, n.get());
		Assert.assertEquals(failed + 1, FxQueue.failed());
		//it is reported once, as the game would; that report is expected here
		Headless.reported.removeIf(t -> "broken animation".equals(t.getMessage()));
	}

	@Test
	public void anAnimationMayAskForAnother(){
		AtomicInteger n = new AtomicInteger();
		FxQueue.play(10, "first", 0, () -> FxQueue.play(10, "second", 0, n::incrementAndGet));
		FxQueue.frame(0.016f);
		FxQueue.frame(0.016f);
		Assert.assertEquals(1, n.get());
	}

	@Test
	public void manyThreadsAskingWhileFramesRunBreakNothing() throws Exception {
		AtomicInteger played = new AtomicInteger();
		List<Throwable> errors = Collections.synchronizedList(new ArrayList<>());
		List<Thread> threads = new ArrayList<>();
		for (int t = 0; t < 4; t++){
			final int seed = t;
			Thread th = new Thread(() -> {
				try {
					for (int i = 0; i < 5000; i++){
						FxQueue.play((seed * 31 + i) % 100, "k" + (i % 3), 0.01f, played::incrementAndGet);
					}
				} catch (Throwable e){
					errors.add(e);
				}
			});
			threads.add(th);
			th.start();
		}
		//the screen's thread, at the same time
		boolean alive = true;
		while (alive){
			FxQueue.frame(0.02f);
			Assert.assertTrue("the queue grew past its limit", FxQueue.waiting() <= FxQueue.MAX);
			alive = false;
			for (Thread th : threads) alive |= th.isAlive();
		}
		for (Thread th : threads) th.join();
		for (int i = 0; i < 200 && FxQueue.waiting() > 0; i++) FxQueue.frame(0.02f);
		Assert.assertTrue(errors.toString(), errors.isEmpty());
		Assert.assertTrue("nothing played", played.get() > 0);
		Assert.assertEquals(0, FxQueue.waiting());
	}

	@Test
	public void theGamesAnimationsDoNothingWithoutAScreen(){
		//the checks have no floor on screen: each must leave quietly, not fail
		int failed = FxQueue.failed();
		ForkFx.sweep(11, 12);
		ForkFx.hook(11, 13);
		ForkFx.salt(14, true);
		ForkFx.venom(15);
		ForkFx.gash(11, 16);
		ForkFx.tick(17, true);
		ForkFx.tick(18, false);
		ForkFx.windTrail(Arrays.asList(20, 21, 22));
		ForkFx.dustTrail(Arrays.asList(30, 31, 32));
		ForkFx.lantern(null, true);
		ForkFx.whistle(null);
		ForkFx.heard(null);
		ForkFx.learnt(null);
		for (int i = 0; i < 10; i++) FxQueue.frame(0.5f);
		Assert.assertEquals(failed, FxQueue.failed());
		Assert.assertEquals(0, FxQueue.waiting());
	}
}
