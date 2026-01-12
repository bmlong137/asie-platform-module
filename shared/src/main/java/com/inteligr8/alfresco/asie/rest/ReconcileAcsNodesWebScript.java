package com.inteligr8.alfresco.asie.rest;

import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.extensions.webscripts.WebScriptException;
import org.springframework.extensions.webscripts.WebScriptRequest;
import org.springframework.extensions.webscripts.WebScriptResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import com.inteligr8.alfresco.asie.model.ShardInstance;
import com.inteligr8.alfresco.asie.service.AcsReconcileService;
import com.inteligr8.alfresco.asie.spi.ReconcileCallback;

@Component(value = "webscript.com.inteligr8.alfresco.asie.reconcileAcsNodes.post")
public class ReconcileAcsNodesWebScript extends AbstractAsieWebScript {
	
	@Autowired
	private AcsReconcileService reconcileService;
	
	@Override
	public void executeAuthorized(WebScriptRequest request, WebScriptResponse response) throws IOException {
		final int fromDbId = this.getRequestTemplateIntegerVariable(request, "fromDbId");
		final int toDbId = this.getRequestTemplateIntegerVariable(request, "toDbId");
		final boolean index = Boolean.TRUE.equals(this.getOptionalQueryParameter(request, "index", Boolean.class));
		final boolean reindex = Boolean.TRUE.equals(this.getOptionalQueryParameter(request, "reindex", Boolean.class));
		final boolean includeReconciled = Boolean.TRUE.equals(this.getOptionalQueryParameter(request, "includeReconciled", Boolean.class));
		
		final Map<String, Object> responseMap = new HashMap<>();
		
		ReconcileCallback callback = new ReconcileCallback() {
			
			@Override
			public void reconciled(long nodeDbId) {
				if (includeReconciled) {
					@SuppressWarnings("unchecked")
					List<Long> unreconciledNodeDbIds = (List<Long>) responseMap.get("reconciled");
					if (unreconciledNodeDbIds == null)
						responseMap.put("reconciled", unreconciledNodeDbIds = new LinkedList<>());
					unreconciledNodeDbIds.add(nodeDbId);
				}
			}
			
			@Override
			public void unreconciled(long nodeDbId) {
				@SuppressWarnings("unchecked")
				List<Long> unreconciledNodeDbIds = (List<Long>) responseMap.get("unreconciled");
				if (unreconciledNodeDbIds == null)
					responseMap.put("unreconciled", unreconciledNodeDbIds = new LinkedList<>());
				unreconciledNodeDbIds.add(nodeDbId);
			}
			
			@Override
			public void processed(long nodeDbId, Set<ShardInstance> instsReconciled, Set<ShardInstance> instsReconciling,
					Map<ShardInstance, String> instsErrorMessages) {
				if (!instsReconciled.isEmpty()) {
					@SuppressWarnings("unchecked")
					Map<Long, List<String>> nodeHosts = (Map<Long, List<String>>) responseMap.get("success");
					if (nodeHosts == null)
						responseMap.put("success", nodeHosts = new HashMap<>());
					
					List<String> instances = new LinkedList<>();
					for (ShardInstance instance : instsReconciled)
						instances.add(instance.getSpec());
					nodeHosts.put(nodeDbId, instances);
				}
				
				if (!instsReconciling.isEmpty()) {
					@SuppressWarnings("unchecked")
					Map<Long, List<String>> nodeHosts = (Map<Long, List<String>>) responseMap.get("scheduled");
					if (nodeHosts == null)
						responseMap.put("scheduled", nodeHosts = new HashMap<>());
					
					List<String> instances = new LinkedList<>();
					for (ShardInstance instance : instsReconciled)
						instances.add(instance.getSpec());
					nodeHosts.put(nodeDbId, instances);
				}
				
				if (!instsErrorMessages.isEmpty()) {
					@SuppressWarnings("unchecked")
					Map<Long, Map<String, Map<String, String>>> nodeHosts = (Map<Long, Map<String, Map<String, String>>>) responseMap.get("error");
					if (nodeHosts == null)
						responseMap.put("error", nodeHosts = new HashMap<>());
					
					Map<String, Map<String, String>> nodeHost = new HashMap<>();
					for (Entry<ShardInstance, String> message : instsErrorMessages.entrySet())
						nodeHost.put(message.getKey().getSpec(), Collections.singletonMap("message", message.getValue()));
					nodeHosts.put(nodeDbId, nodeHost);
				}
			}
		};
		
		try {
			this.reconcileService.reconcile(fromDbId, toDbId, null, index, reindex, callback, 1L, TimeUnit.HOURS, 2L, TimeUnit.MINUTES);

			if (responseMap.containsKey("error")) {
				response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
			} else if (responseMap.containsKey("scheduled")) {
				response.setStatus(HttpStatus.ACCEPTED.value());
			} else {
				response.setStatus(HttpStatus.OK.value());
			}

			response.setContentType("application/json");
			this.getObjectMapper().writeValue(response.getWriter(), responseMap);
		} catch (InterruptedException ie) {
			throw new WebScriptException(HttpStatus.SERVICE_UNAVAILABLE.value(), "The reindex was interrupted", ie);
		} catch (TimeoutException te) {
			throw new WebScriptException(HttpStatus.INTERNAL_SERVER_ERROR.value(), "The reindex may continue, but timed-out waiting", te);
		}
    }
	
	private int getRequestTemplateIntegerVariable(WebScriptRequest request, String templateVariableName) {
		String str = request.getServiceMatch().getTemplateVars().get(templateVariableName);
		return Integer.valueOf(str);
	}
    
}
