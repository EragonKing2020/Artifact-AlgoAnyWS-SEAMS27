package org.nrabier.algoany.algo_any.results.result_solution;

import org.nrabier.algoany.algo_any.algo.RunningAlgo;
import org.nrabier.algoany.algo_any.limit_time.LimitTime;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgo;

import java.lang.reflect.Constructor;

public class ResultSolutionBuilder {
    @SuppressWarnings("unchecked")
    public static <S extends ResultSolution, RA extends RunningAlgo<?, ?, ?, ?>> S buildResultSolution(Class<S> resultSolutionType, RA runAlgo) {
        try {
            Constructor<S>[] constructors = (Constructor<S>[]) resultSolutionType.getDeclaredConstructors();
            for (Constructor<S> constructor : constructors) {
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                if (parameterTypes.length == 1 && parameterTypes[0].isInstance(runAlgo))
                    return constructor.newInstance(runAlgo);
            }
            return null;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
