package com.inteligr8.alfresco.asie.enterprise.service;

import java.util.Collection;

import org.alfresco.repo.index.shard.ShardInstance;
import org.alfresco.repo.index.shard.ShardState;
import org.springframework.stereotype.Component;

@Component
public class ShardAnalysisService {

    public ShardInstance computeLeadShard(Collection<ShardState> shardNodesCache) {
		if (shardNodesCache.isEmpty())
			return null;
		
		long latestTime = 0L;
		ShardInstance latestNode = null;
		
		for (ShardState shardNodeCache : shardNodesCache) {
			if (latestTime < shardNodeCache.getLastIndexedTxCommitTime()) {
				latestNode = shardNodeCache.getShardInstance();
				latestTime = shardNodeCache.getLastIndexedTxCommitTime();
			}
		}
		
		return latestNode;
    }
    
}
