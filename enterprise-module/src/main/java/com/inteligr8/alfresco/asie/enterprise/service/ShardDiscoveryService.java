package com.inteligr8.alfresco.asie.enterprise.service;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Collections;
import java.util.HashMap;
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
import org.alfresco.util.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import com.inteligr8.alfresco.asie.Constants;
import com.inteligr8.alfresco.asie.model.ShardSet;
import com.inteligr8.alfresco.asie.model.SolrHost;
import com.inteligr8.alfresco.asie.model.ShardInstanceState;

@Component
public class ShardDiscoveryService implements com.inteligr8.alfresco.asie.spi.ShardDiscoveryService {
	
	private final Logger logger = LoggerFactory.getLogger(this.getClass());
    
    @Autowired
    @Qualifier(Constants.QUALIFIER_ASIE)
    private ShardRegistry shardRegistry;
    
    @Override
    public ShardSet findSetByCore(String core) {
		Map<Floc, Map<Shard, Set<ShardState>>> flocs = this.shardRegistry.getFlocs();
		if (flocs.isEmpty())
    		return null;
    	this.logger.trace("Found {} shard sets", flocs.size());
    	
		for (Entry<Floc, Map<Shard, Set<ShardState>>> floc : flocs.entrySet()) {
			for (Entry<Shard, Set<ShardState>> flocShard : floc.getValue().entrySet()) {
				for (ShardState shardState : flocShard.getValue()) {
					ShardSet shardSet = ShardSet.from(floc.getKey(), shardState);
					if (shardSet.getCore().equals(core)) {
						this.logger.debug("Found matching shard set: {}: {}", core, shardSet);
						return shardSet;
					}
				}
			}
		}

		this.logger.trace("Did not find matching shard set: {}", core);
		return null;
    }
    
    @Override
    public SolrHost findNode(String nodeHostname, int nodePort) {
		Map<Floc, Map<Shard, Set<ShardState>>> flocs = this.shardRegistry.getFlocs();
		if (flocs.isEmpty())
    		return null;
    	this.logger.trace("Found {} shard sets", flocs.size());
    	
    	Map<String, InetAddress> resolvedAddresses = new HashMap<>();
    	
		for (Entry<Floc, Map<Shard, Set<ShardState>>> floc : flocs.entrySet()) {
			for (Entry<Shard, Set<ShardState>> flocShard : floc.getValue().entrySet()) {
				for (ShardState shardState : flocShard.getValue()) {
					ShardInstance shardInstance = shardState.getShardInstance();
					if (!nodeHostname.equalsIgnoreCase(shardInstance.getHostName())) {
						if (!resolvedAddresses.containsKey(nodeHostname))
							resolvedAddresses.put(nodeHostname, this.resolve(nodeHostname));
						InetAddress nodeAddress = resolvedAddresses.get(nodeHostname);
				    	this.logger.trace("Resolved: {} => {}", nodeHostname, nodeAddress);
						if (nodeAddress == null)
							continue;

						if (!resolvedAddresses.containsKey(shardInstance.getHostName()))
							resolvedAddresses.put(shardInstance.getHostName(), this.resolve(shardInstance.getHostName()));
						InetAddress shardInstanceAddress = resolvedAddresses.get(shardInstance.getHostName());
				    	this.logger.trace("Resolved: {} => {}", shardInstance.getHostName(), shardInstanceAddress);
						if (!nodeAddress.equals(shardInstanceAddress))
							continue;
					}

					if (nodePort == shardInstance.getPort()) {
						SolrHost node = SolrHost.from(shardInstance);
				    	this.logger.debug("Found node: {}", node);
						return node;
					}
				}
			}
		}

		this.logger.trace("Did not find matching node: {}:{}", nodeHostname, nodePort);
		return null;
    }
    
    @Override
    public Map<ShardSet, Map<Integer, ShardInstanceState>> findByNode(SolrHost node) {
		Map<Floc, Map<Shard, Set<ShardState>>> flocs = this.shardRegistry.getFlocs();
		if (flocs.isEmpty())
    		return Collections.emptyMap();
    	this.logger.trace("Found {} shard sets", flocs.size());
		
    	Map<ShardSet, Map<Integer, ShardInstanceState>> setShardStates = new HashMap<>();
    	
		for (Entry<Floc, Map<Shard, Set<ShardState>>> floc : flocs.entrySet())
			setShardStates.putAll(this.findByNode(node, floc.getKey(), floc.getValue()));

		return setShardStates;
    }
    
