package org.nrabier.algoany.algo_any.cp.resolution;

import org.chocosolver.solver.Solver;
import org.chocosolver.solver.search.strategy.strategy.AbstractStrategy;
import org.chocosolver.solver.variables.IntVar;
import org.nrabier.algoany.algo_any.algo.RunningAlgoCP;
import org.nrabier.algoany.algo_any.cp.model.ModelTest;

/**
 * Implements the resolution that start by the Upper Bound (UB) of the objective variable,
 * and decrement one by one until a solution is found. This solution is necessarily the greatest one.
 * @author Nathan RABIER
 *
 * @param <M>
 */
public class ResolutionFromUB<M extends ModelTest<?>> extends ResolutionFrom<M> {
	
	public ResolutionFromUB() {
	}
	
	@Override
	protected void setSearchFrom(RunningAlgoCP<?, ?, M> runAlgo) {
		Solver solver = runAlgo.getSolver();
		AbstractStrategy<IntVar> searchUnder = solver.getSearch();
		solver.setSearch(new ChocoStratFromUB(runAlgo.getModTest()),
									searchUnder);
        solver.setRestartOnSolutions();
	}
}
