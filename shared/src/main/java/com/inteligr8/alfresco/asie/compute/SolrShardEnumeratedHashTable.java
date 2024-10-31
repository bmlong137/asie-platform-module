package com.inteligr8.alfresco.asie.compute;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.inteligr8.alfresco.asie.service.SolrShardHashService;

@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class SolrShardEnumeratedHashTable extends SolrShardHashTable<Object> {
	
	/**
	 * For Spring use only
	 */
	public SolrShardEnumeratedHashTable(int shards) {
		super(shards);
	}
	
	/**
	 * For non-Spring use
	 */
	public SolrShardEnumeratedHashTable(int shards, SolrShardHashService sshs) {
		super(shards, sshs);
	}
	
	public SolrShardEnumeratedHashTable build(Collection<?> objs) {
		for (Object obj : objs) {
			int hashed = this.hashForward(obj);
			
			Set<Object> ns = this.reverseHash.get(hashed);
			if (ns == null)
				this.reverseHash.put(hashed, ns = new HashSet<>());
			ns.add(obj);
		}
		
		return this;
	}
	
	public SolrShardEnumeratedHashTable build(Object... objs) {
		for (Object obj : objs) {
			int hashed = this.hashForward(obj);
			
			Set<Object> ns = this.reverseHash.get(hashed);
			if (ns == null)
				this.reverseHash.put(hashed, ns = new HashSet<>());
			ns.add(obj);
		}
		
		return this;
	}
	
}
