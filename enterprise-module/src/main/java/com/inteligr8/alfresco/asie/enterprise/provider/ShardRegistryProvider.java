package com.inteligr8.alfresco.asie.enterprise.provider;

import org.alfresco.repo.index.shard.ShardRegistry;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

import com.inteligr8.alfresco.asie.Constants;
import com.inteligr8.alfresco.asie.enterprise.EnterpriseConstants;
import com.inteligr8.alfresco.asie.provider.AbstractProvider;

@Configuration
public class ShardRegistryProvider extends AbstractProvider<ShardRegistry> {
	
	/**
	 * This allows for the selection of the primary or first ShardRegistry
	 * registered in the Spring BeanFactory.
	 * 
	 * @return A ShardRegistry.
	 */
	@Bean(Constants.BEAN_SHARD_REGISTRY)
	@Qualifier(Constants.QUALIFIER_ASIE)
	@Scope(ConfigurableBeanFactory.SCOPE_SINGLETON)
	public ShardRegistry selectBean() {
		return this.getPrimaryOrNamed(ShardRegistry.class, EnterpriseConstants.BEAN_SHARD_REGISTRY);
	}

}
