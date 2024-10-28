package com.inteligr8.alfresco.asie.enterprise.rest.model;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import org.alfresco.repo.index.shard.ShardState;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonFormat.Shape;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(Include.NON_EMPTY)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ShardNodeInfo extends NodeInfo {
	
	@JsonProperty
	private Long txsCompleted;
	
	@JsonProperty
	@JsonFormat(shape = Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
	private OffsetDateTime latestTx;
	
	public ShardNodeInfo() {
	}
	
	public ShardNodeInfo(ShardState shard) {
		super(shard.getShardInstance());
		this.setLatestTx(OffsetDateTime.ofInstant(Instant.ofEpochMilli(shard.getLastIndexedTxCommitTime()), ZoneOffset.UTC));
		this.setTxsCompleted(shard.getLastIndexedTxId());
	}
	
	public Long getTxsCompleted() {
		return txsCompleted;
	}
	
	public void setTxsCompleted(Long txsCompleted) {
		this.txsCompleted = txsCompleted;
	}
	
	public OffsetDateTime getLatestTx() {
		return latestTx;
	}
	
	public void setLatestTx(OffsetDateTime latestTx) {
		this.latestTx = latestTx;
	}

}
