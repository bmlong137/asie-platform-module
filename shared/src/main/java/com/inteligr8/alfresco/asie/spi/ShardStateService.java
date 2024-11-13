package com.inteligr8.alfresco.asie.spi;

public interface ShardStateService {
	
	/**
	 * Clears the shard state.
	 * 
	 * This allows the framework to provide an alternative implementation from
	 * what is provided by Alfresco Enterprise, which sometimes fails.
	 */
	void clear();

}
