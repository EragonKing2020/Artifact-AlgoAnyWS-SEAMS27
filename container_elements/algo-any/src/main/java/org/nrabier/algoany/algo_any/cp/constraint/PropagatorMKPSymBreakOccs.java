package org.nrabier.algoany.algo_any.cp.constraint;

import org.chocosolver.memory.IEnvironment;
import org.chocosolver.memory.IStateBool;
import org.chocosolver.memory.IStateInt;
import org.chocosolver.solver.constraints.Propagator;
import org.chocosolver.solver.constraints.PropagatorPriority;
import org.chocosolver.solver.exception.ContradictionException;
import org.chocosolver.solver.search.loop.monitors.IMonitorDownBranch;
import org.chocosolver.solver.search.loop.monitors.IMonitorOpenNode;
import org.chocosolver.solver.search.loop.monitors.IMonitorUpBranch;
import org.chocosolver.solver.search.strategy.assignments.DecisionOperatorFactory;
import org.chocosolver.solver.search.strategy.decision.Decision;
import org.chocosolver.solver.search.strategy.decision.IntDecision;
import org.chocosolver.solver.variables.IVariableMonitor;
import org.chocosolver.solver.variables.IntVar;
import org.chocosolver.solver.variables.events.IEventType;
import org.chocosolver.solver.variables.events.IntEventType;
import org.chocosolver.util.ESat;
import org.chocosolver.util.tools.ArrayUtils;
import org.nrabier.algoany.algo_any.cp.model.IModelMultiKnapsack1D;
import org.nrabier.algoany.algo_any.cp.model.ModelPacking1D;
import org.nrabier.algoany.algo_any.cp.model.ModelPackingItemBin1D;
import org.nrabier.algoany.algo_any.data.DataMultiKnapsack1D;
import org.nrabier.algoany.algo_any.utils.Permutation;
import org.nrabier.algoany.algo_any.utils.PermutationIStateInt;
import org.nrabier.algoany.algo_any.utils.Utils;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.IntStream;

/**
 * Implement CDBF strategy. It's also a dynamic constraint that will break some symmetries.
 * @author Nathan RABIER
 *
 */
public class PropagatorMKPSymBreakOccs<M extends ModelPacking1D<? extends DataMultiKnapsack1D> & IModelMultiKnapsack1D> extends Propagator<IntVar> implements IMonitorUpBranch, IMonitorOpenNode, IMonitorDownBranch, IVariableMonitor<IntVar> {
	M packingModel;

	int[] capaBinBefore;
	Permutation permCapaBefore;
	boolean doPropagate = false;

    IStateBool capaCalculated;
    Map<IntVar,IStateBool> nbOccLB;
    Map<IntVar,IStateInt> nbOccLBBefore;
    IStateBool binLoadUB;
    IStateInt[] actualBinLoads;
    PermutationIStateInt permRemainingCapa;

	public PropagatorMKPSymBreakOccs(M packingModel) {
        super(ArrayUtils.flatten(packingModel.getNbOcc()), PropagatorPriority.LINEAR, true);
        this.packingModel = packingModel;
		packingModel.getModel().getSolver().plugMonitor(this);
        initialiseIState();
    }

    protected void initialiseIState() {
        IEnvironment env = model.getEnvironment();
        actualBinLoads = new IStateInt[packingModel.getBinLoads().length];
        for (int j = 0; j < packingModel.getBinLoads().length; j ++) {
            actualBinLoads[j] = env.makeInt(0);
        }
        capaCalculated = env.makeBool(false);
        nbOccLB = new HashMap<IntVar, IStateBool>();
        nbOccLBBefore = new HashMap<IntVar, IStateInt>();
        for (IntVar var : ArrayUtils.flatten(packingModel.getNbOcc())) {
            var.addMonitor(this);
            nbOccLB.put(var, env.makeBool(var.isInstantiated()));
            nbOccLBBefore.put(var, env.makeInt(0));
        }
        binLoadUB = env.makeBool(false);
        for (IntVar var : packingModel.getBinLoads()) {
            var.addMonitor(this);
        }
        permRemainingCapa = new PermutationIStateInt(env, packingModel.getBinLoads().length);
        computeActualLoad();
    }

