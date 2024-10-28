package com.inteligr8.alfresco.asie.provider;

import org.alfresco.service.cmr.attributes.AttributeService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

import com.inteligr8.alfresco.asie.Constants;

@Configuration
public class AttributeServiceProvider {
	
	@Autowired
	private ApplicationContext context;
	
	/**
	 * This allows for the selection of the primary or first AttributeService
	 * registered in the Spring BeanFactory.  OOTB, there are multiple
	 * AttributeService options and you would typically want
	 * 'attributeService`.  But an extension could have a @Primary that we
	 * would want to use instead.
	 * 
	 * @return An AttributeService.
	 */
	@Bean("asieAttributeService")
	@Qualifier(Constants.QUALIFIER_ASIE)
	@Scope(ConfigurableBeanFactory.SCOPE_SINGLETON)
	public AttributeService selectAttributeService() {
		return this.getPrimaryOrNamed(AttributeService.class, "attributeService");
	}
	
	private <T> T getPrimaryOrNamed(Class<T> type, String beanName) {
		ObjectProvider<T> provider = this.context.getBeanProvider(type);
		
		// this will select the primary or if there is just one impl, that one impl
		T t = provider.getIfUnique();
		if (t == null) {
			// this will select the named bean; throwing exception if there is none
			t = this.context.getBean(beanName, type);
		}
		
		return t;
	}

}
