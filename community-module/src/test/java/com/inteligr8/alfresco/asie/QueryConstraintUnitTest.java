package com.inteligr8.alfresco.asie;

import java.util.ArrayList;
import java.util.List;

import org.alfresco.repo.search.impl.parsers.FTSLexer;
import org.alfresco.repo.search.impl.parsers.FTSParser;
import org.alfresco.service.cmr.search.SearchParameters.Operator;
import org.antlr.runtime.ANTLRStringStream;
import org.antlr.runtime.CharStream;
import org.antlr.runtime.CommonTokenStream;
import org.antlr.runtime.RecognitionException;
import org.antlr.runtime.tree.CommonTree;
import org.antlr.runtime.tree.Tree;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;

public class QueryConstraintUnitTest {

	private static final ObjectMapper om = new ObjectMapper();
	
	@BeforeClass
	public static void init() {
		SimpleModule module = new SimpleModule();
		module.addSerializer(Tree.class, new TreeSerializer());
		om.registerModule(module);
	}
	
	@Test
	public void testSingleExactTerm() throws RecognitionException, JsonProcessingException {
		Tree tree = this.parseFts("=@cm:title:test", Operator.AND);
		tree = this.validateChildren(tree, "DISJUNCTION");
		tree = this.validateChildren(tree, "CONJUNCTION");
		tree = this.validateChildren(tree, "DEFAULT");
		tree = this.validateChildren(tree, "EXACT_TERM", "test");
		tree = this.validateChildren(tree, "FIELD_REF", "title");
		this.validate(tree, "PREFIX", "cm");
	}
	
	@Test
	public void testSingleFuzzyTerm() throws RecognitionException, JsonProcessingException {
		Tree tree = this.parseFts("@cm:title:test", Operator.AND);
		tree = this.validateChildren(tree, "DISJUNCTION");
		tree = this.validateChildren(tree, "CONJUNCTION");
		tree = this.validateChildren(tree, "DEFAULT");
		tree = this.validateChildren(tree, "TERM", "test");
		tree = this.validateChildren(tree, "FIELD_REF", "title");
		this.validate(tree, "PREFIX", "cm");
	}
	
	@Test
	public void testSingleFuzzyString() throws RecognitionException, JsonProcessingException {
		Tree tree = this.parseFts("@cm:title:'testing'", Operator.AND);
		tree = this.validateChildren(tree, "DISJUNCTION");
		tree = this.validateChildren(tree, "CONJUNCTION");
		tree = this.validateChildren(tree, "DEFAULT");
		tree = this.validateChildren(tree, "PHRASE", "'testing'");
		tree = this.validateChildren(tree, "FIELD_REF", "title");
		this.validate(tree, "PREFIX", "cm");
	}
	
	@Test
	public void testSingleFuzzyStringDoubleQuotes() throws RecognitionException, JsonProcessingException {
		Tree tree = this.parseFts("cm:title:\"testing\"", Operator.AND);
		tree = this.validateChildren(tree, "DISJUNCTION");
		tree = this.validateChildren(tree, "CONJUNCTION");
		tree = this.validateChildren(tree, "DEFAULT");
		tree = this.validateChildren(tree, "PHRASE", "\"testing\"");
		tree = this.validateChildren(tree, "FIELD_REF", "title");
		this.validate(tree, "PREFIX", "cm");
	}
	
	@Test
	public void testSingleRange() throws RecognitionException, JsonProcessingException {
		Tree tree = this.parseFts("@cm:created:[NOW TO '2025-01-01T00:00:00'>", Operator.AND);
		tree = this.validateChildren(tree, "DISJUNCTION");
		tree = this.validateChildren(tree, "CONJUNCTION");
		tree = this.validateChildren(tree, "DEFAULT");
		tree = this.validateChildren(tree, "RANGE", "INCLUSIVE", "NOW", "'2025-01-01T00:00:00'", "EXCLUSIVE");
		tree = this.validateChildren(tree, "FIELD_REF", "created");
		this.validate(tree, "PREFIX", "cm");
	}
	
	@Test
	public void testTwoTerms() throws RecognitionException, JsonProcessingException {
		Tree tree = this.parseFts("=@cm:title:test1 AND @cm:author:test2", Operator.AND);
		tree = this.validateChildren(tree, "DISJUNCTION");
		List<Tree> trees = this.validateChildren(tree, "CONJUNCTION", 2);
		
		tree = trees.get(0);
		tree = this.validateChildren(tree, "DEFAULT");
		tree = this.validateChildren(tree, "EXACT_TERM", "test1");
		tree = this.validateChildren(tree, "FIELD_REF", "title");
		this.validate(tree, "PREFIX", "cm");
		
		tree = trees.get(1);
		tree = this.validateChildren(tree, "DEFAULT");
		tree = this.validateChildren(tree, "TERM", "test2");
		tree = this.validateChildren(tree, "FIELD_REF", "author");
		this.validate(tree, "PREFIX", "cm");
	}
	
	protected void validate(Tree tree, String text, String... extraValues) {
		Assert.assertNotNull(tree);
		Assert.assertEquals(text, tree.getText());
		Assert.assertEquals(extraValues.length, tree.getChildCount());
		for (int c = 0; c < extraValues.length; c++)
			Assert.assertEquals(extraValues[c], tree.getChild(c).getText());
	}
	
	protected Tree validateChildren(Tree tree, String text, String... extraValues) {
		Assert.assertNotNull(tree);
		Assert.assertEquals(text, tree.getText());
		Assert.assertEquals(extraValues.length + 1, tree.getChildCount());
		for (int c = 0; c < extraValues.length; c++)
			Assert.assertEquals(extraValues[c], tree.getChild(c).getText());
		return tree.getChild(extraValues.length);
	}
	
	protected List<Tree> validateChildren(Tree tree, String text, int count) {
		Assert.assertNotNull(tree);
		Assert.assertEquals(text, tree.getText());
		Assert.assertEquals(count, tree.getChildCount());
		List<Tree> children = new ArrayList<>();
		for (int c = 0; c < tree.getChildCount(); c++)
			children.add(tree.getChild(c));
		return children;
	}
	
	protected Tree parseFts(String ftsQuery, Operator defaultOperator) throws RecognitionException, JsonProcessingException {
        CharStream cs = new ANTLRStringStream(ftsQuery);
        FTSLexer lexer = new FTSLexer(cs);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        FTSParser parser = new FTSParser(tokens);
        parser.setDefaultFieldConjunction(defaultOperator.equals(Operator.AND));
        parser.setMode(defaultOperator.equals(Operator.AND) ? FTSParser.Mode.DEFAULT_CONJUNCTION : FTSParser.Mode.DEFAULT_DISJUNCTION);
        CommonTree tree = (CommonTree) parser.ftsQuery().getTree();
        return tree;
	}

}
