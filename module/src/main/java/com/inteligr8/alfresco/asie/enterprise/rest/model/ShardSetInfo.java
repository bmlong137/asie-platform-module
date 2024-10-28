package com.inteligr8.alfresco.asie.enterprise.rest.model;

import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.alfresco.repo.index.shard.Floc;
import org.alfresco.repo.index.shard.ShardState;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.inteligr8.alfresco.asie.enterprise.model.ShardSet;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(Include.NON_EMPTY)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ShardSetInfo {

	@JsonProperty
	private String methodSpec;
	
	@JsonProperty
	private int shardCount;

	@JsonProperty
	private Map<Integer, ShardInfo> shards;

	@JsonProperty
	private Map<Integer, Set<Object>> shardHashSamples = new TreeMap<>();
	
	public ShardSetInfo() {
	}
	
	public ShardSetInfo(Floc floc, ShardState anyShardNode) {
		ShardSet shardSet = new ShardSet(floc, anyShardNode);
		this.methodSpec = shardSet.toSpec();
		this.setShardCount(floc.getNumberOfShards());
	}

	public String getMethodSpec() {
		return this.methodSpec;
	}
	
	public void setMethodSpec(String methodSpec) {
		this.methodSpec = methodSpec;
	}

	public int getShardCount() {
		return shardCount;
	}

	public void setShardCount(int shardCount) {
		this.shardCount = shardCount;
	}

	public Map<Integer, ShardInfo> getShards() {
		return shards;
	}

	public void setShards(Map<Integer, ShardInfo> shards) {
		this.shards = shards;
	}
	
	public Map<Integer, Set<Object>> getShardHashSamples() {
		return shardHashSamples;
	}
	
	public void setShardHashSamples(Map<Integer, Set<Object>> shardHashSamples) {
		this.shardHashSamples = shardHashSamples;
	}

}
