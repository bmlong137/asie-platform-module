package com.inteligr8.alfresco.asie.compute;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.alfresco.service.cmr.search.SearchParameters;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class QueryInspectorFactory implements InitializingBean {
	
	@Autowired
	private List<QueryInspector> inspectors;
	
	private Map<String, QueryInspector> languageInspectorMap = new HashMap<>();
	
	@Override
	public void afterPropertiesSet() throws Exception {
		for (QueryInspector inspector : this.inspectors) {
			for (String language : inspector.getSupportedLanguages())
				this.languageInspectorMap.put(language, inspector);
		}
	}
	
	public QueryInspector selectQueryInspector(SearchParameters searchParams) {
		return this.languageInspectorMap.get(searchParams.getLanguage());
	}

}
