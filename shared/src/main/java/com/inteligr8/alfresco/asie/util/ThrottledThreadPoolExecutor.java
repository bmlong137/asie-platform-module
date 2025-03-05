package com.inteligr8.alfresco.asie.util;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Callable;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import com.google.common.util.concurrent.ThreadFactoryBuilder;

public class ThrottledThreadPoolExecutor extends ThreadPoolExecutor {
	
	public ThrottledThreadPoolExecutor(
			int coreThreadPoolSize,
            int maximumThreadPoolSize,
            int maximumQueueSize,
            long keepAliveTime,
            TimeUnit unit,
            String threadNamePrefix) {
		super(coreThreadPoolSize, maximumThreadPoolSize, keepAliveTime, unit,
				new ArrayBlockingQueue<>(maximumQueueSize),
				new ThreadFactoryBuilder()
						.setNameFormat(threadNamePrefix + "-%d")
						.build());
	}
	
	public ThrottledThreadPoolExecutor(
			int coreThreadPoolSize,
            int maximumThreadPoolSize,
            int maximumQueueSize,
            long keepAliveTime,
            TimeUnit unit,
            String threadNamePrefix,
            RejectedExecutionHandler rejectedExecutionHandler) {
		super(coreThreadPoolSize, maximumThreadPoolSize, keepAliveTime, unit,
				new ArrayBlockingQueue<>(maximumQueueSize),
				new ThreadFactoryBuilder()
						.setNameFormat(threadNamePrefix + "-%d")
						.build(),
				rejectedExecutionHandler);
	}
	
	/**
	 * @param timeout Negative to not wait
	 */
	public <T> RunnableFuture<T> submit(Callable<T> task, long timeout, TimeUnit unit) throws InterruptedException, TimeoutException {
		WaitableRunnable wrunnable = new WaitableRunnable() {
			
			@Override
			protected void runWaitable() throws InterruptedException {
				try {
					task.call();
				} catch (InterruptedException ie) {
					throw ie;
				} catch (Exception e) {
					throw new RuntimeException(e);
				}
			}
			
		};

		return new RunnableFuture<T>(this, this.submit(wrunnable, timeout, unit));
	}

	/**
	 * @param timeout Negative to not wait
	 */
	public RunnableFuture<?> submit(Runnable runnable, long timeout, TimeUnit unit) throws InterruptedException, TimeoutException {
		WaitableRunnable wrunnable = new WaitableRunnable() {
			
			@Override
			protected void runWaitable() {
				runnable.run();
			}
			
		};
		
		return new RunnableFuture<Void>(this, this.submit(wrunnable, timeout, unit));
	}
	
	private WaitableRunnable submit(WaitableRunnable runnable, long throttlingBlockTimeout, TimeUnit throttlingBlockUnit) throws InterruptedException, TimeoutException {
		// if no core threads are running, the queue won't be monitored for runnables
		this.prestartAllCoreThreads();

		if (throttlingBlockTimeout < 0L) {
			this.getQueue().put(runnable);
		} else {
			if (!this.getQueue().offer(runnable, throttlingBlockTimeout, throttlingBlockUnit))
				throw new TimeoutException();
		}
		
		return runnable;
	}

}
