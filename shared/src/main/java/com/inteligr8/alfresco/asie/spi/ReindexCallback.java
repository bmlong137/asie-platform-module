package com.inteligr8.alfresco.asie.spi;

import com.inteligr8.alfresco.asie.model.ShardInstance;

public interface ReindexCallback extends ActionCallback {
	
	@Override
	default void unknownResult(ShardInstance instance) {
		throw new IllegalStateException();
	}

}
