package org.nrabier.algoany.algo_any.cp.model;

import org.chocosolver.memory.IEnvironment;
import org.chocosolver.memory.IStateBool;
import org.chocosolver.memory.IStateInt;
import org.chocosolver.solver.variables.IVariableMonitor;
import org.chocosolver.solver.variables.IntVar;
import org.chocosolver.solver.variables.events.IEventType;
import org.chocosolver.solver.variables.events.IntEventType;
import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.utils.Permutation;
import org.nrabier.algoany.algo_any.utils.PermutationIStateInt;
import org.nrabier.algoany.algo_any.utils.Utils;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * The abstract class to create a BinPackingModel1D.
 * @author Nathan RABIER
 *
 */
public abstract class ModelPackingItemBin1D<D extends DataBinPacking1D> extends ModelPacking1D<D> implements IVariableMonitor<IntVar> {
	protected IntVar[] itemBin;

	// Used in some strategies/propagators
	// Calculate the remaining capacity of each bin.
	IStateBool capaCalculated;
	IStateInt indexInCapaSorted;
	Map<IntVar,IStateBool> itemBinJustInstantiated;
	IStateBool binLoadUB;
	IStateInt[] actualBinLoads;
	PermutationIStateInt permRemainingCapa;

	protected ModelPackingItemBin1D(D data) {
		this(data, false);
	}

    protected ModelPackingItemBin1D(D data, boolean addDummyBin) {
        super(data, addDummyBin);
    }
    /**
     * Initialize variables and set the constraints.
     */
    public void setConstraints() {
        initialiseVars();
        constraints();
        initialiseIState();
    }

	/**
	 * Initialise the variables.
	 */
	protected void initialiseVars() {
        super.initialiseVars();
		int nbBins = this.getBinLoads().length;
		int nbItems = data.getNbItems();
		this.itemBin = model.intVarArray("itemBin", nbItems, 0, nbBins - 1);
	}
	
	/**
	 * Initialise the IState objects.
	 */
	protected void initialiseIState() {
		IEnvironment env = model.getEnvironment();
		actualBinLoads = new IStateInt[this.getBinLoads().length];
		for (int j = 0; j < this.getBinLoads().length; j ++) {
			actualBinLoads[j] = env.makeInt(0);
		}
		indexInCapaSorted = env.makeInt(-1);
		capaCalculated = env.makeBool(false);
		itemBinJustInstantiated = new HashMap<IntVar, IStateBool>();
		for (IntVar var : itemBin) {
			var.addMonitor(this);
			itemBinJustInstantiated.put(var, env.makeBool(var.isInstantiated()));
		}
		binLoadUB = env.makeBool(false);
		for (IntVar var : binLoads) {
			var.addMonitor(this);
		}
		permRemainingCapa = new PermutationIStateInt(env, this.getBinLoads().length);
		computeActualLoad();
	}

	
	@Override
	public void onUpdate(IntVar var, IEventType evt) {
		if (itemBinJustInstantiated.containsKey(var)) {
			if (IntEventType.INSTANTIATE != evt) return;
			itemBinJustInstantiated.get(var).set(true);
		}
		else {
			if ((IntEventType.DECUPP != evt) && (IntEventType.INSTANTIATE != evt)) return;
			binLoadUB.set(true);
		}
		capaCalculated.set(false);
		indexInCapaSorted.set(-1);
	}

	/*
	@Override
	public void afterDownBranch(boolean left){
		//System.out.println("afterDownBranch");
		if (left) testComputedRemainingCapa();
	}

	@Override
	public void beforeDownBranch(boolean left){
		//System.out.println("before down branch : " + left);
		//if (left) testComputedRemainingCapa();
	}
	@Override
	public void afterUpBranch(){
		//System.out.println("after up branch");
		testComputedRemainingCapa();
	}*/

	/*@Override
	public void beforeOpenNode(){
		testComputedRemainingCapa();
	}*/

	/**
	 * Compute and store the actual loads in each bin,
	 * according to the instantiated variables.
	 * Compute also the permutation related to the increasing remaining capacities.
	 */
	private void computeActualLoad() {
		binLoadUB.set(false);
		HashMap<Integer, Integer> quantityAddedToBin = new HashMap<Integer, Integer>();
		for(int j = 0; j < data.getNbItems(); j ++)
			if (itemBinJustInstantiated.get(getItemBin()[j]).get() && getItemBin()[j].isInstantiated()) {
				int binSorted = permRemainingCapa.getSorted(getItemBin()[j].getValue());
				quantityAddedToBin.put(binSorted, data.getSizesItems()[j] + (quantityAddedToBin.getOrDefault(binSorted, 0)));
				itemBinJustInstantiated.get(getItemBin()[j]).set(false);
			}
		Boolean[] notEmpty = permRemainingCapa.getPermutation().getSortedTbl(Arrays.stream(binLoads).map(b -> b.getLB() > 0).toArray(Boolean[]::new));
		int[] prevLoads = Arrays.stream(actualBinLoads).mapToInt(IStateInt::get).toArray();
		for (Integer bin : quantityAddedToBin.keySet()) {
			prevLoads[bin] += quantityAddedToBin.get(bin);
		}
		int[] remainingCapa = new int[this.getBinLoads().length];
		for (int i = 0; i < this.getBinLoads().length; i ++) remainingCapa[i] = getBinLoads()[permRemainingCapa.getUnsorted(i)].getUB() - prevLoads[i];
		int[] permCapa = Utils.getPerm(remainingCapa, true, notEmpty);
		int[] nextLoads = new Permutation(permCapa).getSortedTbl(prevLoads);
		for (int j = 0; j < this.getBinLoads().length; j ++) actualBinLoads[j].set(nextLoads[j]);
		permRemainingCapa.composeWithSorted(permCapa);
	}
	
	private int[] computeRemainingCap() {
		int[] remainingCapa = new int[this.getBinLoads().length];
		for (int i = 0; i < this.getBinLoads().length; i ++) remainingCapa[i] = getBinLoads()[permRemainingCapa.getUnsorted(i)].getUB() - actualBinLoads[i].get();
		return remainingCapa;
	}
	
	/**
	 * Test if it is needed to recalculate the remaining capacities.
	 */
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

    public IStateInt getIndexInCapaSorted() {
        return indexInCapaSorted;
    }

    public boolean getCapaCalculated() {
        return capaCalculated.get();
    }

	public IntVar[] getItemBin() {
		return itemBin;
	}
}
