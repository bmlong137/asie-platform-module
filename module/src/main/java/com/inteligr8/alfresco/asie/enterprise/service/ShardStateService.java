package com.inteligr8.alfresco.asie.enterprise.service;

import org.alfresco.repo.cache.SimpleCache;
import org.alfresco.repo.index.shard.ShardInstance;
import org.alfresco.repo.index.shard.ShardState;
import org.alfresco.service.cmr.attributes.AttributeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import com.inteligr8.alfresco.asie.Constants;

@Component
public class ShardStateService {
	
	private final Logger logger = LoggerFactory.getLogger(this.getClass());
	
	@Autowired
	@Qualifier(Constants.QUALIFIER_ASIE)
	private AttributeService attrService;

	@Autowired
	@Qualifier("shardStateCache")
    private SimpleCache<ShardInstance, ShardState> shardStateCache;

	@Autowired
	@Qualifier("shardToGuidCache")
    private SimpleCache<ShardInstance, String> shardToGuidCache;
	
	public void clear() {
		this.logger.info("Removing all nodes/shards from the shard registry");
		
		// this clears the state from the backend database
		this.attrService.removeAttribute(Constants.ATTR_SHARD_STATE);
		this.attrService.removeAttribute(Constants.ATTR_SHARD_SUBSCRIPTION);
		
		// this clears the state from Hazelcast
		this.shardStateCache.clear();
		this.shardToGuidCache.clear();
	}
	
	public void clear(String guid) {
		this.logger.info("Removing node from the shard registry: {}", guid);
		
		ShardState shardState = (ShardState) this.attrService.getAttribute(Constants.ATTR_SHARD_STATE, guid);

		// this clears the state from the backend database
		this.attrService.removeAttribute(Constants.ATTR_SHARD_STATE, guid);
		this.attrService.removeAttribute(Constants.ATTR_SHARD_SUBSCRIPTION, guid);

		// this clears the state from Hazelcast
		if (shardState != null) {
			this.shardStateCache.remove(shardState.getShardInstance());
			this.shardToGuidCache.remove(shardState.getShardInstance());
		}
	}

}
