package com.inteligr8.alfresco.asie.service;

import java.net.URL;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.regex.Matcher;

import org.alfresco.model.ContentModel;
import org.alfresco.repo.index.shard.Floc;
import org.alfresco.repo.index.shard.Shard;
import org.alfresco.repo.index.shard.ShardInstance;
import org.alfresco.repo.index.shard.ShardRegistry;
import org.alfresco.repo.index.shard.ShardState;
import org.alfresco.service.cmr.repository.NodeRef;
import org.alfresco.service.cmr.repository.NodeService;
import org.alfresco.service.cmr.repository.StoreRef;
import org.alfresco.service.cmr.search.SearchParameters;
import org.alfresco.service.cmr.search.SearchService;
import org.alfresco.service.namespace.NamespaceService;
import org.alfresco.service.namespace.QName;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;

import com.inteligr8.alfresco.asie.Constants;
import com.inteligr8.alfresco.asie.api.CoreAdminApi;
import com.inteligr8.alfresco.asie.model.ActionCoreResponse;
import com.inteligr8.alfresco.asie.model.ShardSet;
import com.inteligr8.alfresco.asie.model.SolrHost;
import com.inteligr8.alfresco.asie.spi.ActionCallback;
import com.inteligr8.alfresco.asie.util.CompositeFuture;
import com.inteligr8.alfresco.asie.util.ThrottledThreadPoolExecutor;
import com.inteligr8.solr.model.Action;
import com.inteligr8.solr.model.ActionResponse;
import com.inteligr8.solr.model.BaseResponse;

