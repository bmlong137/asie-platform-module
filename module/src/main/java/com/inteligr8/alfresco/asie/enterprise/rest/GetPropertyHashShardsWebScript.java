package com.inteligr8.alfresco.asie.enterprise.rest;

import java.io.IOException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeMap;

import org.alfresco.repo.index.shard.Floc;
import org.alfresco.repo.index.shard.Shard;
import org.alfresco.repo.index.shard.ShardMethodEnum;
import org.alfresco.repo.index.shard.ShardState;
import org.alfresco.util.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.extensions.webscripts.WebScriptException;
import org.springframework.extensions.webscripts.WebScriptRequest;
import org.springframework.extensions.webscripts.WebScriptResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import com.inteligr8.alfresco.asie.compute.SolrShardHashTable;
import com.inteligr8.alfresco.asie.enterprise.rest.model.NodeInfo;
import com.inteligr8.alfresco.asie.enterprise.rest.model.PropertyHashShardSetInfo;
import com.inteligr8.alfresco.asie.enterprise.rest.model.ShardInfo;
import com.inteligr8.alfresco.asie.enterprise.rest.model.ShardNodeInfo;
import com.inteligr8.alfresco.asie.enterprise.service.ShardDiscoveryService;

@Component(value = "webscript.com.inteligr8.alfresco.asie.enterprise.propertyHashShards.get")
public class GetPropertyHashShardsWebScript extends AbstractAsieEnterpriseWebScript {
    
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    
    @Autowired
    private ShardDiscoveryService sds;

    @Override
    public void executeAuthorized(WebScriptRequest req, WebScriptResponse res) throws IOException {
		this.logger.trace("execute()");

		SolrShardHashSampleType sampleHashType = this.getRequiredPathParameter(req, "sampleHashType", SolrShardHashSampleType.class);
		
		Integer max = this.getOptionalQueryParameter(req, "max", Integer.class);
		Integer min = this.getOptionalQueryParameter(req, "min", Integer.class);
		List<String> values = this.getOptionalQueryParameterAsList(req);
		this.validateParameters(min, max, values);
		
		List<PropertyHashShardSetInfo> shardSets = new LinkedList<>();
		
		Collection<Pair<Floc, Map<Shard, Set<ShardState>>>> flocs = this.sds.findByShardMethod(ShardMethodEnum.PROPERTY);
		if (flocs.isEmpty())
			throw new WebScriptException(HttpStatus.NO_CONTENT.value(), "There are no property-based shards");
		
		for (Pair<Floc, Map<Shard, Set<ShardState>>> floc : flocs) {
			ShardState anyShardNode = this.getAnyShardNode(floc.getSecond());
			PropertyHashShardSetInfo shardSet = new PropertyHashShardSetInfo(floc.getFirst(), anyShardNode);
			shardSet.setShards(new TreeMap<>());

			int maxShards = floc.getFirst().getNumberOfShards();
			SolrShardHashTable<?> sampleHashTable = this.createSampleHashTable(sampleHashType, maxShards);
			
			Map<Integer, List<Object>> shardToHashMap = new HashMap<>();
			
			if (max != null && min != null) {
				for (int i = min; i <= max; i++) {
					int shardId = sampleHashTable.hashForward(i);
					this.getAdd(shardToHashMap, shardId, i);
				}
			} else if (values != null) {
				for (String value : values) {
					int shardId = sampleHashTable.hashForward(value);
					this.getAdd(shardToHashMap, shardId, value);
				}
			}
			
			for (Entry<Shard, Set<ShardState>> shardCache : floc.getSecond().entrySet()) {
				ShardInfo shard = new ShardInfo();
				shard.setId(shardCache.getKey().getInstance());
				shard.setNodes(new HashMap<>());
				
				for (ShardState shardNodeCache : shardCache.getValue()) {
					if (shard.getTxsCompleted() == null || shard.getTxsCompleted().longValue() < shardNodeCache.getLastIndexedTxId()) {
						shard.setLatestTx(OffsetDateTime.ofInstant(Instant.ofEpochMilli(shardNodeCache.getLastIndexedTxCommitTime()), ZoneOffset.UTC));
						shard.setTxsCompleted(shardNodeCache.getLastIndexedTxId());
					}
					
					NodeInfo node = new ShardNodeInfo(shardNodeCache);
					shard.getNodes().put(node.getId(), node);
				}
	
				List<Object> hashedValues = shardToHashMap.get(shard.getId());
				if (hashedValues != null) for (Object hashedValue : hashedValues)
					shardSet.getShards().put(hashedValue, shard);
			}
			
			shardSets.add(shardSet);
		}

		res.setContentType(MediaType.APPLICATION_JSON_VALUE);
		res.setContentEncoding("utf-8");
		this.getObjectMapper().writeValue(res.getWriter(), shardSets);
    }
    
    private ShardState getAnyShardNode(Map<Shard, Set<ShardState>> shards) {
    	for (Set<ShardState> shardNodes : shards.values())
    		for (ShardState shardNode : shardNodes)
    			return shardNode;
    	return null;
    }
    
    private List<String> getOptionalQueryParameterAsList(WebScriptRequest req) {
		String valuesStr = this.getOptionalQueryParameter(req, "values");
		if (valuesStr == null)
			return null;
		
		String[] values = valuesStr.trim().split("[ ]*[,|][ ]*");
		return Arrays.asList(values);
    }
    
    private void validateParameters(Integer min, Integer max, List<String> values) {
		if (max != null && min != null) {
			if (min > max)
				throw new WebScriptException(HttpStatus.BAD_REQUEST.value(), "The `min` parameter value may not be greater than the `max` parameter value");
		} else if (values != null) {
		} else {
			throw new WebScriptException(HttpStatus.BAD_REQUEST.value(), "Either `min`/`max` or `values` query parameter is required");
		}
    }
    
    private <K, V> void getAdd(Map<K, List<V>> map, K key, V value) {
    	List<V> values = map.get(key);
    	if (values == null) {
    		values = new LinkedList<>();
    		map.put(key, values);
    	}
    	
    	values.add(value);
    }
    
}
