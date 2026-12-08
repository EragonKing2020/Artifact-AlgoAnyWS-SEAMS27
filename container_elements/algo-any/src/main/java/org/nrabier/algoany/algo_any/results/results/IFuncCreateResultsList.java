package org.nrabier.algoany.algo_any.results.results;

import org.nrabier.algoany.algo_any.algo.RunningAlgo;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgo;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;

import java.util.List;

/**
 * Functional Interface to create a Results object (or a child of Results),
 * using two String, nameResult and limitTime and a list of R (subType of ResultInstanceAlgo configuring Results).
 * @author Nathan RABIER
 *
 * @param <R> The ResultInstanceAlgo subType.
 * @param <T> The Result type configured with R.
 */
@FunctionalInterface
public interface IFuncCreateResultsList<R extends ResultInstanceAlgo<?, ? extends ResultSolution, ? extends RunningAlgo<?, ?, ?, ?>>, T extends AResults<T, R>> {

	public T apply(String nameResults, List<R> results);

}
