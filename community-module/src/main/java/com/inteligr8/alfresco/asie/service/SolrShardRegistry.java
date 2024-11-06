package com.inteligr8.alfresco.asie.service;

import java.io.Serializable;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.OptionalInt;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.alfresco.repo.cache.SimpleCache;
import org.alfresco.repo.index.shard.Floc;
import org.alfresco.repo.index.shard.Shard;
import org.alfresco.repo.index.shard.ShardInstance;
import org.alfresco.repo.index.shard.ShardMethodEnum;
import org.alfresco.repo.index.shard.ShardRegistry;
import org.alfresco.repo.index.shard.ShardState;
import org.alfresco.repo.lock.JobLockService;
import org.alfresco.service.cmr.attributes.AttributeService;
import org.alfresco.service.cmr.attributes.AttributeService.AttributeQueryCallback;
import org.alfresco.service.cmr.dictionary.DataTypeDefinition;
import org.alfresco.service.cmr.dictionary.DictionaryService;
import org.alfresco.service.cmr.search.SearchParameters;
import org.alfresco.service.namespace.NamespaceService;
import org.alfresco.service.namespace.QName;
import org.apache.commons.lang3.ObjectUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEvent;
import org.springframework.extensions.surf.util.AbstractLifecycleBean;
import org.springframework.stereotype.Component;

import com.inteligr8.alfresco.asie.Constants;
import com.inteligr8.alfresco.asie.cache.MultiValueCache;
import com.inteligr8.alfresco.asie.compute.QueryInspector;
import com.inteligr8.alfresco.asie.compute.QueryInspector.QueryRangeValue;
import com.inteligr8.alfresco.asie.compute.QueryInspector.QuerySingleValue;
import com.inteligr8.alfresco.asie.compute.QueryInspector.QueryValue;
import com.inteligr8.alfresco.asie.compute.QueryInspectorFactory;
import com.inteligr8.alfresco.asie.model.Node;
import com.inteligr8.alfresco.asie.model.ShardSet;

@Component
public class SolrShardRegistry extends AbstractLifecycleBean implements ShardRegistry {
	
	private final Logger logger = LoggerFactory.getLogger(this.getClass());
	private final Pattern coreShardPattern = Pattern.compile("(.+)-[0-9]+");
	
	private final QName shardLock = QName.createQName(Constants.NAMESPACE_ASIE, "shardLock");
	
	@Autowired
	private ShardStateService sss;
	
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
	@Qualifier(Constants.BEAN_FLOC_SHARD_NODE_CACHE)
	private SimpleCache<Floc, Map<Integer, Set<ShardInstance>>> flocShardNodeCache;
	
	@Autowired
	@Qualifier(Constants.BEAN_ONLINE_SHARD_STATE_CACHE)
	private SimpleCache<ShardInstance, ShardState> onlineNodeShardStateCache;
	
	@Autowired
	@Qualifier(Constants.BEAN_OFFILINE_SHARD_STATE_CACHE)
	private SimpleCache<ShardInstance, ShardState> offlineNodeShardStateCache;
	
	@Autowired
	@Qualifier(Constants.BEAN_CORE_EXPLICIT_CACHE)
	private SimpleCache<String, QName> coreExplicitIdCache;
	
	@Value("${inteligr8.asie.registerUnknownShardOffline}")
	private boolean registerOffline;
	
	@Value("${inteligr8.asie.offlineIdleShardInSeconds}")
	private int offlineIdleShardInSeconds;
	
	@Value("${inteligr8.asie.forgetOfflineShardInSeconds}")
	private int forgetOfflineShardInSeconds;
	
