package org.nrabier.algoany.algo_any.cp.strategy;

import org.chocosolver.memory.IStateInt;
import org.chocosolver.solver.search.strategy.assignments.DecisionOperatorFactory;
import org.chocosolver.solver.search.strategy.decision.Decision;
import org.chocosolver.solver.search.strategy.decision.IntDecision;
import org.chocosolver.solver.search.strategy.strategy.AbstractStrategy;
import org.chocosolver.solver.variables.IntVar;
import org.chocosolver.util.PoolManager;
import org.nrabier.algoany.algo_any.cp.model.ModelMultiKnapsack1D;
import org.nrabier.algoany.algo_any.cp.model.ModelPackingItemBin1D;
import org.nrabier.algoany.algo_any.utils.Permutation;
import org.nrabier.algoany.algo_any.utils.Utils;

/**
 * Implement DFF strategy. It's also a dynamic constraint that will break some symmetries.
 * @author Nathan RABIER
 *
 */
public class ChocoStratMKPDFF extends AbstractStrategy<IntVar> {
	// enables to recycle decision objects (good practice)
    PoolManager<IntDecision> pool = new PoolManager<IntDecision>();

    ModelMultiKnapsack1D bpModel;

	IStateInt iVarNextSorted;

	public ChocoStratMKPDFF(ModelMultiKnapsack1D mkpModel) {
        super(mkpModel.getItemBin());
        this.bpModel = mkpModel;
        iVarNextSorted = mkpModel.getModel().getEnvironment().makeInt(0);
    }
	
	private int computeVarNext() {
		Permutation permItem = bpModel.getData().getPermEfficiencies();
		for (int i = iVarNextSorted.get(); i < bpModel.getData().getNbItems(); i ++) {
			IntVar itBi = vars[permItem.getUnsorted(i)];
			if (!itBi.isInstantiated()) {
				iVarNextSorted.set(i);
				return permItem.getUnsorted(i);
			}
		}
		return -1;
	}
	
	private int computeNextValue(int iVarNext) {
        IntVar[] itemBin = bpModel.getItemBin();
        return itemBin[iVarNext].getLB();
	}

	@Override
	public Decision<IntVar> getDecision() {
		IntDecision d = pool.getE();
        if(d==null) d = new IntDecision(pool);

        int nextVar = computeVarNext();
        if (nextVar == -1) return null;
        
        int nextValue = computeNextValue(nextVar);
        d.set(vars[nextVar], nextValue, DecisionOperatorFactory.makeIntEq());
        return d;
	}
}
