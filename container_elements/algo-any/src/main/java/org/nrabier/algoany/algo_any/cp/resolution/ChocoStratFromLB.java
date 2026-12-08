package org.nrabier.algoany.algo_any.cp.resolution;

import org.chocosolver.solver.search.strategy.assignments.DecisionOperatorFactory;
import org.chocosolver.solver.search.strategy.decision.Decision;
import org.chocosolver.solver.search.strategy.decision.IntDecision;
import org.chocosolver.solver.search.strategy.strategy.AbstractStrategy;
import org.chocosolver.solver.variables.IntVar;
import org.chocosolver.util.PoolManager;
import org.nrabier.algoany.algo_any.cp.model.ModelTest;

/**
 * Choco Strategy to resolve the problem by starting by the lowest value possible on the objective variable,
 * and incrementally increase until a solution is found.
 * @author Nathan RABIER
 *
 */
public class ChocoStratFromLB extends AbstractStrategy<IntVar> {
	PoolManager<IntDecision> pool = new PoolManager<IntDecision>();

    int previousValue;
    
	public ChocoStratFromLB(ModelTest<?> modelTest) {
		this(modelTest.getObjectiveVar());
	}

    public ChocoStratFromLB(IntVar objectiveVar) {
        super(new IntVar[] {objectiveVar});
        previousValue = objectiveVar.getLB() - 1;
    }

	@Override
	public Decision<IntVar> getDecision() {
		IntDecision d = pool.getE();
        if(d==null) d = new IntDecision(pool);
        
        IntVar objective = vars[0];
        
        if (!objective.isInstantiated()) {
            System.out.println();
            System.out.println(objective.getLB());
            int nextValue = objective.getLB() > previousValue ? objective.getLB() : previousValue + 1;
            System.out.println(nextValue);
        	d.set(objective, nextValue, DecisionOperatorFactory.makeIntEq());
            previousValue = nextValue;
        	return d;
        }
		
		return null;
	}

}
