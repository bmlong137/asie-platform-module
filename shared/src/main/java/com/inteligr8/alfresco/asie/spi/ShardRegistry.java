package com.inteligr8.alfresco.asie.spi;

import org.alfresco.repo.index.shard.ShardInstance;

public interface ShardRegistry extends org.alfresco.repo.index.shard.ShardRegistry {
	
	void unregisterShardInstance(ShardInstance shardInstance);

}
