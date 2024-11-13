package com.inteligr8.alfresco.asie.service;

import java.io.Serializable;
import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.Random;
import java.util.Set;

import org.alfresco.repo.cache.SimpleCache;
import org.alfresco.repo.index.shard.Floc;
import org.alfresco.repo.index.shard.ShardState;
import org.alfresco.repo.lock.JobLockService;
import org.alfresco.service.cmr.attributes.AttributeService;
import org.alfresco.service.cmr.attributes.AttributeService.AttributeQueryCallback;
import org.alfresco.service.cmr.dictionary.DataTypeDefinition;
import org.alfresco.service.cmr.dictionary.DictionaryService;
import org.alfresco.service.cmr.search.SearchParameters;
import org.alfresco.service.namespace.NamespaceService;
import org.alfresco.service.namespace.QName;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEvent;
import org.springframework.extensions.surf.util.AbstractLifecycleBean;
import org.springframework.stereotype.Component;

import com.inteligr8.alfresco.asie.CommunityConstants;
import com.inteligr8.alfresco.asie.Constants;
import com.inteligr8.alfresco.asie.compute.QueryInspector;
import com.inteligr8.alfresco.asie.compute.QueryInspector.QueryRangeValue;
import com.inteligr8.alfresco.asie.compute.QueryInspector.QuerySingleValue;
import com.inteligr8.alfresco.asie.compute.QueryInspector.QueryValue;
import com.inteligr8.alfresco.asie.compute.QueryInspectorFactory;
import com.inteligr8.alfresco.asie.model.Shard;
import com.inteligr8.alfresco.asie.model.ShardInstance;
import com.inteligr8.alfresco.asie.model.ShardInstanceState;
import com.inteligr8.alfresco.asie.model.ShardSet;
import com.inteligr8.alfresco.asie.model.SolrHost;
import com.inteligr8.alfresco.asie.spi.ShardRegistry;
import com.inteligr8.alfresco.cachext.CollectionCache;
import com.inteligr8.alfresco.cachext.MultiValueCache;

@Component
public class SolrShardRegistry extends AbstractLifecycleBean implements ShardRegistry {
	
	private final Logger logger = LoggerFactory.getLogger(this.getClass());
	private final Random random = new Random();
	private final QName shardLock = QName.createQName(Constants.NAMESPACE_ASIE, "shardLock");
	
	@Autowired
	@Qualifier(Constants.QUALIFIER_ASIE)
	private AttributeService attrService;
	
	@Autowired
	private NamespaceService namespaceService;
	
	@Autowired
	private DictionaryService dictionaryService;
	
	@Autowired
	private QueryInspectorFactory queryInspectorFactory;
	
	@Autowired
	private JobLockService jobLockService;
	
	@Autowired
	@Qualifier(CommunityConstants.BEAN_SHARDSETS_CACHE)
	private SimpleCache<String, ShardSet> shardsetsCache;
	
	@Autowired
	@Qualifier(CommunityConstants.BEAN_NODES_CACHE)
	private SimpleCache<String, SolrHost> nodesCache;
	
	@Autowired
	@Qualifier(CommunityConstants.BEAN_SHARD_NODES_CACHE)
	private MultiValueCache<Shard, SolrHost> shardNodesCache;
	
	@Autowired
	@Qualifier(CommunityConstants.BEAN_SHARDINST_STATE_CACHE)
	private SimpleCache<ShardInstance, ShardInstanceState> shardInstanceStatesCache;
	
	@Autowired
	@Qualifier(CommunityConstants.BEAN_NODE_UNAVAIL_CACHE)
	private CollectionCache<SolrHost, HashSet<SolrHost>> nodeUnavailableCache;
	
	@Autowired
	@Qualifier(CommunityConstants.BEAN_NODE_DISABLE_CACHE)
	private CollectionCache<SolrHost, HashSet<SolrHost>> nodeDisableCache;
	
	@Autowired
	@Qualifier(CommunityConstants.BEAN_SHARDINST_UNAVAIL_CACHE)
	private CollectionCache<ShardInstance, HashSet<ShardInstance>> shardInstanceUnavailableCache;
	
