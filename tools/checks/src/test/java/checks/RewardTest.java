package checks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.TurnQueue;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.LostAdventurer;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.RewardParcel;
import com.shatteredpixel.shatteredpixeldungeon.fork.rivals.RivalBoss;
import com.shatteredpixel.shatteredpixeldungeon.fork.temple.TempleLevel;
import com.shatteredpixel.shatteredpixeldungeon.fork.temple.TempleTreasure;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;

import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.atomic.AtomicReference;

/**
 * A "pick one" reward goes into the pack in the turn that earns it. It used to wait for the render thread, which ran it
 * while other turns went on: beating Cerberus just as an ally handed over what it had found changed the pack from two
 * threads at once and closed the game (Dec 2026). Here nothing posted to the render thread ever runs, so a reward
 * that waits for it never arrives.
 */
public class RewardTest extends Check {

	@BeforeClass
	public static void start() throws Exception {
		Headless.start();
	}

	private static void floor( int depth, int branch ) throws Exception {
		for (ForkSettings.Feature f : ForkSettings.Feature.values()) ForkSettings.set(f, f.defaultOn);
		GamesInProgress.curSlot = 1;
		GamesInProgress.selectedClass = HeroClass.MAGE;
		Dungeon.hero = null;
		Dungeon.level = null;
		Dungeon.seed = 4500 + depth;
		Dungeon.customSeedText = "";
		Mob.clearHeldAllies();
		Headless.seedRandom(4500 + depth);
		Dungeon.init();
		Dungeon.depth = depth;
		Dungeon.branch = branch;
		Dungeon.switchLevel(Dungeon.newLevel(), -1);
	}

	//things dropped need a heap that is already drawn
	private static void drawnHeap( int cell ){
		Heap h = new Heap();
		h.pos = cell;
		h.sprite = new ItemSprite(){
			@Override
			public void drop(){}
			@Override
			public void place( int cell ){}
		};
		Dungeon.level.heaps.put(cell, h);
	}

	private static CharSprite quietSprite(){
		return new CharSprite(){
			@Override
			public void die(){}
		};
	}

	//a run may begin with one already (StartGift)
	private static int parcels(){
		int n = 0;
		for (Item i : Dungeon.hero.belongings.backpack.items) if (i instanceof RewardParcel) n++;
		return n;
	}

	@Test
	public void aRivalsRewardComesAsItFalls() throws Exception {
		for (int depth : new int[]{5, 15, 20, 25}){
			floor(depth, TempleLevel.BRANCH);
			RivalBoss boss = null;
			for (Mob m : Dungeon.level.mobs) if (m instanceof RivalBoss) boss = (RivalBoss) m;
			Assert.assertNotNull("no rival on floor " + depth, boss);
			boss.EXP = 0; //the hero gaining it is shown over their sprite
			boss.sprite = quietSprite();
			drawnHeap(boss.pos);
			int before = parcels();
			boss.die(Dungeon.hero);
			Assert.assertEquals("rewards of " + boss.getClass().getSimpleName(), before + 1, parcels());
		}
	}

	@Test
	public void theTemplesTreasureComesAsItIsPickedUp() throws Exception {
		floor(7, TempleLevel.BRANCH);
		int before = parcels();
		new TempleTreasure().doPickUp(Dungeon.hero, Dungeon.hero.pos);
		Assert.assertEquals("rewards", before + 1, parcels());
	}

	@Test
	public void theLostAdventurerPaysInTheirTurn() throws Exception {
		floor(3, 0);
		LostAdventurer a = new LostAdventurer();
		Field escorting = LostAdventurer.class.getDeclaredField("escorting");
		escorting.setAccessible(true);
		escorting.set(a, true);
		a.pos = Dungeon.level.exit();
		a.sprite = quietSprite();
		Dungeon.level.mobs.add(a);
		Method act = LostAdventurer.class.getDeclaredMethod("act");
		act.setAccessible(true);
		int before = parcels();
		act.invoke(a);
		Assert.assertEquals("rewards", before + 1, parcels());
		Assert.assertFalse("still on the floor", Dungeon.level.mobs.contains(a));
	}

	//an item arriving on one thread while the other sorts the pack or goes through it
	@Test
	public void thePackCanBeUsedFromBothThreads() throws Exception {
		floor(2, 0);
		final Bag pack = Dungeon.hero.belongings.backpack;
		int before = pack.items.size();
		final AtomicReference<Throwable> wrong = new AtomicReference<>();
		final int each = 6;
		for (int round = 0; round < 300 && wrong.get() == null; round++){
			final CountDownLatch go = new CountDownLatch(1);
			Thread[] both = new Thread[2];
			final RewardParcel[][] put = new RewardParcel[2][each];
			for (int t = 0; t < 2; t++){
				final RewardParcel[] mine = put[t];
				both[t] = new Thread(() -> {
					try {
						go.await();
						for (int i = 0; i < each; i++){
							mine[i] = new RewardParcel();
							pack.items.add(mine[i]);
							Collections.sort(pack.items, Item.itemComparator);
							for (Item any : Dungeon.hero.belongings) Assert.assertNotNull(any);
						}
					} catch (Throwable e){
						wrong.set(e);
					}
				});
				both[t].start();
			}
			go.countDown();
			for (Thread t : both) t.join();
			Assert.assertNull("the pack broke: " + wrong.get(), wrong.get());
			Assert.assertEquals("items", before + 2*each, pack.items.size());
			for (RewardParcel[] mine : put) for (RewardParcel p : mine) Assert.assertTrue("an item was lost", pack.items.remove(p));
		}
	}

	//a change asked for while turns are being played waits for the next one; nothing is saved without it
	@Test
	public void changesQueueWhileTurnsArePlayed() throws Exception {
		floor(2, 0);
		Method beforeTurn = Class.forName("com.shatteredpixel.shatteredpixeldungeon.fork.TurnQueue").getDeclaredMethod("beforeTurn");
		beforeTurn.setAccessible(true);
		final SynchronousQueue<Boolean> turn = new SynchronousQueue<>(), done = new SynchronousQueue<>();
		Thread turns = new Thread(() -> {
			try {
				while (turn.take()){
					beforeTurn.invoke(null);
					done.put(true);
				}
			} catch (Exception e){
				throw new RuntimeException(e);
			}
		});
		turns.setDaemon(true);
		turns.start();
		turn.put(true);
		done.take();

		Dungeon.hero.ready = false;
		final List<String> ran = new ArrayList<>();
		TurnQueue.run(() -> ran.add("first on " + (Thread.currentThread() == turns)));
		TurnQueue.run(() -> ran.add("second on " + (Thread.currentThread() == turns)));
		Assert.assertTrue("it did not wait for the turn being played", ran.isEmpty());
		turn.put(true);
		done.take();
		Assert.assertEquals(Arrays.asList("first on true", "second on true"), ran);

		TurnQueue.run(() -> ran.add("saved"));
		Assert.assertEquals(2, ran.size());
		Dungeon.saveAll();
		Assert.assertEquals("saved without it", 3, ran.size());

		Dungeon.hero.ready = true; //the turns wait for the player
		TurnQueue.run(() -> ran.add("at once"));
		Assert.assertEquals(4, ran.size());
		turn.put(false);
		turns.join();
	}
}
