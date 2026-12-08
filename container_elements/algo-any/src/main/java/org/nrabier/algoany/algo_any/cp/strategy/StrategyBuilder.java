package org.nrabier.algoany.algo_any.cp.strategy;

import java.lang.reflect.Constructor;
import java.util.List;


public class StrategyBuilder {
	
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public static Strategy<?, ?> buildStrategy(List<Class<? extends Strategy<?, ?>>> strategyType) {
		try {
			if (strategyType == null || strategyType.isEmpty()) return new StrategyDefaultChoco();
			if (strategyType.size() == 1)
				return strategyType.getFirst().getDeclaredConstructor().newInstance();
			Constructor<Strategy<?, ?>>[] constructors = (Constructor<Strategy<?, ?>>[]) strategyType.getFirst().getDeclaredConstructors();
			for (Constructor<Strategy<?, ?>> constructor : constructors) {
				Class<?>[] parameterTypes = constructor.getParameterTypes();
				Strategy<?, ?> stratUnder = buildStrategy(strategyType.subList(1, strategyType.size()));
				if (parameterTypes.length == 1 && parameterTypes[0].isInstance(stratUnder))
					return constructor.newInstance(stratUnder);
			}
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
		return null;
	}
	
}
