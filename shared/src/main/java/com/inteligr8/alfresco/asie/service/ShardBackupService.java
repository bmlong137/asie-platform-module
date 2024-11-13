package com.inteligr8.alfresco.asie.service;

import java.io.Serializable;

import org.alfresco.service.cmr.attributes.AttributeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.inteligr8.alfresco.asie.Constants;
import com.inteligr8.alfresco.asie.model.ShardSet;
import com.inteligr8.alfresco.asie.model.SolrHost;

@Component
public class ShardBackupService implements com.inteligr8.alfresco.asie.spi.ShardBackupService {

    private static final String ATTR_BACKUP_NODE = "backupNode";
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
	
	@Autowired
	@Qualifier(Constants.QUALIFIER_ASIE)
	private AttributeService attributeService;
	
	@Value("${inteligr8.asie.backup.persistTimeMinutes}")
	private int persistTimeMinutes;
	
	public SolrHost selectNode(ShardSet shardSet, int shardId, SolrHost node) {
		String shardKey = shardSet.getCore() + "-" + shardId;
		
		PersistedNode backupNode = (PersistedNode) this.attributeService.getAttribute(Constants.ATTR_ASIE, ATTR_BACKUP_NODE, shardKey);
		this.logger.debug("Found backup node: {}", backupNode);
		
		if (backupNode == null || backupNode.isExpired()) {
			backupNode = new PersistedNode(node);
			this.attributeService.setAttribute(backupNode, Constants.ATTR_ASIE, ATTR_BACKUP_NODE, shardKey);
		}
		
		return backupNode.getNode();
	}
	
	public void forget() {
		this.attributeService.removeAttribute(Constants.ATTR_ASIE, ATTR_BACKUP_NODE);
	}
	
	public void forget(ShardSet shardSet, int shardId) {
		String shardKey = shardSet.getCore() + "-" + shardId;
		this.attributeService.removeAttribute(Constants.ATTR_ASIE, ATTR_BACKUP_NODE, shardKey);
	}
	
	
    
    private class PersistedNode implements Serializable {
		
		private static final long serialVersionUID = 4105196543023419818L;
		
		private final SolrHost node;
		private long expireTimeMillis;
		
		PersistedNode(SolrHost node) {
			this.node = node;
			this.reset();
		}
		
		void reset() {
			this.expireTimeMillis = System.currentTimeMillis() + persistTimeMinutes * 60L * 1000L;
		}
		
		boolean isExpired() {
			return this.expireTimeMillis < System.currentTimeMillis();
		}
		
		SolrHost getNode() {
			return this.node;
		}
		
		@Override
		public String toString() {
			return "node: " + this.node + "; expires in: " + (System.currentTimeMillis() - this.expireTimeMillis) + " ms";
		}
    	
    }

}
