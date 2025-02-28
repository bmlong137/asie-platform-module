package com.inteligr8.alfresco.asie;

import org.junit.jupiter.api.Assertions;

public class AssertionUtil {
	
	public static <T> T assertNotNull(T obj) {
		Assertions.assertNotNull(obj);
		return obj;
	}
	
	public static <T> T assertNotNull(T obj, String message) {
		Assertions.assertNotNull(obj, message);
		return obj;
	}
	
	public static void assertType(Object obj, Class<?> type) {
		Assertions.assertNotNull(obj);
		Assertions.assertEquals(type, obj.getClass());
	}
	
	public static void assertType(Object obj, Class<?> type, String message) {
		Assertions.assertNotNull(obj, message);
		Assertions.assertEquals(type, obj.getClass(), message);
	}

}
