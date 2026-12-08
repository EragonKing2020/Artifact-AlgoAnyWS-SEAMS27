package org.nrabier.algoany.algo_any.cp.strategy;

import org.chocosolver.solver.Solver;
import org.nrabier.algoany.algo_any.cp.model.ModelBinPacking1D;
import org.nrabier.algoany.algo_any.cp.model.ModelMultiKnapsack1D;
import org.nrabier.algoany.algo_any.cp.model.ModelPackingItemBin1D;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;

/**
 * Implement DFF strategy.
 * @author Nathan RABIER
 *
 */
public class StrategyMKPDFF<M extends ModelMultiKnapsack1D> implements Strategy<M, ResultSolution> {

	public StrategyMKPDFF() {
	}
	
	@Override
	public void setStrategy(M bpMod, ResultSolution bpResult) {
		Solver solver = bpMod.getModel().getSolver();
		solver.setSearch(new ChocoStratMKPDFF(bpMod));
	}
}
