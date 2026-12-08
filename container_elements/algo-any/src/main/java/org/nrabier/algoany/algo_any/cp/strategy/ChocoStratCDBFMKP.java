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

/**
 * Implement CDBF strategy.
 * @author Nathan RABIER
 *
 */
public class ChocoStratCDBFMKP extends AbstractStrategy<IntVar> {
	// enables to recycle decision objects (good practice)
    PoolManager<IntDecision> pool = new PoolManager<IntDecision>();

	ModelMultiKnapsack1D bpModel;

	IStateInt iVarNextSorted;

	public ChocoStratCDBFMKP(ModelMultiKnapsack1D bpModel) {
        super(bpModel.getItemBin());
        this.bpModel = bpModel;
        iVarNextSorted = bpModel.getModel().getEnvironment().makeInt(0);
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
		IStateInt indexStart = bpModel.getIndexInCapaSorted();
		int indexOrder = indexStart.get();
		Permutation permRemainingCapa = bpModel.getPermRemainingCapa();
		while (indexOrder < bpModel.getBinLoads().length - 1) {
			indexOrder ++;
			int iBin = permRemainingCapa.getUnsorted(indexOrder);
			if (indexOrder - 1 == indexStart.get() && bpModel.getBinLoads()[iBin].isInstantiated()) {indexStart.add(1);}
            if (iBin == bpModel.getData().getNbBins()) continue; /*Skip dummy bin*/
			if ((itemBin[iVarNext]).contains(iBin)) {
				return iBin;
			}
		}
        /*Dummy bin as been skipped, so consider it*/
        if (bpModel.isDummyBin() && (itemBin[iVarNext]).contains(bpModel.getData().getNbBins())) return bpModel.getData().getNbBins();
		System.out.println("Not Normal....");
		for (int index = indexStart.get(); index >= 0; index --)
			if ((itemBin[iVarNext]).contains(permRemainingCapa.getUnsorted(index)))
				return index;
		return -1;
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
