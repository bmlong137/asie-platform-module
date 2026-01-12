package com.inteligr8.alfresco.asie.service;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import org.alfresco.model.ContentModel;
import org.alfresco.model.RenditionModel;
import org.alfresco.service.cmr.repository.NodeRef;
import org.alfresco.service.cmr.repository.NodeRef.Status;
import org.alfresco.service.cmr.repository.NodeService;
import org.alfresco.service.cmr.repository.StoreRef;
import org.alfresco.service.cmr.search.QueryConsistency;
import org.alfresco.service.cmr.search.ResultSet;
import org.alfresco.service.cmr.search.SearchParameters;
import org.alfresco.service.cmr.search.SearchService;
import org.alfresco.service.namespace.NamespaceService;
import org.alfresco.service.namespace.QName;
import org.apache.commons.collections4.SetUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.inteligr8.alfresco.asie.model.ShardInstance;
import com.inteligr8.alfresco.asie.spi.IndexCallback;
import com.inteligr8.alfresco.asie.spi.ReconcileCallback;
import com.inteligr8.alfresco.asie.spi.ReindexCallback;
import com.inteligr8.alfresco.asie.util.CompositeFuture;
import com.inteligr8.alfresco.asie.util.ThrottledThreadPoolExecutor;

@Component
public class AcsReconcileService implements InitializingBean, DisposableBean {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());
	private final Logger reconcileLogger = LoggerFactory.getLogger("inteligr8.asie.reconcile");
	private final Set<QName> ignoreNodesWithAspects = SetUtils.unmodifiableSet(
			RenditionModel.ASPECT_RENDITION,
			RenditionModel.ASPECT_RENDITION2);
	
	@Autowired
	private NodeService nodeService;
	
	@Autowired
	private NamespaceService namespaceService;
	
	@Autowired
	private SearchService searchService;
	
	@Autowired
	private IndexService indexService;
	
	@Autowired
	private ReindexService reindexService;
	
	@Value("${inteligr8.asie.reconciliation.nodesChunkSize:250}")
	private int nodesChunkSize;
	
	@Value("${inteligr8.asie.reconciliation.nodeTimeoutSeconds:10}")
	private int nodeTimeoutSeconds;
	
	@Value("${inteligr8.asie.reconciliation.concurrentQueueSize:64}")
	private int concurrentQueueSize;
	
	@Value("${inteligr8.asie.reconciliation.concurrency:2}")
	private int concurrency;
	
	private ThrottledThreadPoolExecutor executor;
	
	@Override
	public void afterPropertiesSet() {
		this.executor = new ThrottledThreadPoolExecutor(this.concurrency, this.concurrency, this.concurrentQueueSize, 1L, TimeUnit.MINUTES, "solr-reconcile");
		this.executor.prestartAllCoreThreads();
	}
	
	@Override
	public void destroy() {
		this.executor.shutdown();
	}
	
	/**
	 * This method reconciles the specified node range between ACS and Solr.
	 * The node range is specified using the ACS unique database identifiers.
	 * There is no other reasonably efficient attack vector.  The callback
	 * handles all the return values.  This is the synchronous alternative to
	 * the other `reconcile` method.
	 * 
	 * There are two sets of parameters regarding timeouts.  The queue timeouts
	 * are for how long the requesting thread should wait for a full queue to
	 * open up space for new re-index executions.  The execution timeouts are
	 * for how long the execution should be allowed to take once dequeued.
	 * There is no timeout for how long the execution is queued.
	 * 
	 * @param fromDbId A node database ID, inclusive.
	 * @param toDbId A node database ID, exclusive.
	 * @param indexUnreconciled For nodes not found in Solr, attempt to index against all applicable Solr instances.
	 * @param reindexReconciled For nodes found in Solr, attempt to re-index against all applicable Solr instances.
	 * @param callback A callback to process multiple returned values from the re-index.
	 * @param queueTimeout A timeout for how long the calling thread should wait for space on the queue.
	 * @param queueUnit The time units for the `queueTimeout`.
	 * @param execTimeout A timeout for the elapsed time the reindex execution should take when dequeued.
	 * @param execUnit The time units for the `execTimeout`.
	 * @throws TimeoutException Either the queue or execution timeout lapsed. 
	 * @throws InterruptedException The re-index was interrupted (server shutdown).
	 */
	public void reconcile(
			long fromDbId, long toDbId, Integer nodesChunkSize,
			boolean indexUnreconciled,
			boolean reindexReconciled,
			ReconcileCallback callback,
			long queueTimeout, TimeUnit queueUnit,
			long execTimeout, TimeUnit execUnit) throws InterruptedException, TimeoutException {
		if (nodesChunkSize == null)
			nodesChunkSize = this.nodesChunkSize;
		if (this.logger.isTraceEnabled())
			this.logger.trace("reconcile({}, {}, {}, {}, {}, {}, {})", fromDbId, toDbId, nodesChunkSize, indexUnreconciled, reindexReconciled, queueUnit.toMillis(queueTimeout), execUnit.toMillis(execTimeout));

		CompositeFuture<Void> future = new CompositeFuture<>();
		
		for (long startDbId = fromDbId; startDbId < toDbId; startDbId += nodesChunkSize) {
			long endDbId = Math.min(toDbId, startDbId + nodesChunkSize);
			future.combine(this.reconcileChunk(startDbId, endDbId, indexUnreconciled, reindexReconciled, callback, queueTimeout, queueUnit, execTimeout, execUnit));
			future.purge(true);
		}
		
		try {
			future.get(execTimeout, execUnit);
		} catch (ExecutionException ee) {
			this.logger.error("Reconciliation thread failed: " + ee.getMessage(), ee);
		}
	}
	
	public Future<Void> reconcile(
			long fromDbId, long toDbId, Integer nodesChunkSize,
			boolean indexUnreconciled,
			boolean reindexReconciled,
			ReconcileCallback callback) throws InterruptedException {
		if (nodesChunkSize == null)
			nodesChunkSize = this.nodesChunkSize;
		this.logger.trace("reconcile({}, {}, {}, {}, {})", fromDbId, toDbId, nodesChunkSize, indexUnreconciled, reindexReconciled);

		CompositeFuture<Void> future = new CompositeFuture<>();
		
		try {
			for (long startDbId = fromDbId; startDbId < toDbId; startDbId += nodesChunkSize) {
				long endDbId = Math.min(toDbId, startDbId + nodesChunkSize);
				future.combine(this.reconcileChunk(startDbId, endDbId, indexUnreconciled, reindexReconciled, callback, -1L, null, -1L, null));
				future.purge(true);
			}
		} catch (TimeoutException te) {
			throw new RuntimeException("This should never happen: " + te.getMessage(), te);
		}
		
		return future;
	}
	
	protected Future<Void> reconcileChunk(
			long fromDbId, long toDbId,
			boolean indexUnreconciled,
			boolean reindexReconciled,
			ReconcileCallback callback,
			long queueTimeout, TimeUnit queueUnit,
			long execTimeout, TimeUnit execUnit) throws InterruptedException, TimeoutException {
		if (this.logger.isTraceEnabled())
			this.logger.trace("reconcileChunk({}, {}, {}, {}, {}, {})", fromDbId, toDbId, indexUnreconciled, reindexReconciled, queueUnit.toMillis(queueTimeout), execUnit.toMillis(execTimeout));
		
		int dbIdCount = (int) (toDbId - fromDbId);
		
		SearchParameters searchParams = new SearchParameters();
		searchParams.addStore(StoreRef.STORE_REF_WORKSPACE_SPACESSTORE);
		searchParams.setQueryConsistency(QueryConsistency.EVENTUAL); // force Solr
		searchParams.setLanguage(SearchService.LANGUAGE_FTS_ALFRESCO);
		searchParams.setQuery("@" + this.formatForFts(ContentModel.PROP_NODE_DBID) + ":[" + fromDbId + " TO " + toDbId + ">");
		searchParams.setMaxItems(dbIdCount);
		searchParams.setBulkFetchEnabled(false);
		searchParams.setIncludeMetadata(false);
		
		// `null`: unknown; or does not exist in DB
		// `true`: exists in DB and Solr
		// `false`: exists in DB, but not Solr
		NodeRef[] nodeRefs = new NodeRef[dbIdCount];
		
		this.logger.trace("Querying for nodes in chunk: {}", searchParams.getQuery());
		ResultSet nodes = this.searchService.query(searchParams);
		this.logger.debug("Found {} of {} possible nodes in chunk: {}-{}", nodes.getNumberFound(), dbIdCount, fromDbId, toDbId);
		for (NodeRef nodeRef : nodes.getNodeRefs()) {
			Status nodeStatus = this.nodeService.getNodeStatus(nodeRef);
			long nodeDbId = nodeStatus.getDbId();
			if (nodeDbId < fromDbId || nodeDbId >= toDbId) {
				this.logger.warn("An unexpected DB ID was included in the result set; ignoring: {} != [{}, {})", nodeDbId, fromDbId, toDbId);
				continue;
			}
			
			int dbIdIndex = (int) (nodeDbId - fromDbId);
			nodeRefs[dbIdIndex] = nodeRef;
		}
		
		CompositeFuture<Void> future = new CompositeFuture<>();

		for (long _nodeDbId = fromDbId; _nodeDbId < toDbId; _nodeDbId++) {
			final long nodeDbId = _nodeDbId;
			this.logger.trace("Attempting to reconcile ACS node: {}", nodeDbId);

			Callable<Void> callable;

			final int dbIdIndex = (int) (nodeDbId - fromDbId);
			if (nodeRefs[dbIdIndex] != null) {
				callable = new Callable<Void>() {
					@Override
					public Void call() throws InterruptedException, TimeoutException {
						logger.trace("A node in the DB is already indexed in Solr: {}: {}", nodeDbId, nodeRefs[dbIdIndex]);
						reconcileLogger.info("RECONCILED: {} <=> {}", nodeDbId, nodeRefs[dbIdIndex]);
						callback.reconciled(nodeDbId);

						if (reindexReconciled)
							reindex(nodeDbId, nodeRefs[dbIdIndex], callback, execTimeout, execUnit);
						return null;
					}
				};
			} else {
				callable = new Callable<Void>() {
					@Override
					public Void call() throws InterruptedException, TimeoutException {
						reconcile(nodeDbId, indexUnreconciled, callback, execTimeout, execUnit);
						return null;
					}
				};
			}
			
			if (queueTimeout < 0L) {
				future.combine(this.executor.submit(callable, -1L, null));
			} else {
				future.combine(this.executor.submit(callable, queueTimeout, queueUnit));
			}
		}
		
		return future;
	}
	
	public void reconcile(long nodeDbId,
			boolean index,
			ReconcileCallback callback,
			long execTimeout, TimeUnit execUnit) throws InterruptedException, TimeoutException {
		NodeRef nodeRef = this.nodeService.getNodeRef(nodeDbId);
		if (nodeRef == null) {
			this.logger.trace("No such ACS node: {}; skipping ...", nodeDbId);
			return;
		}
		
		if (!StoreRef.STORE_REF_WORKSPACE_SPACESSTORE.equals(nodeRef.getStoreRef())) {
			this.logger.trace("A deliberately ignored store in the DB is not indexed in Solr: {}: {}", nodeDbId, nodeRef);
			return;
		}

		Set<QName> aspects = this.nodeService.getAspects(nodeRef);
		aspects.retainAll(this.ignoreNodesWithAspects);
		if (!aspects.isEmpty()) {
			this.logger.trace("A deliberately ignored node in the DB is not indexed in Solr: {}: {}: {}", nodeDbId, nodeRef, aspects);
			return;
		}
		
		if (!index) {
			this.logger.debug("A node in the DB is not indexed in Solr: {}: {}", nodeDbId, nodeRef);
			this.reconcileLogger.info("UNRECONCILED: {} <=> {}", nodeDbId, nodeRef);
			callback.unreconciled(nodeDbId);
		} else {
			logger.debug("A node in the DB is not indexed in Solr; attempt to index: {}: {}", nodeDbId, nodeRef);
			this.index(nodeDbId, nodeRef, callback, execTimeout, execUnit);
		}
	}
	
	public void index(long nodeDbId, NodeRef nodeRef,
			ReconcileCallback callback,
			long execTimeout, TimeUnit execUnit) throws InterruptedException, TimeoutException {
		Set<ShardInstance> syncHosts = new HashSet<>();
		Set<ShardInstance> asyncHosts = new HashSet<>();
		Map<ShardInstance, String> errorHosts = new HashMap<>();
		
		IndexCallback indexCallback = new IndexCallback() {
			
			@Override
			public void success(ShardInstance instance) {
				reconcileLogger.info("INDEXED: {} <=> {} in {}", nodeDbId, nodeRef, instance);
				syncHosts.add(instance);
			}
			
			@Override
			public void scheduled(ShardInstance instance) {
				reconcileLogger.info("INDEXING: {} <=> {} in {}", nodeDbId, nodeRef, instance);
				asyncHosts.add(instance);
			}
			
			@Override
			public void error(ShardInstance instance, String message) {
				reconcileLogger.info("FAILED INDEX: {} <=> {} in {}", nodeDbId, nodeRef, instance);
				errorHosts.put(instance, message);
			}
		};
		
		try {
			if (execTimeout < 0L) {
				this.indexService.index(nodeDbId, indexCallback).get();
			} else {
				this.indexService.index(nodeDbId, indexCallback).get(execTimeout, execUnit);
			}
		} catch (ExecutionException ee) {
			throw new RuntimeException("An unexpected exception occurred: " + ee.getMessage(), ee);
		}
		
		if (callback != null)
			callback.processed(nodeDbId, syncHosts, asyncHosts, errorHosts);
	}
	
	public void reindex(long nodeDbId, NodeRef nodeRef,
			ReconcileCallback callback,
			long execTimeout, TimeUnit execUnit) throws InterruptedException, TimeoutException {
		Set<ShardInstance> syncHosts = new HashSet<>();
		Set<ShardInstance> asyncHosts = new HashSet<>();
		Map<ShardInstance, String> errorHosts = new HashMap<>();
		
		ReindexCallback reindexCallback = new ReindexCallback() {
			
			@Override
			public void success(ShardInstance instance) {
				reconcileLogger.info("REINDEXED: {} <=> {} in {}", nodeDbId, nodeRef, instance);
				syncHosts.add(instance);
			}
			
			@Override
			public void scheduled(ShardInstance instance) {
				reconcileLogger.info("REINDEXING: {} <=> {} in {}", nodeDbId, nodeRef, instance);
				asyncHosts.add(instance);
			}
			
			@Override
			public void error(ShardInstance instance, String message) {
				reconcileLogger.info("FAILED REINDEX: {} <=> {} in {}", nodeDbId, nodeRef, instance);
				errorHosts.put(instance, message);
			}
		};
		
		try {
			if (execTimeout < 0L) {
				this.reindexService.reindex(nodeDbId, reindexCallback).get();
			} else {
				this.reindexService.reindex(nodeDbId, reindexCallback).get(execTimeout, execUnit);
			}
		} catch (ExecutionException ee) {
			throw new RuntimeException("An unexpected exception occurred: " + ee.getMessage(), ee);
		}
		
		if (callback != null)
			callback.processed(nodeDbId, syncHosts, asyncHosts, errorHosts);
	}
	
	private String formatForFts(QName qname) {
		return qname.toPrefixString(this.namespaceService).replace("-", "\\-").replace(":", "\\:");
	}

}
