package com.inteligr8.alfresco.asie.api;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import com.inteligr8.alfresco.asie.AssertionUtil;
import com.inteligr8.alfresco.asie.model.ActionCoreResponse;
import com.inteligr8.alfresco.asie.model.core.ReindexRequest;
import com.inteligr8.solr.model.Action;
import com.inteligr8.solr.model.Action.Status;
import com.inteligr8.solr.model.Cores;
import com.inteligr8.solr.model.ResponseHeader;

public class CoreAdminReindexUnitTest extends AbstractApiUnitTest {
	
	@Test
	public void reindex() {
		CoreAdminApi api = client.getCoreAdminApi();
		
		ActionCoreResponse<Action> response = api.reindex(
				new ReindexRequest()
						.withCore(defaultCore));
		Assertions.assertNotNull(response);
		
		ResponseHeader responseHeader = AssertionUtil.assertNotNull(response.getResponseHeader());
		Assertions.assertEquals(0, responseHeader.getStatus());

		Cores<Action> cores = AssertionUtil.assertNotNull(response.getCores());
		Action action = AssertionUtil.assertNotNull(cores.getByCore(defaultCore));
		
		Assertions.assertEquals(Status.Scheduled, action.getStatus());
	}

}