	@Autowired
	@Qualifier(CommunityConstants.BEAN_SHARDINST_DISABLE_CACHE)
	private CollectionCache<ShardInstance, HashSet<ShardInstance>> shardInstanceDisableCache;
	
	@Autowired
	@Qualifier(CommunityConstants.BEAN_CORE_EXPLICIT_CACHE)
	private SimpleCache<String, QName> coreExplicitIdCache;
	
	@Value("${inteligr8.asie.registerUnknownShardOffline}")
	private boolean registerOffline;
	
	@Value("${inteligr8.asie.offlineIdleShardInSeconds}")
	private int offlineIdleShardInSeconds;
	
	@Value("${inteligr8.asie.forgetOfflineShardInSeconds}")
	private int forgetOfflineShardInSeconds;
	
	@Override
	protected void onBootstrap(ApplicationEvent event) {
		this.loadPersistedToCache();
	}
	
	@Override
	protected void onShutdown(ApplicationEvent event) {
	}

	protected void loadPersistedToCache() {
		String lockId = this.jobLockService.getLock(this.shardLock, 2500L, 500L, 10);
		try {
			this.attrService.getAttributes(new AttributeQueryCallback() {
				@Override
				public boolean handleAttribute(Long id, Serializable value, Serializable[] keys) {
					String core = (String) keys[1];
					if (!shardsetsCache.contains(core)) {
						ShardSet shardSet = (ShardSet) value;
						shardsetsCache.put(core, shardSet);
						
						switch (shardSet.getMethod()) {
							case EXPLICIT_ID:
								cacheExplicitShard(shardSet, false);
								break;
							default:
						}
					}
					return true;
				}
			}, CommunityConstants.ATTR_ASIE_SHARDSET);

			this.attrService.getAttributes(new AttributeQueryCallback() {
				@Override
				public boolean handleAttribute(Long id, Serializable value, Serializable[] keys) {
					String nodeSpec = (String) keys[2];
					SolrHost node = (SolrHost) value;
					if (!nodesCache.contains(nodeSpec))
						nodesCache.put(nodeSpec, node);
					if (Boolean.TRUE.equals(attrService.getAttribute(CommunityConstants.ATTR_ASIE_NODE, CommunityConstants.ATTR_DISABLE, nodeSpec))) {
						if (!nodeDisableCache.contains(node))
							nodeDisableCache.add(node);
					} else if (nodeDisableCache.contains(node)) {
						nodeDisableCache.remove(node);
					}
					return true;
				}
			}, CommunityConstants.ATTR_ASIE_NODE, CommunityConstants.ATTR_OBJECT);

			this.attrService.getAttributes(new AttributeQueryCallback() {
				@Override
				public boolean handleAttribute(Long id, Serializable value, Serializable[] keys) {
					Shard shard = (Shard) keys[1];
					SolrHost node = (SolrHost) keys[2];
					if (!shardNodesCache.contains(shard, node))
						shardNodesCache.add(shard, node);
					return true;
				}
			}, CommunityConstants.ATTR_ASIE_SHARD_NODES);

			this.attrService.getAttributes(new AttributeQueryCallback() {
				@Override
				public boolean handleAttribute(Long id, Serializable value, Serializable[] keys) {
					ShardInstance shardNode = (ShardInstance) keys[2];
					ShardInstanceState state = (ShardInstanceState) value;
					if (!shardInstanceStatesCache.contains(shardNode))
						shardInstanceStatesCache.put(shardNode, state);
					if (Boolean.TRUE.equals(attrService.getAttribute(CommunityConstants.ATTR_ASIE_SHARD_NODE, CommunityConstants.ATTR_DISABLE, shardNode))) {
						if (!shardInstanceDisableCache.contains(shardNode))
							shardInstanceDisableCache.add(shardNode);
					} else if (shardInstanceDisableCache.contains(shardNode)) {
						shardInstanceDisableCache.remove(shardNode);
					}
					return true;
				}
			}, CommunityConstants.ATTR_ASIE_NODE, CommunityConstants.ATTR_OBJECT);
		} finally {
			this.jobLockService.releaseLock(lockId, this.shardLock);
		}
	}
	
