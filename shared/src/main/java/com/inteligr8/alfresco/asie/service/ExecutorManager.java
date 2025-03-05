package com.inteligr8.alfresco.asie.service;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.RemovalListener;
import com.google.common.cache.RemovalNotification;
import com.inteligr8.alfresco.asie.util.ThrottledThreadPoolExecutor;

/**
 * This class manages the instantiation and shutdown of `ExecutorService`
 * instances that are "rarely" used.
 * 
 * The default implementation of each `ExecutorService` do not support 0 core
 * threads unless you want undesirable effects.  So they hold threads and could
 * hold them for weeks without being used.
 * 
 * We will shutdown and dereference the whole `ExecutorService` when there are
 * no other hard references and after the `keepAliveTime` expires.
 */
@Component
public class ExecutorManager implements InitializingBean, DisposableBean, RemovalListener<String, ExecutorService> {
	
	@Value("${inteligr8.asie.executors.expireTimeInMinutes:30}")
	private int expireTimeInMinutes;
	
	private Cache<String, ExecutorService> refCache;
	private Cache<String, ExecutorService> expiringCache;
	
	@Override
	public void afterPropertiesSet() throws Exception {
		// a weak value happens when the executor is no longer referenced
		// the possible references are by the caller temporarily using and the `expiringCache` (below; so it expired)
		// this keeps the pool from being shutdown after it expires if the caller is still referencing it
		// ultimately, if it is cached, it will be in this cache and MAY be in the `expiringCache`. 
		this.refCache = CacheBuilder.newBuilder()
				.initialCapacity(8)
				.weakValues()
				.removalListener(this)
				.build();
		
		this.expiringCache = CacheBuilder.newBuilder()
				.initialCapacity(8)
				.expireAfterAccess(this.expireTimeInMinutes, TimeUnit.MINUTES)
				.build();
	}
	
	@Override
	public void destroy() throws Exception {
		this.refCache.invalidateAll();
		this.refCache.cleanUp();
		this.expiringCache.invalidateAll();
		this.expiringCache.cleanUp();
	}
	
	@Override
	public void onRemoval(RemovalNotification<String, ExecutorService> notification) {
		notification.getValue().shutdown();
	}
	
	public ThrottledThreadPoolExecutor createThrottled(
			String name,
			int coreThreadPoolSize,
            int maximumThreadPoolSize,
            int maximumQueueSize,
            long keepAliveTime,
            TimeUnit unit) {
		return this.createThrottled(name, coreThreadPoolSize, maximumThreadPoolSize, maximumQueueSize, keepAliveTime, unit, null);
	}
	
	public ThrottledThreadPoolExecutor createThrottled(
			final String name,
			final int coreThreadPoolSize,
			final int maximumThreadPoolSize,
            final int maximumQueueSize,
            final long keepAliveTime,
            final TimeUnit unit,
            final RejectedExecutionHandler rejectedExecutionHandler) {
		try {
			// if it is already cached, reuse the cache; otherwise create one
			final ExecutorService executor = this.refCache.get(name, new Callable<ThrottledThreadPoolExecutor>() {
				@Override
				public ThrottledThreadPoolExecutor call() {
					ThrottledThreadPoolExecutor executor = null;
					if (rejectedExecutionHandler == null) {
						executor = new ThrottledThreadPoolExecutor(coreThreadPoolSize, maximumThreadPoolSize, maximumQueueSize,
								keepAliveTime, unit,
								name);
					} else {
						executor = new ThrottledThreadPoolExecutor(coreThreadPoolSize, maximumThreadPoolSize, maximumQueueSize,
								keepAliveTime, unit,
								name,
								rejectedExecutionHandler);
					}
					
					executor.prestartAllCoreThreads();
					return executor;
				}
			});
			
			return (ThrottledThreadPoolExecutor) this.expiringCache.get(name, new Callable<ExecutorService>() {
				@Override
				public ExecutorService call() throws Exception {
					return executor;
				}
			});
		} catch (ExecutionException ee) {
			throw new RuntimeException("This should never happen", ee);
		}
	}
	
	public ExecutorService get(String name) {
		// grab from the expiring cache first, so we can 
		ExecutorService executor = this.expiringCache.getIfPresent(name);
		if (executor != null)
			return executor;
		
		executor = this.refCache.getIfPresent(name);
		if (executor == null)
			return null;
		
		// the executor expired, but it was still referenced by the caller
		// re-cache it
		this.expiringCache.put(name, executor);
		return executor;
	}
	
}