    private Map<ShardSet, Map<Integer, ShardInstanceState>> findByNode(SolrHost node, Floc floc, Map<Shard, Set<ShardState>> shards) {
    	ShardSet shardSet = null;
    	Map<ShardSet, Map<Integer, ShardInstanceState>> setShardStates = new HashMap<>();
    	int shardStateCount = 0;
    	
		for (Entry<Shard, Set<ShardState>> flocShard : shards.entrySet()) {
			for (ShardState shardState : flocShard.getValue()) {
				if (shardSet == null)
					shardSet = ShardSet.from(floc, shardState);
				
				ShardInstance shardInstance = shardState.getShardInstance();
				if (node.equals(SolrHost.from(shardInstance))) {
					this.logger.trace("Found shard on node: {}: {}", node, shardInstance.getShard().getInstance());
					Map<Integer, ShardInstanceState> shardStates = setShardStates.get(shardSet);
					if (shardStates == null)
						setShardStates.put(shardSet, shardStates = new HashMap<>());
					shardStates.put(flocShard.getKey().getInstance(), ShardInstanceState.from(shardState));
					shardStateCount++;
				}
			}
		}

    	this.logger.debug("Found {} shard states for node: {}", shardStateCount, node);
		return setShardStates;
    }
    
    @Override
    public Set<ShardSet> findSetsByShardMethod(ShardMethodEnum... shardMethods) {
		Map<Floc, Map<Shard, Set<ShardState>>> flocs = this.shardRegistry.getFlocs();
		if (flocs.isEmpty())
			return Collections.emptySet();
    	this.logger.trace("Found {} shard sets", flocs.size());
    	
    	Set<ShardMethodEnum> shardMethodSet = CollectionUtils.asSet(shardMethods);
    	Set<ShardSet> shardSets = new HashSet<>();
		
		for (Entry<Floc, Map<Shard, Set<ShardState>>> floc : flocs.entrySet()) {
			if (shardMethodSet.contains(floc.getKey().getShardMethod())) {
				this.logger.trace("Found qualifying shard method: {}", floc.getKey().getShardMethod());
				ShardState shardState = this.extractAnyShardState(floc.getValue());
				this.logger.trace("Found single shard state representing shard method: {}: {}", floc.getKey().getShardMethod(), shardState);
				shardSets.add(ShardSet.from(floc.getKey(), shardState));
			}
		}

    	this.logger.debug("Found {} shard sets of methods: {}", flocs.size(), shardMethods);
		return shardSets;
    }
    
    @Override
    public Set<SolrHost> findNodes(ShardSet shardSet) {
		Map<Floc, Map<Shard, Set<ShardState>>> flocs = this.shardRegistry.getFlocs();
		if (flocs.isEmpty())
			return Collections.emptySet();
    	this.logger.trace("Found {} shard sets", flocs.size());
		
		for (Entry<Floc, Map<Shard, Set<ShardState>>> floc : flocs.entrySet()) {
			Set<SolrHost> nodes = this.findNodes(shardSet, null, floc.getKey(), floc.getValue());
			if (nodes != null) {
		    	this.logger.debug("Found {} nodes for set: {}", nodes.size(), shardSet);
				return nodes;
			}
		}

    	this.logger.debug("Found {} nodes for set: {}", 0, shardSet);
		return Collections.emptySet();
    }
    
    @Override
    public Set<SolrHost> findNodesByShard(ShardSet shardSet, int shardId) {
		Map<Floc, Map<Shard, Set<ShardState>>> flocs = this.shardRegistry.getFlocs();
		if (flocs.isEmpty())
			return Collections.emptySet();
    	this.logger.trace("Found {} shard sets", flocs.size());
		
		for (Entry<Floc, Map<Shard, Set<ShardState>>> floc : flocs.entrySet()) {
			Set<SolrHost> nodes = this.findNodes(shardSet, shardId, floc.getKey(), floc.getValue());
			if (nodes != null) {
		    	this.logger.debug("Found {} nodes for shard #{} in set: {}", nodes.size(), shardId, shardSet);
				return nodes;
			}
		}

    	this.logger.debug("Found {} nodes for shard #{} in set: {}", 0, shardId, shardSet);
		return Collections.emptySet();
    }
    