	private void cacheExplicitShard(ShardSet shardSet, boolean overwrite) {
		if (overwrite || !this.coreExplicitIdCache.contains(shardSet.getCore())) {
			String property = shardSet.getPrefixedProperty();
			QName propertyQName = QName.createQName(property, namespaceService);

			this.logger.debug("Mapping core to explicit ID: {} => {}", shardSet.getCore(), propertyQName);
			this.coreExplicitIdCache.put(shardSet.getCore(), propertyQName);
		}
	}
	
	protected void persistCache() {
		String lockId = this.jobLockService.getLock(this.shardLock, 2500L, 100L, 50);
		try {
			this.persistShardSetCache();
			this.persistNodeCache();
			this.persistShardNodeCache();
			this.persistShardInstanceCache();
		} finally {
			this.jobLockService.releaseLock(lockId, this.shardLock);
		}
	}
	
	private void persistShardSetCache() {
		// add anything missing
		// update anything changed
		for (String core : this.shardsetsCache.getKeys()) {
			ShardSet shardSet = this.shardsetsCache.get(core);
			this.checkSetAttribute(shardSet, CommunityConstants.ATTR_ASIE_SHARDSET, core);
		}
		
		// we are not removing anything removed from the cache, as it might have expired
		// it will just recache on the next load
	}
	
	private void persistNodeCache() {
		// add anything missing
		// update anything changed
		for (String nodeSpec : this.nodesCache.getKeys()) {
			SolrHost node = this.nodesCache.get(nodeSpec);
			this.checkSetAttribute(node, CommunityConstants.ATTR_ASIE_NODE, CommunityConstants.ATTR_OBJECT, nodeSpec);
		}
		
		// we are not removing anything removed from the cache, as it might have expired
		// it will just recache on the next load

		// add anything disabled
		for (SolrHost node : this.nodeDisableCache.values())
			this.checkSetAttribute(Boolean.TRUE, CommunityConstants.ATTR_ASIE_NODE, CommunityConstants.ATTR_DISABLE, node.getSpec());
		
		// remove anything not disabled
		this.attrService.getAttributes(new AttributeQueryCallback() {
			@Override
			public boolean handleAttribute(Long id, Serializable value, Serializable[] keys) {
				SolrHost node = SolrHost.from((String) keys[2]);
				if (!nodeDisableCache.contains(node))
					attrService.removeAttribute(keys);
				return true;
			}
		}, CommunityConstants.ATTR_ASIE_NODE, CommunityConstants.ATTR_DISABLE);
	}
	
	private void persistShardNodeCache() {
		// add anything missing
		// update anything changed
		for (Shard shard : this.shardNodesCache.getKeys()) {
			Collection<SolrHost> nodes = this.shardNodesCache.get(shard);
			for (SolrHost node : nodes) {
				this.checkSetAttribute(node, CommunityConstants.ATTR_ASIE_SHARD_NODES, shard, node.getSpec());
			}
		}
		
		// we are not removing anything removed from the cache, as it might have expired
		// it will just recache on the next load
	}
	
	private void persistShardInstanceCache() {
		// add anything missing
		// update anything changed
		for (ShardInstance shardNode : this.shardInstanceStatesCache.getKeys()) {
			ShardInstanceState state = this.shardInstanceStatesCache.get(shardNode);
			ShardInstanceState currentState = (ShardInstanceState) this.attrService.getAttribute(CommunityConstants.ATTR_ASIE_SHARD_NODE, CommunityConstants.ATTR_OBJECT, shardNode);
			if (currentState != null) {
				if (currentState.compareTo(state) >= 0) {
					// do nothing
				} else {
					this.logger.debug("The persisted state was old; updating: {}: {} => {}", shardNode, currentState, state);
					this.attrService.setAttribute(state, CommunityConstants.ATTR_ASIE_SHARD_NODE, CommunityConstants.ATTR_OBJECT, shardNode);
				}
			} else {
				this.attrService.setAttribute(state, CommunityConstants.ATTR_ASIE_SHARD_NODE, CommunityConstants.ATTR_OBJECT, shardNode);
			}
		}
		
		// we are not removing anything removed from the cache, as it might have expired
		// it will just recache on the next load
		
		// add anything disabled
		for (ShardInstance shardNode : this.shardInstanceDisableCache.values())
			this.checkSetAttribute(Boolean.TRUE, CommunityConstants.ATTR_ASIE_SHARD_NODE, CommunityConstants.ATTR_DISABLE, shardNode);
		
		// remove anything not disabled
		this.attrService.getAttributes(new AttributeQueryCallback() {
			@Override
			public boolean handleAttribute(Long id, Serializable value, Serializable[] keys) {
				ShardInstance shardNode = (ShardInstance) keys[2];
				if (!shardInstanceDisableCache.contains(shardNode))
					attrService.removeAttribute(keys);
				return true;
			}
		}, CommunityConstants.ATTR_ASIE_SHARD_NODE, CommunityConstants.ATTR_DISABLE);
	}
	
