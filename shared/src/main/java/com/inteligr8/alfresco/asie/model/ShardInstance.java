package com.inteligr8.alfresco.asie.model;

import java.io.Serializable;

public class ShardInstance implements Serializable {
	
	private static final long serialVersionUID = 7455521296197234581L;

	public static ShardInstance from(Shard shard, SolrHost node) {
		return new ShardInstance(shard, node);
	}
	
	private final String spec;
	
	protected ShardInstance(Shard shard, SolrHost node) {
		this.spec =  node.getSpec() + "~" + shard.getSpec();
	}
	
	public org.alfresco.repo.index.shard.ShardInstance toAlfrescoModel(org.alfresco.repo.index.shard.Shard shard) {
		SolrHost node = this.extractNode();
		
		String core = shard.getFloc().getPropertyBag().get("coreName");
		
		org.alfresco.repo.index.shard.ShardInstance shardInstance = new org.alfresco.repo.index.shard.ShardInstance();
		shardInstance.setHostName(node.getHostname());
		shardInstance.setPort(node.getPort());
		shardInstance.setBaseUrl(node.getPath() + "/" + core + "-" + shard.getInstance());
		shardInstance.setShard(shard);
		return shardInstance;
	}
	
	public String getSpec() {
		return spec;
	}
	
	public SolrHost extractNode() {
		int pos = this.spec.indexOf('~');
		return SolrHost.from(this.spec.substring(0, pos));
	}
	
	public Shard extractShard() {
		int pos = this.spec.indexOf('~');
		return Shard.from(this.spec.substring(pos+1));
	}
	
	@Override
	public boolean equals(Object obj) {
		if (!(obj instanceof ShardInstance))
			return false;
		ShardInstance shard = (ShardInstance) obj;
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
