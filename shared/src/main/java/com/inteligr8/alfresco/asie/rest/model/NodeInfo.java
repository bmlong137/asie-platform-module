package com.inteligr8.alfresco.asie.rest.model;

import java.util.Map;
import java.util.TreeMap;

import org.alfresco.repo.index.shard.ShardInstance;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inteligr8.alfresco.asie.model.Node;

public abstract class NodeInfo {

	@JsonProperty	
	private String id;
	
	@JsonProperty
	private Map<Integer, ShardInfo> shards;
	
	public NodeInfo() {
	}
	
	public NodeInfo(ShardInstance nodeCache) {
		this.setId(new Node(nodeCache).getId());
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
