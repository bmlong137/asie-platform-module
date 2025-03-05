package com.inteligr8.alfresco.asie.util;

import java.util.concurrent.Future;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RunnableFuture<T> implements Future<T> {
	
	private final Logger logger = LoggerFactory.getLogger(this.getClass());
	private final ThreadPoolExecutor executor;
	private final WaitableRunnable runnable;
	
	public RunnableFuture(ThreadPoolExecutor executor, WaitableRunnable runnable) {
		this.executor = executor;
		this.runnable = runnable;
	}
	
	@Override
	public boolean cancel(boolean mayInterruptIfRunning) {
		if (this.executor.remove(this.runnable)) {
			this.logger.debug("Cancelled runnable by removing from queue");
			return true;
		} else if (mayInterruptIfRunning && this.runnable.interrupt()) {
			this.logger.debug("Cancelled runnable by interrupting it");
			return true;
		}
		return false;
	}
	
	/**
	 * This method will not never timeout and will only return or throw when
	 * the runnable is complete or interrupted.
	 * 
	 * @return Always `null`.
	 */
	@Override
	public T get() throws InterruptedException {
		this.runnable.waitUntilDone();
		return null;
	}
	
	/**
	 * This method will timeout in the specified amount of time after the
	 * execution commences.  This will wait indefinitely as the execution is
	 * queued.  Once it is in the executing state, the clock starts.  This
	 * alters the default behavior of the `Future` interface.
	 * 
	 * @param timeout A positive integer representing a period of time.
	 * @param unit The time unit of the `timeout` parameter.
	 * @return Always `null`.
	 */
	@Override
	public T get(long timeout, TimeUnit unit) throws InterruptedException, TimeoutException {
		this.runnable.waitUntilExecutionElapsed(timeout, unit);
		return null;
	}
	
	@Override
	public boolean isCancelled() {
		return this.runnable.isInterrupted();
	}
	
	@Override
	public boolean isDone() {
		return this.runnable.isDone();
	}

}
