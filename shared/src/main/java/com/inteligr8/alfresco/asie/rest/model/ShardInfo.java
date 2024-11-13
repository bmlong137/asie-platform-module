package com.inteligr8.alfresco.asie.rest.model;

import java.time.OffsetDateTime;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonFormat.Shape;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inteligr8.alfresco.asie.model.ShardInstanceState;

@JsonInclude(Include.NON_EMPTY)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ShardInfo implements ResponseInfo {
	
	public static ShardInfo from(int shardId) {
		return new ShardInfo(shardId, null);
	}
	
	public static ShardInfo from(int shardId, ShardInstanceState nodeShardState) {
		return new ShardInfo(shardId, nodeShardState);
	}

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
	
	protected ShardInfo(int shardId, ShardInstanceState nodeShardState) {
		this.id = shardId;
		this.latestTx = nodeShardState == null ? null : nodeShardState.getLastIndexedTxTime();
		this.txsCompleted = nodeShardState == null ? null : nodeShardState.getLastIndexedTxId();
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
