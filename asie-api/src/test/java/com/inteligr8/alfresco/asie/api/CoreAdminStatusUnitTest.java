package com.inteligr8.alfresco.asie.api;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import com.inteligr8.alfresco.asie.AsieClient;
import com.inteligr8.alfresco.asie.AssertionUtil;
import com.inteligr8.alfresco.asie.model.core.Report;
import com.inteligr8.alfresco.asie.model.core.ReportRequest;
import com.inteligr8.alfresco.asie.model.core.ReportResponse;
import com.inteligr8.alfresco.asie.model.core.Summary;
import com.inteligr8.alfresco.asie.model.core.SummaryRequest;
import com.inteligr8.alfresco.asie.model.core.SummaryResponse;
import com.inteligr8.solr.model.CoreMetadata;
import com.inteligr8.solr.model.Cores;
import com.inteligr8.solr.model.ResponseHeader;
import com.inteligr8.solr.model.core.StatusRequest;
import com.inteligr8.solr.model.core.StatusResponse;

import jakarta.ws.rs.ProcessingException;

public class CoreAdminStatusUnitTest extends AbstractApiUnitTest {
	
	@Test
	public void noHost() {
		AsieClient client = new AsieClient("doesnotexist");
		CoreAdminApi api = client.getCoreAdminApi();
		
		Assertions.assertThrows(ProcessingException.class, () -> {
			api.getStatus(
					new StatusRequest()
							.withCore(defaultCore));
		});
	}
	
	@Test
	public void summary() {
		CoreAdminApi api = client.getCoreAdminApi();
		
		SummaryResponse response = api.getSummary(
				new SummaryRequest()
						.withCore(defaultCore));
		Assertions.assertNotNull(response);
		
		ResponseHeader responseHeader = AssertionUtil.assertNotNull(response.getResponseHeader());
		Assertions.assertEquals(0, responseHeader.getStatus());

		Cores<Summary> cores = AssertionUtil.assertNotNull(response.getCores());
		Summary summary = AssertionUtil.assertNotNull(cores.getByCore(defaultCore));
		
		AssertionUtil.assertType(summary.getByField("Active"), Boolean.class);
		AssertionUtil.assertType(summary.getByField("Number of Searchers"), Integer.class);
		AssertionUtil.assertType(summary.getByField("Last Index TX Commit Time"), Long.class);
		AssertionUtil.assertType(summary.getByField("Last Index TX Commit Date"), String.class);
	}
	
	@Test
	public void status() {
		CoreAdminApi api = client.getCoreAdminApi();
		
		StatusResponse response = api.getStatus(
				new StatusRequest()
						.withCore(defaultCore));
		Assertions.assertNotNull(response);
		
		ResponseHeader responseHeader = AssertionUtil.assertNotNull(response.getResponseHeader());
		Assertions.assertEquals(0, responseHeader.getStatus());

		Cores<CoreMetadata> cores = AssertionUtil.assertNotNull(response.getCores());
		CoreMetadata core = AssertionUtil.assertNotNull(cores.getByCore(defaultCore));
		
		Assertions.assertEquals(core, core.getName());
		Assertions.assertNotNull(core.getStartDateTime());
	}
	
	@Test
	public void report() {
		CoreAdminApi api = client.getCoreAdminApi();
		
		ReportResponse response = api.getReport(
				new ReportRequest()
						.withCore(defaultCore));
		Assertions.assertNotNull(response);
		
		ResponseHeader responseHeader = AssertionUtil.assertNotNull(response.getResponseHeader());
		Assertions.assertEquals(0, responseHeader.getStatus());

		Cores<Report> cores = AssertionUtil.assertNotNull(response.getCores());
		Report report = AssertionUtil.assertNotNull(cores.getByCore(defaultCore));
		
		AssertionUtil.assertType(report.getByField("Index error count"), Integer.class);
		AssertionUtil.assertType(report.getByField("Last indexed transaction commit time"), Long.class);
		AssertionUtil.assertType(report.getByField("Last indexed transaction commit date"), String.class);
	}

}
