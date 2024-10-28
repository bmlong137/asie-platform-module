package com.inteligr8.alfresco.asie.enterprise.rest;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.extensions.webscripts.WebScriptException;
import org.springframework.extensions.webscripts.WebScriptRequest;
import org.springframework.extensions.webscripts.WebScriptResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import com.inteligr8.alfresco.asie.compute.SolrShardEnumeratedHashTable;
import com.inteligr8.alfresco.asie.compute.SolrShardHashTable;
import com.inteligr8.alfresco.asie.compute.SolrShardNumericHashTable;
import com.inteligr8.alfresco.asie.service.SolrShardHashService;

@Component(value = "webscript.com.inteligr8.alfresco.asie.enterprise.sampleHashes.get")
public class GetSampleHashesWebScript extends AbstractAsieEnterpriseWebScript {
    
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    
    @Autowired
    private SolrShardHashService sshs;

    @Override
    public void executeAuthorized(WebScriptRequest req, WebScriptResponse res) throws IOException {
		this.logger.trace("execute()");
		
		int shards = this.getRequiredPathParameter(req, "shards", Integer.class);
		Integer max = this.getOptionalQueryParameter(req, "max", Integer.class);
		Integer min = this.getOptionalQueryParameter(req, "min", Integer.class);
		List<String> values = this.getOptionalQueryParameterAsList(req);
		this.validateParameters(min, max, values);
		
		Map<String, Integer> forward = new HashMap<>();
		Map<Integer, Collection<? extends Object>> reverse = new HashMap<>();
		
		SolrShardHashTable<?> table = null;
		if (max != null && min != null) {
			table = new SolrShardNumericHashTable(shards, this.sshs).build(min, max);
			for (int i = min; i <= max; i++)
				forward.put(String.valueOf(i), table.hashForward(i));
		} else if (values != null) {
			table = new SolrShardEnumeratedHashTable(shards, this.sshs).build(values);
			for (String value : values)
				forward.put(value, table.hashForward(value));
		}
		
		for (int s = 0; s < shards; s++) {
			Set<?> vs = table.hashReverse(s);
			if (vs != null && !vs.isEmpty()) {
				reverse.put(s, vs);
			} else {
				reverse.put(s, Collections.emptyList());
			}
		}
		
		Map<String, Map<?, ?>> response = new HashMap<>();
		response.put("forward", forward);
		response.put("reverse", reverse);

		res.setContentType(MediaType.APPLICATION_JSON_VALUE);
		res.setContentEncoding("utf-8");
		this.getObjectMapper().writeValue(res.getWriter(), response);
    }
    
    private List<String> getOptionalQueryParameterAsList(WebScriptRequest req) {
		String valuesStr = this.getOptionalQueryParameter(req, "values");
		if (valuesStr == null)
			return null;
		
		String[] values = valuesStr.trim().split("[ ]*[,|][ ]*");
		return Arrays.asList(values);
    }
    
    private void validateParameters(Integer min, Integer max, List<String> values) {
		if (max != null && min != null) {
			if (min > max)
				throw new WebScriptException(HttpStatus.BAD_REQUEST.value(), "The `min` parameter value may not be greater than the `max` parameter value");
		} else if (values != null) {
		} else {
			throw new WebScriptException(HttpStatus.BAD_REQUEST.value(), "Either `min`/`max` or `values` query parameter is required");
		}
    }
    
}
