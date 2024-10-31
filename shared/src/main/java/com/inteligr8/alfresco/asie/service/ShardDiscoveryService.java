package com.inteligr8.alfresco.asie.service;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import org.alfresco.repo.index.shard.Floc;
import org.alfresco.repo.index.shard.Shard;
import org.alfresco.repo.index.shard.ShardInstance;
import org.alfresco.repo.index.shard.ShardMethodEnum;
import org.alfresco.repo.index.shard.ShardRegistry;
import org.alfresco.repo.index.shard.ShardState;
import org.alfresco.util.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import com.inteligr8.alfresco.asie.Constants;
import com.inteligr8.alfresco.asie.model.ShardSet;

@Component
public class ShardDiscoveryService implements com.inteligr8.alfresco.asie.spi.ShardDiscoveryService {
	
	private final Logger logger = LoggerFactory.getLogger(this.getClass());
    
    @Autowired
    @Qualifier(Constants.QUALIFIER_ASIE)
    private ShardRegistry shardRegistry;

    public ShardInstance computeLeadShard(Collection<ShardState> shardNodesCache) {
		if (shardNodesCache.isEmpty())
			return null;
		
		long latestTime = 0L;
		ShardInstance latestNode = null;
		
		for (ShardState shardNodeCache : shardNodesCache) {
			if (latestTime < shardNodeCache.getLastIndexedTxCommitTime()) {
				latestNode = shardNodeCache.getShardInstance();
				latestTime = shardNodeCache.getLastIndexedTxCommitTime();
			}
		}
		
		return latestNode;
    }
    
    public Set<ShardState> findByNode(String nodeHostname, int nodePort) {
		Map<Floc, Map<Shard, Set<ShardState>>> flocs = this.shardRegistry.getFlocs();
		if (flocs.isEmpty())
    		return Collections.emptySet();
		
    	Set<ShardState> shards = new HashSet<>();
    	
		for (Entry<Floc, Map<Shard, Set<ShardState>>> floc : flocs.entrySet()) {
			for (Entry<Shard, Set<ShardState>> flocShard : floc.getValue().entrySet()) {
				for (ShardState shardState : flocShard.getValue()) {
					ShardInstance shardInstance = shardState.getShardInstance();
					if (!nodeHostname.equalsIgnoreCase(shardInstance.getHostName())) {
						InetAddress nodeAddress = this.resolve(nodeHostname);
						if (nodeAddress == null)
							continue;
						
						InetAddress shardInstanceAddress = this.resolve(shardInstance.getHostName());
						if (!nodeAddress.equals(shardInstanceAddress))
							continue;
					}
					
					if (nodePort == shardInstance.getPort())
						shards.add(shardState);
				}
			}
		}
		
		return shards;
    }
	
	public Map<Shard, Set<ShardState>> findByShardSet(ShardSet shardSet) {
		Map<Floc, Map<Shard, Set<ShardState>>> flocs = this.shardRegistry.getFlocs();
		if (flocs.isEmpty())
			return Collections.emptyMap();
    	this.logger.trace("Found {} shard sets", flocs.size());
    	
		for (Entry<Floc, Map<Shard, Set<ShardState>>> floc : flocs.entrySet()) {
			if (!floc.getKey().getShardMethod().equals(shardSet.getMethod()))
				continue;
			
			if (!shardSet.getConfig().isEmpty()) {
				if (floc.getValue().isEmpty())
					continue;
				Shard firstShard = floc.getValue().keySet().iterator().next();
				
				Set<ShardState> firstShardStates = floc.getValue().get(firstShard);
				if (firstShardStates == null || firstShardStates.isEmpty())
					continue;
				ShardState firstShardState = firstShardStates.iterator().next();
				
				Map<String, String> firstShardProps = firstShardState.getPropertyBag();
				if (!shardSet.isConfigurationFor(firstShardProps))
					continue;
			}
			
			return floc.getValue();
		}
		
		return Collections.emptyMap();
	}
    
    public Collection<Pair<Floc, Map<Shard, Set<ShardState>>>> findByShardMethod(ShardMethodEnum shardMethod) {
		Map<Floc, Map<Shard, Set<ShardState>>> flocs = this.shardRegistry.getFlocs();
		if (flocs.isEmpty())
			return Collections.emptyList();
    	this.logger.trace("Found {} shard sets", flocs.size());
    	
		List<Pair<Floc, Map<Shard, Set<ShardState>>>> filteredFlocs = new LinkedList<>();
		
		for (Entry<Floc, Map<Shard, Set<ShardState>>> floc : flocs.entrySet()) {
			if (!floc.getKey().getShardMethod().equals(shardMethod))
				continue;
			filteredFlocs.add(new Pair<>(floc.getKey(), floc.getValue()));
		}
		
		return filteredFlocs;
    }
    
    public <T> Set<T> filterByShard(Map<Shard, Set<T>> shards, int shardId) {
    	if (shards == null)
    		return null;
    	
		for (Entry<Shard, Set<T>> shard : shards.entrySet()) {
			if (shard.getKey().getInstance() == shardId)
				return shard.getValue();
		}
		
		return Collections.emptySet();
    }
    
    public Set<ShardState> findByShard(ShardSet shardSet, int shardId) {
    	Map<Shard, Set<ShardState>> shards = this.findByShardSet(shardSet);
    	return this.filterByShard(shards, shardId);
	}
    
    private InetAddress resolve(String hostname) {
    	try {
    		return InetAddress.getByName(hostname);
    	} catch (UnknownHostException uhe) {
    		return null;
    	}
    }
    
}
