package com.inteligr8.alfresco.asie.model;

import java.io.Serializable;

import org.alfresco.repo.index.shard.Floc;

public class Shard implements Serializable {
	
	private static final long serialVersionUID = 5683743181748541736L;

	public static Shard from(ShardSet shardSet, int shardId) {
		return new Shard(shardSet, shardId);
	}

	public static Shard from(String spec) {
		return new Shard(spec);
	}
	
	private final String spec;
	
	protected Shard(ShardSet shardSet, int shardId) {
		this.spec = shardSet.getCore() + "-" + shardId;
	}
	
	protected Shard(String spec) {
		this.spec = spec;
	}
	
	public org.alfresco.repo.index.shard.Shard toAlfrescoModel(Floc floc) {
		org.alfresco.repo.index.shard.Shard shard = new org.alfresco.repo.index.shard.Shard();
		shard.setFloc(floc);
		shard.setInstance(this.extractShardId());
		return shard;
	}
	
	public String getSpec() {
		return this.spec;
	}
	
	public String getCoreName() {
		return this.spec;
	}
	
	public String extractShardSetCore() {
		int pos = this.spec.lastIndexOf('-');
		return this.spec.substring(0, pos);
	}
	
	public int extractShardId() {
		int pos = this.spec.lastIndexOf('-');
		return Integer.parseInt(this.spec.substring(pos+1));
	}
	
	@Override
	public boolean equals(Object obj) {
		if (!(obj instanceof Shard))
			return false;
		Shard shard = (Shard) obj;
		return this.spec.equals(shard.spec);
	}
	
	@Override
	public int hashCode() {
		return this.spec.hashCode();
	}
	
	@Override
	public String toString() {
		return this.spec;
	}

}
