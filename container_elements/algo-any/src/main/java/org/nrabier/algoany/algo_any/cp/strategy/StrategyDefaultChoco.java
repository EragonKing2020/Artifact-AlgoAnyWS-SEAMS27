package org.nrabier.algoany.algo_any.cp.strategy;

import org.nrabier.algoany.algo_any.cp.model.ModelTest;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;

/**
 * Basic CP strategy (minDomLBSearch).
 * @author Nathan RABIER
 *
 * @param <M> The type of the modelTest.
 */
public class StrategyDefaultChoco<M extends ModelTest<?>> implements Strategy<M, ResultSolution> {
	
	public StrategyDefaultChoco() {
	}
	
	@Override
	public void setStrategy(M modTest, ResultSolution warmStart) {
	}
}