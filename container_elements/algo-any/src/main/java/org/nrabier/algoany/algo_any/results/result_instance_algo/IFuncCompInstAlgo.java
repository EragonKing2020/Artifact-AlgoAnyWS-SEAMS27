package org.nrabier.algoany.algo_any.results.result_instance_algo;

import org.nrabier.algoany.algo_any.algo.RunningAlgo;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;

import java.util.function.Function;

/**
 * Functional interface that take a ResultInstanceAlgo of a child of this class,
 * and transform it in a String to compare it with other ResultInstanceAlgo.
 * @author Nathan RABIER
 *
 * @param <R> The type of the parameter, must extend ResultInstanceAlgo
 */
@FunctionalInterface
public interface IFuncCompInstAlgo<R extends ResultInstanceAlgo<?, ? extends ResultSolution, ? extends RunningAlgo<?, ?, ?, ?>>> extends Function<R, String> {

	public String apply(R r);

}
