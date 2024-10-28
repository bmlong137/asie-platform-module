package com.inteligr8.alfresco.asie.model.core;

import com.inteligr8.solr.model.JsonFormattedResponseRequest;

import jakarta.annotation.Nonnull;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.QueryParam;

public class SummaryRequest extends JsonFormattedResponseRequest<SummaryRequest> {
	
	private static final String ACTION = "summary";
	
	@QueryParam("action")
	@DefaultValue(ACTION)
	@Nonnull
	private String action = ACTION;
	
	@QueryParam("core")
	@Nonnull
	private String core;
	
	@QueryParam("detail")
	private Boolean includeDetails;
	
	@QueryParam("hist")
	private Boolean includeHistogram;
	
	@QueryParam("values")
	private Boolean includeSomeValues;
	
	@QueryParam("reset")
	private Boolean resetStats;
	
	public String getAction() {
		return action;
	}
	
	public void setAction(String action) {
		this.action = action;
	}
	
	public String getCore() {
		return core;
	}
	
	public void setCore(String core) {
		this.core = core;
	}
	
	public SummaryRequest withCore(String core) {
		this.core = core;
		return this;
	}
	
	public Boolean getIncludeDetails() {
		return includeDetails;
	}
	
	public void setIncludeDetails(Boolean includeDetails) {
		this.includeDetails = includeDetails;
	}
	
	public SummaryRequest includeDetails(boolean includeDetails) {
		this.includeDetails = includeDetails;
		return this;
	}
	
	public Boolean getIncludeHistogram() {
		return includeHistogram;
	}
	
	public void setIncludeHistogram(Boolean includeHistogram) {
		this.includeHistogram = includeHistogram;
	}
	
	public SummaryRequest includeHistogram(boolean includeHistogram) {
		this.includeHistogram = includeHistogram;
		return this;
	}
	
	public Boolean getIncludeSomeValues() {
		return includeSomeValues;
	}
	
	public void setIncludeSomeValues(Boolean includeSomeValues) {
		this.includeSomeValues = includeSomeValues;
	}
	
	public SummaryRequest includeSomeValues(boolean includeSomeValues) {
		this.includeSomeValues = includeSomeValues;
		return this;
	}
	
	public Boolean getResetStats() {
		return resetStats;
	}
	
	public void setResetStats(Boolean resetStats) {
		this.resetStats = resetStats;
	}
	
	public SummaryRequest resetStats(boolean resetStats) {
		this.resetStats = resetStats;
		return this;
	}

}
