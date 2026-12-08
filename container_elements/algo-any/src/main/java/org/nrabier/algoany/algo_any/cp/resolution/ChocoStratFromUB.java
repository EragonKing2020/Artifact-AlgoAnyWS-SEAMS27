package org.nrabier.algoany.algo_any.cp.resolution;

import org.chocosolver.solver.search.strategy.assignments.DecisionOperatorFactory;
import org.chocosolver.solver.search.strategy.decision.Decision;
import org.chocosolver.solver.search.strategy.decision.IntDecision;
import org.chocosolver.solver.search.strategy.strategy.AbstractStrategy;
import org.chocosolver.solver.variables.IntVar;
import org.chocosolver.util.PoolManager;
import org.nrabier.algoany.algo_any.cp.model.ModelTest;

/**
 * Choco Strategy to resolve the problem by starting by the greatest value possible on the objective variable,
 * and incrementally decreasing until a solution is found.
 * @author Nathan RABIER
 *
 */
public class ChocoStratFromUB extends AbstractStrategy<IntVar> {
	PoolManager<IntDecision> pool = new PoolManager<IntDecision>();
    
	protected ChocoStratFromUB(ModelTest<?> modelTest) {
		super(new IntVar[] {modelTest.getObjectiveVar()});
	}

	@Override
	public Decision<IntVar> getDecision() {
		IntDecision d = pool.getE();
        if(d==null) d = new IntDecision(pool);
        
        IntVar objective = vars[0];
        
        if (!objective.isInstantiated()) {
        	d.set(objective, objective.getUB(), DecisionOperatorFactory.makeIntEq());
        	return d;
        }
		
		return null;
	}

}
