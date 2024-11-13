package com.inteligr8.alfresco.asie.rest;

import java.io.IOException;
import java.util.List;
import java.util.TreeMap;

import org.alfresco.util.Pair;
import org.springframework.extensions.webscripts.WebScriptRequest;
import org.springframework.extensions.webscripts.WebScriptResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import com.inteligr8.alfresco.asie.compute.SolrShardHashTable;
import com.inteligr8.alfresco.asie.model.ShardSet;
import com.inteligr8.alfresco.asie.model.SolrHost;
import com.inteligr8.alfresco.asie.model.ShardInstanceState;
import com.inteligr8.alfresco.asie.rest.model.NodeInfo;
import com.inteligr8.alfresco.asie.rest.model.ShardInfo;
import com.inteligr8.alfresco.asie.rest.model.ShardNodeInfo;
import com.inteligr8.alfresco.asie.rest.model.ShardSetInfo;

@Component(value = "webscript.com.inteligr8.alfresco.asie.shard.get")
public class GetShardWebScript extends AbstractAsieShardWebScript {

    @Override
    public void execute(WebScriptRequest req, WebScriptResponse res, int shardId, ShardSet shardSet, List<Pair<SolrHost, ShardInstanceState>> nodeShardStates) throws IOException {
    	SolrShardHashSampleType sampleHashType = this.getOptionalQueryParameter(req, "sampleHashType", SolrShardHashSampleType.class);

		Short maxShards = shardSet.getShards();
		SolrShardHashTable<?> sampleHashTable = null;
		if (sampleHashType != null && maxShards != null)
			sampleHashTable = this.createSampleHashTable(sampleHashType, maxShards);

		ShardSetInfo shardSetResponse = ShardSetInfo.from(shardSet);

		ShardInfo shardResponse = ShardInfo.from(shardId);
		shardResponse.setShardSet(shardSetResponse);
		shardResponse.setNodes(new TreeMap<>());
		if (sampleHashTable != null)
			this.addShardHashSamples(shardResponse, sampleHashTable);
			
		for (Pair<SolrHost, ShardInstanceState> nodeShardState : nodeShardStates) {
			if (shardResponse.getTxsCompleted() == null || shardResponse.getTxsCompleted().longValue() < nodeShardState.getSecond().getLastIndexedTxId()) {
				shardResponse.setLatestTx(nodeShardState.getSecond().getLastIndexedTxTime());
				shardResponse.setTxsCompleted(nodeShardState.getSecond().getLastIndexedTxId());
			}
			
			NodeInfo node = ShardNodeInfo.from(nodeShardState.getFirst(), nodeShardState.getSecond());
			shardResponse.getNodes().put(node.getId(), node);
		}

		res.setContentType(MediaType.APPLICATION_JSON_VALUE);
		res.setContentEncoding("utf-8");
		this.getObjectMapper().writeValue(res.getWriter(), shardResponse);
    }
    
}
