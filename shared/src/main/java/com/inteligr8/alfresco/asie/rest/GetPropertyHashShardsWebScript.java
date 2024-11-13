package com.inteligr8.alfresco.asie.rest;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeMap;

import org.alfresco.repo.index.shard.ShardMethodEnum;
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
import com.inteligr8.alfresco.asie.model.ShardSet;
import com.inteligr8.alfresco.asie.model.SolrHost;
import com.inteligr8.alfresco.asie.model.ShardInstanceState;
import com.inteligr8.alfresco.asie.rest.model.NodeInfo;
import com.inteligr8.alfresco.asie.rest.model.PropertyHashShardSetInfo;
import com.inteligr8.alfresco.asie.rest.model.ShardInfo;
import com.inteligr8.alfresco.asie.rest.model.ShardNodeInfo;
import com.inteligr8.alfresco.asie.spi.ShardDiscoveryService;

@Component(value = "webscript.com.inteligr8.alfresco.asie.propertyHashShards.get")
public class GetPropertyHashShardsWebScript extends AbstractAsieShardableWebScript {
    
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
		
		List<PropertyHashShardSetInfo> shardSetsResponse = new LinkedList<>();

		Set<ShardSet> shardSets = this.sds.findSetsByShardMethod(ShardMethodEnum.PROPERTY);
		if (shardSets.isEmpty())
			throw new WebScriptException(HttpStatus.NO_CONTENT.value(), "There are no property-based shards");
		
		for (ShardSet shardSet : shardSets) {
			PropertyHashShardSetInfo shardSetResponse = PropertyHashShardSetInfo.from(shardSet);
			shardSetResponse.setShards(new TreeMap<>());

			Short shardCount = shardSet.getShards();
			SolrShardHashTable<?> sampleHashTable = this.createSampleHashTable(sampleHashType, shardCount);
			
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
			
			for (Entry<Integer, Pair<SolrHost, ShardInstanceState>> shard : this.sds.findLatestNodeStates(shardSet).entrySet()) {
				ShardInfo shardResponse = ShardInfo.from(shard.getKey(), shard.getValue().getSecond());
				shardResponse.setNodes(new HashMap<>());
					
				NodeInfo nodeResponse = ShardNodeInfo.from(shard.getValue().getFirst(), shard.getValue().getSecond());
				shardResponse.getNodes().put(nodeResponse.getId(), nodeResponse);
	
				List<Object> hashedValues = shardToHashMap.get(shardResponse.getId());
				if (hashedValues != null) for (Object hashedValue : hashedValues)
					shardSetResponse.getShards().put(hashedValue, shardResponse);
			}
			
			shardSetsResponse.add(shardSetResponse);
		}

		res.setContentType(MediaType.APPLICATION_JSON_VALUE);
		res.setContentEncoding("utf-8");
		this.getObjectMapper().writeValue(res.getWriter(), shardSetsResponse);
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
