package com.inteligr8.alfresco.asie.util;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import org.apache.commons.lang3.mutable.MutableInt;
import org.apache.commons.lang3.tuple.Pair;
import org.junit.Assert;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CompositeFutureUnitTest {
	
	private final Logger logger = LoggerFactory.getLogger(this.getClass());
	
	@Test
	public void test() throws InterruptedException, ExecutionException, TimeoutException {
		ExecutorService executor = Executors.newWorkStealingPool(3);

		CompositeFuture<Void> futures = new CompositeFuture<Void>();
		this.logger.trace("Execution submitting");
		futures.combine(executor.submit(new Pausable(100L)));
		this.logger.trace("Execution submitting");
		futures.combine(executor.submit(new Pausable(200L)));
		this.logger.trace("Execution submitting");
		futures.combine(executor.submit(new Pausable(300L)));
		this.logger.trace("Execution submitting");
		futures.combine(executor.submit(new Pausable(400L)));
		this.logger.trace("Execution submitting");
		futures.combine(executor.submit(new Pausable(500L)));

		Thread.sleep(50L);
		
		Assert.assertEquals(Pair.of(5, 0), futures.counts());
		
		Thread.sleep(100L);
		Assert.assertEquals(Pair.of(4, 1), futures.counts());
		
		Thread.sleep(100L);
		Assert.assertEquals(Pair.of(3, 2), futures.counts());
		
		Thread.sleep(100L);
		Assert.assertEquals(Pair.of(2, 3), futures.counts());
		
		Thread.sleep(100L);
		Assert.assertEquals(Pair.of(2, 3), futures.counts());
		
		Thread.sleep(100L);
		Assert.assertEquals(Pair.of(1, 4), futures.counts());
		
		Thread.sleep(200L);
		Assert.assertEquals(Pair.of(0, 5), futures.counts());
		
		long startTime = System.currentTimeMillis();
		futures.get();
		Assert.assertTrue(System.currentTimeMillis() - startTime < 5);
		
		startTime = System.currentTimeMillis();
		futures.get(10L, TimeUnit.SECONDS);
		Assert.assertTrue(System.currentTimeMillis() - startTime < 5);
	}
	
	
	
	private class Pausable implements Callable<Void> {
		
		private static final MutableInt SEQUENCE = new MutableInt(1);
		private final int seq;
		private final long pauseInMillis;
		
		public Pausable(long pauseInMillis) {
			synchronized (SEQUENCE) {
				this.seq = SEQUENCE.getAndIncrement();
			}
			this.pauseInMillis = pauseInMillis;
		}
		
		@Override
		public Void call() throws InterruptedException {
			logger.trace("Thread started execution: " + Thread.currentThread().getName() + ": " + this.seq);
			Thread.sleep(this.pauseInMillis);
			logger.trace("Thread ending execution: " + Thread.currentThread().getName() + ": " + this.seq);
			return null;
		}
	}

}