	@Override
	protected void onBootstrap(ApplicationEvent event) {
		String lock = this.jobLockService.getLock(this.shardLock, 2500L, 500L, 10);
		try {
			this.attrService.getAttributes(new AttributeQueryCallback() {
				@Override
				public boolean handleAttribute(Long id, Serializable value, Serializable[] keys) {
					switch ((String) keys[2]) {
						case Constants.ATTR_STATE:
							ShardState shardNodeState = (ShardState) value;
							ShardInstance shardNode = shardNodeState.getShardInstance();
							cacheShard(shardNode, shardNodeState, (String) keys[1]);
							return true;
						default:
							return true;
							
					}
				}
			}, Constants.ATTR_ASIE_NODE_SHARD);
		} finally {
			this.jobLockService.releaseLock(lock, this.shardLock);
		}
	}
	
	@Override
	protected void onShutdown(ApplicationEvent event) {
	}

	/**
	 * This is private because it must be wrapped in a cluster-safe lock
	 */
	private void cacheShard(ShardInstance shardNode, ShardState shardNodeState, String nodeShardId) {
		ShardInstance detachedShardNode = this.detach(shardNode);
		
		SimpleCache<ShardInstance, ShardState> shardCache = this.onlineNodeShardStateCache;
		ShardState cachedShardNodeState = this.onlineNodeShardStateCache.get(detachedShardNode);
		if (cachedShardNodeState == null) {
			cachedShardNodeState = this.offlineNodeShardStateCache.get(detachedShardNode);
			shardCache = this.offlineNodeShardStateCache;
		}

		Shard shard = shardNode.getShard();
		this.putPutAdd(this.flocShardNodeCache, shard.getFloc(), shard.getInstance(), detachedShardNode);
		
		if (cachedShardNodeState == null) {
			Boolean online = (Boolean) this.attrService.getAttribute(Constants.ATTR_ASIE_NODE_SHARD, nodeShardId, Constants.ATTR_ONLINE);
			if (online != null) {
				if (online.booleanValue()) {
					this.onlineNodeShardStateCache.put(detachedShardNode, cachedShardNodeState);
				} else {
					this.offlineNodeShardStateCache.put(detachedShardNode, cachedShardNodeState);
				}
			} else {
				if (this.registerOffline) {
					this.offlineNodeShardStateCache.put(detachedShardNode, cachedShardNodeState);
				} else {
					this.onlineNodeShardStateCache.put(detachedShardNode, cachedShardNodeState);
				}
			}
		} else if (cachedShardNodeState.getLastIndexedTxId() < shardNodeState.getLastIndexedTxId()) {
			// update the cached state if the state's last indexes transaction is later
			shardCache.put(shardNode, this.detach(shardNodeState));
		}
		
		switch (shardNode.getShard().getFloc().getShardMethod()) {
			case EXPLICIT_ID:
				cacheExplicitShard(shardNode, shardNodeState);
				break;
			default:
		}
	}
	
	private void cacheExplicitShard(ShardInstance shardNode, ShardState shardNodeState) {
		String coreName = shardNode.getShard().getFloc().getPropertyBag().get("coreName");
		if (coreName != null && !this.coreExplicitIdCache.contains(coreName)) {
			String property = shardNodeState.getPropertyBag().get("shard.key");
			QName propertyQName = QName.createQName(property, this.namespaceService);
			
			this.logger.debug("Mapping core to explicit ID: {} => {}", coreName, propertyQName);
			this.coreExplicitIdCache.put(coreName, propertyQName);
		}
	}
	
	@Override
	public void registerShardState(ShardState shardNodeState) {
		ShardInstance shardNode = shardNodeState.getShardInstance();
		Node node = new Node(shardNode);
		this.fixFlocPropertyBag(shardNodeState);
		
		String lock = this.jobLockService.getLock(this.shardLock, 2500L, 500L, 10);
		try {
			this.cacheShard(shardNode, shardNodeState, node.getId());
			this.persistShards();
		} finally {
			this.jobLockService.releaseLock(lock, this.shardLock);
		}
	}
	
