package com.inteligr8.alfresco.asie.enterprise.rest;

import java.io.IOException;
import java.io.Serializable;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.alfresco.repo.index.shard.Shard;
import org.alfresco.repo.index.shard.ShardState;
import org.alfresco.service.cmr.attributes.AttributeService;
import org.alfresco.service.cmr.attributes.AttributeService.AttributeQueryCallback;
import org.apache.commons.lang3.tuple.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.extensions.webscripts.WebScriptRequest;
import org.springframework.extensions.webscripts.WebScriptResponse;
import org.springframework.http.HttpStatus;

import com.inteligr8.alfresco.asie.Constants;
import com.inteligr8.alfresco.asie.api.CoreAdminApi;
import com.inteligr8.alfresco.asie.model.ShardSet;
import com.inteligr8.alfresco.asie.rest.AbstractAsieNodeWebScript;
import com.inteligr8.alfresco.asie.rest.model.NodeParameterSet;
import com.inteligr8.alfresco.asie.spi.ShardBackupService;
import com.inteligr8.alfresco.asie.enterprise.service.ShardStateService;
import com.inteligr8.solr.model.CoreMetadata;
import com.inteligr8.solr.model.core.StatusRequest;
import com.inteligr8.solr.model.core.StatusResponse;
import com.inteligr8.solr.model.core.UnloadRequest;

public abstract class AbstractUnregisterNodeWebScript<T extends NodeParameterSet> extends AbstractAsieNodeWebScript {
	
	private final Logger logger = LoggerFactory.getLogger(this.getClass());
	
	@Autowired
	@Qualifier(Constants.QUALIFIER_ASIE)
	private AttributeService attrService;
	
	@Autowired
	private ShardBackupService sbs;
	
	@Autowired
	private ShardStateService sss;
	
	protected abstract T createParameters(WebScriptRequest req, String nodeHostname, int nodePort);
	
	@Override
	protected void execute(WebScriptRequest req, WebScriptResponse res, String nodeHostname, int nodePort)
			throws IOException {
		T params = this.createParameters(req, nodeHostname, nodePort);
		
		final List<Pair<Serializable[], ShardState>> matchingCores = new LinkedList<>();
		
		AttributeQueryCallback callback = new AttributeQueryCallback() {
			@Override
			public boolean handleAttribute(Long id, Serializable value, Serializable[] keys) {
				ShardState shardState = (ShardState) value;
				if (!matches(params, shardState))
					return true;
				
				matchingCores.add(Pair.of(keys, shardState));
				return true;
			}
		};
		
		this.sss.iterate(callback);

		Serializable[] keys = new String[] {
				Constants.ATTR_ASIE,
				Constants.ATTR_UNLOADED,
				nodeHostname + ":" + nodePort
		};
		
		@SuppressWarnings("unchecked")
		Map<String, String> cores = (Map<String, String>) this.attrService.getAttribute(keys);
		if (cores == null)
			cores = new HashMap<>();
		try {
			for (Pair<Serializable[], ShardState> matchingCore : matchingCores) {
				ShardState shardNode = matchingCore.getValue();
				String core = shardNode.getPropertyBag().get("coreName");
				
				try {
					StatusResponse status = this.getCoreStatus(nodeHostname, nodePort, core);
					if (status == null) {
						this.logger.warn("Registered host/core status could not be retrieved: {}:{}/solr/{}", nodeHostname, nodePort, core);
					} else {
						CoreMetadata coreMetadata = status.getStatus().getCores().get(core);
						if (coreMetadata == null || coreMetadata.getName() == null) {
							this.logger.warn("Registered core does not actually exist on the node host; could be a DNS issue: {}:{}/solr/{}", nodeHostname, nodePort, core);
						} else {
							this.unloadCore(nodeHostname, nodePort, core);
							cores.put(core, coreMetadata.getInstancePath());
						}
					}
				} finally {
					this.sss.remove(matchingCore.getKey());
					
					Shard shard = shardNode.getShardInstance().getShard();
					this.sbs.forget(ShardSet.from(shard.getFloc(), shardNode), shard.getInstance());
				}
			}
		} finally {
			// FIXME maybe a separate tx?
			this.attrService.setAttribute((Serializable) cores, keys);
		}

    	res.setStatus(HttpStatus.OK.value());
	}
	
	protected boolean matches(T params, ShardState shardState) {
		if (!params.getHostname().equalsIgnoreCase(shardState.getShardInstance().getHostName())) {
			InetAddress nodeAddress = params.getAddress();
			if (nodeAddress == null)
				return false;
			InetAddress shardNodeAddress = resolve(shardState.getShardInstance().getHostName());
			if (!nodeAddress.equals(shardNodeAddress))
				return false;
		}
		
		if (params.getPort() != shardState.getShardInstance().getPort())
			return false;
		
		return true;
	}
	
	private InetAddress resolve(String hostname) {
		try {
			return InetAddress.getByName(hostname);
		} catch (UnknownHostException uhe) {
			// suppress
			return null;
		}
	}
	
	protected StatusResponse getCoreStatus(String nodeHostname, int nodePort, String core) {
		this.logger.debug("Retrieving status for core {} on ASIE node: {}", core, nodeHostname);
		CoreAdminApi api = this.getApiService().createApi(nodeHostname, nodePort, CoreAdminApi.class);
		return api.getStatus(new StatusRequest().withCore(core));
	}
	
	protected void unloadCore(String nodeHostname, int nodePort, String core) {
		this.logger.info("Unloading core {} on ASIE node: {}", core, nodeHostname);
		CoreAdminApi api = this.getApiService().createApi(nodeHostname, nodePort, CoreAdminApi.class);
		api.unload(new UnloadRequest().withCore(core));
	}
    
}
