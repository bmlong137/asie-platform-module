package com.inteligr8.alfresco.asie.enterprise.rest.model;

import java.util.Map;
import java.util.TreeMap;

import org.alfresco.repo.index.shard.ShardInstance;

import com.fasterxml.jackson.annotation.JsonProperty;

public abstract class NodeInfo {
	
	public static String determineId(ShardInstance nodeCache) {
		int lastSlash = nodeCache.getBaseUrl().lastIndexOf('/');
		return nodeCache.getHostName() + ":" + nodeCache.getPort() + nodeCache.getBaseUrl().substring(0, lastSlash);
	}

	@JsonProperty	
	private String id;
	
	@JsonProperty
	private Map<Integer, ShardInfo> shards;
	
	public NodeInfo() {
	}
	
	public NodeInfo(ShardInstance nodeCache) {
		this.setId(determineId(nodeCache));
	}
	
	public String getId() {
		return id;
	}
	
	public void setId(String id) {
		this.id = id;
	}
	
	public Map<Integer, ShardInfo> getShards() {
		if (shards == null)
			shards = new TreeMap<>();
		return shards;
	}
	
	public void setShards(Map<Integer, ShardInfo> shards) {
		this.shards = shards;
	}

}
