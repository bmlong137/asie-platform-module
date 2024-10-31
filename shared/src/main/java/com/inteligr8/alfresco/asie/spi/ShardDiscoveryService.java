package com.inteligr8.alfresco.asie.spi;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

import org.alfresco.repo.index.shard.Floc;
import org.alfresco.repo.index.shard.Shard;
import org.alfresco.repo.index.shard.ShardInstance;
import org.alfresco.repo.index.shard.ShardMethodEnum;
import org.alfresco.repo.index.shard.ShardState;
import org.alfresco.util.Pair;

import com.inteligr8.alfresco.asie.model.ShardSet;

public interface ShardDiscoveryService {
	
	/**
	 * Determine the lead shard in the specified node/shard snapshot metadata.
	 * 
	 * @param shardNodes A collection of snapshot metadata.
	 * @return A single node/shard holding the latest snapshot metadata.
	 */
	ShardInstance computeLeadShard(Collection<ShardState> shardNodes);
	
	/**
	 * Find the latest snapshot of each shard on the specified node.
	 * 
	 * @param nodeHostname The hostname of a ASIE node.
	 * @param nodePort The port of an ASIE node.
	 * @return A set of the latest snapshot metadata of shards.
	 */
	Set<ShardState> findByNode(String nodeHostname, int nodePort);
	
	/**
	 * Find the shards, their nodes, and the latest snapshot of each within the
	 * specified shard set.
	 * 
	 * @param shardSet A shard set.
	 * @return A map of shards to sets of the latest snapshot metadata of those shards and their nodes.
	 */
	Map<Shard, Set<ShardState>> findByShardSet(ShardSet shardSet);
	
	/**
	 * Find the shards, their nodes, and the latest snapshot of each using the
	 * specified shard method.
	 * 
	 * @param shardMethod A shard method.
	 * @return A collection of maps of shards to sets of the latest snapshot metadata of those shards and their nodes.
	 */
	Collection<Pair<Floc, Map<Shard, Set<ShardState>>>> findByShardMethod(ShardMethodEnum shardMethod);
	
	/**
	 * Filter the latest snapshot of each shard.
	 *  
	 * @param shards A map of shards to sets of the latest snapshot metadata of those shards and their nodes.
	 * @param shardId A 0-based index of a shard.
	 * @return A set of the latest snapshot metadata of shards.
	 */
	<T> Set<T> filterByShard(Map<Shard, Set<T>> shards, int shardId);

	/**
	 * Find the latest snapshot of each shard and their nodes within the
	 * specified shard set.
	 *  
	 * @param shardSet A shard set.
	 * @param shardId A 0-based index of a shard.
	 * @return A set of the latest snapshot metadata of shards.
	 */
	Set<ShardState> findByShard(ShardSet shardSet, int shardId);

}
