package org.nrabier.algoany.algo_any.preprocessing;

import org.nrabier.algoany.algo_any.cp.strategy.Strategy;
import org.nrabier.algoany.algo_any.cp.strategy.StrategyDefaultChoco;
import org.nrabier.algoany.algo_any.data.Data;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;

import java.lang.reflect.Constructor;
import java.util.List;

public class PreprocessorBuilder {

    public static <D extends Data, WS extends ResultSolution> Preprocessor<?, ?, ?, ?, ?, ?, ?> buildPreprocessor(List<Class<? extends Preprocessor<?, ?, ?, ?, ?, ?, ?>>> preprocessorTypes, D data, WS warmStart) {
        if (preprocessorTypes == null) return null;
        Preprocessor<?, ?, ?, ?, ?, ?, ?> preprocessor = null;
        for (Class<? extends Preprocessor<?, ?, ?, ?, ?, ?, ?>> t : preprocessorTypes) {
            preprocessor = buildSinglePreprocessor(t, preprocessor, data, warmStart);
        }
        return preprocessor;
    }

    protected static <D extends Data, WS extends ResultSolution> Preprocessor<?, ?, ?, ?, ?, ?, ?> buildSinglePreprocessor(Class<? extends Preprocessor<?, ?, ?, ?, ?, ?, ?>> t, Preprocessor<?, ?, ?, ?, ?, ?, ?> preprocessorBefore, D data, WS warmStart) {
        try {
            Constructor<Preprocessor<?, ?, ?, ?, ?, ?, ?>>[] constructors = (Constructor<Preprocessor<?, ?, ?, ?, ?, ?, ?>>[]) t.getDeclaredConstructors();
            for (Constructor<Preprocessor<?, ?, ?, ?, ?, ?, ?>> constructor : constructors) {
                //System.out.println(constructor);
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                if (preprocessorBefore == null && parameterTypes.length == 2 && parameterTypes[0].isInstance(data) && (warmStart == null || parameterTypes[1].isInstance(warmStart))) {
                    return constructor.newInstance(data, warmStart);
                } else if (preprocessorBefore != null && parameterTypes.length == 1 && parameterTypes[0].isInstance(preprocessorBefore)) {
                    return constructor.newInstance(preprocessorBefore);
                }
            }
            //System.err.println("No constructor found for " + t.getSimpleName() + " with data " + data.getClass().getSimpleName() + " and warmStart " + warmStart.getClass().getSimpleName());
            throw new RuntimeException("No constructor found for " + t.getSimpleName() + " with data " + data.getClass().getSimpleName() + " and warmStart " + warmStart.getClass().getSimpleName());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
