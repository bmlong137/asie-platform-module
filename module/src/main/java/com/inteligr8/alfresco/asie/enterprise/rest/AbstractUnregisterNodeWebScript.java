package com.inteligr8.alfresco.asie.enterprise.rest;

import java.io.IOException;
import java.io.Serializable;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

import org.alfresco.repo.index.shard.ShardState;
import org.alfresco.service.cmr.attributes.AttributeService;
import org.alfresco.service.cmr.attributes.AttributeService.AttributeQueryCallback;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.extensions.webscripts.WebScriptException;
import org.springframework.extensions.webscripts.WebScriptRequest;
import org.springframework.extensions.webscripts.WebScriptResponse;
import org.springframework.http.HttpStatus;

import com.inteligr8.alfresco.asie.Constants;
import com.inteligr8.alfresco.asie.api.CoreAdminApi;
import com.inteligr8.alfresco.asie.enterprise.service.ShardBackupService;
import com.inteligr8.alfresco.asie.enterprise.service.ShardStateService;
import com.inteligr8.alfresco.asie.model.NodeParameterSet;
import com.inteligr8.alfresco.asie.model.core.DisableIndexingRequest;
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
		
		final Map<String, ShardState> guidCores = new HashMap<>();
		
		AttributeQueryCallback callback = new AttributeQueryCallback() {
			@Override
			public boolean handleAttribute(Long id, Serializable value, Serializable[] keys) {
				ShardState shardState = (ShardState) value;
				if (!matches(params, shardState))
					return true;
				
				String guid = (String) keys[1];
				guidCores.put(guid, shardState);
				return true;
			}
		};
		
		this.attrService.getAttributes(callback, Constants.ATTR_SHARD_STATE);

		Serializable[] keys = new String[] {
				Constants.ATTR_ASIE,
				Constants.ATTR_UNLOADED_NODE_CORES,
				nodeHostname + ":" + nodePort
		};
		
		@SuppressWarnings("unchecked")
		Map<String, String> cores = (Map<String, String>) this.attrService.getAttribute(keys);
		if (cores == null)
			cores = new HashMap<>();
		try {
			for (Entry<String, ShardState> guidCore : guidCores.entrySet()) {
				ShardState shardNode = guidCore.getValue();
				String core = shardNode.getPropertyBag().get("coreName");
				
				StatusResponse status = this.getCoreStatus(nodeHostname, nodePort, core);
				if (status == null)
					throw new WebScriptException(HttpStatus.INTERNAL_SERVER_ERROR.value(), "This should never happen");
				CoreMetadata coreMetadata = status.getStatus().getCores().get(core);
				if (coreMetadata == null || coreMetadata.getName() == null) {
					this.logger.warn("Registered core does not actually exist on the node host; could be a DNS issue: {}:{}/solr/{}", nodeHostname, nodePort, core);
					continue;
				}
				
				this.unloadCore(nodeHostname, nodePort, core);
				cores.put(core, coreMetadata.getInstancePath());
				
				String guid = guidCore.getKey();
				this.removeShard(guid, shardNode);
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
		CoreAdminApi api = this.createApi(nodeHostname, nodePort);
		return api.getStatus(new StatusRequest().withCore(core));
	}
	
	protected void unloadCore(String nodeHostname, int nodePort, String core) {
		this.logger.info("Unloading core {} on ASIE node: {}", core, nodeHostname);
		CoreAdminApi api = this.createApi(nodeHostname, nodePort);
		api.unload(new UnloadRequest().withCore(core));
	}
	
	protected void disableIndexing(String nodeHostname, int nodePort) {
		this.logger.info("Disabling indexing on ASIE node: {}", nodeHostname);
		CoreAdminApi api = this.createApi(nodeHostname, nodePort);
		api.disableIndexing(new DisableIndexingRequest());
	}
	
	protected void disableCoreIndexing(String nodeHostname, int nodePort, String core) {
		this.logger.info("Disabling indexing on ASIE node/core: {}/{}", nodeHostname, core);
		CoreAdminApi api = this.createApi(nodeHostname, nodePort);
		api.disableIndexing(new DisableIndexingRequest().withCore(core));
	}
	
	protected void removeShard(String guid, ShardState shardNode) {
		this.sss.clear(guid);
		this.sbs.forget(shardNode);
	}
    
}
