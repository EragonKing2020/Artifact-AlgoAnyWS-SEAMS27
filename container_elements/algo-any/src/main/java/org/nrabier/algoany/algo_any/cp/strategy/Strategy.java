package org.nrabier.algoany.algo_any.cp.strategy;

import org.nrabier.algoany.algo_any.cp.model.ModelTest;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;

/**
 * Interface representing a Strategy. A strategy is what is used during resolution to make decisions in the decision tree
 * i.e. assigning a value to a variable depending on the environment.
 * @author Nathan RABIER
 *
 * @param <M> The type of the modelTest.
 */
public interface Strategy<M extends ModelTest<?>, WS extends ResultSolution> {
	public void setStrategy(M modTest, WS warmStart);
	
	default public String getName() {
		return this.getClass().getSimpleName();
	}
}
