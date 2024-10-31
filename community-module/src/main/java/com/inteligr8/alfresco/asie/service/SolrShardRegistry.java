package com.inteligr8.alfresco.asie.service;

import java.io.Serializable;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.Map.Entry;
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
import org.alfresco.repo.search.impl.QueryParserUtils;
import org.alfresco.repo.search.impl.parsers.AlfrescoFunctionEvaluationContext;
import org.alfresco.repo.search.impl.parsers.CMISLexer;
import org.alfresco.repo.search.impl.parsers.FTSLexer;
import org.alfresco.repo.search.impl.parsers.FTSParser;
import org.alfresco.repo.search.impl.parsers.FTSQueryParser;
import org.alfresco.repo.search.impl.querymodel.Conjunction;
import org.alfresco.repo.search.impl.querymodel.Constraint;
import org.alfresco.repo.search.impl.querymodel.Disjunction;
import org.alfresco.repo.search.impl.querymodel.FunctionalConstraint;
import org.alfresco.repo.search.impl.querymodel.QueryEngine;
import org.alfresco.repo.search.impl.querymodel.QueryModelFactory;
import org.alfresco.repo.search.impl.querymodel.QueryOptions;
import org.alfresco.repo.search.impl.querymodel.QueryOptions.Connective;
import org.alfresco.repo.search.impl.querymodel.impl.BaseConstraint;
import org.alfresco.repo.search.impl.querymodel.impl.lucene.LuceneQueryBuilderComponent;
import org.alfresco.service.cmr.attributes.AttributeService;
import org.alfresco.service.cmr.attributes.AttributeService.AttributeQueryCallback;
import org.alfresco.service.cmr.dictionary.DictionaryService;
import org.alfresco.service.cmr.search.SearchParameters;
import org.alfresco.service.cmr.search.SearchParameters.Operator;
import org.alfresco.service.cmr.search.SearchService;
import org.alfresco.service.namespace.NamespaceService;
import org.alfresco.service.namespace.QName;
import org.antlr.runtime.ANTLRStringStream;
import org.antlr.runtime.CharStream;
import org.antlr.runtime.CommonTokenStream;
import org.antlr.runtime.tree.CommonTree;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEvent;
import org.springframework.extensions.surf.util.AbstractLifecycleBean;
import org.springframework.stereotype.Component;

import com.inteligr8.alfresco.asie.Constants;
import com.inteligr8.alfresco.asie.model.Node;
import com.inteligr8.alfresco.asie.model.ShardSet;

@Component
public class SolrShardRegistry extends AbstractLifecycleBean implements ShardRegistry {
	
	private final Logger logger = LoggerFactory.getLogger(this.getClass());
	private final Pattern coreShardPattern = Pattern.compile("(.+)-[0-9]+");
	
	@Autowired
	private ShardStateService sss;
	
	@Autowired
	@Qualifier(Constants.QUALIFIER_ASIE)
	private AttributeService attrService;
	
	@Autowired
	private NamespaceService namespaceService;
	
	@Autowired
	@Qualifier(Constants.BEAN_SHARD_STATE_CACHE)
	private SimpleCache<ShardInstance, ShardState> onlineShardCache;
	
	@Autowired
	@Qualifier(Constants.BEAN_OFFILINE_SHARD_STATE_CACHE)
	private SimpleCache<ShardInstance, ShardState> offlineShardCache;
	
	@Autowired
	@Qualifier(Constants.BEAN_CORE_EXPLICIT_CACHE)
	private SimpleCache<String, QName> coreExplicitIdCache;
	
	@Autowired
	@Qualifier(Constants.BEAN_FLOC_CACHE)
	private SimpleCache<Floc, Boolean> flocCache;
	
	@Value("${inteligr8.asie.registerUnknownShardOffline}")
	private boolean registerOffline;
	
	@Value("${inteligr8.asie.offlineIdleShardInSeconds}")
	private int offlineIdleShardInSeconds;
	
	@Value("${inteligr8.asie.forgetOfflineShardInSeconds}")
	private int forgetOfflineShardInSeconds;
	