public abstract class AbstractNodeActionService {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());
	
	@Autowired
	private NamespaceService namespaceService;
	
	@Autowired
	private NodeService nodeService;
	
	@Autowired
	private ApiService apiService;
	
	@Autowired
	private ExecutorManager executorManager;
	
	@Autowired
	private SolrShardHashService shardHashService;
	
	@Autowired(required = false)
	@Qualifier(Constants.QUALIFIER_ASIE)
	private ShardRegistry shardRegistry;
	
	@Value("${inteligr8.asie.default.concurrentQueueSize:64}")
	private int concurrentQueueSize;
	
	@Value("${inteligr8.asie.default.concurrency:16}")
	private int concurrency;
	
	protected int getConcurrency() {
		return this.concurrency;
	}
	
	protected int getConcurrentQueueSize() {
		return this.concurrentQueueSize;
	}

	protected abstract String getThreadNamePrefix();
	
	protected abstract String getActionName();
	
	/**
	 * This method executes an action on the specified node in Solr using its
	 * ACS unique database identifier.  The callback handles all the return
	 * values. This is the synchronous alternative to the other `action`
	 * method.
	 * 
	 * There are two sets of parameters regarding timeouts.  The queue timeouts
	 * are for how long the requesting thread should wait for a full queue to
	 * open up space for new executions.  The execution timeouts are for how
	 * long the execution should be allowed to take once dequeued.  There is no
	 * timeout for how long the execution is queued.
	 * 
	 * @param nodeDbId A node database ID.
	 * @param callback A callback to process multiple returned values from the action.
	 * @param fullQueueTimeout A timeout for how long the calling thread should wait for space on the queue.
	 * @param fullQueueUnit The time units for the `queueTimeout`.
	 * @param execTimeout A timeout for the elapsed time the execution should take when dequeued.
	 * @param execUnit The time units for the `execTimeout`.
	 * @throws TimeoutException Either the queue or execution timeout lapsed. 
	 * @throws InterruptedException The execution was interrupted (server shutdown).
	 */
	protected void action(long nodeDbId, ActionCallback callback, long fullQueueTimeout, TimeUnit fullQueueUnit, long execTimeout, TimeUnit execUnit) throws TimeoutException, InterruptedException {
		long fullQueueExpireTimeMillis = System.currentTimeMillis() + fullQueueUnit.toMillis(fullQueueTimeout);
		Future<Void> future = this._action(nodeDbId, callback, fullQueueExpireTimeMillis);
		try {
			future.get(execTimeout, execUnit);
		} catch (ExecutionException ee) {
			this.logger.error("Reindex thread failed: " + ee.getMessage(), ee);
		}
	}
	
	/**
	 * This method executes an action on the specified node in Solr using its
	 * ACS unique database identifier.  The callback handles all the return
	 * values.  This is the asynchronous alternative to the other `action`
	 * method.
	 * 
	 * This method may block indefinitely when the queue is full.  Once all
	 * executions are queued, this will return a single future representing all
	 * the executions.
	 * 
	 * @param nodeDbId A node database ID.
	 * @param callback A callback to process multiple returned values from the execution.
	 * @return A reference to the future or active executing task.
	 * @throws InterruptedException The execution was interrupted (server shutdown).
	 */
	protected Future<Void> action(long nodeDbId, ActionCallback callback) throws InterruptedException {
		try {
			return this._action(nodeDbId, callback, null);
		} catch (TimeoutException te) {
			throw new RuntimeException("This should never happen: " + te.getMessage(), te);
		}
	}
	
	private Future<Void> _action(long nodeDbId, ActionCallback callback, Long fullQueueExpireTimeMillis) throws TimeoutException, InterruptedException {
		List<com.inteligr8.alfresco.asie.model.ShardInstance> eligibleInstances = this.findPossibleShardInstances(nodeDbId);
		this.logger.debug("Will attempt to {} ACS node against {} shard instances: {}", this.getActionName(), eligibleInstances.size(), nodeDbId);
		
		CompositeFuture<Void> future = new CompositeFuture<>();
		
		ThrottledThreadPoolExecutor executor = this.executorManager.createThrottled(
				this.getThreadNamePrefix(),
				this.getConcurrency(), this.getConcurrency(), this.getConcurrentQueueSize(),
				1L, TimeUnit.MINUTES);
		
		for (final com.inteligr8.alfresco.asie.model.ShardInstance instance : eligibleInstances) {
			this.logger.trace("Will attempt to {} ACS node against shard instance: {}: {}", this.getActionName(), nodeDbId, instance);
			
			Callable<Void> callable = new Callable<>() {
				@Override
				public Void call() {
					String core = instance.extractShard().getCoreName();
					SolrHost host = instance.extractNode();
					URL url = host.toUrl(apiService.isSecure() ? "https" : "http");
					CoreAdminApi api = apiService.createApi(url.toString(), CoreAdminApi.class);
					
					try {
						logger.debug("Performing {} of ACS node against shard instance: {}: {}", getActionName(), nodeDbId, instance);
						BaseResponse apiResponse = execute(api, core, nodeDbId);
						logger.trace("Performed {} of ACS node against shard instance: {}: {}", getActionName(), nodeDbId, instance);
						
						Action action = null;
						if (apiResponse instanceof ActionCoreResponse<?>) {
							action = ((ActionCoreResponse<Action>) apiResponse).getCores().getByCore(core);
						} else if (apiResponse instanceof ActionResponse<?>) {
							action = ((ActionResponse<Action>) apiResponse).getAction();
						}
						
						if (action == null) {
							callback.unknownResult(instance);
						} else {
							switch (action.getStatus()) {
								case Scheduled:
									callback.scheduled(instance);
									break;
								case Success:
									callback.success(instance);
									break;
						    	default:
						    		if (apiResponse instanceof com.inteligr8.alfresco.asie.model.BaseResponse) {
						    			com.inteligr8.alfresco.asie.model.BaseResponse asieResponse = (com.inteligr8.alfresco.asie.model.BaseResponse) apiResponse;
										logger.debug("Performance of {} of ACS node against shard instance failed: {}: {}: {}", getActionName(), nodeDbId, instance, asieResponse.getException());
										callback.error(instance, asieResponse.getException());
						    		} else {
										logger.debug("Performance of {} of ACS node against shard instance failed: {}: {}: {}", getActionName(), nodeDbId, instance, apiResponse.getResponseHeader().getStatus());
										callback.error(instance, String.valueOf(apiResponse.getResponseHeader().getStatus()));
						    		}
							}
						}
					} catch (Exception e) {
						logger.error("An exception occurred", e);
						callback.error(instance, e.getMessage());
					}
					
					return null;
				}
			};
			
			if (fullQueueExpireTimeMillis == null) {
				future.combine(executor.submit(callable, -1L, null));
			} else {
				future.combine(executor.submit(callable, fullQueueExpireTimeMillis - System.currentTimeMillis(), TimeUnit.MILLISECONDS));
			}
		}
		
		return future;
	}
	
	protected abstract BaseResponse execute(CoreAdminApi api, String core, long nodeDbId);
	
	private List<com.inteligr8.alfresco.asie.model.ShardInstance> findPossibleShardInstances(long nodeDbId) {
		if (this.shardRegistry == null)
			throw new UnsupportedOperationException("ACS instances without a sharding configuration are not yet implemented");
		
		SearchParameters searchParams = new SearchParameters();
		searchParams.setLanguage(SearchService.LANGUAGE_FTS_ALFRESCO);
		searchParams.setQuery("@" + this.formatForFts(ContentModel.PROP_NODE_DBID) + ":" + nodeDbId);

		List<com.inteligr8.alfresco.asie.model.ShardInstance> instances = new LinkedList<>();
		
		// we need a ShardRegistry method like getIndexSlice, but
		// (1) works with shard methods other than explicit
		// (2) returns all possible instances/nodes, not just one node per instance
		
		for (Entry<Floc, Map<Shard, Set<ShardState>>> floc : this.shardRegistry.getFlocs().entrySet()) {
			if (!floc.getKey().getStoreRefs().contains(StoreRef.STORE_REF_WORKSPACE_SPACESSTORE))
				continue;

			Integer shardHash = null;
			ShardSet shardset = null;
			for (Entry<Shard, Set<ShardState>> shard : floc.getValue().entrySet()) {
				for (ShardState shardState : shard.getValue()) {
					// every shard and instance (state) in the FLOC is the same
					// but we need one ShardState to determine the full configuration
					// so we are computing the shardHash once and caching it
					if (shardset == null) {
						shardset = ShardSet.from(floc.getKey(), shardState);
						switch (shardset.getMethod()) {
							case PROPERTY:
								this.logger.trace("Using property-based sharding method; discovering target shard ...");
								NodeRef nodeRef = this.nodeService.getNodeRef(nodeDbId);
								Object propValue = this.nodeService.getProperty(nodeRef, QName.createQName(shardset.getPrefixedProperty(), this.namespaceService));
								if (propValue != null) {
									this.logger.trace("Discovered node property for sharding: {} <=> {} => {}", nodeDbId, nodeRef, propValue);
									Matcher matcher = shardset.getRegex().matcher(propValue.toString());
									String hashable = matcher.group(1);
									this.logger.trace("Extracted shardable value from node: {} <=> {} => {}", nodeDbId, propValue, hashable);
									shardHash = this.shardHashService.hash(hashable, shardset.getShards().intValue());
									this.logger.debug("Hash shardable value to shard instance ID: {} <=> {} => {}", nodeDbId, hashable, shardHash);
								}
								break;
							default:
								this.logger.trace("Despite sharding, considering all shards and nodes without optimization: {}: {}", nodeDbId, instances);
						}
					}
					
					if (shardHash != null) {
						if (shard.getKey().getInstance() == shardHash)
							instances.add(this.toModel(shardState.getShardInstance(), shardState));
					} else {
						instances.add(this.toModel(shardState.getShardInstance(), shardState));
					}
				}
			}
		}


		return instances;
	}
	
	private com.inteligr8.alfresco.asie.model.ShardInstance toModel(ShardInstance instance, ShardState anyShardState) {
		Floc floc = instance.getShard().getFloc();
		
		ShardSet shardSet = ShardSet.from(floc, anyShardState);
		SolrHost host = SolrHost.from(instance);
		com.inteligr8.alfresco.asie.model.Shard shard = com.inteligr8.alfresco.asie.model.Shard.from(shardSet, instance.getShard().getInstance());
		return com.inteligr8.alfresco.asie.model.ShardInstance.from(shard, host);
	}
	
	private String formatForFts(QName qname) {
		return qname.toPrefixString(this.namespaceService).replace("-", "\\-").replace(":", "\\:");
	}

}
