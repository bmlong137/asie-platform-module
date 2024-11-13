package com.inteligr8.alfresco.asie;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;

public class SimpleCaster {
	
	public static <T> T transform(String str, Class<T> returnType) {
		if (str == null)
			return null;
		
		if (returnType.isAssignableFrom(String.class)) {
			@SuppressWarnings("unchecked")
			T t = (T) str;
			return t;
		}
		
		try {
			Constructor<T> constructor = returnType.getConstructor(String.class);
			return constructor.newInstance(str);
		} catch (NoSuchMethodException | IllegalAccessException | InstantiationException | InvocationTargetException e) {
			// suppress
		}
		
		for (String staticMethod : Arrays.asList("from", "valueOf")) {
			try {
				return invoke(returnType, staticMethod, str);
			} catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
				// suppress
			}
		}
		
		throw new IllegalArgumentException();
	}

	private static <T> T invoke(Class<T> returnType, String staticMethodName, Object... arguments) throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
		Method method = returnType.getDeclaredMethod(staticMethodName, String.class);
		if (!returnType.isAssignableFrom(method.getReturnType()))
			throw new NoSuchMethodException();
		
		@SuppressWarnings("unchecked")
		T t = (T) method.invoke(null, arguments);
		return t;
	}	

}
