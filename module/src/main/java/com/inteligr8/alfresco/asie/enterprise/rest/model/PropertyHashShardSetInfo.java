package com.inteligr8.alfresco.asie.enterprise.rest.model;

import java.util.Map;

import org.alfresco.repo.index.shard.Floc;
import org.alfresco.repo.index.shard.ShardState;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.inteligr8.alfresco.asie.enterprise.model.ShardSet;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(Include.NON_EMPTY)
@JsonIgnoreProperties(ignoreUnknown = true)
public class PropertyHashShardSetInfo {

	@JsonProperty	
	private String methodSpec;
	
	@JsonProperty
	private int shardCount;

	@JsonProperty
	private Map<Object, ShardInfo> shards;
	
	public PropertyHashShardSetInfo() {
	}
	
	public PropertyHashShardSetInfo(Floc floc, ShardState anyShardNode) {
		ShardSet shardSet = new ShardSet(floc, anyShardNode);
		this.setMethodSpec(shardSet.toSpec());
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

	public Map<Object, ShardInfo> getShards() {
		return shards;
	}

	public void setShards(Map<Object, ShardInfo> shards) {
		this.shards = shards;
	}

}
