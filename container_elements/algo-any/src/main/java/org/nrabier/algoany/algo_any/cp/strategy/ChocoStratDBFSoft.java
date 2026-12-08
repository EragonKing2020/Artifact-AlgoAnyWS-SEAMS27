package org.nrabier.algoany.algo_any.cp.strategy;

import java.util.Arrays;

import org.chocosolver.memory.IEnvironment;
import org.chocosolver.memory.IStateBool;
import org.chocosolver.memory.IStateInt;
import org.chocosolver.solver.search.strategy.assignments.DecisionOperatorFactory;
import org.chocosolver.solver.search.strategy.decision.Decision;
import org.chocosolver.solver.search.strategy.decision.IntDecision;
import org.chocosolver.solver.search.strategy.strategy.AbstractStrategy;
import org.chocosolver.solver.variables.IntVar;
import org.chocosolver.util.PoolManager;
import org.nrabier.algoany.algo_any.cp.model.ModelBinPacking1D;
import org.nrabier.algoany.algo_any.utils.Permutation;
import org.nrabier.algoany.algo_any.utils.Utils;

/**
 * Implements CDBF strategy, but only by orienting search and not constraining it about symmetries.
 * @author Nathan RABIER
 *
 */
public class ChocoStratDBFSoft extends AbstractStrategy<IntVar> {
	// enables to recycle decision objects (good practice)
    PoolManager<IntDecision> pool = new PoolManager<IntDecision>();
    
	ModelBinPacking1D bpModel;
	
	int[][] remainingCapaSorted;
	int[][] permRemainingCapa;
	IStateInt[] index;
	int[] varDecision;
	IStateBool[][] possiblesItemsBins;
	IStateInt order;
	
	public ChocoStratDBFSoft(ModelBinPacking1D bpModel) {
		super(bpModel.getData().getPermSizes().getSortedTbl(bpModel.getItemBin()));
		this.bpModel = bpModel;
	}
	
	@Override
	public boolean init() {
		remainingCapaSorted = new int[vars.length + 1][bpModel.getData().getNbBins()];
		permRemainingCapa = new int[vars.length + 1][bpModel.getData().getNbBins()];
		index = new IStateInt[vars.length + 1];
		IEnvironment env = vars[0].getModel().getEnvironment();
		for (int i = 0; i < index.length; i ++)
			index[i] = env.makeInt(-1);
		varDecision = new int[vars.length + 1];
		possiblesItemsBins = new IStateBool[bpModel.getData().getNbItems()][bpModel.getData().getNbBins()];
		for (int i = 0; i < possiblesItemsBins.length; i ++)
			for (int j = 0; j < possiblesItemsBins[0].length; j ++)
				possiblesItemsBins[i][j] = env.makeBool(true);
		order = env.makeInt(-1);
		return true;
	}
	