	protected void persistCache(ShardSet shardSet, SolrHost node, Shard shard, ShardInstance shardNode, ShardInstanceState state) {
		String lockId = this.jobLockService.getLock(this.shardLock, 2000L, 100L, 50);
		try {
			this.checkSetAttribute(shardSet, CommunityConstants.ATTR_ASIE_SHARDSET, shardSet.getCore());
			this.checkSetAttribute(node, CommunityConstants.ATTR_ASIE_NODE, CommunityConstants.ATTR_OBJECT, node.getSpec());
			this.checkSetAttribute(node, CommunityConstants.ATTR_ASIE_SHARD_NODES, shard, node.getSpec());
			this.checkSetAttribute(state, CommunityConstants.ATTR_ASIE_SHARD_NODE, CommunityConstants.ATTR_OBJECT, shardNode);
		} finally {
			this.jobLockService.releaseLock(lockId, this.shardLock);
		}
	}
	
	private void checkSetAttribute(Serializable value, Serializable... keys) {
		Serializable currentValue = this.attrService.getAttribute(keys);
		if (currentValue != null) {
			if (currentValue.equals(value))
				return;
			this.logger.warn("The attribute value unexpectedly changed: {}: {} => {}", keys, currentValue, value);
		}
		
		this.attrService.setAttribute(value, keys);
	}
	
	@Override
	public void registerShardState(ShardState shardNodeState) {
		ShardSet shardSet = ShardSet.from(shardNodeState.getShardInstance().getShard().getFloc(), shardNodeState);
		Shard shard = Shard.from(shardSet, shardNodeState.getShardInstance().getShard().getInstance());
		SolrHost node = SolrHost.from(shardNodeState.getShardInstance());
		ShardInstance shardNode = ShardInstance.from(shard, node);
		ShardInstanceState state = ShardInstanceState.from(shardNodeState);
		
		this.persistCache(shardSet, node, shard, shardNode, state);
	}
	
	@Override
	public void unregisterShardInstance(org.alfresco.repo.index.shard.ShardInstance shardInstance) {
		ShardSet shardSet = ShardSet.from(shardInstance.getShard().getFloc(), null);
		Shard shard = Shard.from(shardSet, shardInstance.getShard().getInstance());
		SolrHost node = SolrHost.from(shardInstance);
		ShardInstance shardNode = ShardInstance.from(shard, node);

		this.shardInstanceStatesCache.remove(shardNode);
		this.shardInstanceDisableCache.remove(shardNode);
		this.shardInstanceUnavailableCache.remove(shardNode);
		this.nodeDisableCache.remove(node);
		this.nodeUnavailableCache.remove(node);
		this.attrService.removeAttribute(CommunityConstants.ATTR_ASIE_SHARD_NODES, shard, node.getSpec());
	}
	
