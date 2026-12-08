package org.nrabier.algoany.algo_any.cp.constraint;

import org.chocosolver.memory.IEnvironment;
import org.chocosolver.solver.constraints.Propagator;
import org.chocosolver.solver.constraints.PropagatorPriority;
import org.chocosolver.solver.exception.ContradictionException;
import org.chocosolver.solver.search.loop.monitors.IMonitorDownBranch;
import org.chocosolver.solver.search.loop.monitors.IMonitorOpenNode;
import org.chocosolver.solver.search.loop.monitors.IMonitorUpBranch;
import org.chocosolver.solver.search.strategy.assignments.DecisionOperatorFactory;
import org.chocosolver.solver.search.strategy.decision.Decision;
import org.chocosolver.solver.search.strategy.decision.IntDecision;
import org.chocosolver.solver.variables.IntVar;
import org.chocosolver.solver.variables.events.IntEventType;
import org.chocosolver.util.ESat;
import org.nrabier.algoany.algo_any.cp.model.ModelPacking1D;
import org.nrabier.algoany.algo_any.cp.model.ModelPackingItemBin1D;
import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.utils.Permutation;
import org.nrabier.algoany.algo_any.utils.Utils;

import java.util.stream.IntStream;

/**
 * Implement CDBF strategy. It's also a dynamic constraint that will break some symmetries.
 * @author Nathan RABIER
 *
 */
public class PropagatorCDBFSymBreak<M extends ModelPackingItemBin1D<?>> extends Propagator<IntVar> implements IMonitorUpBranch, IMonitorOpenNode, IMonitorDownBranch {
	M packingModel;

	int[] capaBinBefore;
	Permutation permCapaBefore;
	boolean doPropagate = false;

	public PropagatorCDBFSymBreak(M packingModel) {
        super(packingModel.getItemBin(), PropagatorPriority.LINEAR, true);
        this.packingModel = packingModel;
		packingModel.getModel().getSolver().plugMonitor(this);
    }

	/*
	@Override
	public void afterUpBranch(){
		//Get the state before applying the negation of the decision
		//(Can cause issues if not stored in the case of having only two options for the variable in the last decision
		//(negation of the decision => choose the other => modify the loads)).
		capaBinBefore = bpModel.getRemainingCapaSorted();
		permCapaBefore = new Permutation(bpModel.getPermRemainingCapa());
	}*/

	@Override
	public void beforeDownBranch(boolean left){
		//System.out.println("before down branch");
		Decision<IntVar> lastDec = vars[0].getModel().getSolver().getDecisionPath().getLastDecision();
		//System.out.println(lastDec);
		//System.out.println(lastDec.getDecisionVariable());
		if (!(lastDec instanceof IntDecision lastIntDec)) return;
        if (!(lastIntDec.getDecOp().equals(DecisionOperatorFactory.makeIntNeq()) && left)
			&& !(lastIntDec.getDecOp().equals(DecisionOperatorFactory.makeIntEq()) && !left)) return;
		//System.out.println("good");
		capaBinBefore = packingModel.getRemainingCapaSorted();
		permCapaBefore = new Permutation(packingModel.getPermRemainingCapa());
		doPropagate = true;
	}

	@Override
    public int getPropagationConditions(int vIdx) {
        return IntEventType.all();
    }
	
	@Override
	public void propagate(int evtmask) throws ContradictionException {
		// Nothing to do
	}
	
	@Override
    public void propagate(int idxVarInProp, int mask) throws ContradictionException {
        IntVar var =  this.vars[idxVarInProp];
        //System.out.println("Propagate " + var);
		@SuppressWarnings("unchecked")
		Decision<IntVar> lastDec = vars[0].getModel().getSolver().getDecisionPath().getLastDecision();
		IntVar varLastDec = lastDec.getDecisionVariable();
        //If it's not the variable in the last decision, do nothing
		if (!var.equals(varLastDec)) return;
        //System.out.println(lastDec);
        if (!doPropagate) {/*System.out.println();*/ return;}
		doPropagate = false;
		//System.out.println("Do !!!! ");
		int iLastBin = (int) lastDec.getDecisionValue(); //In unsorted view
		int iLastItem = idxVarInProp; //Not sorted
		//int[] remainingCapaSorted = bpModel.getRemainingCapaSorted();
		//Permutation permRemainingCapa = bpModel.getPermRemainingCapa();
		int[] simItem = getItemsSimilar(iLastBin, iLastItem);
		int[] simBins = getBinsSimilar(iLastBin, iLastItem);
		IEnvironment env = vars[0].getModel().getEnvironment();
		/*System.out.println("Rem capa : " + Arrays.toString(remainingCapaSorted));
		System.out.println("Perm : " + Arrays.toString(permRemainingCapa.getSortedToUnsorted()));
		System.out.println("worldIndex " + env.getWorldIndex());
		System.out.println("lubItem " + lubItem[0] + "-" + lubItem[1]);*/
		for (int iItem : simItem) {
			//System.out.print("Remove from " + similarVar + "? ");
			//System.out.print(similarVar.instantiationWorldIndex() + " ");
			if (vars[iItem].instantiationWorldIndex() >= env.getWorldIndex()) {
				//System.out.print("Yes ");
				for (int iBin : simBins) {
					//System.out.print(iBin + " ");
                    actionOnSimilarBinItem(iBin, iItem, iLastBin, iLastItem);
				}
				//System.out.println();
			}
			//else System.out.println("No");
		}
		//System.out.println();
    }

    protected int[] getBinsSimilar(int iBin, int iItem){
        int[] lbUb = Utils.getIndexSameThan(capaBinBefore, permCapaBefore.getSorted(iBin));
        return IntStream.range(lbUb[0], lbUb[1]).map(permCapaBefore::getUnsorted).toArray();
    }

    protected int[] getItemsSimilar(int iBin, int iItem){
        Permutation perm = packingModel.getData().getPermSizes();
        int[] sizeItemSorted = perm.getSortedTbl(packingModel.getData().getSizesItems());
        int[] lbUb = Utils.getIndexSameThan(sizeItemSorted, perm.getSorted(iItem));
        return IntStream.range(lbUb[0], lbUb[1]).map(perm::getUnsorted).toArray();
    }

    protected void actionOnSimilarBinItem(int iBin, int iItem, int iLastBin, int iLastItem) throws ContradictionException {
        vars[iItem].removeValue(iBin, this);
    }

	@Override
	public ESat isEntailed() {
		return ESat.TRUE;
	}
}
