package com.inteligr8.alfresco.asie.service;

import org.alfresco.service.cmr.attributes.AttributeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import com.inteligr8.alfresco.asie.Constants;

@Component
public class ShardStateService implements com.inteligr8.alfresco.asie.spi.ShardStateService {
	
	@Autowired
	@Qualifier(Constants.QUALIFIER_ASIE)
	private AttributeService attrService;
	
	@Autowired
	private SolrShardRegistry shardRegistry;
	
	@Override
	public void clear() {
		this.shardRegistry.purge();
	}

}
