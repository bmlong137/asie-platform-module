package com.inteligr8.alfresco.asie.enterprise.bootstrap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEvent;
import org.springframework.extensions.surf.util.AbstractLifecycleBean;
import org.springframework.stereotype.Component;

import com.inteligr8.alfresco.asie.spi.ShardStateService;

/**
 * This is a workaround to a bug with the Alfresco Enterprise Solr purge
 * functionality, letting it fail due to a concurrency exception.  This skips
 * all the fancy stuff and just hard purges the shards.
 */
@Component
public class ShardPurgeOnInitService extends AbstractLifecycleBean {
	
	private final Logger logger = LoggerFactory.getLogger(this.getClass());
	
	@Autowired
	private ShardStateService sss;
	
	@Value("${search.solrShardRegistry.purgeOnInit}")
	private boolean enabled;
	
	@Override
	protected void onBootstrap(ApplicationEvent event) {
		if (this.enabled) {
			this.logger.debug("Purge on initialization is enabled with 'search.solrShardRegistry.purgeOnInit'");
			this.sss.clear();
		}
	}
	
	@Override
	protected void onShutdown(ApplicationEvent event) {
	}

}
