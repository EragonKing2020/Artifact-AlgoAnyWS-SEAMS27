package org.nrabier.algoany.algo_any.results.result_instance_algo;

import org.nrabier.algoany.algo_any.algo.RunningAlgo;
import org.nrabier.algoany.algo_any.limit_time.LimitTime;
import org.nrabier.algoany.algo_any.preprocessing.Preprocessor;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;

@FunctionalInterface
public interface IFuncCreateResultInstanceAlgoWithPreprocessor<RA extends RunningAlgo<?, ?, ?, ?>, RI extends ResultInstanceAlgo<?, ? extends ResultSolution, ? extends RunningAlgo<?, ?, ?, ?>>> {
	
	public RI apply(RA runAlgo, LimitTime limitTime, Preprocessor<?, ?, ?, ?, ?, ?, ?> preprocessor);
}
