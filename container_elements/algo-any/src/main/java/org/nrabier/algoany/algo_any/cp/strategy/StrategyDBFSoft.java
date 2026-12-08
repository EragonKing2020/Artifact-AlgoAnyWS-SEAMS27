package org.nrabier.algoany.algo_any.cp.strategy;

import org.chocosolver.solver.Solver;
import org.nrabier.algoany.algo_any.cp.model.ModelBinPacking1D;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;

/**
 * Implements CDBF strategy, but only by orienting search and not constraining it about symmetries.
 * @author Nathan RABIER
 *
 */
public class StrategyDBFSoft implements Strategy<ModelBinPacking1D, ResultSolution> {
	
	public StrategyDBFSoft() {
	}
	
	@Override
	public void setStrategy(ModelBinPacking1D bpMod, ResultSolution warmStart) {
		Solver solver = bpMod.getModel().getSolver();
		solver.setSearch(new ChocoStratDBFSoft(bpMod));
	}
}
