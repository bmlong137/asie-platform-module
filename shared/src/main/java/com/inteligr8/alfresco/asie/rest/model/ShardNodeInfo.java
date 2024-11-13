package com.inteligr8.alfresco.asie.rest.model;

import java.time.OffsetDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonFormat.Shape;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inteligr8.alfresco.asie.model.SolrHost;
import com.inteligr8.alfresco.asie.model.ShardInstanceState;

@JsonInclude(Include.NON_EMPTY)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ShardNodeInfo extends NodeInfo {
	
	public static ShardNodeInfo from(SolrHost node, ShardInstanceState nodeShardState) {
		return new ShardNodeInfo(node, nodeShardState);
	}
	
	@JsonProperty
	private Long txsCompleted;
	
	@JsonProperty
	@JsonFormat(shape = Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
	private OffsetDateTime latestTx;
	
	/**
	 * For Spring deserialization
	 */
	public ShardNodeInfo() {
	}
	
	protected ShardNodeInfo(SolrHost node, ShardInstanceState nodeShardState) {
		super(node);
		this.latestTx = nodeShardState.getLastIndexedTxTime();
		this.txsCompleted = nodeShardState.getLastIndexedTxId();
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