	@Override
	protected void onBootstrap(ApplicationEvent event) {
		this.attrService.getAttributes(new AttributeQueryCallback() {
			@Override
			public boolean handleAttribute(Long id, Serializable value, Serializable[] keys) {
				switch ((String) keys[2]) {
					case Constants.ATTR_STATE:
						ShardState shardNodeState = (ShardState) value;
						ShardInstance shardNode = shardNodeState.getShardInstance();
						cacheShard(shardNode, shardNodeState, (String) keys[1]);
						
						if (ShardMethodEnum.EXPLICIT_ID.toString().equals(shardNodeState.getPropertyBag().get("shard.method"))) {
							String coreName = shardNode.getShard().getFloc().getPropertyBag().get("coreName");
							if (coreName != null && !coreExplicitIdCache.contains(coreName)) {
								String property = shardNodeState.getPropertyBag().get("shard.key");
								QName propertyQname = QName.createQName(property, namespaceService);
								
								logger.debug("Mapping core to explicit ID: {} => {}", coreName, propertyQname);
								coreExplicitIdCache.put(coreName, propertyQname);
							}
						}
						
						return true;
					default:
						return true;
						
				}
			}
		}, Constants.ATTR_ASIE_NODES);
	}
	
	@Override
	protected void onShutdown(ApplicationEvent event) {
	}
	
