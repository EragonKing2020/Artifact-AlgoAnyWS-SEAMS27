package org.nrabier.algoany.algo_any.cp.strategy;

import org.chocosolver.solver.Solver;
import org.nrabier.algoany.algo_any.cp.model.ModelPackingItemBin1D;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;

/**
 * Implement CDBF strategy.
 * @author Nathan RABIER
 *
 */
public class StrategyCDBF implements Strategy<ModelPackingItemBin1D<?>, ResultSolution> {
	
	public StrategyCDBF() {
	}
	
	@Override
	public void setStrategy(ModelPackingItemBin1D<?> bpMod, ResultSolution warmStart) {
		Solver solver = bpMod.getModel().getSolver();
		solver.setSearch(new ChocoStratCDBF(bpMod));
	}
}