    @Override
    public void onUpdate(IntVar var, IEventType evt) throws ContradictionException {
        if (nbOccLB.containsKey(var)) {
            if (IntEventType.INSTANTIATE != evt && IntEventType.INCLOW != evt) return;
            nbOccLB.get(var).set(true);
        }
        else {
            if ((IntEventType.DECUPP != evt) && (IntEventType.INSTANTIATE != evt)) return;
            binLoadUB.set(true);
        }
        capaCalculated.set(false);
    }

    private void computeActualLoad() {
        binLoadUB.set(false);
        HashMap<Integer, Integer> quantityAddedToBin = new HashMap<Integer, Integer>();
        for(int j = 0; j < packingModel.getNbOcc().length; j ++)
            for (int i = 0; i < packingModel.getNbOcc()[0].length; i++)
                if (nbOccLB.get(packingModel.getNbOcc()[j][i]).get() && packingModel.getNbOcc()[j][i].getLB() != nbOccLBBefore.get(packingModel.getNbOcc()[j][i]).get()) {
                    int binSorted = permRemainingCapa.getSorted(j);
                    quantityAddedToBin.put(binSorted, packingModel.getSizesItemsOccs()[i] * (packingModel.getNbOcc()[j][i].getLB()  - nbOccLBBefore.get(packingModel.getNbOcc()[j][i]).get()) + (quantityAddedToBin.getOrDefault(binSorted, 0)));
                    nbOccLB.get(packingModel.getNbOcc()[j][i]).set(false);
                    nbOccLBBefore.get(packingModel.getNbOcc()[j][i]).set(packingModel.getNbOcc()[j][i].getLB());
                }
        int[] prevLoads = Arrays.stream(actualBinLoads).mapToInt(IStateInt::get).toArray();
        for (Integer bin : quantityAddedToBin.keySet()) {
            prevLoads[bin] += quantityAddedToBin.get(bin);
        }
        int[] remainingCapa = new int[packingModel.getBinLoads().length];
        for (int i = 0; i < packingModel.getBinLoads().length; i ++) remainingCapa[i] = packingModel.getBinLoads()[permRemainingCapa.getUnsorted(i)].getUB() - prevLoads[i];
        int[] permCapa = Utils.getPerm(remainingCapa, true);
        int[] nextLoads = new Permutation(permCapa).getSortedTbl(prevLoads);
        for (int j = 0; j < packingModel.getBinLoads().length; j ++) actualBinLoads[j].set(nextLoads[j]);
        permRemainingCapa.composeWithSorted(permCapa);
    }

    private int[] computeRemainingCap() {
        int[] remainingCapa = new int[packingModel.getBinLoads().length];
        for (int i = 0; i < packingModel.getBinLoads().length; i ++) remainingCapa[i] = packingModel.getBinLoads()[permRemainingCapa.getUnsorted(i)].getUB() - actualBinLoads[i].get();
        return remainingCapa;
    }

    private void testComputedRemainingCapa() {
        if (!capaCalculated.get()) {
            computeActualLoad();
            capaCalculated.set(true);
        }
    }

    /**
     * Get the remaining capacities in growing order.
     * @return The remaining capacities sorted.
     */
    public int[] getRemainingCapaSorted(){
        testComputedRemainingCapa();
        return computeRemainingCap();
    }

