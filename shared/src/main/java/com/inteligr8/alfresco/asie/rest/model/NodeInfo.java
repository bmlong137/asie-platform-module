package com.inteligr8.alfresco.asie.rest.model;

import java.util.Map;
import java.util.TreeMap;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inteligr8.alfresco.asie.model.SolrHost;

public abstract class NodeInfo implements ResponseInfo {

	@JsonProperty	
	private String id;
	
	@JsonProperty
	private Map<Integer, ShardInfo> shards;
	
	public NodeInfo() {
	}
	
	protected NodeInfo(SolrHost node) {
		this.id = node.getSpec();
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
