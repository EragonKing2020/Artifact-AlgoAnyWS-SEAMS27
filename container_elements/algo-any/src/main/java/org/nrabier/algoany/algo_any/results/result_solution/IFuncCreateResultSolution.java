package org.nrabier.algoany.algo_any.results.result_solution;

import org.nrabier.algoany.algo_any.algo.RunningAlgo;

import java.util.function.Function;

/**
 * Functional interface to create an object which is a subType of ResultSolution using a ModelTest object (or an object subTyped),
 * the solver object and the solution object.
 * @author Nathan RABIER
 *
 * @param <S> The type created, subType of ResultSolution.
 * @param <RA> The type of the runningAlgo.
 */
@FunctionalInterface
public interface IFuncCreateResultSolution<S extends ResultSolution, RA extends RunningAlgo<?, ?, ?, ?>> extends Function<RA, S> {

	public S apply(RA runAlgo);

}
