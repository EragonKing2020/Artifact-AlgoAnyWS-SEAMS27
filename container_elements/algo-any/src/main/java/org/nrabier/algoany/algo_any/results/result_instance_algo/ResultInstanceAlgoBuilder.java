package org.nrabier.algoany.algo_any.results.result_instance_algo;

import java.lang.reflect.Constructor;

import org.nrabier.algoany.algo_any.algo.RunningAlgo;
import org.nrabier.algoany.algo_any.limit_time.LimitTime;
import org.nrabier.algoany.algo_any.preprocessing.Preprocessor;
import org.nrabier.algoany.algo_any.results.result_solution.IFuncCreateResultSolution;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolutionBuilder;
import org.nrabier.algoany.algo_any.warm_start.WarmStartBuilder;

public class ResultInstanceAlgoBuilder {

	@SuppressWarnings("unchecked")
	public static <S extends ResultSolution, RA extends RunningAlgo<?, ?, ?, ?>, RI extends ResultInstanceAlgo<?, S, RA>> RI buildResultInstanceAlgo(Class<RI> resultInstanceAlgoType, Class<S> resultSolutionType, RA runAlgo, LimitTime limitTime, WarmStartBuilder warmStartBuilder, Preprocessor<?, ?, ?, ?, ?, ?, ?> preprocessor) {
		try {
			Constructor<RI>[] constructors = (Constructor<RI>[]) resultInstanceAlgoType.getDeclaredConstructors();
			IFuncCreateResultSolution<S, RA> funcCreateResSol = resultSolutionType == null? null: (runAlgo1 -> ResultSolutionBuilder.buildResultSolution(resultSolutionType, runAlgo1));
			for (Constructor<RI> constructor : constructors) {
				Class<?>[] parameterTypes = constructor.getParameterTypes();
				if (funcCreateResSol != null) {
					if (parameterTypes.length == 5 && (runAlgo == null || parameterTypes[0].isInstance(runAlgo)) && (limitTime == null || parameterTypes[1].isInstance(limitTime))
							&& (warmStartBuilder == null || parameterTypes[2].isInstance(warmStartBuilder)) && (preprocessor == null || parameterTypes[3].isInstance(preprocessor)) && parameterTypes[4].isInstance(funcCreateResSol))
						return constructor.newInstance(runAlgo, limitTime, warmStartBuilder, preprocessor, funcCreateResSol);
				}
				else if (parameterTypes.length == 4 && (runAlgo == null || parameterTypes[0].isInstance(runAlgo)) && (limitTime == null || parameterTypes[1].isInstance(limitTime))
						&& (warmStartBuilder == null || parameterTypes[2].isInstance(warmStartBuilder)) && (preprocessor == null || parameterTypes[3].isInstance(preprocessor)))
					return constructor.newInstance(runAlgo, limitTime, warmStartBuilder, preprocessor);
			}
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
		return null;
	}
}