	@Override
	public Map<Floc, Map<org.alfresco.repo.index.shard.Shard, Set<ShardState>>> getFlocs() {
		Map<String, Floc> flocs = new HashMap<>();
		Map<Floc, Map<org.alfresco.repo.index.shard.Shard, Set<ShardState>>> response = new HashMap<>();
		
		for (Shard shard : this.shardNodesCache.getKeys()) {
			String core = shard.extractShardSetCore();
			ShardSet shardSet = this.shardsetsCache.get(core);

			Map<org.alfresco.repo.index.shard.Shard, Set<ShardState>> shards;
			Floc floc = flocs.get(core);
			if (floc != null) {
				floc = shardSet.toAlfrescoModel();
				shards = new HashMap<>();
			} else {
				shards = response.get(floc);
			}
			
			org.alfresco.repo.index.shard.Shard shard_ = shard.toAlfrescoModel(floc);
			Set<ShardState> states = shards.get(shard_);
			if (states == null)
				states = new HashSet<>();
			
			for (SolrHost node : this.shardNodesCache.get(shard)) {
				if (this.nodeDisableCache.contains(node) || this.nodeUnavailableCache.contains(node)) {
					this.logger.debug("Excluding node as it is disabled or considered unavailable: {}", node);
					continue;
				}
				
				ShardInstance shardNode = ShardInstance.from(shard, node);
				if (this.shardInstanceDisableCache.contains(shardNode) || this.shardInstanceUnavailableCache.contains(shardNode)) {
					this.logger.debug("Excluding shard node as it is disabled or considered unavailable: {}", shardNode);
					continue;
				}
				
				ShardInstanceState shardNodeState = this.shardInstanceStatesCache.get(shardNode);
				states.add(shardNodeState.toAlfrescoModel(shardNode.toAlfrescoModel(shard_)));
			}
			
			if (!states.isEmpty())
				shards.put(shard_, states);
			if (!shards.isEmpty())
				response.put(floc, shards);
		}
		
		return response;
	}
	
	@Override
	public void purge() {
		String lockId = this.jobLockService.getLock(this.shardLock, 2500L, 100L, 50);
		try {
			this.logger.info("Removing all nodes/shards from the shard registry");
			this.shardsetsCache.clear();
			this.attrService.removeAttributes(CommunityConstants.ATTR_ASIE_SHARDSET);
			
			this.nodesCache.clear();
			this.nodeDisableCache.clear();
			this.nodeUnavailableCache.clear();
			this.attrService.removeAttributes(CommunityConstants.ATTR_ASIE_NODE);
			
			this.shardNodesCache.clear();
			this.attrService.removeAttributes(CommunityConstants.ATTR_ASIE_SHARD_NODES);
			
			this.shardInstanceStatesCache.clear();
			this.shardInstanceDisableCache.clear();
			this.shardInstanceUnavailableCache.clear();
			this.attrService.removeAttributes(CommunityConstants.ATTR_ASIE_SHARD_NODE);
		} finally {
			this.jobLockService.releaseLock(lockId, this.shardLock);
		}
	}
	
	@Override
	public void purgeAgedOutShards() {
		OffsetDateTime onlineExpired = OffsetDateTime.now().minusSeconds(this.offlineIdleShardInSeconds);
		OffsetDateTime offlineExpired = OffsetDateTime.now().minusSeconds(this.forgetOfflineShardInSeconds);
		
		for (ShardInstance shardNode : this.shardInstanceStatesCache.getKeys()) {
			ShardInstanceState state = this.shardInstanceStatesCache.get(shardNode);
			SolrHost node = shardNode.extractNode();
			
			if (this.shardInstanceDisableCache.contains(shardNode)) {
				this.logger.debug("Ignoring disabled shard instance during purgeAgedOutShards()");
			} else if (this.nodeDisableCache.contains(node)) {
				this.logger.debug("Ignoring disabled node during purgeAgedOutShards()");
			} else if (state.getLastUpdated().isBefore(offlineExpired)) {
				this.shardInstanceStatesCache.remove(shardNode);
				if (this.shardInstanceUnavailableCache.remove(shardNode)) {
					this.logger.info("Forgetting about already offline shard: {}", shardNode);
				} else if (this.nodeUnavailableCache.remove(node)) {
					this.logger.info("Forgetting about already offline shard: {}", shardNode);
				} else {
					this.logger.warn("Forgetting about online shard: {}", shardNode);
				}
			} else if (state.getLastUpdated().isBefore(onlineExpired)) {
				this.logger.warn("Taking shard offline: {}", shardNode);
				this.shardInstanceUnavailableCache.add(shardNode);
			}
		}
	}
	
	@Override
	public QName getExplicitIdProperty(String coreName) {
		return this.coreExplicitIdCache.get(coreName);
	}
	