	protected void fixFlocPropertyBag(ShardState shardNodeState) {
		Floc floc = shardNodeState.getShardInstance().getShard().getFloc();
		if (floc.getPropertyBag().isEmpty()) {
			for (Entry<String, String> prop : shardNodeState.getPropertyBag().entrySet()) {
				if (prop.getKey().startsWith("shard.")) {
					floc.getPropertyBag().put(prop.getKey(), prop.getValue());
				} else if (prop.getKey().equals("coreName")) {
					String coreName = this.extractCoreName(prop.getValue());
					if (coreName != null)
						floc.getPropertyBag().put(prop.getKey(), coreName);
				}
			}
		}
	}
	
	protected String extractCoreName(String coreShardName) {
		Matcher matcher = this.coreShardPattern.matcher(coreShardName);
		if (!matcher.matches())
			return null;
		return matcher.group(1);
	}
	
	/**
	 * This is private because it must be wrapped in a cluster-safe lock
	 */
	private void persistShards() {
		long onlineExpired = System.currentTimeMillis() - this.offlineIdleShardInSeconds * 1000L;
		long offlineExpired = System.currentTimeMillis() - this.forgetOfflineShardInSeconds * 1000L;
		
		for (ShardInstance shardNode : this.onlineNodeShardStateCache.getKeys()) {
			String nodeShardId = new Node(shardNode).getId() + ";" + shardNode.getShard().getInstance();
			ShardState shardNodeState = this.onlineNodeShardStateCache.get(shardNode);
			if (shardNodeState.getLastUpdated() < onlineExpired) {
				this.logger.warn("Taking shard offline: {}", shardNode);
				this.onlineNodeShardStateCache.remove(shardNode);
				this.offlineNodeShardStateCache.put(shardNode, shardNodeState);
			} else {
				this.attrService.setAttribute(shardNodeState, Constants.ATTR_ASIE_NODE_SHARD, nodeShardId, Constants.ATTR_STATE);
				this.attrService.setAttribute(Boolean.TRUE, Constants.ATTR_ASIE_NODE_SHARD, nodeShardId, Constants.ATTR_ONLINE);
			}
		}

		for (ShardInstance shardNode : this.offlineNodeShardStateCache.getKeys()) {
			String nodeShardId = new Node(shardNode).getId() + ";" + shardNode.getShard().getInstance();
			ShardState shardNodeState = this.offlineNodeShardStateCache.get(shardNode);
			if (shardNodeState.getLastUpdated() < offlineExpired) {
				this.logger.info("Forgetting about already offline shard: {}", shardNode);
				this.offlineNodeShardStateCache.remove(shardNode);
			} else {
				this.attrService.setAttribute(shardNodeState, Constants.ATTR_ASIE_NODE_SHARD, nodeShardId, Constants.ATTR_STATE);
				this.attrService.setAttribute(Boolean.FALSE, Constants.ATTR_ASIE_NODE_SHARD, nodeShardId, Constants.ATTR_ONLINE);
			}
		}
	}
	
	@Override
	public Map<Floc, Map<Shard, Set<ShardState>>> getFlocs() {
		Map<Floc, Map<Shard, Set<ShardState>>> flocs = new HashMap<>();
		
		for (ShardInstance shardNode : this.onlineNodeShardStateCache.getKeys()) {
			Floc floc = shardNode.getShard().getFloc();
			
			Map<Shard, Set<ShardState>> shards = flocs.get(floc);
			if (shards == null)
				flocs.put(floc, shards = new HashMap<>());
			
			Set<ShardState> shardNodeStates = shards.get(shardNode.getShard());
			if (shardNodeStates == null)
				shards.put(shardNode.getShard(), shardNodeStates = new HashSet<>());
			
			ShardState shardNodeState = this.onlineNodeShardStateCache.get(shardNode);
			if (shardNodeState != null) // in case it was removed during the looping (very rare)
				shardNodeStates.add(shardNodeState);
		}
		
		return flocs;
	}
	
	@Override
	public void purge() {
		this.sss.clear();
	}
	
