package com.inteligr8.alfresco.asie.compute;

import java.util.HashSet;
import java.util.Set;

import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.inteligr8.alfresco.asie.service.SolrShardHashService;

@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class SolrShardNumericHashTable extends SolrShardHashTable<Long> {
		
	/**
	 * For Spring use only
	 */
	public SolrShardNumericHashTable(int shards) {
		super(shards);
	}
	
	/**
	 * For non-Spring use
	 */
	public SolrShardNumericHashTable(int shards, SolrShardHashService sshs) {
		super(shards, sshs);
	}
	
	public SolrShardNumericHashTable build(long start, long end) {
		for (long n = start; n <= end; n++) {
			int hashed = this.hashForward(n);
			
			Set<Long> ns = this.reverseHash.get(hashed);
			if (ns == null)
				this.reverseHash.put(hashed, ns = new HashSet<>());
			ns.add(n);
		}
		
		return this;
	}
	
}
