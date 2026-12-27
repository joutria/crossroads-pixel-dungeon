package com.shatteredpixel.shatteredpixeldungeon.fork;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;

import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Changes to the run asked for from the screen's thread (windows, animations, Game.runOnRenderThread) while the turns are
 * going on. SPD puts such a change in an Actor of its own, so that it gets its turn (see TippedDart in Item.collect); that
 * one waits for the player's next action when nobody else is playing, so here they queue instead: they run one by one, in
 * order, between two turns, or at once if the turns are stopped waiting for the player. The run is never saved without them.
 */
public class TurnQueue {

	private static final ConcurrentLinkedQueue<Runnable> waiting = new ConcurrentLinkedQueue<>();
	private static volatile Thread turns = null; //the one that plays the turns, SPD's actor thread

	/** Any thread: runs it now if no turn can be going on at the same time, or else right before the next one. */
	public static void run( Runnable change ){
		waiting.add(change);
		if (Thread.currentThread() == turns || stopped()) flush();
	}

	//nobody but the caller is touching the run
	private static boolean stopped(){
		return turns == null || !turns.isAlive() || Dungeon.hero == null || !Dungeon.hero.isAlive() || Dungeon.hero.ready;
	}

	//ForkHooks.acting: on the actor thread, right before each turn
	static void beforeTurn(){
		turns = Thread.currentThread();
		if (!waiting.isEmpty()) flush();
	}

	//ForkHooks.sceneUpdated: each frame. The turns may stop with something still waiting
	static void frame(){
		if (!waiting.isEmpty() && stopped()) flush();
	}

	//ForkHooks.saving, and the two above
	static void flush(){
		Runnable change;
		while ((change = waiting.poll()) != null) change.run();
	}

	//ForkHooks.resetRun, Dungeon.loadGame: nothing passes from one run to another
	static void reset(){
		waiting.clear();
		turns = null;
	}
}
