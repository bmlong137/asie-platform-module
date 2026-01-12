package com.inteligr8.alfresco.asie.api;

import com.inteligr8.alfresco.asie.model.ActionCoreResponse;
import com.inteligr8.alfresco.asie.model.EmptyResponse;
import com.inteligr8.alfresco.asie.model.core.CheckRequest;
import com.inteligr8.alfresco.asie.model.core.DisableIndexingRequest;
import com.inteligr8.alfresco.asie.model.core.EnableIndexingRequest;
import com.inteligr8.alfresco.asie.model.core.FixAction;
import com.inteligr8.alfresco.asie.model.core.FixRequest;
import com.inteligr8.alfresco.asie.model.core.IndexRequest;
import com.inteligr8.alfresco.asie.model.core.IndexingStatusAction;
import com.inteligr8.alfresco.asie.model.core.NewCoreRequest;
import com.inteligr8.alfresco.asie.model.core.NewDefaultIndexRequest;
import com.inteligr8.alfresco.asie.model.core.PurgeRequest;
import com.inteligr8.alfresco.asie.model.core.ReindexRequest;
import com.inteligr8.alfresco.asie.model.core.ReportRequest;
import com.inteligr8.alfresco.asie.model.core.ReportResponse;
import com.inteligr8.alfresco.asie.model.core.RetryAction;
import com.inteligr8.alfresco.asie.model.core.RetryRequest;
import com.inteligr8.alfresco.asie.model.core.SummaryRequest;
import com.inteligr8.alfresco.asie.model.core.SummaryResponse;
import com.inteligr8.alfresco.asie.model.core.UpdateCoreRequest;
import com.inteligr8.alfresco.asie.model.core.UpdateLog4jRequest;
import com.inteligr8.alfresco.asie.model.core.UpdateSharedRequest;
import com.inteligr8.solr.model.Action;
import com.inteligr8.solr.model.ActionResponse;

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
	ActionResponse<Action> updateCore(@BeanParam UpdateCoreRequest request);

	@GET
	@Produces(MediaType.APPLICATION_JSON)
	ActionResponse<Action> check(@BeanParam CheckRequest request);

	@GET
	@Produces(MediaType.APPLICATION_JSON)
	ActionResponse<Action> updateShared(@BeanParam UpdateSharedRequest request);

	@GET
	@Produces(MediaType.APPLICATION_JSON)
	ActionResponse<Action> updateLog4j(@BeanParam UpdateLog4jRequest request);

	@GET
	@Produces(MediaType.APPLICATION_JSON)
	ActionCoreResponse<Action> purge(@BeanParam PurgeRequest request);

	@GET
	@Produces(MediaType.APPLICATION_JSON)
	ActionCoreResponse<Action> index(@BeanParam IndexRequest request);

	@GET
	@Produces(MediaType.APPLICATION_JSON)
	ActionCoreResponse<Action> reindex(@BeanParam ReindexRequest request);

	@GET
	@Produces(MediaType.APPLICATION_JSON)
	ActionCoreResponse<RetryAction> retry(@BeanParam RetryRequest request);

	@GET
	@Produces(MediaType.APPLICATION_JSON)
	ActionCoreResponse<FixAction> fix(@BeanParam FixRequest request);

	@GET
	@Produces(MediaType.APPLICATION_JSON)
	ActionCoreResponse<IndexingStatusAction> enableIndexing(@BeanParam EnableIndexingRequest request);

	@GET
	@Produces(MediaType.APPLICATION_JSON)
	ActionCoreResponse<IndexingStatusAction> disableIndexing(@BeanParam DisableIndexingRequest request);

	@GET
	@Produces(MediaType.APPLICATION_JSON)
	ReportResponse getReport(@BeanParam ReportRequest request);

	@GET
	@Produces(MediaType.APPLICATION_JSON)
	SummaryResponse getSummary(@BeanParam SummaryRequest request);

}
