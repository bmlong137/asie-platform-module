package com.inteligr8.alfresco.asie.enterprise.rest;

import java.io.IOException;
import java.io.Serializable;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.alfresco.service.cmr.attributes.AttributeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.extensions.webscripts.WebScriptException;
import org.springframework.extensions.webscripts.WebScriptRequest;
import org.springframework.extensions.webscripts.WebScriptResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import com.inteligr8.alfresco.asie.Constants;
import com.inteligr8.alfresco.asie.api.CoreAdminApi;
import com.inteligr8.alfresco.asie.rest.AbstractAsieNodeWebScript;
import com.inteligr8.solr.model.ExceptionResponse;
import com.inteligr8.solr.model.core.CreateRequest;
import com.inteligr8.solr.model.core.ReloadRequest;

import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.InternalServerErrorException;

@Component(value = "webscript.com.inteligr8.alfresco.asie.nodeShard.post")
public class ReloadNodeShardWebScript extends AbstractAsieNodeWebScript {
	
	private final Logger logger = LoggerFactory.getLogger(this.getClass());
	private final Pattern shardRangePattern = Pattern.compile("([0-9]+)-([0-9]+)");
	
	@Autowired
	@Qualifier(Constants.QUALIFIER_ASIE)
	private AttributeService attrService;
	
	@Override
	protected void execute(WebScriptRequest req, WebScriptResponse res, final String nodeHostname, final int nodePort)
			throws IOException {
		String shardCore = this.getRequiredPathParameter(req, "shardCore");
		int shardId = this.getRequiredPathParameter(req, "shardId", Integer.class);
		String coreName = shardCore + "-" + shardId;
		
		Serializable[] keys = new String[] {
				Constants.ATTR_ASIE,
				Constants.ATTR_UNLOADED,
				nodeHostname + ":" + nodePort
		};
		
		Map<String, String> cores = this.fetchUnloadedCores(keys);
		if (!cores.containsKey(coreName)) {
			cores.putAll(this.fetchOtherCores(req));
		}
		
		boolean changed = false;
		String coreInstancePath = cores.get(coreName);
		if (coreInstancePath == null)
			throw new WebScriptException(HttpStatus.NOT_FOUND.value(), "The specified node/shard could not be found or formulated");
			
		this.logger.info("Reloading core {} on ASIE node: {}", coreName, nodeHostname);
		CoreAdminApi api = this.getApiService().createApi(nodeHostname, nodePort, CoreAdminApi.class);
		try {
			api.create(new CreateRequest()
					.withCore(coreName)
					.withConfigDirectory(coreInstancePath));
		} catch (BadRequestException bre) {
			this.logger.warn("Core {} does not exist on ASIE node: {}; forgetting it", coreName, nodeHostname);
			cores.remove(coreName);
			changed = true;
		} catch (InternalServerErrorException isee) {
			ExceptionResponse response = isee.getResponse().readEntity(ExceptionResponse.class);
			if (response.getError() == null || response.getError().getMessage() == null || !response.getError().getMessage().endsWith(" already exists."))
				throw isee;
			
			this.logger.warn("Core {} was already loaded on ASIE node: {}; reloading ...", coreName, nodeHostname);
			api.reload(new ReloadRequest()
					.withCore(coreName));
		}
		
		if (changed)
			this.attrService.setAttribute((Serializable) cores, keys);

    	res.setStatus(HttpStatus.OK.value());
    }
	
	private Map<String, String> fetchUnloadedCores(Serializable[] keys) {
		@SuppressWarnings("unchecked")
		Map<String, String> cores = (Map<String, String>) this.attrService.getAttribute(keys);
		if (cores == null)
			cores = new HashMap<String, String>();
		return cores;
	}
	
	private Map<String, String> fetchOtherCores(WebScriptRequest req) {
		String coreName = this.getOptionalQueryParameter(req, "coreName");
		if (coreName == null)
			coreName = this.getOptionalQueryParameter(req, "core");
		String shardRange = this.getOptionalQueryParameter(req, "shardRange");
		Short shardCount = this.getOptionalQueryParameter(req, "shardCount", Short.class);
		if (coreName == null || shardRange == null || shardCount == null)
			return Collections.emptyMap();

		String template = this.getOptionalQueryParameter(req, "template");
		if (template == null)
			template = "rerank";
		Short nodeId = this.getOptionalQueryParameter(req, "nodeId", Short.class);
		if (nodeId == null)
			nodeId = 1;
		Short nodeCount = this.getOptionalQueryParameter(req, "nodeCount", Short.class);
		if (nodeCount == null)
			nodeCount = 2;

		String baseConfigDirectory = template + "--" + coreName + "--shards--" + shardCount + "-x-1--node--" + nodeId + "-of-" + nodeCount;
		
		Matcher matcher = this.shardRangePattern.matcher(shardRange);
		if (!matcher.find())
			throw new WebScriptException(HttpStatus.BAD_REQUEST.value(), "The 'shardRange' query parameter value is not formatted as expected");

		Map<String, String> cores = new HashMap<>();
		
		short startShardId = Short.parseShort(matcher.group(1));
		short endShardId = Short.parseShort(matcher.group(2));
		for (short shardId = startShardId; shardId <= endShardId; shardId++) {
			String shardConfigDirectory = baseConfigDirectory + "/" + coreName + "-" + shardId;
			cores.put(coreName, shardConfigDirectory);
		}
		
		return cores;
	}
    
}