	@Override
	public Decision<IntVar> getDecision() {
		IntDecision d = pool.getE();
        if(d==null) d = new IntDecision(pool);

		/*System.out.println("");
		System.out.println("");
		System.out.println("Previous decision : " + vars[0].getModel().getSolver().getDecisionPath().getLastDecision());
		System.out.println("Order : " + (order.get()));*/
		@SuppressWarnings("unchecked")
		Decision<IntVar> lastDec = vars[0].getModel().getSolver().getDecisionPath().getLastDecision();
		IntVar varLastDec = lastDec.getDecisionVariable();
		//System.out.println("Depth : " + vars[0].getModel().getSolver().getCurrentDepth());
		IntVar varNext = null;
		
		if (varLastDec != null && !varLastDec.isInstantiatedTo(permRemainingCapa[order.get()][index[order.get()].get()])) {
			//Backtrack => "filtrage" domaines à partir d'index et varDecision.
			varNext = varLastDec;
			int iLastBin = (int) lastDec.getDecisionValue(); //In unsorted view
			int iLastItem = varDecision[order.get()]; //Not sorted
			int[] sizeItemSorted = bpModel.getData().getPermSizes().getSortedTbl(bpModel.getData().getSizesItems());
			int[] lubItem = Utils.getIndexValueSameThan(sizeItemSorted, bpModel.getData().getSizesItems()[iLastItem]);
			int[] lubBin = Utils.getIndexSameThan(remainingCapaSorted[order.get()], iLastBin);
			for (int iItem = lubItem[0]; iItem <= lubItem[1]; iItem ++)
				for (int iBin = lubBin[0]; iBin <= lubBin[1]; iBin ++)
					possiblesItemsBins[iItem][iBin].set(false);
		}
		
		if (varLastDec == null || varLastDec.isInstantiated()) {
			order.set(order.get() + 1);
			varNext = computeVarNext(order.get());
			if (varNext == null) return null;
			computeRemainingCapa(order.get());
		}
		
		
		//IntVar[] itemBin = bpModel.getItemBin();
		IStateInt indexOrder = index[order.get()];
		
		/*System.out.println("Var : " + itemBin[varDecision[order.get()]]);
		System.out.println("Index : " + indexOrder.get());
		System.out.println("RemainingCapaSorted : " + Arrays.toString(remainingCapaSorted[order.get()]));
		System.out.println("PermRemainingCapa : " + Arrays.toString(permRemainingCapa[order.get()]));
		*/
		int indexNext = computeNextIndex(order.get(), indexOrder.get());
		int nextVal = permRemainingCapa[order.get()][indexNext];
		indexOrder.set(indexNext);
		
		
        // next decision is assigning nextVar to the value nextVal.
        d.set(varNext,nextVal, DecisionOperatorFactory.makeIntEq());
		//System.out.println("Decision : " + d);
        return d;
        
	}
	
	private IntVar computeVarNext(int order) {
		IntVar[] itemBin = bpModel.getItemBin();
		Permutation permItem = bpModel.getData().getPermSizes();
		for (int i = 0; i < bpModel.getData().getNbItems(); i ++) {
			IntVar itBi = itemBin[permItem.getUnsorted(i)];
			if (!itBi.isInstantiated()) {
				varDecision[order] = permItem.getUnsorted(i);
				return itBi;
			}
		}
		return null;
	}
	
	private void computeRemainingCapa(int order) {
		IntVar[] itemBin = bpModel.getItemBin();
		Permutation permItem = bpModel.getData().getPermSizes();
		int[] capaBin = Arrays.copyOf(bpModel.getData().getCapacitiesBins(), bpModel.getData().getNbBins());
		int[] sizeItem = bpModel.getData().getSizesItems();
		for (int i = 0; i < bpModel.getData().getNbItems(); i ++) {
			IntVar itBi = itemBin[permItem.getUnsorted(i)];
			if (itBi.isInstantiated()) {
				capaBin[itBi.getValue()] -= sizeItem[permItem.getUnsorted(i)];
			}
		}
		//System.out.println("CapaBin : " + Arrays.toString(capaBin));
		int[] permCapa = Utils.getPerm(capaBin, true);
		int[] sortedCapa = Utils.applyPermTbl(capaBin, permCapa);
		remainingCapaSorted[order] = sortedCapa;
		permRemainingCapa[order] = permCapa;
	}
	
	private int computeNextIndex(int order, int indexNext) {
		int indexNextLB = -1;
		IntVar[] itemBin = bpModel.getItemBin();
		int indexStart = indexNext;
		//System.out.println("Possibles ? " + Arrays.deepToString(possiblesItemsBins[varDecision[order]]));
		while (indexNext < bpModel.getData().getNbBins() - 1) {
			indexNext ++;
			int iBin = permRemainingCapa[order][indexNext];
			if ((itemBin[varDecision[order]]).contains(iBin)) {
				if (possiblesItemsBins[varDecision[order]][iBin].get()) {
					return indexNext;
				}
				else {
					if (indexNextLB == -1) {
						indexNextLB = indexNext;
					}
				}
			}
		}
		//System.out.println("Pas fou...");
		if (indexNextLB == -1)
			for (int index = indexStart; index >= 0; index --)
				if ((itemBin[varDecision[order]]).contains(permRemainingCapa[order][index]))
					return index;
		return indexNextLB;
	}
}
