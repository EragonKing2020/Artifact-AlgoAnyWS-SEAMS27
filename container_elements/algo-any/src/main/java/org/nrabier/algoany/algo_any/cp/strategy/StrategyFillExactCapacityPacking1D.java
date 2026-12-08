package org.nrabier.algoany.algo_any.cp.strategy;

import org.chocosolver.solver.Solver;
import org.chocosolver.solver.search.strategy.strategy.AbstractStrategy;
import org.chocosolver.solver.variables.IntVar;
import org.nrabier.algoany.algo_any.cp.model.ModelPacking1D;
import org.nrabier.algoany.algo_any.cp.model.ModelPackingItemBin1D;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;

/**
 * Strategy that will fill an item into a bin if this item will complete the bin to it's maximum possible capacity.
 * Let another strategy choose the rest of the time.
 * @author Nathan RABIER
 *
 */
public class StrategyFillExactCapacityPacking1D<M extends ModelPackingItemBin1D<?>, WS extends ResultSolution> extends StrategyIntermediate<M, WS> {

	public StrategyFillExactCapacityPacking1D(Strategy<? super M, ? super WS> stratUnder) {
		super(stratUnder);
	}

	@Override
	public void setThisStrategy(M bpModel, WS warmStart) {
		Solver solver = bpModel.getModel().getSolver();
		AbstractStrategy<IntVar> searchUnder = solver.getSearch();
		solver.setSearch(new ChocoStratFillExactCapacityPacking1D(bpModel),
				searchUnder);
	}
	
	@Override
	public String getThisName() {
		return "FillExact";
	}
}
