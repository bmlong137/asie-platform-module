package com.inteligr8.alfresco.asie.api;

import java.net.MalformedURLException;

import org.junit.jupiter.api.BeforeAll;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.inteligr8.alfresco.asie.AsieClient;

public class AbstractApiUnitTest {
	
	protected Logger logger = LoggerFactory.getLogger(this.getClass());
	
	protected static AsieClient client;
	protected static String defaultCore = "alfresco";
	
	@BeforeAll
	private static void init() throws MalformedURLException {
		client = new AsieClient("localhost");
	}

}