	@Override
	public Set<Integer> getShardInstanceList(String coreName) {
		Set<Integer> shardIds = new HashSet<>();
		
		ShardSet shardSet = this.shardsetsCache.get(coreName);
		if (shardSet == null)
			return Collections.emptySet();
		
		
		for (Shard shard : this.shardNodesCache.getKeys()) {
			if (shardSet.getCore().equals(shard.extractShardSetCore())) {
				shardIds.add(shard.extractShardId());
			}
		}
		
		return shardIds;
	}
	
	@Override
	public OptionalInt getShardInstanceByTransactionTimestamp(String coreId, long txnTimestamp) {
		throw new UnsupportedOperationException();
	}
	
	@Override
	public List<org.alfresco.repo.index.shard.ShardInstance> getIndexSlice(SearchParameters searchParameters) {
		if (searchParameters.getQuery() == null)
			return Collections.emptyList();
		
		List<org.alfresco.repo.index.shard.ShardInstance> bestShards = null;
		
		for (String shardSetSpec : this.shardsetsCache.getKeys()) {
			ShardSet shardSet = this.shardsetsCache.get(shardSetSpec);
			List<org.alfresco.repo.index.shard.ShardInstance> shards = new LinkedList<>();
			
			switch (shardSet.getMethod()) {
				case EXPLICIT_ID:
					String property = shardSet.getPrefixedProperty();
					QName propertyQName = QName.createQName(property, this.namespaceService);
					DataTypeDefinition dtdef = this.dictionaryService.getProperty(propertyQName).getDataType();
					
					QueryInspector inspector = this.queryInspectorFactory.selectQueryInspector(searchParameters);
					if (inspector == null)
						continue;
					
					Set<Integer> shardIds = new HashSet<>();
					List<QueryValue> values = inspector.findRequiredPropertyValues(searchParameters.getQuery(), searchParameters.getDefaultOperator(), propertyQName, dtdef);
					for (QueryValue value : values) {
						if (value instanceof QuerySingleValue<?>) {
							@SuppressWarnings("unchecked")
							Number num = ((QuerySingleValue<? extends Number>) value).getValue();
							shardIds.add(num.intValue());
						} else if (value instanceof QueryRangeValue<?>) {
							@SuppressWarnings("unchecked")
							QueryRangeValue<? extends Number> num = (QueryRangeValue<? extends Number>) value;
							int start = num.getStart().intValue();
							if (!num.isIncludeStart())
								start++;
							int end = num.getStart().intValue();
							if (!num.isIncludeEnd())
								end--;
							for (int shardId = start; shardId <= end; shardId++)
								shardIds.add(shardId);
						}
					}
					
					shards.addAll(this.getIndexSlice(shardSet, shardIds));
				default:
					// make no determination
			}
			
			if (!shards.isEmpty() && (bestShards == null || shards.size() < bestShards.size()))
				bestShards = shards;
		}
		
		return bestShards;
	}
	
	protected List<org.alfresco.repo.index.shard.ShardInstance> getIndexSlice(ShardSet shardSet, Collection<Integer> shardIds) {
		List<org.alfresco.repo.index.shard.ShardInstance> shardNodes = new LinkedList<>();
		
		for (Integer shardId : shardIds) {
			Shard shard = Shard.from(shardSet, shardId);
			
			Collection<SolrHost> nodes = this.shardNodesCache.get(shard);
			List<SolrHost> availableNodes = new LinkedList<>();
			for (SolrHost node : nodes) {
				if (this.nodeDisableCache.contains(node) || this.nodeUnavailableCache.contains(node))
					continue;
				
				ShardInstance shardNode = ShardInstance.from(shard, node);
				if (this.shardInstanceDisableCache.contains(shardNode) || this.shardInstanceUnavailableCache.contains(shardNode))
					continue;
				
				availableNodes.add(node);
			}
			
			SolrHost randomNode = availableNodes.get(this.random.nextInt(availableNodes.size()));
			
			shardNodes.add(ShardInstance.from(shard, randomNode).toAlfrescoModel(shard.toAlfrescoModel(shardSet.toAlfrescoModel())));
		}
		
		return shardNodes;
	}

}
