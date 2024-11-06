package com.inteligr8.alfresco.asie;

public interface Constants {
	
	static final String NAMESPACE_ASIE = "http://inteligr8.com/alfresco/asie";
	
	static final String QUALIFIER_ASIE = "asie";

	// OOTB
	static final String BEAN_SHARD_STATE_CACHE = "shardStateCache";
	static final String BEAN_SHARD_GUID_CACHE = "shardToGuidCache";

	static final String BEAN_OFFILINE_SHARD_STATE_CACHE = "offlineShardStateCache";
	static final String BEAN_CORE_EXPLICIT_CACHE = "coreExplicitIdCache";
	static final String BEAN_OBJECT_MAPPER = "asie.ObjectMapper";
	static final String BEAN_ATTRIBUTE_SERVICE = "asie.AttributeService";
	static final String BEAN_SHARD_REGISTRY = "asie.ShardRegistry";

	static final String ATTR_ASIE = "inteligr8.asie";
	static final String ATTR_ASIE_NODE_SHARD = "inteligr8.asie.nodeShard";
	static final String ATTR_STATE = "state";
	static final String ATTR_ONLINE = "online";
	static final String ATTR_UNLOADED = "unloadedNode.cores";

}
