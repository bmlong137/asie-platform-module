package com.inteligr8.alfresco.asie.spi;

import java.io.Serializable;

import org.alfresco.service.cmr.attributes.AttributeService.AttributeQueryCallback;

public interface ShardStateService {
	
	/**
	 * Clears the shard state.
	 */
	void clear();
	
	void remove(Serializable... keys);
	
	void iterate(AttributeQueryCallback callback);

}
