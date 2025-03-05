package com.inteligr8.alfresco.asie.util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import org.apache.commons.lang3.tuple.MutablePair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CompositeFuture<T> implements Future<T> {
	
	private final Logger logger = LoggerFactory.getLogger(this.getClass());
	private final Collection<Future<T>> futures = new ConcurrentLinkedQueue<>();
	
	public MutablePair<Integer, Integer> counts() {
		MutablePair<Integer, Integer> counts = MutablePair.of(0, 0);
		for (Future<T> future : this.futures) {
			if (future.isDone()) {
				counts.setRight(counts.getRight().intValue() + 1);
			} else {
				counts.setLeft(counts.getLeft().intValue() + 1);
			}
		}
		
		return counts;
	}
	
	public int countIncomplete() {
		return this.counts().getLeft().intValue();
	}
	
	public int countCompleted() {
		return this.counts().getRight().intValue();
	}
	
	public void combine(Future<T> future) {
		this.futures.add(future);
	}
	
	public void combine(Collection<Future<T>> futures) {
		this.futures.addAll(futures);
	}
	
	@Override
	public boolean cancel(boolean mayInterruptIfRunning) {
		boolean cancelled = true;
		for (Future<T> future : this.futures)
			if (!future.cancel(mayInterruptIfRunning))
				cancelled = false;
		
		return cancelled;
	}
	
	public List<T> getList() throws InterruptedException, ExecutionException {
		List<T> results = new ArrayList<>(this.futures.size());
		for (Future<T> future : this.futures)
			results.add(future.get());
		
		return results;
	}
	
	@Override
	public T get() throws InterruptedException, ExecutionException {
		this.getList();
		return null;
	}
	
	public List<T> getList(long timeout, TimeUnit unit) throws InterruptedException, ExecutionException, TimeoutException {
		long expireTimeMillis = System.currentTimeMillis() + unit.toMillis(timeout);
		
		List<T> results = new ArrayList<>(this.futures.size());
		for (Future<T> future : this.futures) {
			if (future instanceof RunnableFuture<?>) {
				this.logger.debug("Waiting {} ms since the start of the exectuion of the future to complete", unit.toMillis(timeout));
				results.add(((RunnableFuture<T>) future).get(timeout, unit));
			} else {
				long remainingTimeMillis = expireTimeMillis - System.currentTimeMillis();
				this.logger.debug("Waiting {} ms for the future to complete", remainingTimeMillis);
				results.add(future.get(remainingTimeMillis, TimeUnit.MILLISECONDS));
			}
		}
		
		return results;
	}
	
	@Override
	public T get(long timeout, TimeUnit unit) throws InterruptedException, ExecutionException, TimeoutException {
		this.getList(timeout, unit);
		return null;
	}
	
	@Override
	public boolean isCancelled() {
		for (Future<T> future : this.futures)
			if (!future.isCancelled())
				return false;
		
		return true;
	}
	
	@Override
	public boolean isDone() {
		for (Future<T> future : this.futures)
			if (!future.isDone())
				return false;
		
		return true;
	}
	
	/**
	 * Remove any futures that are done (or cancelled).
	 * 
	 * @param includeCancelled `true` to purge cancelled futures; `false` to purge only completed futures
	 */
	public void purge(boolean includeCancelled) {
		List<CompositeFuture<?>> cfutures = new LinkedList<>();
		int removedCancelled = 0;
		int removedDone = 0;
		
		Iterator<Future<T>> i = this.futures.iterator();
		while (i.hasNext()) {
			Future<T> future = i.next();
			if (future.isCancelled()) {
				if (includeCancelled) {
					removedCancelled++;
					i.remove();
				}
			} else if (future.isDone()) {
				removedDone++;
				i.remove();
			} else if (future instanceof CompositeFuture<?>) {
				cfutures.add((CompositeFuture<?>) future);
			}
		}
		
		this.logger.debug("Purged {} cancelled and {} completed futures", removedCancelled, removedDone);
		
		for (CompositeFuture<?> cfuture : cfutures)
			cfuture.purge(includeCancelled);
	}

}
