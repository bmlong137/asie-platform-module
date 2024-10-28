package com.inteligr8.alfresco.asie.compute;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;

import com.inteligr8.alfresco.asie.service.SolrShardHashService;

public class SolrShardHashTable<T> {
	
	private final int shards;
	protected Map<Integer, Set<T>> reverseHash;
	
	@Autowired
	private SolrShardHashService sshs;
	
	/**
	 * For Spring use only
	 */
	public SolrShardHashTable(int shards) {
		this.shards = shards;
		this.reverseHash = new HashMap<>();
	}
	
	/**
	 * For non-Spring use
	 */
	public SolrShardHashTable(int shards, SolrShardHashService sshs) {
		this(shards);
		this.sshs = sshs;
	}
	
	public int hashForward(Object obj) {
		return this.sshs.hash(obj, this.shards);
	}
	
	public Set<T> hashReverse(int hash) {
		return this.reverseHash.get(hash);
	}
	
}
