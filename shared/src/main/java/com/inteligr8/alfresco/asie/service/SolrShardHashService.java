package com.inteligr8.alfresco.asie.service;

import java.nio.charset.Charset;
import java.util.regex.Matcher;

import org.alfresco.error.AlfrescoRuntimeException;
import org.alfresco.service.cmr.repository.NodeRef;
import org.alfresco.service.cmr.repository.NodeService;
import org.alfresco.service.namespace.NamespaceService;
import org.alfresco.service.namespace.QName;
import org.apache.commons.codec.digest.MurmurHash3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.inteligr8.alfresco.asie.model.ShardSet;

@Component
public class SolrShardHashService {
	
	private final Charset charset = Charset.forName("utf-8");
	private final Logger logger = LoggerFactory.getLogger(this.getClass());
	
	@Autowired
	private NamespaceService namespaceService;
	
	@Autowired
	private NodeService nodeService;
	
	public int hash(Object obj, int shardCount) {
		String str = obj.toString();
		byte[] bytes = str.getBytes(this.charset);
		
		// From ASIE source:
		// Math.abs(Hash.murmurhash3_x86_32(shardBy, 0, shardBy.length(), 66)) % shardCount
		
		// Using Apache Commons Codec:
		MurmurHash3.IncrementalHash32x86 hash = new MurmurHash3.IncrementalHash32x86();
		hash.start(66);
		hash.add(bytes, 0, bytes.length);
		return Math.abs(hash.end()) % shardCount;
	}
	
	/**
	 * @param shardset A ShardSet.
	 * @param nodeDbId The numeric database ID of an ACS node.
	 * @return A shard instance from 0 to 1 less than the number of shards; -1 if unable to hash.
	 */
	public int computeShardInstanceId(ShardSet shardset, long nodeDbId) {
		NodeRef nodeRef = this.nodeService.getNodeRef(nodeDbId);
		if (nodeRef == null)
			throw new AlfrescoRuntimeException("The node " + nodeDbId + " does not exist");
		return this.computeShardInstanceId(shardset, nodeRef);
	}

	/**
	 * @param shardset A ShardSet.
	 * @param nodeRef A reference to an ACS node.
	 * @return A shard instance from 0 to 1 less than the number of shards; -1 if unable to hash.
	 */
	public int computeShardInstanceId(ShardSet shardset, NodeRef nodeRef) {
		switch (shardset.getMethod()) {
			case PROPERTY:
				QName hashableProperty = QName.createQName(shardset.getPrefixedProperty(), this.namespaceService);
				Object fullPropertyValue = this.nodeService.getProperty(nodeRef, hashableProperty);
				if (fullPropertyValue == null) {
					this.logger.debug("Unable to determine shard instance ID because property does not exist on node: {}: {}", nodeRef, hashableProperty);
					return -1;
				}
				
				this.logger.trace("Discovered node property for sharding: {} => {}", nodeRef, fullPropertyValue);
				String hashableValue = fullPropertyValue.toString();
				if (shardset.getRegex() != null) {
					Matcher matcher = shardset.getRegex().matcher(hashableValue);
					if (!matcher.find()) {
						this.logger.debug("Unable to determine shard instance ID because regex pattern doesn't match the hashing property value: {}: {}: {}", nodeRef, shardset.getRegex(), hashableValue);
						return -1;
					}
					hashableValue = matcher.group(1);
					this.logger.trace("Extracted shardable value from node: {}: {} => {}", nodeRef, fullPropertyValue, hashableValue);
				}
				
				int shardHash = this.hash(hashableValue, shardset.getShards().intValue());
				this.logger.debug("Hash shardable value to shard instance ID: {}: {} => {}", nodeRef, hashableValue, shardHash);
				return shardHash;
			default:
				this.logger.trace("Unable to determine shard instance ID due to shard method: {}", shardset.getMethod());
				return -1;
		}
	}

}
