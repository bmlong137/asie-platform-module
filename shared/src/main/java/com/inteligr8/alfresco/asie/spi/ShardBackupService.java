package com.inteligr8.alfresco.asie.spi;

import java.util.Collection;

import org.alfresco.repo.index.shard.ShardState;

import com.inteligr8.alfresco.asie.model.Node;

public interface ShardBackupService {
	
	Node fetchNode(Collection<ShardState> shardNodes);
	
	void forget();
	
	void forget(ShardState shardNode);

}
