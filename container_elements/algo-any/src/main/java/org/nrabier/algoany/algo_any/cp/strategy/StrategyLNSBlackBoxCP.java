package org.nrabier.algoany.algo_any.cp.strategy;

import org.chocosolver.solver.Model;
import org.chocosolver.solver.Solver;
import org.chocosolver.solver.search.limits.FailCounter;
import org.chocosolver.solver.search.loop.lns.INeighborFactory;
import org.chocosolver.solver.variables.IntVar;
import org.nrabier.algoany.algo_any.cp.model.ModelTest;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;

/**
 * Basic LNS-CP strategy (random LNS, need another strategy).
 * @author Nathan RABIER
 *
 * @param <M> The type of the modelTest.
 */
public class StrategyLNSBlackBoxCP<M extends ModelTest<?>, WS extends ResultSolution> extends StrategyIntermediate<M, WS> {

	public StrategyLNSBlackBoxCP(Strategy<? super M, ? super WS> stratUnder) {
		super(stratUnder);
	}
	
	protected void setStrategy(Model model, IntVar[] varDecision) {
		Solver solver = model.getSolver();
		//solver.setSearch(Search.minDomLBSearch(varDecision));
		//solver.setSearch(Search.inputOrderLBSearch(varDecision));
		solver.setLNS(INeighborFactory.blackBox(varDecision), new FailCounter(solver, 100));
	}

	@Override
	public void setThisStrategy(M modTest, WS warmStart) {
		setStrategy(modTest.getModel(), modTest.getDecisionsVars());
	}
	
	@Override
	public String getName() {
		return "LNSBlackBox";
	}
}
