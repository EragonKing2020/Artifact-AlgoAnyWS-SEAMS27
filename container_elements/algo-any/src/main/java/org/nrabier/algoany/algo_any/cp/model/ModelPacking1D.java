package org.nrabier.algoany.algo_any.cp.model;

import org.chocosolver.solver.variables.IntVar;
import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.utils.Permutation;
import org.nrabier.algoany.algo_any.utils.PermutationIStateInt;
import org.nrabier.algoany.algo_any.utils.Utils;

import java.util.Arrays;

/**
 * The abstract class to create a BinPackingModel1D.
 * @author Nathan RABIER
 *
 */
public abstract class ModelPacking1D<D extends DataBinPacking1D> extends ModelTest<D> {
	protected IntVar[] binLoads;
    protected boolean dummyBin;

	protected ModelPacking1D(D data) {
		this(data, false);
	}

    protected ModelPacking1D(D data, boolean addDummyBin) {
        super();
        setParamsObj(data, addDummyBin);
        System.out.println("Dummy ? " + addDummyBin);
        setConstraints();
    }

    protected void setParamsObj(D data, boolean addDummyBin) {
        super.setParamsObj(data);
        this.dummyBin = addDummyBin;
    }

    protected abstract void constraints();

    /**
     * Initialize variables and set the constraints.
     */
    public void setConstraints() {
        initialiseVars();
        constraints();
    }

	/**
	 * Initialise the variables.
	 */
	protected void initialiseVars() {
		int nbBins = data.getNbBins();
		this.binLoads = new IntVar[nbBins + (isDummyBin() ? 1 : 0)];
		for (int i = 0; i < nbBins; i ++) this.binLoads[i] = model.intVar("binLoads[" + i + "]", 0, data.getCapacitiesBins()[i]);
        if (isDummyBin()) this.binLoads[nbBins] = model.intVar("binLoads[" + nbBins + "]", 0, Arrays.stream(data.getSizesItems()).sum());
	}

	
	public IntVar[] getBinLoads() {
		return binLoads;
	}

    public boolean isDummyBin() {
        return dummyBin;
    }
}
