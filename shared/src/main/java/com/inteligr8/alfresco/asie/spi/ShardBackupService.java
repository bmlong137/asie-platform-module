package com.inteligr8.alfresco.asie.spi;

import com.inteligr8.alfresco.asie.model.ShardSet;
import com.inteligr8.alfresco.asie.model.SolrHost;

public interface ShardBackupService {
	
	SolrHost selectNode(ShardSet shardSet, int shardId, SolrHost bestNode);
	
	void forget();
	
	void forget(ShardSet shardSet, int shardId);

}
