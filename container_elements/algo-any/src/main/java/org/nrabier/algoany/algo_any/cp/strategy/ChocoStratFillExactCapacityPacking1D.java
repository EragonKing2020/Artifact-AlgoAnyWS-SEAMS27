package org.nrabier.algoany.algo_any.cp.strategy;

import org.chocosolver.solver.search.strategy.assignments.DecisionOperatorFactory;
import org.chocosolver.solver.search.strategy.decision.Decision;
import org.chocosolver.solver.search.strategy.decision.IntDecision;
import org.chocosolver.solver.search.strategy.strategy.AbstractStrategy;
import org.chocosolver.solver.variables.IntVar;
import org.chocosolver.util.PoolManager;
import org.nrabier.algoany.algo_any.cp.model.ModelPacking1D;
import org.nrabier.algoany.algo_any.cp.model.ModelPackingItemBin1D;
import org.nrabier.algoany.algo_any.utils.Permutation;

/**
 * Strategy that will fill an item into a bin if this item will complete the bin to it's maximum possible capacity.
 * @author Nathan RABIER
 *
 */
public class ChocoStratFillExactCapacityPacking1D extends AbstractStrategy<IntVar> {
	PoolManager<IntDecision> pool = new PoolManager<IntDecision>();
    
	private final ModelPackingItemBin1D<?> bpModel;
	
	protected ChocoStratFillExactCapacityPacking1D(ModelPackingItemBin1D<?> bpModel) {
		super(bpModel.getItemBin());
		this.bpModel = bpModel;
	}

	@Override
	public Decision<IntVar> getDecision() {
		IntDecision d = pool.getE();
        if(d==null) d = new IntDecision(pool);

        int[] remainingCapaSorted = bpModel.getRemainingCapaSorted();
        Permutation permRemainingCapa = bpModel.getPermRemainingCapa();
        Permutation permSizeItems = bpModel.getData().getPermSizes();
        int[] sizeItemsSorted = permSizeItems.getSortedTbl(bpModel.getData().getSizesItems());
        
        /*int j = remainingCapaSorted.length - 1;
        int i = 0;
        boolean found = false;*/
        int j = 0;
        int i = sizeItemsSorted.length - 1;
        boolean found = false;

        /*System.out.println();
        System.out.println();
        System.out.println("Fill Exact");
        System.out.println("lastDec : " + vars[0].getModel().getSolver().getDecisionPath().getLastDecision());
        System.out.println("vars : " + Arrays.deepToString(vars));
        System.out.println("capaSorted : " + Arrays.toString(remainingCapaSorted));
        System.out.println("permCapa : " + Arrays.toString(permRemainingCapa.getSortedToUnsorted()));
        System.out.println("sizeSorted : " + Arrays.toString(sizeItemsSorted));
        System.out.println("permSize : " + Arrays.toString(permSizeItems.getSortedToUnsorted()));*/
        /*while (!found && i < sizeItemsSorted.length && j >= 0) {
        	//System.out.print(i + "-" + j + " ");
        	if (vars[permSizeItems[i]].isInstantiated()) i ++;
        	else if (binLoads.get(permRemainingCapa[j]).getLB() == 0) j --;
        	else if (remainingCapaSorted[j] == sizeItemsSorted[i]) found = true;
        	else if (remainingCapaSorted[j] > sizeItemsSorted[i]) j --;
        	else i ++;
        }*/
        while (!found && i >= 0 && j < remainingCapaSorted.length) {
        	//System.out.print(i + "-" + j + " ");
        	if (vars[permSizeItems.getUnsorted(i)].isInstantiated()) i --;
        	else if (bpModel.getBinLoads()[permRemainingCapa.getUnsorted(j)].getLB() == 0) j ++;
        	else if (remainingCapaSorted[j] == sizeItemsSorted[i] && vars[permSizeItems.getUnsorted(i)].contains(permRemainingCapa.getUnsorted(j))) found = true;
        	else if (remainingCapaSorted[j] > sizeItemsSorted[i]) i --;
        	else j ++;
        }
        //System.out.print("obj : " + bpModel.getNbUsedBins());
        //System.out.println();
        //System.out.println("Found : " + found);
		if (!found) return null;
		d.set(vars[permSizeItems.getUnsorted(i)], permRemainingCapa.getUnsorted(j), DecisionOperatorFactory.makeIntEq());
		//System.out.println(d);
		//System.out.print(" size : " + sizeItemsSorted[i] + " capaBin : " + remainingCapaSorted[j]);
        d.setRefutable(false);
		return d;
	}
}
