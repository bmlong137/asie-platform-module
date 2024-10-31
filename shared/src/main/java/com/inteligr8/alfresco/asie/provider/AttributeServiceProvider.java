package com.inteligr8.alfresco.asie.provider;

import org.alfresco.service.cmr.attributes.AttributeService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

import com.inteligr8.alfresco.asie.Constants;

@Configuration
public class AttributeServiceProvider extends AbstractProvider<AttributeService> {
	
	/**
	 * This allows for the selection of the primary or first AttributeService
	 * registered in the Spring BeanFactory.  OOTB, there are multiple
	 * AttributeService options and you would typically want
	 * 'attributeService`.  But an extension could have a @Primary that we
	 * would want to use instead.
	 * 
	 * @return An AttributeService.
	 */
	@Bean(Constants.BEAN_ATTRIBUTE_SERVICE)
	@Qualifier(Constants.QUALIFIER_ASIE)
	@Scope(ConfigurableBeanFactory.SCOPE_SINGLETON)
	public AttributeService selectBean() {
		return this.getPrimaryOrNamed(AttributeService.class, "attributeService");
	}

}
