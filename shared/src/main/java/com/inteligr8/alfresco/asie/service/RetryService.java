package com.inteligr8.alfresco.asie.service;

import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import org.springframework.stereotype.Component;

import com.inteligr8.alfresco.asie.api.CoreAdminApi;
import com.inteligr8.alfresco.asie.model.ActionCoreResponse;
import com.inteligr8.alfresco.asie.model.core.RetryAction;
import com.inteligr8.alfresco.asie.model.core.RetryRequest;
import com.inteligr8.alfresco.asie.spi.ActionCallback;

@Component
public class RetryService extends AbstractActionService {
	
	@Override
	protected String getActionName() {
		return "retry";
	}
	
	@Override
	protected String getThreadNamePrefix() {
		return "solr-retry";
	}
	
	@Override
	protected ActionCoreResponse<RetryAction> execute(CoreAdminApi api, String core) {
		RetryRequest apiRequest = new RetryRequest().withCore(core);
		return api.retry(apiRequest);
	}
	
	public Future<Void> retry(ActionCallback callback) throws InterruptedException {
		return super.action(callback);
	}
	
	public void retry(ActionCallback callback, long fullQueueTimeout, TimeUnit fullQueueUnit,
			long execTimeout, TimeUnit execUnit) throws TimeoutException, InterruptedException {
		super.action(callback, fullQueueTimeout, fullQueueUnit, execTimeout, execUnit);
	}

}
