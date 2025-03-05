package com.inteligr8.alfresco.asie.service;

import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import org.springframework.stereotype.Component;

import com.inteligr8.alfresco.asie.api.CoreAdminApi;
import com.inteligr8.alfresco.asie.model.ActionCoreResponse;
import com.inteligr8.alfresco.asie.model.core.FixAction;
import com.inteligr8.alfresco.asie.model.core.FixRequest;
import com.inteligr8.alfresco.asie.spi.ActionCallback;

@Component
public class FixService extends AbstractActionService {
	
	@Override
	protected String getActionName() {
		return "fix";
	}
	
	@Override
	protected String getThreadNamePrefix() {
		return "solr-fix";
	}
	
	@Override
	protected ActionCoreResponse<FixAction> execute(CoreAdminApi api, String core) {
		FixRequest apiRequest = new FixRequest().withCore(core);
		return api.fix(apiRequest);
	}
	
	public Future<Void> fix(ActionCallback callback) throws InterruptedException {
		return super.action(callback);
	}
	
	public void fix(ActionCallback callback, long fullQueueTimeout, TimeUnit fullQueueUnit,
			long execTimeout, TimeUnit execUnit) throws TimeoutException, InterruptedException {
		super.action(callback, fullQueueTimeout, fullQueueUnit, execTimeout, execUnit);
	}

}
