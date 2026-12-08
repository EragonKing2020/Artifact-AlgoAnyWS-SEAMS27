package org.nrabier.algoany.algo_any.cp.strategy;

import org.chocosolver.solver.Solver;
import org.nrabier.algoany.algo_any.cp.model.ModelMultiKnapsack1D;
import org.nrabier.algoany.algo_any.cp.model.ModelPackingItemBin1D;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;

/**
 * Implement CDBF strategy.
 * @author Nathan RABIER
 *
 */
public class StrategyCDBFMKP implements Strategy<ModelMultiKnapsack1D, ResultSolution> {

	public StrategyCDBFMKP() {
	}
	
	@Override
	public void setStrategy(ModelMultiKnapsack1D bpMod, ResultSolution warmStart) {
		Solver solver = bpMod.getModel().getSolver();
		solver.setSearch(new ChocoStratCDBFMKP(bpMod));
	}
}