    private Set<SolrHost> findNodes(ShardSet shardSet, Integer shardId, Floc floc, Map<Shard, Set<ShardState>> shards) {
    	Set<SolrHost> nodes = new HashSet<>();
    	boolean checked = false;

		for (Entry<Shard, Set<ShardState>> shard : shards.entrySet()) {
			if (shardId == null || shardId.intValue() == shard.getKey().getInstance()) {
				for (ShardState shardState : shard.getValue()) {
					if (!checked && !shardSet.equals(ShardSet.from(floc, shardState)))
						return null;
					checked = true;
					
					ShardInstance shardInstance = shardState.getShardInstance();
					SolrHost node = SolrHost.from(shardInstance);
					nodes.add(node);
				}
			}
		}

		return nodes;
    }
    
    @Override
    public Map<Integer, Pair<SolrHost, ShardInstanceState>> findLatestNodeStates(ShardSet shardSet) {
		Map<Floc, Map<Shard, Set<ShardState>>> flocs = this.shardRegistry.getFlocs();
		if (flocs.isEmpty())
			return Collections.emptyMap();
    	this.logger.trace("Found {} shard sets", flocs.size());
		
		for (Entry<Floc, Map<Shard, Set<ShardState>>> floc : flocs.entrySet()) {
			Map<Integer, Pair<SolrHost, ShardInstanceState>> shardNodeStates = this.findLatestNodeStates(shardSet, floc.getKey(), floc.getValue());
			if (shardNodeStates != null) {
		    	this.logger.debug("Found {} shard node states for set: {}", shardNodeStates.size(), shardSet);
				return shardNodeStates;
			}
		}

    	this.logger.debug("Found {} shard node states for set: {}", 0, shardSet);
		return Collections.emptyMap();
    }
    
    private Map<Integer, Pair<SolrHost, ShardInstanceState>> findLatestNodeStates(ShardSet shardSet, Floc floc, Map<Shard, Set<ShardState>> shards) {
    	Map<Integer, Pair<SolrHost, ShardInstanceState>> shardNodeStates = new HashMap<>();
    	boolean checked = false;
    	
    	com.inteligr8.alfresco.asie.spi.ShardDiscoveryService.ShardedNodeShardStateComparator comparator = new com.inteligr8.alfresco.asie.spi.ShardDiscoveryService.ShardedNodeShardStateComparator();

		for (Entry<Shard, Set<ShardState>> shard : shards.entrySet()) {
			int shardId = shard.getKey().getInstance();
			for (ShardState shardState : shard.getValue()) {
				if (!checked && !shardSet.equals(ShardSet.from(floc, shardState)))
					return null;
				checked = true;
				
				ShardInstance shardInstance = shardState.getShardInstance();
				SolrHost node = SolrHost.from(shardInstance);
				ShardInstanceState nodeShardState = ShardInstanceState.from(shardState);
				
				Pair<SolrHost, ShardInstanceState> pair = new Pair<>(node, nodeShardState);
				if (comparator.compare(pair, shardNodeStates.get(shardId)) < 0)
					shardNodeStates.put(shardId, pair);
			}
		}

		return shardNodeStates;
    }
    
    @Override
    public List<Pair<SolrHost, ShardInstanceState>> findNodeStatesByShard(ShardSet shardSet, int shardId) {
		Map<Floc, Map<Shard, Set<ShardState>>> flocs = this.shardRegistry.getFlocs();
		if (flocs.isEmpty())
			return Collections.emptyList();
    	this.logger.trace("Found {} shard sets", flocs.size());
		
		for (Entry<Floc, Map<Shard, Set<ShardState>>> floc : flocs.entrySet()) {
			List<Pair<SolrHost, ShardInstanceState>> nodeStates = this.findNodeStates(shardSet, shardId, floc.getKey(), floc.getValue());
			if (nodeStates != null) {
		    	this.logger.debug("Found {} node states for shard #{} in set: {}", nodeStates.size(), shardId, shardSet);
				return nodeStates;
			}
		}

    	this.logger.debug("Found {} node states for shard #{} in set: {}", 0, shardId, shardSet);
		return Collections.emptyList();
    }
    