    /**
     * Get the permutation to apply to the initial order of bins (in the data) to get them ordered by growing remaining capacity.
     * The i-th bin in the ordered by growing capacity table correspond to the perm[i]-th bin in the initial order (in the data).
     * @return The permutation.
     */
    public Permutation getPermRemainingCapa() {
        testComputedRemainingCapa();
        return permRemainingCapa.getPermutation();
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
        //TODO Improve to consider <= and >= decisions.
        if (!(lastIntDec.getDecOp().equals(DecisionOperatorFactory.makeIntNeq()) && left)
			&& !(lastIntDec.getDecOp().equals(DecisionOperatorFactory.makeIntEq()) && !left)) return;
		//System.out.println("good");
		capaBinBefore = this.getRemainingCapaSorted();
		permCapaBefore = new Permutation(this.getPermRemainingCapa());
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
        int nbOcc = (int) lastDec.getDecisionValue();
		int iLastBin = idxVarInProp / packingModel.getNbOcc()[0].length; //In unsorted view
		int iLastItem = idxVarInProp % packingModel.getNbOcc()[0].length; //Not sorted
        /*System.out.println("nbBins : " + packingModel.getData().getNbBins());
        System.out.println("nbOcc : " + nbOcc);
        System.out.println("iLastBin : " + iLastBin);
        System.out.println("iLastItem : " + iLastItem);
        System.out.println("Sizes Items : " + Arrays.toString(packingModel.getData().getSizesItems()));*/
		int[] simItem = getItemsSimilar(iLastBin, iLastItem, nbOcc);
		int[] simBins = getBinsSimilar(iLastBin, iLastItem, nbOcc);
		IEnvironment env = vars[0].getModel().getEnvironment();
		/*System.out.println("Rem capa : " + Arrays.toString(capaBinBefore));
		System.out.println("Perm : " + Arrays.toString(permCapaBefore.getSortedToUnsorted()));
        System.out.println("SimItems : " + Arrays.toString(simItem));
        System.out.println("SimBins : " + Arrays.toString(simBins));
		System.out.println("worldIndex " + env.getWorldIndex());*/
		for (int iItem : simItem) {
			//System.out.print("Remove from " + similarVar + "? ");
			//System.out.print(similarVar.instantiationWorldIndex() + " ");
			if (vars[iItem].instantiationWorldIndex() >= env.getWorldIndex()) {
				//System.out.print("Yes ");
				for (int iBin : simBins) {
					//System.out.print(iBin + " ");
                    actionOnSimilarBinItem(iBin, iItem, nbOcc, iLastBin, iLastItem);
				}
				//System.out.println();
			}
			//else System.out.println("No");
		}
		//System.out.println();
    }

    protected int[] getBinsSimilar(int iBin, int iItem, int nbOcc){
        if (iBin == packingModel.getData().getNbBins()) return new int[]{iBin};
        int[] lbUb = Utils.getIndexSameThan(capaBinBefore, permCapaBefore.getSorted(iBin));
        return IntStream.range(lbUb[0], lbUb[1]).map(permCapaBefore::getUnsorted).filter(i -> i != packingModel.getData().getNbBins()).toArray();
    }

    protected int[] getItemsSimilar(int iBin, int iItem, int nbOcc){
        int[] lbUbSimSizes = Utils.getIndexSameThan(packingModel.getSizesItemsOccs(), packingModel.getPermSizesItemsOccs().getSorted(iItem));
        int[] lbUbSimValues = Utils.getIndexSameThan(packingModel.getValuesItemsOccs(), packingModel.getPermValuesItemsOccs().getSorted(iItem));
        return IntStream.range(lbUbSimSizes[0], lbUbSimSizes[1]).map(packingModel.getPermSizesItemsOccs()::getUnsorted)
                .filter(i -> lbUbSimValues[0] <= packingModel.getPermValuesItemsOccs().getSorted(i) && lbUbSimValues[1] >= packingModel.getPermValuesItemsOccs().getSorted(i)).toArray();
    }

    protected void actionOnSimilarBinItem(int iBin, int iItem, int nbOcc, int iLastBin, int iLastItem) throws ContradictionException {
        packingModel.getNbOcc()[iBin][iItem].removeValue(nbOcc, this);
    }

	@Override
	public ESat isEntailed() {
		return ESat.TRUE;
	}
}
