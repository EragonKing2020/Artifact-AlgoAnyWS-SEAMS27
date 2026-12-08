package org.nrabier.algoany.algo_any.cp.strategy;

import org.chocosolver.solver.Solver;
import org.chocosolver.solver.search.limits.FailCounter;
import org.nrabier.algoany.algo_any.cp.model.ModelBinPacking1D;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;

/**
 * LNS Strategy for Bin-packing that choose randomly a certain number of bin to be fixed and the others to be freed.
 * @author Nathan RABIER
 *
 */
public class StrategyLNSBPLessFilledBinOriented<M extends ModelBinPacking1D, WS extends ResultSolution> extends StrategyIntermediate<M, WS> {

	public StrategyLNSBPLessFilledBinOriented(Strategy<? super M, ? super WS> stratUnder) {
		super(stratUnder);
	}

	@Override
	public void setThisStrategy(M bpMod, WS warmStart) {
		Solver solver = bpMod.getModel().getSolver();
		solver.setLNS(new ChocoNeighborhoodBPLessFilledBinOriented(bpMod), new FailCounter(solver, 100));
	}

	@Override
	public String getThisName() {
		return "LNSBPLessFilledBinOriented";
	}
}
