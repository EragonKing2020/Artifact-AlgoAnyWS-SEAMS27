package org.nrabier.algoany.algo_any.cp.strategy;

import org.chocosolver.memory.IStateInt;
import org.chocosolver.solver.search.strategy.assignments.DecisionOperatorFactory;
import org.chocosolver.solver.search.strategy.decision.Decision;
import org.chocosolver.solver.search.strategy.decision.IntDecision;
import org.chocosolver.solver.search.strategy.strategy.AbstractStrategy;
import org.chocosolver.solver.variables.IntVar;
import org.chocosolver.util.PoolManager;
import org.nrabier.algoany.algo_any.cp.model.IModelMultiKnapsack1D;
import org.nrabier.algoany.algo_any.cp.model.ModelBinPacking1D;
import org.nrabier.algoany.algo_any.cp.model.ModelMultiKnapsack1D;
import org.nrabier.algoany.algo_any.utils.Permutation;

/**
 * Implement DWF strategy.
 * @author Nathan RABIER
 *
 */
public class ChocoStratMKPDWF extends AbstractStrategy<IntVar> {
	// enables to recycle decision objects (good practice)
    PoolManager<IntDecision> pool = new PoolManager<IntDecision>();

    ModelMultiKnapsack1D bpModel;

	IStateInt iVarNextSorted;

	public ChocoStratMKPDWF(ModelMultiKnapsack1D bpModel) {
        super(bpModel.getItemBin());
        this.bpModel = bpModel;
        iVarNextSorted = bpModel.getModel().getEnvironment().makeInt(0);
    }
	
	private int computeVarNext() {
		Permutation permItem = bpModel.getData().getPermSizes();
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
		int indexOrder = bpModel.getData().getNbBins();
		Permutation permRemainingCapa = bpModel.getPermRemainingCapa();
		while (indexOrder >= 0) {
			int iBin = permRemainingCapa.getUnsorted(indexOrder);
			if (iBin != bpModel.getData().getNbBins() && (itemBin[iVarNext]).contains(iBin)) {
                return iBin;
			}
			indexOrder --;
		}
		return -1;
	}

	@Override
	public Decision<IntVar> getDecision() {
		IntDecision d = pool.getE();
        if(d==null) d = new IntDecision(pool);
        
        int nextVar = computeVarNext();
        if (nextVar == -1) return null;
        
        int nextValue = computeNextValue(nextVar);
		if (nextValue == -1) return null;

        d.set(vars[nextVar], nextValue, DecisionOperatorFactory.makeIntEq());
        return d;
	}
}
