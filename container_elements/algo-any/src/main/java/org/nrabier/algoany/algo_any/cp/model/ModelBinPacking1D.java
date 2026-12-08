package org.nrabier.algoany.algo_any.cp.model;

import org.chocosolver.solver.variables.IntVar;
import org.nrabier.algoany.algo_any.data.BPLB;
import org.nrabier.algoany.algo_any.data.DataBinPacking1D;

/**
 * The abstract class to create a BinPackingModel1D.
 * @author Nathan RABIER
 *
 */
public abstract class ModelBinPacking1D extends ModelPackingItemBin1D<DataBinPacking1D> {
    protected IntVar nbUsedBins;

	protected <D extends DataBinPacking1D> ModelBinPacking1D(D data) {
		super(data);
	}

    @Override
    public void initialiseVars(){
        super.initialiseVars();
        this.nbUsedBins = model.intVar("obj", 1, data.getNbBins());
    }

    @Override
    protected void constraints(){
        constraintBinPack();
        constraintNbUsedBins();
        constraintLB();
    }
	
	/**
	 * Post the constraint to have nbUsedBins equals to the number of different values in the itemBin variables.
	 */
	protected void constraintNbUsedBins() {
		//model.nValues(itemBin, nbUsedBins).post(); //Works but take a lot of time during propagation.
		IntVar cntEmpty = model.count("nbEmptyBins",0, binLoads);
		model.arithm(nbUsedBins, "=", model.intVar(data.getNbBins()) ,"-",cntEmpty).post();
	}
	
	/**
	 * Constraint that nbUsedBins will be greater than a lower bound.
	 */
	protected void constraintLB() {
		model.arithm(this.getObjectiveVar(), ">=", BPLB.getLBMax(data)).post();
		//System.out.println("LB : " + data.getLBMax());
	}
	
	/**nbUsedBins
	 * Constraint linking the binLoads and ItemBin.
	 */
	protected abstract void constraintBinPack();


    public IntVar getNbUsedBins() {
        return nbUsedBins;
    }

	public IntVar[] getDecisionsVars() {
		return getItemBin();
	}

	public IntVar getObjectiveVar() {
		return this.getNbUsedBins();
	}

    public boolean maximizeOptimisation() {
        return false;
    }
}
