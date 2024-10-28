package com.inteligr8.alfresco.asie.api;

import com.inteligr8.alfresco.asie.model.ActionResponse;
import com.inteligr8.alfresco.asie.model.EmptyResponse;
import com.inteligr8.alfresco.asie.model.core.CheckRequest;
import com.inteligr8.alfresco.asie.model.core.DisableIndexingRequest;
import com.inteligr8.alfresco.asie.model.core.EnableIndexingRequest;
import com.inteligr8.alfresco.asie.model.core.FixRequest;
import com.inteligr8.alfresco.asie.model.core.FixResponseAction;
import com.inteligr8.alfresco.asie.model.core.IndexingStatusAction;
import com.inteligr8.alfresco.asie.model.core.NewCoreRequest;
import com.inteligr8.alfresco.asie.model.core.NewDefaultIndexRequest;
import com.inteligr8.alfresco.asie.model.core.PurgeRequest;
import com.inteligr8.alfresco.asie.model.core.ReindexRequest;
import com.inteligr8.alfresco.asie.model.core.ReportRequest;
import com.inteligr8.alfresco.asie.model.core.ReportResponse;
import com.inteligr8.alfresco.asie.model.core.RetryRequest;
import com.inteligr8.alfresco.asie.model.core.RetryResponseAction;
import com.inteligr8.alfresco.asie.model.core.SummaryRequest;
import com.inteligr8.alfresco.asie.model.core.SummaryResponse;
import com.inteligr8.alfresco.asie.model.core.UpdateCoreRequest;
import com.inteligr8.alfresco.asie.model.core.UpdateLog4jRequest;
import com.inteligr8.alfresco.asie.model.core.UpdateSharedRequest;
import com.inteligr8.solr.model.ResponseAction;

import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("admin/cores")
public interface CoreAdminApi extends com.inteligr8.solr.api.CoreAdminApi {

	@GET
	@Produces(MediaType.APPLICATION_JSON)
	EmptyResponse newCore(@BeanParam NewCoreRequest request);

	@GET
	@Produces(MediaType.APPLICATION_JSON)
	EmptyResponse newDefaultIndex(@BeanParam NewDefaultIndexRequest request);

	@GET
	@Produces(MediaType.APPLICATION_JSON)
	ActionResponse<ResponseAction> updateCore(@BeanParam UpdateCoreRequest request);

	@GET
	@Produces(MediaType.APPLICATION_JSON)
	ActionResponse<ResponseAction> check(@BeanParam CheckRequest request);

	@GET
	@Produces(MediaType.APPLICATION_JSON)
	ActionResponse<ResponseAction> updateShared(@BeanParam UpdateSharedRequest request);

	@GET
	@Produces(MediaType.APPLICATION_JSON)
	ActionResponse<ResponseAction> updateLog4j(@BeanParam UpdateLog4jRequest request);

	@GET
	@Produces(MediaType.APPLICATION_JSON)
	ActionResponse<ResponseAction> purge(@BeanParam PurgeRequest request);

	@GET
	@Produces(MediaType.APPLICATION_JSON)
	ActionResponse<ResponseAction> reindex(@BeanParam ReindexRequest request);

	@GET
	@Produces(MediaType.APPLICATION_JSON)
	ActionResponse<RetryResponseAction> retry(@BeanParam RetryRequest request);

	@GET
	@Produces(MediaType.APPLICATION_JSON)
	ActionResponse<FixResponseAction> fix(@BeanParam FixRequest request);

	@GET
	@Produces(MediaType.APPLICATION_JSON)
	ActionResponse<IndexingStatusAction> enableIndexing(@BeanParam EnableIndexingRequest request);

	@GET
	@Produces(MediaType.APPLICATION_JSON)
	ActionResponse<IndexingStatusAction> disableIndexing(@BeanParam DisableIndexingRequest request);

	@GET
	@Produces(MediaType.APPLICATION_JSON)
	ReportResponse getReport(@BeanParam ReportRequest request);

	@GET
	@Produces(MediaType.APPLICATION_JSON)
	SummaryResponse getSummary(@BeanParam SummaryRequest request);

}