	protected void cacheShard(ShardInstance shardNode, ShardState shardNodeState, String nodeId) {
		SimpleCache<ShardInstance, ShardState> shardCache = this.onlineShardCache;
		ShardState cachedShardNodeState = this.onlineShardCache.get(shardNode);
		if (cachedShardNodeState == null) {
			cachedShardNodeState = this.offlineShardCache.get(shardNode);
			shardCache = this.offlineShardCache;
		}
		
		if (cachedShardNodeState == null) {
			Boolean online = (Boolean) this.attrService.getAttribute(Constants.ATTR_ASIE_NODES, nodeId, Constants.ATTR_ONLINE);
			if (online != null) {
				if (online.booleanValue()) {
					this.onlineShardCache.put(shardNode, cachedShardNodeState);
				} else {
					this.offlineShardCache.put(shardNode, cachedShardNodeState);
				}
			} else {
				if (this.registerOffline) {
					this.offlineShardCache.put(shardNode, cachedShardNodeState);
				} else {
					this.onlineShardCache.put(shardNode, cachedShardNodeState);
				}
			}
		} else if (cachedShardNodeState.getLastIndexedTxId() < shardNodeState.getLastIndexedTxId()) {
			shardCache.put(shardNode, shardNodeState);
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
		Matcher matcher = coreShardPattern.matcher(coreShardName);
		if (!matcher.matches())
			return null;
		return matcher.group(1);
	}
	
	@Override
	public void registerShardState(ShardState shardNodeState) {
		ShardInstance shardNode = shardNodeState.getShardInstance();
		Node node = new Node(shardNode);
		this.fixFlocPropertyBag(shardNodeState);
		this.cacheShard(shardNode, shardNodeState, node.getId());
	}
	
	@Override
	public Map<Floc, Map<Shard, Set<ShardState>>> getFlocs() {
		Map<Floc, Map<Shard, Set<ShardState>>> flocs = new HashMap<>();
		
		for (ShardInstance shardNode : this.onlineShardCache.getKeys()) {
			Floc floc = shardNode.getShard().getFloc();
			
			Map<Shard, Set<ShardState>> shards = flocs.get(floc);
			if (shards == null)
				flocs.put(floc, shards = new HashMap<>());
			
			Set<ShardState> shardNodeStates = shards.get(shardNode.getShard());
			if (shardNodeStates == null)
				shards.put(shardNode.getShard(), shardNodeStates = new HashSet<>());
			
			ShardState shardNodeState = this.onlineShardCache.get(shardNode);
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
		
		for (ShardInstance shardNode : this.onlineShardCache.getKeys()) {
			ShardState shardNodeState = this.onlineShardCache.get(shardNode);
			if (shardNodeState.getLastUpdated() < onlineExpired) {
				this.logger.warn("Taking shard offline: {}", shardNode);
				this.onlineShardCache.remove(shardNode);
				this.offlineShardCache.put(shardNode, shardNodeState);
			}
		}

		for (ShardInstance shardNode : this.offlineShardCache.getKeys()) {
			ShardState shardNodeState = this.offlineShardCache.get(shardNode);
			if (shardNodeState.getLastUpdated() < offlineExpired) {
				this.logger.info("Forgetting about already offline shard: {}", shardNode);
				this.offlineShardCache.remove(shardNode);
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
		
		for (ShardInstance shardNode : this.onlineShardCache.getKeys()) {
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
		for (Floc floc : this.flocCache.getKeys()) {
			Set<Integer> shardIds = new HashSet<>();
			
			switch (floc.getShardMethod()) {
				case EXPLICIT_ID:
					String property = floc.getPropertyBag().get("shard.key");
					// check filters and other parameters
					if (searchParameters.getQuery() != null) {
						SearchTerm term = this.extractPropertySearchTeam(searchParameters, property);
						if (term != null && term.operator.equals("=")) {
							try {
								shardIds.add(Integer.parseInt(term.value));
							} catch (NumberFormatException nfe) {
								// skip
							}
						}
					}
					break;
			}
		}
		searchParameters.get
		// TODO Auto-generated method stub
		return null;
	}
	
	private SearchTerm extractPropertySearchTeam(SearchParameters searchParameters, String property) {
		switch (searchParameters.getLanguage()) {
			case SearchService.LANGUAGE_CMIS_ALFRESCO:
			case SearchService.LANGUAGE_CMIS_STRICT:
			case SearchService.LANGUAGE_INDEX_CMIS:
			case SearchService.LANGUAGE_SOLR_CMIS:
				return this.extractCmisPropertySearchTerm(searchParameters, property, "=");
			case SearchService.LANGUAGE_FTS_ALFRESCO:
			case SearchService.LANGUAGE_INDEX_ALFRESCO:
			case SearchService.LANGUAGE_INDEX_FTS_ALFRESCO:
			case SearchService.LANGUAGE_LUCENE:
			case SearchService.LANGUAGE_SOLR_ALFRESCO:
			case SearchService.LANGUAGE_SOLR_FTS_ALFRESCO:
				return this.extractFtsPropertySearchTerm(searchParameters, "=@" + property);
			default:
				return null;
		}
	}
	
	@Autowired
	private QueryEngine queryEngine;
	
	@Autowired
	private DictionaryService dictionaryService;
	
	private SearchTerm extractFtsPropertySearchTerm(SearchParameters searchParameters, String field) {
		// TODO include filter and other possible constraints
		
		if (searchParameters.getQuery() == null)
			return null;

        CharStream cs = new ANTLRStringStream(searchParameters.getQuery());
        FTSLexer lexer = new FTSLexer(cs);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        FTSParser parser = new FTSParser(tokens);
        parser.setDefaultFieldConjunction(searchParameters.getDefaultFTSOperator().equals(Operator.AND));
        parser.setMode(searchParameters.getDefaultFTSOperator().equals(Operator.AND) ? FTSParser.Mode.DEFAULT_CONJUNCTION : FTSParser.Mode.DEFAULT_DISJUNCTION);
        CommonTree ftsNode = (CommonTree) parser.ftsQuery().getTree();
	}
	
	private SearchTerm extractCmisPropertySearchTerm(SearchParameters searchParameters, String field, String operator) {
		// TODO include filter and other possible constraints
		
		if (searchParameters.getQuery() == null)
			return null;

        CharStream cs = new ANTLRStringStream(searchParameters.getQuery());
		CMISLexer lexer = new CMISLexer();
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        FTSParser parser = new FTSParser(tokens);
        parser.setDefaultFieldConjunction(searchParameters.getDefaultFTSOperator().equals(Operator.AND));
        parser.setMode(searchParameters.getDefaultFTSOperator().equals(Operator.AND) ? FTSParser.Mode.DEFAULT_CONJUNCTION : FTSParser.Mode.DEFAULT_DISJUNCTION);
        CommonTree ftsNode = (CommonTree) parser.ftsQuery().getTree();
	}
	
	
	
	private class SearchTerm {
		
		private String field;
		private String operator;
		private String value;
		
	}

}
