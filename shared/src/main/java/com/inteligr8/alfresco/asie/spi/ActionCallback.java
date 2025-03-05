package com.inteligr8.alfresco.asie.spi;

import com.inteligr8.alfresco.asie.model.ShardInstance;

public interface ActionCallback {
	
	void success(ShardInstance instance);

	void scheduled(ShardInstance instance);

	void error(ShardInstance instance, String message);
	
	void unknownResult(ShardInstance instance);

}
