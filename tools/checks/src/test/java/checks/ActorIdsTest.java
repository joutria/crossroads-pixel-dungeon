package checks;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;

import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Actors are found by their id (a buff's target, a mark on an enemy, saves that point at someone). Actor.remove lets go
 * of its lock while onRemove runs, so the actor can be added again in that moment: by onRemove itself, or by the other
 * thread (the turns and the screen are two). Its id must stay then, or the actor plays on while nobody can find it.
 */
public class ActorIdsTest extends Check {

	@BeforeClass
	public static void start() throws Exception {
		Headless.start();
	}

	@Before
	public void noActors(){
		Actor.clear();
	}

	//a removed actor that nobody brings back can't be found any more, as before
	@Test
	public void aRemovedActorIsGone(){
		Plain a = new Plain();
		Actor.add(a);
		int id = a.id();
		Assert.assertSame(a, Actor.findById(id));
		Actor.remove(a);
		Assert.assertFalse(Actor.all().contains(a));
		Assert.assertNull("a removed actor can still be found", Actor.findById(id));
	}

	@Test
	public void anActorAddedAgainByItsOwnRemovalKeepsItsId(){
		ComesBack a = new ComesBack();
		Actor.add(a);
		int id = a.id();
		Actor.remove(a);
		Assert.assertTrue("the actor was not added again", Actor.all().contains(a));
		Assert.assertSame("an actor that is still there can't be found by its id", a, Actor.findById(id));
	}

	@Test(timeout = 30_000)
	public void anActorAddedAgainByTheOtherThreadKeepsItsId() throws Exception {
		Slow a = new Slow();
		Actor.add(a);
		int id = a.id();
		Thread remover = new Thread(() -> Actor.remove(a), "removes");
		remover.start();
		Assert.assertTrue("onRemove never ran", a.removing.await(10, TimeUnit.SECONDS));
		//the other thread brings it back while its removal is still on its way
		Actor.add(a);
		a.goOn.countDown();
		remover.join(10_000);
		Assert.assertTrue("the actor added again is not there", Actor.all().contains(a));
		Assert.assertSame("an actor that is still there can't be found by its id", a, Actor.findById(id));
	}

	private static class Plain extends Actor {
		@Override
		protected boolean act(){
			spend(1);
			return true;
		}
	}

	//its removal brings it straight back (as a buff that is detached and attached again)
	private static class ComesBack extends Plain {
		boolean back;
		@Override
		protected void onRemove(){
			if (!back){
				back = true;
				Actor.add(this);
			}
		}
	}

	//its removal waits until the test says
	private static class Slow extends Plain {
		final CountDownLatch removing = new CountDownLatch(1), goOn = new CountDownLatch(1);
		@Override
		protected void onRemove(){
			removing.countDown();
			try {
				goOn.await(10, TimeUnit.SECONDS);
			} catch (InterruptedException e){
				Thread.currentThread().interrupt();
			}
		}
	}
}
