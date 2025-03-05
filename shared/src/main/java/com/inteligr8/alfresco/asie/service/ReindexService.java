package com.inteligr8.alfresco.asie.service;

import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import org.springframework.stereotype.Component;

import com.inteligr8.alfresco.asie.api.CoreAdminApi;
import com.inteligr8.alfresco.asie.model.ActionCoreResponse;
import com.inteligr8.alfresco.asie.model.core.ReindexRequest;
import com.inteligr8.alfresco.asie.spi.ActionCallback;
import com.inteligr8.solr.model.Action;

@Component
public class ReindexService extends AbstractNodeActionService {
	
	@Override
	protected String getActionName() {
		return "re-index";
	}
	
	@Override
	protected String getThreadNamePrefix() {
		return "solr-reindex";
	}
	
	@Override
	protected ActionCoreResponse<Action> execute(CoreAdminApi api, String core, long nodeDbId) {
		ReindexRequest apiRequest = new ReindexRequest().withCore(core).withNodeId(nodeDbId);
		return api.reindex(apiRequest);
	}
	
	public Future<Void> reindex(long nodeDbId, ActionCallback callback) throws InterruptedException {
		return super.action(nodeDbId, callback);
	}
	
	public void reindex(long nodeDbId, ActionCallback callback, long fullQueueTimeout, TimeUnit fullQueueUnit,
			long execTimeout, TimeUnit execUnit) throws TimeoutException, InterruptedException {
		super.action(nodeDbId, callback, fullQueueTimeout, fullQueueUnit, execTimeout, execUnit);
	}

}
