package org.nrabier.algoany.algo_any.gurobi;

import org.nrabier.algoany.algo_any.data.Data;

import java.lang.reflect.Constructor;

public class ModelGurobiBuilder {


    @SuppressWarnings("unchecked")
    public static <M extends ModelGurobi<? super D, ?>, D extends Data> M buildModelGurobi(Class<?> modelType, D data) {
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
