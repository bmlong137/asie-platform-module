package com.inteligr8.alfresco.asie.enterprise.service;

import java.io.Serializable;
import java.util.Collection;

import org.alfresco.repo.index.shard.Shard;
import org.alfresco.repo.index.shard.ShardInstance;
import org.alfresco.repo.index.shard.ShardState;
import org.alfresco.service.cmr.attributes.AttributeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.inteligr8.alfresco.asie.Constants;
import com.inteligr8.alfresco.asie.enterprise.rest.model.NodeInfo;

@Component
public class ShardBackupService {

    private static final String ATTR_BACKUP_NODE = "backupNode";
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    
    @Autowired
    private ShardAnalysisService sas;
	
	@Autowired
	@Qualifier(Constants.QUALIFIER_ASIE)
	private AttributeService attributeService;
	
	@Value("${inteligr8.asie.backup.persistTimeMinutes}")
	private int persistTimeMinutes;
	
	public String fetchNodeId(Collection<ShardState> shardNodes) {
		if (shardNodes.isEmpty())
			return null;
		
		ShardState shardNode0 = shardNodes.iterator().next();
		ShardInstance node0Shard = shardNode0.getShardInstance();
		Shard shard = node0Shard.getShard();
		String shardKey = shard.getFloc().getShardMethod().name() + "~" + shard.getFloc().getNumberOfShards() + "~" + shard.getInstance();
		
		PersistedNode backupNode = (PersistedNode) this.attributeService.getAttribute(Constants.ATTR_ASIE, ATTR_BACKUP_NODE, shardKey);
		this.logger.debug("Found backup node: {}", backupNode);
		
		if (backupNode == null || backupNode.isExpired()) {
			ShardInstance backupShardInstance = this.sas.computeLeadShard(shardNodes);
			backupNode = new PersistedNode(NodeInfo.determineId(backupShardInstance));
			this.attributeService.setAttribute(backupNode, Constants.ATTR_ASIE, ATTR_BACKUP_NODE, shardKey);
		}
		
		return backupNode.getNode();
	}
	
	public void forget() {
		this.attributeService.removeAttribute(Constants.ATTR_ASIE, ATTR_BACKUP_NODE);
	}
	
	public void forget(ShardState shardNode) {
		ShardInstance nodeShard = shardNode.getShardInstance();
		Shard shard = nodeShard.getShard();
		String shardKey = shard.getFloc().getShardMethod().name() + "~" + shard.getFloc().getNumberOfShards() + "~" + shard.getInstance();
		
		this.attributeService.removeAttribute(Constants.ATTR_ASIE, ATTR_BACKUP_NODE, shardKey);
	}
	
	
    
    private class PersistedNode implements Serializable {
		
		private static final long serialVersionUID = 1L;
		
		private final String node;
		private long expireTimeMillis;
		
		PersistedNode(String node) {
			this.node = node;
			this.reset();
		}
		
		void reset() {
			this.expireTimeMillis = System.currentTimeMillis() + persistTimeMinutes * 60L * 1000L;
		}
		
		boolean isExpired() {
			return this.expireTimeMillis < System.currentTimeMillis();
		}
		
		String getNode() {
			return this.node;
		}
		
		@Override
		public String toString() {
			return "node: " + this.node + "; expires in: " + (System.currentTimeMillis() - this.expireTimeMillis) + " ms";
		}
    	
    }

}