    private List<Pair<SolrHost, ShardInstanceState>> findNodeStates(ShardSet shardSet, Integer shardId, Floc floc, Map<Shard, Set<ShardState>> shards) {
    	List<Pair<SolrHost, ShardInstanceState>> nodeStates = new LinkedList<>();
    	boolean checked = false;

		for (Entry<Shard, Set<ShardState>> shard : shards.entrySet()) {
			if (shardId == null || shardId.intValue() == shard.getKey().getInstance()) {
				for (ShardState shardState : shard.getValue()) {
					if (!checked && !shardSet.equals(ShardSet.from(floc, shardState)))
						return null;
					checked = true;
					
					ShardInstance shardInstance = shardState.getShardInstance();
					SolrHost node = SolrHost.from(shardInstance);
					ShardInstanceState nodeShardState = ShardInstanceState.from(shardState);
					nodeStates.add(new Pair<>(node, nodeShardState));
				}
			}
		}

		return nodeStates;
    }
    
    @Override
    public Set<Integer> findIdsByNode(ShardSet shardSet, SolrHost node) {
		Map<Floc, Map<Shard, Set<ShardState>>> flocs = this.shardRegistry.getFlocs();
		if (flocs.isEmpty())
			return Collections.emptySet();
    	this.logger.trace("Found {} shard sets", flocs.size());
		
		for (Entry<Floc, Map<Shard, Set<ShardState>>> floc : flocs.entrySet()) {
			Set<Integer> shardIds = this.findIdsByNode(shardSet, node, floc.getKey(), floc.getValue());
			if (shardIds != null) {
		    	this.logger.debug("Found {} shards for node '{}' in set: {}", shardIds.size(), node, shardSet);
				return shardIds;
			}
		}

    	this.logger.debug("Found {} node states for node '{}' in set: {}", 0, node, shardSet);
		return Collections.emptySet();
    }
    
    private Set<Integer> findIdsByNode(ShardSet shardSet, SolrHost node, Floc floc, Map<Shard, Set<ShardState>> shards) {
    	Set<Integer> shardIds = new HashSet<>();
    	boolean checked = false;

		for (Entry<Shard, Set<ShardState>> shard : shards.entrySet()) {
			for (ShardState shardState : shard.getValue()) {
				if (!checked && !shardSet.equals(ShardSet.from(floc, shardState)))
					return null;
				checked = true;
				
				ShardInstance shardInstance = shardState.getShardInstance();
				if (node.equals(SolrHost.from(shardInstance)))
					shardIds.add(shard.getKey().getInstance());
			}
		}

		return shardIds;
    }
    
    @Override
    public Map<Integer, ShardInstanceState> findStatesByNode(ShardSet shardSet, SolrHost node) {
		Map<Floc, Map<Shard, Set<ShardState>>> flocs = this.shardRegistry.getFlocs();
		if (flocs.isEmpty())
			return Collections.emptyMap();
    	this.logger.trace("Found {} shard sets", flocs.size());
		
		for (Entry<Floc, Map<Shard, Set<ShardState>>> floc : flocs.entrySet()) {
			Map<Integer, ShardInstanceState> shardStates = this.findStatesByNode(shardSet, node, floc.getKey(), floc.getValue());
			if (shardStates != null) {
		    	this.logger.debug("Found {} shard states for node '{}' in set: {}", shardStates.size(), node, shardSet);
				return shardStates;
			}
		}

    	this.logger.debug("Found {} shard states for node '{}' in set: {}", 0, node, shardSet);
		return Collections.emptyMap();
    }
    
    private Map<Integer, ShardInstanceState> findStatesByNode(ShardSet shardSet, SolrHost node, Floc floc, Map<Shard, Set<ShardState>> shards) {
    	Map<Integer, ShardInstanceState> shardStates = new HashMap<>();
    	boolean checked = false;

		for (Entry<Shard, Set<ShardState>> shard : shards.entrySet()) {
			for (ShardState shardState : shard.getValue()) {
				if (!checked && !shardSet.equals(ShardSet.from(floc, shardState)))
					return null;
				checked = true;
				
				ShardInstance shardInstance = shardState.getShardInstance();
				if (node.equals(SolrHost.from(shardInstance)))
					shardStates.put(shard.getKey().getInstance(), ShardInstanceState.from(shardState));
			}
		}

		return shardStates;
    }
    
    private ShardState extractAnyShardState(Map<Shard, Set<ShardState>> shards) {
		if (shards.isEmpty())
			return null;
		
		for (Set<ShardState> shardStates : shards.values())
			for (ShardState shardState : shardStates)
				return shardState;
		
		return null;
    }
    
    private InetAddress resolve(String hostname) {
    	try {
    		return InetAddress.getByName(hostname);
    	} catch (UnknownHostException uhe) {
    		return null;
    	}
    }
    
}
