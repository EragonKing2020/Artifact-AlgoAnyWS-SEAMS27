package org.nrabier.algoany.algo_any.cp.strategy;

import org.chocosolver.solver.Model;
import org.chocosolver.solver.search.strategy.Search;
import org.chocosolver.solver.variables.IntVar;
import org.nrabier.algoany.algo_any.cp.model.ModelTest;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;

/**
 * Basic CP strategy (minDomLBSearch).
 * @author Nathan RABIER
 *
 * @param <M> The type of the modelTest.
 */
public class StrategyCP<M extends ModelTest<?>> implements Strategy<M, ResultSolution> {
	
	public StrategyCP() {
	}
	
	public void setStrategy(Model model, IntVar[] varDecision) {
		//model.getSolver().setSearch(Search.minDomUBSearch(varDecision));
		model.getSolver().setSearch(Search.inputOrderLBSearch(varDecision));
	}
	
	@Override
	public void setStrategy(M modTest, ResultSolution warmStart) {
		setStrategy(modTest.getModel(), modTest.getDecisionsVars());
	}
}