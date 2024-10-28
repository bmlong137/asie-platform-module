package com.inteligr8.alfresco.asie.enterprise.bootstrap;

import org.alfresco.service.cmr.attributes.AttributeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEvent;
import org.springframework.extensions.surf.util.AbstractLifecycleBean;
import org.springframework.stereotype.Component;

import com.inteligr8.alfresco.asie.Constants;

/**
 * This is a workaround to a bug with the Alfresco Enterprise Solr purge
 * functionality, letting it fail due to a concurrency exception.  This skips
 * all the fancy stuff and just hard purges the shards.
 */
@Component
public class ShardPurgeService extends AbstractLifecycleBean {
	
	private final Logger logger = LoggerFactory.getLogger(this.getClass());
	
	@Autowired
	@Qualifier(Constants.QUALIFIER_ASIE)
	private AttributeService attributeService;
	
	@Value("${search.solrShardRegistry.purgeOnInit}")
	private boolean enabled;
	
	@Override
	protected void onBootstrap(ApplicationEvent event) {
		this.logger.info("Using workaround for Alfresco Enterprise Solr ShardRegistry purge");
		this.attributeService.removeAttributes(Constants.ATTR_SHARD_STATE);
		this.attributeService.removeAttributes(Constants.ATTR_SHARD_SUBSCRIPTION);
		this.attributeService.removeAttributes(Constants.ATTR_ASIE);
	}
	
	@Override
	protected void onShutdown(ApplicationEvent event) {
		// nothing to do
	}

}
