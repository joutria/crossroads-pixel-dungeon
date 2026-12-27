package com.shatteredpixel.shatteredpixeldungeon.fork;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * What a bag holds. The turns and the screen run on two threads and both use the hero's bags: with a plain ArrayList,
 * an item arriving on one while the other sorted or went through the bag closed the game (ConcurrentModificationException).
 * Here each change is whole, and going through the bag sees it as it was at the start, like CopyOnWriteArrayList but
 * still the ArrayList that SPD's code asks for. Its lock is never held while calling code outside, so it can't freeze.
 *
 * It keeps the game from crashing. Something with several steps (is it there? then take it) belongs in a turn: TurnQueue.
 */
public class PackList<T> extends ArrayList<T> {

	private transient Object[] now = null; //as it is now, made when first asked for; never changed once made

	private synchronized Object[] now(){
		if (now == null) now = super.toArray();
		return now;
	}

	@Override
	public Iterator<T> iterator(){
		final Object[] seen = now();
		return new Iterator<T>(){
			private int next = 0;

			@Override
			public boolean hasNext(){
				return next < seen.length;
			}

			@Override
			@SuppressWarnings("unchecked")
			public T next(){
				if (next >= seen.length) throw new NoSuchElementException();
				return (T) seen[next++];
			}

			@Override
			public void remove(){
				if (next == 0) throw new IllegalStateException();
				PackList.this.remove(seen[next - 1]);
			}
		};
	}

	@Override
	public synchronized boolean add( T t ){
		now = null;
		return super.add(t);
	}

	@Override
	public synchronized void add( int index, T t ){
		now = null;
		super.add(index, t);
	}

	@Override
	public boolean addAll( Collection<? extends T> c ){
		Object[] more = c.toArray(); //before taking the lock: it may be another bag
		synchronized (this){
			now = null;
			return super.addAll(cast(more));
		}
	}

	@SuppressWarnings("unchecked")
	private Collection<T> cast( Object[] a ){
		return (Collection<T>) Arrays.asList(a);
	}

	@Override
	public synchronized T set( int index, T t ){
		now = null;
		return super.set(index, t);
	}

	@Override
	public synchronized T remove( int index ){
		now = null;
		return super.remove(index);
	}

	@Override
	public synchronized boolean remove( Object o ){
		now = null;
		return super.remove(o);
	}

	@Override
	public synchronized void clear(){
		now = null;
		super.clear();
	}

	//not ArrayList's own, which old Android versions don't have
	@Override
	@SuppressWarnings("unchecked")
	public synchronized void sort( Comparator<? super T> c ){
		T[] sorted = (T[]) super.toArray();
		Arrays.sort(sorted, c);
		now = null;
		for (int i = 0; i < sorted.length; i++) super.set(i, sorted[i]);
	}

	@Override
	public synchronized int size(){
		return super.size();
	}

	@Override
	public synchronized boolean isEmpty(){
		return super.isEmpty();
	}

	@Override
	public synchronized T get( int index ){
		return super.get(index);
	}

	@Override
	public synchronized int indexOf( Object o ){
		return super.indexOf(o);
	}

	@Override
	public synchronized boolean contains( Object o ){
		return super.indexOf(o) >= 0;
	}

	@Override
	public synchronized Object[] toArray(){
		return super.toArray();
	}

	@Override
	public synchronized <A> A[] toArray( A[] a ){
		return super.toArray(a);
	}

	@Override
	public synchronized Object clone(){
		return super.clone();
	}
}
