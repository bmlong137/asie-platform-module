package com.inteligr8.alfresco.asie.model;

import java.io.Serializable;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Map.Entry;

import org.alfresco.repo.index.shard.ShardInstance;
import org.alfresco.repo.index.shard.ShardState;
import org.apache.commons.lang3.builder.HashCodeBuilder;

public class ShardInstanceState implements Serializable, Comparable<ShardInstanceState> {
	
	private static final long serialVersionUID = 2893797002689889478L;

	public static ShardInstanceState from(ShardState shardState) {
		return new ShardInstanceState(shardState);
	}

	private final OffsetDateTime lastUpdated;
	private final long lastIndexedChangeSetId;
	private final OffsetDateTime lastIndexedChangeSetTime;
	private final long lastIndexedTxId;
	private final OffsetDateTime lastIndexedTxTime;
	private transient Integer hash = null;
	
	private ShardInstanceState(ShardState shardState) {
		this.lastUpdated = Instant.ofEpochMilli(shardState.getLastUpdated()).atOffset(ZoneOffset.UTC);
		this.lastIndexedChangeSetId = shardState.getLastIndexedChangeSetId();
		this.lastIndexedChangeSetTime = Instant.ofEpochMilli(shardState.getLastIndexedChangeSetCommitTime()).atOffset(ZoneOffset.UTC);
		this.lastIndexedTxId = shardState.getLastIndexedTxId();
		this.lastIndexedTxTime = Instant.ofEpochMilli(shardState.getLastIndexedTxCommitTime()).atOffset(ZoneOffset.UTC);
	}
	
	public ShardState toAlfrescoModel(ShardInstance shardInstance) {
		ShardState state = new ShardState();
		state.setLastIndexedChangeSetCommitTime(this.lastIndexedChangeSetTime.toInstant().toEpochMilli());
		state.setLastIndexedChangeSetId(this.lastIndexedChangeSetId);
		state.setLastIndexedTxCommitTime(this.lastIndexedTxTime.toInstant().toEpochMilli());
		state.setLastIndexedTxId(this.lastIndexedTxId);
		state.setLastUpdated(this.lastUpdated.toInstant().toEpochMilli());
		state.setShardInstance(shardInstance);
		
		for (Entry<String, String> prop : shardInstance.getShard().getFloc().getPropertyBag().entrySet())
			if (prop.getKey().startsWith("shard."))
				state.getPropertyBag().put(prop.getKey(), prop.getValue());
		String core = shardInstance.getShard().getFloc().getPropertyBag().get("coreName");
		if (core != null)
			state.getPropertyBag().put("coreName", core + "-" + shardInstance.getShard().getInstance());
		
		return state;
	}
	
	public OffsetDateTime getLastUpdated() {
		return lastUpdated;
	}
	
	public long getLastIndexedChangeSetId() {
		return lastIndexedChangeSetId;
	}
	
	public OffsetDateTime getLastIndexedChangeSetTime() {
		return lastIndexedChangeSetTime;
	}
	
	public long getLastIndexedTxId() {
		return lastIndexedTxId;
	}
	
	public OffsetDateTime getLastIndexedTxTime() {
		return lastIndexedTxTime;
	}
	
	@Override
	public int compareTo(ShardInstanceState o) {
		return -this.lastUpdated.compareTo(o.lastUpdated);
	}
	
	@Override
	public boolean equals(Object obj) {
		if (!(obj instanceof ShardInstanceState))
			return false;
		ShardInstanceState snss = (ShardInstanceState) obj;
		
		return this.lastIndexedChangeSetId == snss.lastIndexedChangeSetId &&
				this.lastIndexedTxId ==  snss.lastIndexedTxId;
	}
	
	@Override
	public int hashCode() {
		if (this.hash == null) {
			this.hash = new HashCodeBuilder()
					.append(this.lastIndexedTxId)
					.append(this.lastIndexedChangeSetId)
					.build();
		}
		
		return this.hash.intValue();
	}

}
