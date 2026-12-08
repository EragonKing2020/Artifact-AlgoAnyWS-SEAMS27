package org.nrabier.algoany.algo_any.cp.constraint;

import java.lang.reflect.Constructor;
import java.util.List;

public class ConstraintBuilder {
	
	@SuppressWarnings("unchecked")
	public static ConstraintTest<?> buildConstraint(List<Class<? extends ConstraintTest<?>>> constraintType) {
		try {
			if (constraintType == null || constraintType.isEmpty()) return null;
			if (constraintType.size() == 1)
				return constraintType.getFirst().getDeclaredConstructor().newInstance();
			Constructor<ConstraintTest<?>>[] constructors = (Constructor<ConstraintTest<?>>[]) constraintType.getFirst().getDeclaredConstructors();
			for (Constructor<ConstraintTest<?>> constructor : constructors) {
				Class<?>[] parameterTypes = constructor.getParameterTypes();
				ConstraintTest<?> constraintUnder = buildConstraint(constraintType.subList(1, constraintType.size()));
				if (parameterTypes.length == 1 && parameterTypes[0].isInstance(constraintUnder))
					return constructor.newInstance(constraintUnder);
			}
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
		return null;
	}
}
