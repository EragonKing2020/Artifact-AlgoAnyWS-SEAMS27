package org.nrabier.algoany.algo_any.cp.strategy;

import org.chocosolver.memory.IStateInt;
import org.chocosolver.solver.search.strategy.assignments.DecisionOperatorFactory;
import org.chocosolver.solver.search.strategy.decision.Decision;
import org.chocosolver.solver.search.strategy.decision.IntDecision;
import org.chocosolver.solver.search.strategy.strategy.AbstractStrategy;
import org.chocosolver.solver.variables.IntVar;
import org.chocosolver.util.PoolManager;
import org.nrabier.algoany.algo_any.cp.model.ModelBinPacking1D;
import org.nrabier.algoany.algo_any.utils.Permutation;

/**
 * Implement CDBF strategy.
 * @author Nathan RABIER
 *
 */
public class ChocoStratCDWF extends AbstractStrategy<IntVar> {
	// enables to recycle decision objects (good practice)
    PoolManager<IntDecision> pool = new PoolManager<IntDecision>();

	ModelBinPacking1D bpModel;

	IStateInt iVarNextSorted;

	public ChocoStratCDWF(ModelBinPacking1D bpModel) {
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
		IntVar[] binLoads = bpModel.getBinLoads();
		int indexOrder = bpModel.getData().getNbBins() - 1;
		int[] sizeItems = bpModel.getData().getSizesItems();
		Permutation permRemainingCapa = bpModel.getPermRemainingCapa();
		int[] remainingCapaSorted = bpModel.getRemainingCapaSorted();
		int iBinFirst = -1;
		while (indexOrder >= 0) {
			int iBin = permRemainingCapa.getUnsorted(indexOrder);
			if ((itemBin[iVarNext]).contains(iBin)) {
				if (iBinFirst == -1) iBinFirst = iBin; // Largest Bin that can accept the item (can be empty)
				if (!binLoads[iBin].contains(0)) { //If bin not empty (already another item in it)
					return iBin;
				}
			}
			if (remainingCapaSorted[indexOrder] < sizeItems[iVarNext]) return iBinFirst;
			indexOrder --;
		}
		return iBinFirst;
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
