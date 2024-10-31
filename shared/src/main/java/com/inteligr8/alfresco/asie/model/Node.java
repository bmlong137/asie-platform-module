package com.inteligr8.alfresco.asie.model;

import java.io.Serializable;

import org.alfresco.repo.index.shard.ShardInstance;

public class Node implements Serializable {
	
	private static final long serialVersionUID = -8834744746109388928L;
	
	private final String id;
	private final ShardInstance shardNode;
	
	public Node(ShardInstance shardNode) {
		this.shardNode = shardNode;
		this.id = this.getHostname() + ":" + this.getPort() + this.getPath();
	}
	
	public String getId() {
		return this.id;
	}
	
	public String getHostname() {
		return this.shardNode.getHostName();
	}
	
	public int getPort() {
		return this.shardNode.getPort();
	}
	
	public String getPath() {
		// baseUrl is to the shard; we want to the node, so exclude the core
		int lastSlash = this.shardNode.getBaseUrl().lastIndexOf('/');
		return this.shardNode.getBaseUrl().substring(0, lastSlash);
	}
	
	@Override
	public boolean equals(Object obj) {
		if (!(obj instanceof Node))
			return false;
		
		Node node = (Node) obj;
		return this.id.equals(node.id);
	}
	
	@Override
	public int hashCode() {
		return this.id.hashCode();
	}
	
	@Override
	public String toString() {
		return this.id;
	}

}
