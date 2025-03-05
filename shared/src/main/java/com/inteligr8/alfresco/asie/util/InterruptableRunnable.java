package com.inteligr8.alfresco.asie.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class InterruptableRunnable implements Runnable {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());
	private final Object threadLock = new Object();
	private boolean run = false;
	private Thread runThread = null;
	private boolean completed = false;
	private boolean interrupted = false;
	
	@Override
	public final void run() {
		synchronized (this.threadLock) {
			this.run = true;
			this.runThread = Thread.currentThread();
		}
		
		try {
			this.runInterruptable();
			this.completed = true;
		} catch (InterruptedException ie) {
			this.logger.debug("Runnable interrupted");
			this.interrupted = true;
			this.interrupted(ie);
		} finally {
			this.runThread = null;
		}
	}
	
	protected abstract void runInterruptable() throws InterruptedException;
	
	public boolean interrupt() {
		synchronized (this.threadLock) {
			if (this.runThread == null)
				return false;

			this.logger.trace("Runnable interrupting ...");
			this.runThread.interrupt();
		}
		
		return true;
	}
	
	protected void interrupted(InterruptedException ie) {
	}
	
	public boolean isQueued() {
		return !this.run;
	}
	
	public boolean isInterrupted() {
		return this.interrupted;
	}
	
	public boolean isCompleted() {
		return this.completed;
	}
	
	public boolean isFailed() {
		synchronized (this.threadLock) {
			return this.run && !this.completed && !this.interrupted && this.runThread == null;
		}
	}
	
	public boolean isDone() {
		synchronized (this.threadLock) {
			return this.run && this.runThread == null;
		}
	}

}
