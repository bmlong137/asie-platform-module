package com.inteligr8.alfresco.asie.compute;

import java.util.List;
import java.util.Set;

import org.alfresco.repo.search.impl.parsers.CMISLexer;
import org.alfresco.repo.search.impl.parsers.CMISParser;
import org.alfresco.service.cmr.search.SearchParameters.Operator;
import org.alfresco.service.cmr.dictionary.DataTypeDefinition;
import org.alfresco.service.cmr.search.SearchService;
import org.alfresco.service.namespace.QName;
import org.antlr.runtime.ANTLRStringStream;
import org.antlr.runtime.CharStream;
import org.antlr.runtime.CommonTokenStream;
import org.antlr.runtime.RecognitionException;
import org.antlr.runtime.tree.CommonTree;
import org.antlr.runtime.tree.Tree;
import org.apache.commons.collections4.SetUtils;
import org.springframework.stereotype.Component;

@Component
public class CmisQueryInspector implements QueryInspector {
	
	private Set<String> supportedLanguages = SetUtils.unmodifiableSet(
			SearchService.LANGUAGE_CMIS_ALFRESCO,
			SearchService.LANGUAGE_CMIS_STRICT,
			SearchService.LANGUAGE_INDEX_CMIS,
			SearchService.LANGUAGE_SOLR_CMIS);
	
	@Override
	public Set<String> getSupportedLanguages() {
		return this.supportedLanguages;
	}
	
	@Override
	public List<QueryValue> findRequiredPropertyValues(String query, Operator defaultOperator, QName property, DataTypeDefinition dataTypeDef) throws RecognitionException {
		Tree tree = this.parseCmis(query, defaultOperator);
		throw new UnsupportedOperationException();
	}
	
	protected Tree parseCmis(String cmisQuery, Operator defaultOperator) throws RecognitionException {
	    CharStream cs = new ANTLRStringStream(cmisQuery);
	    CMISLexer lexer = new CMISLexer(cs);
	    CommonTokenStream tokens = new CommonTokenStream(lexer);
	    CMISParser parser = new CMISParser(tokens);
	    CommonTree tree = (CommonTree) parser.query().getTree();
	    return tree;
	}

}
