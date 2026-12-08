package org.nrabier.algoany.algo_any.cp.model;

import org.nrabier.algoany.algo_any.cp.strategy.Strategy;
import org.nrabier.algoany.algo_any.data.Data;

import java.lang.reflect.Constructor;

public class ModelTestBuilder {
	
	
	@SuppressWarnings("unchecked")
	public static <D extends Data, M extends ModelTest<? super D>> M buildModelTest(Class<?> modelType, D data) {
		try {
			for (Constructor<?> constructor : modelType.getConstructors()) {
				Class<?>[] parameterTypes = constructor.getParameterTypes();
				if (parameterTypes.length == 1 && parameterTypes[0].isInstance(data))
					return (M) constructor.newInstance(data);
			}
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
		return null;
	}
}
