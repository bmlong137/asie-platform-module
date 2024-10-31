package com.inteligr8.alfresco.asie.provider;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.inteligr8.alfresco.asie.Constants;

@Configuration
public class ObjectMapperProvider {
	
	@Bean(Constants.BEAN_OBJECT_MAPPER)
	@Qualifier(Constants.QUALIFIER_ASIE)
	@Scope(ConfigurableBeanFactory.SCOPE_SINGLETON)
	public ObjectMapper createObjectMapper() {
		ObjectMapper om = new ObjectMapper();
		om.registerModule(new JavaTimeModule());
    	om.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
		return om;
	}

}