	@Override
	public void purgeAgedOutShards() {
		long onlineExpired = System.currentTimeMillis() - this.offlineIdleShardInSeconds * 1000L;
		long offlineExpired = System.currentTimeMillis() - this.forgetOfflineShardInSeconds * 1000L;
		
		for (ShardInstance shardNode : this.onlineNodeShardStateCache.getKeys()) {
			ShardState shardNodeState = this.onlineNodeShardStateCache.get(shardNode);
			if (shardNodeState.getLastUpdated() < onlineExpired) {
				this.logger.warn("Taking shard offline: {}", shardNode);
				this.onlineNodeShardStateCache.remove(shardNode);
				this.offlineNodeShardStateCache.put(shardNode, shardNodeState);
			}
		}

		for (ShardInstance shardNode : this.offlineNodeShardStateCache.getKeys()) {
			ShardState shardNodeState = this.offlineNodeShardStateCache.get(shardNode);
			if (shardNodeState.getLastUpdated() < offlineExpired) {
				this.logger.info("Forgetting about already offline shard: {}", shardNode);
				this.offlineNodeShardStateCache.remove(shardNode);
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
		
		for (ShardInstance shardNode : this.onlineNodeShardStateCache.getKeys()) {
			shardIds.add(shardNode.getShard().getInstance());
		}
		
		return shardIds;
	}
	
	@Override
	public OptionalInt getShardInstanceByTransactionTimestamp(String coreId, long txnTimestamp) {
		throw new UnsupportedOperationException();
	}
	
	@Override
	public List<ShardInstance> getIndexSlice(SearchParameters searchParameters) {
		if (searchParameters.getQuery() == null)
			return Collections.emptyList();
		
		List<ShardInstance> bestShards = null;
		
		for (Floc floc : this.flocShardMultiCache.getKeys()) {
			List<ShardInstance> shards = new LinkedList<>();
			
			switch (floc.getShardMethod()) {
				case EXPLICIT_ID:
					String property = floc.getPropertyBag().get("shard.key");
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
					
					// shardIds to shardInstances
					break;
				default:
					// make no determination
			}
			
			if (!shards.isEmpty() && (bestShards == null || shards.size() < bestShards.size()))
				bestShards = shards;
		}
		
		return bestShards;
	}
	
	protected List<ShardInstance> getIndexSlice() {
		
	}
	
	private ShardInstance detach(ShardInstance shardNode) {
		ShardInstance detachedShardNode = new ShardInstance();
		detachedShardNode.setHostName(shardNode.getHostName());
		detachedShardNode.setPort(shardNode.getPort());
		detachedShardNode.setBaseUrl(shardNode.getBaseUrl());
		return detachedShardNode;
	}
	
	private ShardState detach(ShardState shardState) {
		ShardState detachedShardState = new ShardState();
		detachedShardState.setLastIndexedChangeSetCommitTime(shardState.getLastIndexedChangeSetCommitTime());
		detachedShardState.setLastIndexedChangeSetId(shardState.getLastIndexedChangeSetId());
		detachedShardState.setLastIndexedTxCommitTime(shardState.getLastIndexedTxCommitTime());
		detachedShardState.setLastIndexedTxId(shardState.getLastIndexedTxId());
		detachedShardState.setLastUpdated(shardState.getLastUpdated());
		detachedShardState.setMaster(shardState.isMaster());
		detachedShardState.setPropertyBag(shardState.getPropertyBag());
		return detachedShardState;
	}
	
	private <K1 extends Serializable, K2, V> boolean putPutAdd(SimpleCache<K1, Map<K2, Set<V>>> cache, K1 cacheKey, K2 mapKey, V mapValue) {
		Map<K2, Set<V>> map = cache.get(cacheKey);
		if (map == null)
			map = new HashMap<>();
		return this.putAdd(map, mapKey, mapValue);
	}
	
	private <K, V> boolean putAdd(Map<K, Set<V>> map, K key, V value) {
		Set<V> set = map.get(key);
		if (set == null)
			set = new HashSet<>();
		return set.add(value);
	}

}
