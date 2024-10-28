package com.inteligr8.alfresco.asie.enterprise.rest.model;

import java.util.Map;

import org.alfresco.repo.index.shard.ShardInstance;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(Include.NON_EMPTY)
@JsonIgnoreProperties(ignoreUnknown = true)
public class NodeShardInfo extends NodeInfo {
	
	@JsonProperty
	private Map<Integer, ShardInfo> shards;
	
	public NodeShardInfo() {
	}
	
	public NodeShardInfo(ShardInstance nodeCache) {
		super(nodeCache);
	}

}
