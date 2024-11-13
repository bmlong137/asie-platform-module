package com.inteligr8.alfresco.asie.enterprise.service;

import java.io.Serializable;
import java.util.Arrays;

import org.alfresco.repo.cache.SimpleCache;
import org.alfresco.repo.index.shard.ShardInstance;
import org.alfresco.repo.index.shard.ShardState;
import org.alfresco.service.cmr.attributes.AttributeService;
import org.alfresco.service.cmr.attributes.AttributeService.AttributeQueryCallback;
import org.apache.commons.lang3.ArrayUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import com.inteligr8.alfresco.asie.Constants;
import com.inteligr8.alfresco.asie.enterprise.EnterpriseConstants;

@Component
public class ShardStateService implements com.inteligr8.alfresco.asie.spi.ShardStateService {
	
	private final Logger logger = LoggerFactory.getLogger(this.getClass());
	
	@Autowired
	@Qualifier(Constants.QUALIFIER_ASIE)
	private AttributeService attrService;

	@Autowired
	@Qualifier(Constants.BEAN_SHARD_STATE_CACHE)
    private SimpleCache<ShardInstance, ShardState> shardStateCache;

	@Autowired
	@Qualifier(Constants.BEAN_SHARD_GUID_CACHE)
    private SimpleCache<ShardInstance, String> shardToGuidCache;

	@Override
	public void clear() {
		this.logger.info("Removing all nodes/shards from the shard registry");
		
		// this clears the state from the backend database
		this.attrService.removeAttributes(EnterpriseConstants.ATTR_SHARD_STATE);
		this.attrService.removeAttributes(EnterpriseConstants.ATTR_SHARD_SUBSCRIPTION);
		this.attrService.removeAttributes(Constants.ATTR_ASIE);
		
		// this clears the state from Hazelcast
		this.shardStateCache.clear();
		this.shardToGuidCache.clear();
	}
	
	public void remove(Serializable... keys) {
		if (keys.length == 0)
			throw new IllegalArgumentException();
		
		this.logger.info("Removing from the shard registry: {}", Arrays.toString(keys));

		Serializable[] shardStateKeys = keys;
		Serializable[] shardSubKeys;
		if (EnterpriseConstants.ATTR_SHARD_STATE.equals(keys[0])) {
			shardSubKeys = ArrayUtils.clone(keys);
			shardSubKeys[0] = EnterpriseConstants.ATTR_SHARD_SUBSCRIPTION;
		} else {
			shardStateKeys = ArrayUtils.addFirst(keys, EnterpriseConstants.ATTR_SHARD_STATE);
			shardSubKeys = ArrayUtils.addFirst(keys, EnterpriseConstants.ATTR_SHARD_SUBSCRIPTION);
		}
		
		ShardState shardState = (ShardState) this.attrService.getAttribute(shardStateKeys);

		// this clears the state from the backend database
		this.attrService.removeAttribute(shardStateKeys);
		this.attrService.removeAttribute(shardSubKeys);

		// this clears the state from Hazelcast
		if (shardState != null) {
			this.shardStateCache.remove(shardState.getShardInstance());
			this.shardToGuidCache.remove(shardState.getShardInstance());
		}
	}

	public void iterate(AttributeQueryCallback callback) {
		this.attrService.getAttributes(callback, EnterpriseConstants.ATTR_SHARD_STATE);
	}

}
