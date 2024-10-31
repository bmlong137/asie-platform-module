package com.inteligr8.alfresco.asie.provider;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

public abstract class AbstractProvider<T> {
	
	@Autowired
	private ApplicationContext context;
	
	public abstract T selectBean();
	
	protected <U extends T> U getPrimaryOrNamed(Class<U> type, String beanName) {
		ObjectProvider<U> provider = this.context.getBeanProvider(type);
		
		// this will select the primary or if there is just one impl, that one impl
		U u = provider.getIfUnique();
		if (u == null) {
			// this will select the named bean; throwing exception if there is none
			u = this.context.getBean(beanName, type);
		}
		
		return u;
	}
	
	protected <U extends T> U getPrimary(Class<U> type) {
		ObjectProvider<U> provider = this.context.getBeanProvider(type);
		
		// this will select the primary or if there is just one impl, that one impl
		return provider.getObject();
	}

}
