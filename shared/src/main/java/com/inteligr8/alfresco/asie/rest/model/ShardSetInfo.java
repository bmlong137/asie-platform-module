package com.inteligr8.alfresco.asie.rest.model;

import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.alfresco.repo.index.shard.ShardMethodEnum;
import org.alfresco.service.cmr.repository.StoreRef;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inteligr8.alfresco.asie.model.ShardSet;

@JsonInclude(Include.NON_EMPTY)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ShardSetInfo implements ResponseInfo {
	
	public static ShardSetInfo from(ShardSet shardSet) {
		return new ShardSetInfo(shardSet);
	}

	@JsonProperty
	private String spec;

	@JsonProperty
	private ShardMethodEnum method;

	@JsonProperty
	private boolean fulltextEnabled;

	@JsonProperty
	private String template;
	
	@JsonProperty
	private Set<StoreRef> storeRefs;

	@JsonProperty
	private Short shardCount;

	@JsonProperty
	private Map<Integer, ShardInfo> shards;

	@JsonProperty
	private Map<Integer, Set<Object>> shardHashSamples = new TreeMap<>();
	
	public ShardSetInfo() {
	}
	
	protected ShardSetInfo(ShardSet shardSet) {
		this.spec = shardSet.toSpec();
		this.method = shardSet.getMethod();
		this.fulltextEnabled = shardSet.hasContent();
		this.template = shardSet.getTemplate();
		this.storeRefs = shardSet.getStoreRefs();
		this.shardCount = shardSet.getShards();
	}

	public String getSpec() {
		return this.spec;
	}
	
	public void setSpec(String spec) {
		this.spec = spec;
	}
	
	public ShardMethodEnum getMethod() {
		return method;
	}
	
	public void setMethod(ShardMethodEnum method) {
		this.method = method;
	}
	
	public boolean isFulltextEnabled() {
		return fulltextEnabled;
	}
	
	public void setFulltextEnabled(boolean fulltextEnabled) {
		this.fulltextEnabled = fulltextEnabled;
	}
	
	public String getTemplate() {
		return template;
	}
	
	public void setTemplate(String template) {
		this.template = template;
	}
	
	public Set<StoreRef> getStoreRefs() {
		return storeRefs;
	}
	
	public void setStoreRefs(Set<StoreRef> storeRefs) {
		this.storeRefs = storeRefs;
	}
	
	public Short getShardCount() {
		return shardCount;
	}
	
	public void setShardCount(Short shardCount) {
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
