package com.inteligr8.alfresco.asie.compute;

import java.util.List;
import java.util.Set;

import org.alfresco.service.cmr.dictionary.DataTypeDefinition;
import org.alfresco.service.cmr.search.SearchParameters.Operator;
import org.alfresco.service.namespace.QName;
import org.antlr.runtime.RecognitionException;

public interface QueryInspector {
	
	Set<String> getSupportedLanguages();
	
	List<QueryValue> findRequiredPropertyValues(String query, Operator defaultOperator, QName property, DataTypeDefinition dataTypeDef) throws RecognitionException;
	
	
	
	public interface QueryValue {
		
	}
	
	public class QuerySingleValue<T> implements QueryValue {
		
		private T value;
		
		public QuerySingleValue(T value) {
			this.value = value;
		}
		
		public T getValue() {
			return value;
		}
		
		@Override
		public String toString() {
			return this.value.toString();
		}
		
	}
	
	public class QueryRangeValue<T> implements QueryValue {
		
		private boolean includeStart;
		private T start;
		private boolean includeEnd;
		private T end;
		
		public QueryRangeValue(boolean includeStart, T start, boolean includeEnd, T end) {
			this.includeStart = includeStart;
			this.start = start;
			this.includeEnd = includeEnd;
			this.end = end;
		}
		
		public boolean isIncludeStart() {
			return includeStart;
		}
		
		public boolean isIncludeEnd() {
			return includeEnd;
		}
		
		public T getStart() {
			return start;
		}
		
		public T getEnd() {
			return end;
		}
		
	}

}
