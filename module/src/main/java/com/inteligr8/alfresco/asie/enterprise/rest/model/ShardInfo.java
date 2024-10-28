package com.inteligr8.alfresco.asie.enterprise.rest.model;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Map;

import org.alfresco.repo.index.shard.ShardState;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonFormat.Shape;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

@JsonInclude(Include.NON_EMPTY)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ShardInfo {

	@JsonProperty	
	private int id;
	
	@JsonProperty
	private Long txsCompleted;
	
	@JsonProperty
	private Long txsRemaining;
	
	@JsonProperty
	@JsonFormat(shape = Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
	private OffsetDateTime latestTx;
	
	@JsonProperty
	private Map<String, NodeInfo> nodes;
	
	@JsonProperty
	private ShardSetInfo shardSet;
	
	public ShardInfo() {
	}
	
	public ShardInfo(ShardState shard) {
		this.setId(shard.getShardInstance().getShard().getInstance());
		this.setLatestTx(OffsetDateTime.ofInstant(Instant.ofEpochMilli(shard.getLastIndexedTxCommitTime()), ZoneOffset.UTC));
		this.setTxsCompleted(shard.getLastIndexedTxId());
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public Long getTxsCompleted() {
		return txsCompleted;
	}

	public void setTxsCompleted(Long txsCompleted) {
		this.txsCompleted = txsCompleted;
	}

	public Long getTxsRemaining() {
		return txsRemaining;
	}

	public void setTxsRemaining(Long txsRemaining) {
		this.txsRemaining = txsRemaining;
	}
	
	public OffsetDateTime getLatestTx() {
		return latestTx;
	}
	
	public void setLatestTx(OffsetDateTime latestTx) {
		this.latestTx = latestTx;
	}
	
	public Map<String, NodeInfo> getNodes() {
		return nodes;
	}
	
	public void setNodes(Map<String, NodeInfo> nodes) {
		this.nodes = nodes;
	}
	
	public ShardSetInfo getShardSet() {
		return shardSet;
	}
	
	public void setShardSet(ShardSetInfo shardSet) {
		this.shardSet = shardSet;
	}

}
