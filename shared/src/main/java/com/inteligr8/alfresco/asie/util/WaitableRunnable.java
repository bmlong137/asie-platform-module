package com.inteligr8.alfresco.asie.util;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public abstract class WaitableRunnable extends ElapsedInterruptableRunnable {

	private final Object lock = new Object();
	private boolean done = false;
	
	@Override
	public final void runElapsed() throws InterruptedException {
		this.done = false;
		try {
			this.runWaitable();
		} finally {
			synchronized (this.lock) {
				this.done = true;
				this.lock.notifyAll();
			}
		}
	}
	
	protected abstract void runWaitable() throws InterruptedException;
	
	public void waitUntilDone() throws InterruptedException {
		synchronized (this.lock) {
			if (!this.done && !this.isDone())
				this.lock.wait();
		}
	}
	
	public void waitUntilDone(long timeout, TimeUnit unit) throws InterruptedException, TimeoutException {
		synchronized (this.lock) {
			if (!this.done && !this.isDone()) {
				long waitTime = unit.toMillis(timeout);
				long startTime = System.currentTimeMillis();
				this.lock.wait(waitTime);
				if (System.currentTimeMillis() - startTime >= waitTime)
					throw new TimeoutException();
			}
		}
	}
	
	public void waitUntilExecutionElapsed(long timeout, TimeUnit unit) throws InterruptedException, TimeoutException {
		synchronized (this.lock) {
			if (!this.done && !this.isDone()) {
				while (this.isQueued())
					Thread.sleep(50L);
				Long elapsedExecutionMillis = this.computeElapsedExecutionMillis();
				long waitTime = unit.toMillis(timeout) - elapsedExecutionMillis;
				long startTime = System.currentTimeMillis();
				this.lock.wait(waitTime);
				if (System.currentTimeMillis() - startTime >= waitTime)
					throw new TimeoutException();
			}
		}
	}

}
