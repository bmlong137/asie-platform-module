package com.inteligr8.alfresco.asie.util;

public abstract class ElapsedInterruptableRunnable extends InterruptableRunnable {

	private final Object runLock = new Object();
	private boolean runOnce = true;
	private boolean run = false;
	private Long executionStartTimeMillis;
	private Long executionEndTimeMillis;
	
	public void setRunOnce(boolean runOnce) {
		this.runOnce = runOnce;
	}

	@Override
	public final void runInterruptable() throws InterruptedException {
		synchronized (this.runLock) { 
			if (this.runOnce && this.run)
				return;
			this.run = true;
		}
		
		this.executionStartTimeMillis = System.currentTimeMillis();
		try {
			this.runElapsed();
		} finally {
			this.executionEndTimeMillis = System.currentTimeMillis();
		}
	}
	
	protected abstract void runElapsed() throws InterruptedException;
	
	public Long computeElapsedExecutionMillis() {
		if (this.executionEndTimeMillis != null) {
			return this.executionEndTimeMillis - this.executionStartTimeMillis;
		} else if (this.executionStartTimeMillis != null) {
			return System.currentTimeMillis() - this.executionStartTimeMillis;
		} else {
			return null;
		}
	}

}
