package com.inteligr8.alfresco.asie.service;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.alfresco.repo.cache.SimpleCache;
import org.alfresco.repo.index.shard.ShardMethodEnum;
import org.alfresco.service.namespace.QName;
import org.alfresco.util.Pair;
import org.alfresco.util.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import com.inteligr8.alfresco.asie.CommunityConstants;
import com.inteligr8.alfresco.asie.model.Shard;
import com.inteligr8.alfresco.asie.model.ShardInstance;
import com.inteligr8.alfresco.asie.model.ShardInstanceState;
import com.inteligr8.alfresco.asie.model.ShardSet;
import com.inteligr8.alfresco.asie.model.SolrHost;
import com.inteligr8.alfresco.cachext.CollectionCache;
import com.inteligr8.alfresco.cachext.MultiValueCache;

@Component
public class ShardDiscoveryService implements com.inteligr8.alfresco.asie.spi.ShardDiscoveryService {
	
	private final Logger logger = LoggerFactory.getLogger(this.getClass());
	
	@Autowired
	@Qualifier(CommunityConstants.BEAN_SHARDSETS_CACHE)
	private SimpleCache<String, ShardSet> shardsetsCache;
	
	@Autowired
	@Qualifier(CommunityConstants.BEAN_NODES_CACHE)
	private SimpleCache<String, SolrHost> nodesCache;
	
	@Autowired
	@Qualifier(CommunityConstants.BEAN_SHARD_NODES_CACHE)
	private MultiValueCache<Shard, SolrHost> shardNodesCache;
	
	@Autowired
	@Qualifier(CommunityConstants.BEAN_SHARDINST_STATE_CACHE)
	private SimpleCache<ShardInstance, ShardInstanceState> shardInstanceStatesCache;
	
	@Autowired
	@Qualifier(CommunityConstants.BEAN_NODE_UNAVAIL_CACHE)
	private CollectionCache<SolrHost, HashSet<SolrHost>> nodeUnavailableCache;
	
	@Autowired
	@Qualifier(CommunityConstants.BEAN_NODE_DISABLE_CACHE)
	private CollectionCache<SolrHost, HashSet<SolrHost>> nodeDisableCache;
	
	@Autowired
	@Qualifier(CommunityConstants.BEAN_SHARDINST_UNAVAIL_CACHE)
	private CollectionCache<ShardInstance, HashSet<ShardInstance>> shardInstanceUnavailableCache;
	
	@Autowired
	@Qualifier(CommunityConstants.BEAN_SHARDINST_DISABLE_CACHE)
	private CollectionCache<ShardInstance, HashSet<ShardInstance>> shardInstanceDisableCache;
	
	@Autowired
	@Qualifier(CommunityConstants.BEAN_CORE_EXPLICIT_CACHE)
	private SimpleCache<String, QName> coreExplicitIdCache;
	
	@Override
	public ShardSet findSetByCore(String core) {
		return this.shardsetsCache.get(core);
	}
	
	@Override
	public SolrHost findNode(String nodeHostname, int nodePort) {
    	Map<String, InetAddress> resolvedAddresses = new HashMap<>();
    	
		for (String nodeSpec : this.nodesCache.getKeys()) {
			SolrHost node = this.nodesCache.get(nodeSpec);

			if (!nodeHostname.equalsIgnoreCase(node.getHostname())) {
				if (!resolvedAddresses.containsKey(nodeHostname))
					resolvedAddresses.put(nodeHostname, this.resolve(nodeHostname));
				InetAddress nodeAddress = resolvedAddresses.get(nodeHostname);
		    	this.logger.trace("Resolved: {} => {}", nodeHostname, nodeAddress);
				if (nodeAddress == null)
					continue;

				if (!resolvedAddresses.containsKey(node.getHostname()))
					resolvedAddresses.put(node.getHostname(), this.resolve(node.getHostname()));
				InetAddress shardInstanceAddress = resolvedAddresses.get(node.getHostname());
		    	this.logger.trace("Resolved: {} => {}", node.getHostname(), shardInstanceAddress);
				if (!nodeAddress.equals(shardInstanceAddress))
					continue;
			}

			if (nodePort == node.getPort()) {
		    	this.logger.debug("Found node: {}", node);
				return node;
			}
		}
		
		return null;
	}
    
    private InetAddress resolve(String hostname) {
    	try {
    		return InetAddress.getByName(hostname);
    	} catch (UnknownHostException uhe) {
    		return null;
    	}
    }
	
