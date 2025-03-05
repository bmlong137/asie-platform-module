package com.inteligr8.alfresco.asie.util;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import org.apache.commons.lang3.mutable.MutableInt;
import org.apache.commons.lang3.tuple.Pair;
import org.junit.Assert;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ThrottledThreadPoolExecutorUnitTest {
	
	private final Logger logger = LoggerFactory.getLogger(this.getClass());
	
	@Test(expected = RejectedExecutionException.class)
	public void testHardRejection() throws InterruptedException, ExecutionException, TimeoutException {
		ThrottledThreadPoolExecutor executor = new ThrottledThreadPoolExecutor(1, 1, 1, 10L, TimeUnit.SECONDS, "not-throttled");
		try {
			long startTime = System.currentTimeMillis();
	
			CompositeFuture<Void> futures = new CompositeFuture<Void>();
			this.logger.trace("Execution submitting");
			futures.combine(executor.submit(new Pausable(100L)));
	
			// confirm there is no blocking as the pool is filled
			this.assertElapsed(startTime, 0L, 50L);
			Assert.assertEquals(Pair.of(1, 0), futures.counts());
			
			this.logger.trace("Execution submitting");
			futures.combine(executor.submit(new Pausable(200L)));
			
			// confirm there is no blocking as the queue is filled
			this.assertElapsed(startTime, 0L, 50L);
			Assert.assertEquals(Pair.of(2, 0), futures.counts());
			
			this.logger.trace("Execution submitting");
			futures.combine(executor.submit(new Pausable(300L)));
		} finally {
			executor.shutdown();
			Assert.assertTrue(executor.awaitTermination(2L, TimeUnit.SECONDS));
		}
	}
	
	@Test
	public void testBlocking() throws InterruptedException, ExecutionException, TimeoutException {
		ThrottledThreadPoolExecutor executor = new ThrottledThreadPoolExecutor(2, 2, 2, 10L, TimeUnit.SECONDS, "throttled");
		try {
			long startTime = System.currentTimeMillis();
	
			CompositeFuture<Void> futures = new CompositeFuture<Void>();
			this.logger.trace("Execution submitting");
			futures.combine(executor.submit(new Pausable(100L), 1L, TimeUnit.SECONDS));
			this.logger.trace("Execution submitting");
			futures.combine(executor.submit(new Pausable(200L), 1L, TimeUnit.SECONDS));
	
			// confirm there is no blocking as the pool is filled
			this.assertElapsed(startTime, 0L, 50L);
			Assert.assertEquals(Pair.of(2, 0), futures.counts());
			
			this.logger.trace("Execution submitting");
			futures.combine(executor.submit(new Pausable(300L), 1L, TimeUnit.SECONDS));
			this.logger.trace("Execution submitting");
			futures.combine(executor.submit(new Pausable(400L), 1L, TimeUnit.SECONDS));
			
			// confirm there is no blocking as the queue is filled
			this.assertElapsed(startTime, 0L, 50L);
			Assert.assertEquals(Pair.of(4, 0), futures.counts());
			
			this.logger.trace("Execution submitting");
			futures.combine(executor.submit(new Pausable(500L), 10L, TimeUnit.SECONDS));
	
			// confirm there is blocking as the pool and queue are full
			this.assertElapsed(startTime, 100L, 150L);
			Assert.assertEquals(Pair.of(4, 1), futures.counts());

			executor.shutdown();
	
			Thread.sleep(150L); // 250ms
			Assert.assertEquals(Pair.of(3, 2), futures.counts());
			
			Thread.sleep(100L); // 350ms
			Assert.assertEquals(Pair.of(3, 2), futures.counts());
			
			Thread.sleep(100L); // 450ms
			Assert.assertEquals(Pair.of(2, 3), futures.counts());
			
			Thread.sleep(100L); // 550ms
			Assert.assertEquals(Pair.of(2, 3), futures.counts());
			
			Thread.sleep(100L); // 650ms
			Assert.assertEquals(Pair.of(1, 4), futures.counts());
			
			Thread.sleep(200L); // 850ms
			Assert.assertEquals(Pair.of(1, 4), futures.counts());
			
			Thread.sleep(100L); // 950 ms
			Assert.assertEquals(Pair.of(0, 5), futures.counts());
			
			startTime = System.currentTimeMillis();
			futures.get();
			this.assertElapsed(startTime, 0L, 25L);
			
			startTime = System.currentTimeMillis();
			futures.get(10L, TimeUnit.SECONDS);
			this.assertElapsed(startTime, 0L, 25L);
		} finally {
			executor.awaitTermination(2L, TimeUnit.SECONDS);
		}
	}
	
	private void assertElapsed(long startTime, long minRangeInclusive, long maxRangeExclusive) {
		long elapsedTime = System.currentTimeMillis() - startTime;
		Assert.assertTrue("The execution time was shorter than expected: " + elapsedTime + " ms < " + minRangeInclusive + " ms", elapsedTime >= minRangeInclusive);
		Assert.assertTrue("The execution time was longer than expected: " + elapsedTime + " ms >= " + maxRangeExclusive + " ms", elapsedTime < maxRangeExclusive);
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
