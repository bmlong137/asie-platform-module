package com.inteligr8.alfresco.asie.spi;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.alfresco.repo.index.shard.ShardMethodEnum;
import org.alfresco.util.Pair;

import com.inteligr8.alfresco.asie.model.ShardSet;
import com.inteligr8.alfresco.asie.model.SolrHost;
import com.inteligr8.alfresco.asie.model.ShardInstanceState;

public interface ShardDiscoveryService {
	
	/**
	 * Determine the lead shard in the specified node/shard snapshot metadata.
	 * 
	 * @param shardNodeStates A collection of shard node/hosts and snapshot metadata.
	 * @return A single node/shard holding the latest snapshot metadata.
	 */
	default SolrHost computeLeadNode(Collection<Pair<SolrHost, ShardInstanceState>> shardNodeStates) {
		if (shardNodeStates.isEmpty())
			return null;
		
		OffsetDateTime latestTime = OffsetDateTime.MIN;
		SolrHost latestNode = null;
		
		for (Pair<SolrHost, ShardInstanceState> shardNodeState : shardNodeStates) {
			if (latestTime.isBefore(shardNodeState.getSecond().getLastIndexedTxTime())) {
				latestNode = shardNodeState.getFirst();
				latestTime = shardNodeState.getSecond().getLastIndexedTxTime();
			}
		}
		
		return latestNode;
	}
	
	/**
	 * Find the shard set by the specified core name.
	 * 
	 * @param core A core name (without the shard identifier suffix).
	 * @return A shard set; null if not found.
	 */
	ShardSet findSetByCore(String core);
	
	/**
	 * Find the node with the specified hostname/port.
	 * 
	 * @param nodeHostname The hostname of a ASIE node.
	 * @param nodePort The port of an ASIE node.
	 * @return A sharded node/host; null if not found.
	 */
	SolrHost findNode(String nodeHostname, int nodePort);
	
	/**
	 * Find the latest snapshot of each shard on the specified node.
	 * 
	 * @param node A sharded node/host.
	 * @return A set of the latest snapshot metadata of shards.
	 */
	Map<ShardSet, Map<Integer, ShardInstanceState>> findByNode(SolrHost node);
	
	/**
	 * Find all shard sets that support the specified shard methods.
	 * 
	 * @param shardMethods An array of shard methods.
	 * @return A set of shard sets.
	 */
	Set<ShardSet> findSetsByShardMethod(ShardMethodEnum... shardMethods);
	
	/**
	 * Find the shard node/hosts for the specified shard set.
	 * 
	 * @param shardSet A shard set.
	 * @return A set of shard node/hosts.
	 */
	Set<SolrHost> findNodes(ShardSet shardSet);
	
	/**
	 * Find the shard node/hosts for the specified shard set and identifier.
	 * 
	 * @param shardSet A shard set.
	 * @param shardId A shard identifier (e.g. 0).
	 * @return A set of shard node/hosts.
	 */
	Set<SolrHost> findNodesByShard(ShardSet shardSet, int shardId);
	
	Map<Integer, Pair<SolrHost, ShardInstanceState>> findLatestNodeStates(ShardSet shardSet);
	
	/**
	 * Find the shard node/hosts and their states for the specified shard set
	 * and identifier.  The list is left in an unknown order, but it is a list
	 * for easy use of a Comparator for sorting.
	 * 
	 * @param shardSet A shard set.
	 * @param shardId A shard identifier (e.g. 0).
	 * @return A list of shard node/hosts and their latest state.
	 */
	List<Pair<SolrHost, ShardInstanceState>> findNodeStatesByShard(ShardSet shardSet, int shardId);
	
	/**
	 * Find the shard identifiers for the specified shard set and node/host.
	 * 
	 * @param shardSet A shard set.
	 * @param node A shard ndoe/host.
	 * @return A set of shard identifiers.
	 */
	Set<Integer> findIdsByNode(ShardSet shardSet, SolrHost node);
	
	/**
	 * Find the shards and their states for the specified shard set and node/host.
	 * 
	 * @param shardSet A shard set.
	 * @param node A shard ndoe/host.
	 * @return A map of shards and their states.
	 */
	Map<Integer, ShardInstanceState> findStatesByNode(ShardSet shardSet, SolrHost node);
	
	

	public class ShardedNodeShardStateComparator implements Comparator<Pair<SolrHost, ShardInstanceState>> {
		@Override
		public int compare(Pair<SolrHost, ShardInstanceState> p1, Pair<SolrHost, ShardInstanceState> p2) {
			return - Long.compare(p1.getSecond().getLastIndexedTxId(), p2.getSecond().getLastIndexedTxId());
		}
	}

}