	@Override
	public Map<ShardSet, Map<Integer, ShardInstanceState>> findByNode(SolrHost node) {
		Map<ShardSet, Map<Integer, ShardInstanceState>> response = new HashMap<>();
		
		for (Shard shard : this.shardNodesCache.getKeys()) {
			ShardSet shardSet = this.shardsetsCache.get(shard.extractShardSetCore());
			
			if (this.shardNodesCache.contains(shard, node)) {
				ShardInstance shardNode = ShardInstance.from(shard, node);
				ShardInstanceState state = this.shardInstanceStatesCache.get(shardNode);

				Map<Integer, ShardInstanceState> shards = response.get(shardSet);
				if (shards == null)
					response.put(shardSet, shards = new HashMap<>());
				shards.put(shard.extractShardId(), state);
			}
		}
		
		return response;
	}
	
	@Override
	public Set<ShardSet> findSetsByShardMethod(ShardMethodEnum... shardMethods) {
		Set<ShardSet> shardSets = new HashSet<>();
		
		Set<ShardMethodEnum> methods = CollectionUtils.asSet(shardMethods);
		for (String core : this.shardsetsCache.getKeys()) {
			ShardSet shardSet = this.shardsetsCache.get(core);
			if (methods.contains(shardSet.getMethod()))
				shardSets.add(shardSet);
		}
		
		return shardSets;
	}
	
	@Override
	public Set<SolrHost> findNodes(ShardSet shardSet) {
		Set<SolrHost> nodes = new HashSet<>();
		
		for (Shard shard : this.shardNodesCache.getKeys()) {
			if (shardSet.getCore().equals(shard.extractShardSetCore()))
				nodes.addAll(this.shardNodesCache.get(shard));
		}
		
		return nodes;
	}
	
	@Override
	public Set<SolrHost> findNodesByShard(ShardSet shardSet, int shardId) {
		Set<SolrHost> nodes = new HashSet<>();
		
		for (Shard shard : this.shardNodesCache.getKeys()) {
			if (shardSet.getCore().equals(shard.extractShardSetCore()) && shardId == shard.extractShardId())
				nodes.addAll(this.shardNodesCache.get(shard));
		}
		
		return nodes;
	}
	
	@Override
	public Map<Integer, Pair<SolrHost, ShardInstanceState>> findLatestNodeStates(ShardSet shardSet) {
		Map<Integer, Pair<SolrHost, ShardInstanceState>> response = new HashMap<>();
		
		for (Shard shard : this.shardNodesCache.getKeys()) {
			if (!shardSet.getCore().equals(shard.extractShardSetCore()))
				continue;
			
			SolrHost latestNode = null;
			ShardInstanceState latestState = null;
			
			for (SolrHost node : this.shardNodesCache.get(shard)) {
				ShardInstance shardNode = ShardInstance.from(shard, node);
				ShardInstanceState state = this.shardInstanceStatesCache.get(shardNode);
				if (latestState == null || state.compareTo(latestState) < 0) {
					latestState = state;
					latestNode = node;
				}
			}

			if (latestNode != null)
				response.put(shard.extractShardId(), new Pair<>(latestNode, latestState));
		}
		
		return response;
	}
	
	@Override
	public List<Pair<SolrHost, ShardInstanceState>> findNodeStatesByShard(ShardSet shardSet, int shardId) {
		List<Pair<SolrHost, ShardInstanceState>> response = new LinkedList<>();
		
		for (Shard shard : this.shardNodesCache.getKeys()) {
			if (!shardSet.getCore().equals(shard.extractShardSetCore()))
				continue;
			
			for (SolrHost node : this.shardNodesCache.get(shard)) {
				ShardInstance shardNode = ShardInstance.from(shard, node);
				ShardInstanceState state = this.shardInstanceStatesCache.get(shardNode);
				response.add(new Pair<>(node, state));
			}
		}
		
		return response;
	}
	
	@Override
	public Set<Integer> findIdsByNode(ShardSet shardSet, SolrHost node) {
		Set<Integer> shardIds = new HashSet<>();
		
		for (Shard shard : this.shardNodesCache.getKeys()) {
			if (shardSet.getCore().equals(shard.extractShardSetCore()) && this.shardNodesCache.contains(shard, node))
				shardIds.add(shard.extractShardId());
		}
		
		return shardIds;
	}
	
	@Override
	public Map<Integer, ShardInstanceState> findStatesByNode(ShardSet shardSet, SolrHost node) {
		// TODO Auto-generated method stub
		return null;
	}

}
