package org.nrabier.algoany.algo_any.gurobi;

import com.gurobi.gurobi.*;
import org.nrabier.algoany.algo_any.data.Data;
import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolutionPacking;
import org.nrabier.algoany.algo_any.utils.GurobiUtils;

public abstract class ModelGurobiPacking1D<D extends DataBinPacking1D, WS extends ResultSolutionPacking> extends ModelGurobi<D, WS> {
    protected boolean dummyBin;

    public ModelGurobiPacking1D() {}

    public ModelGurobiPacking1D(D data) {
        this(data, false);
    }

    public ModelGurobiPacking1D(D data, boolean dummyBin) {
        super();
        setParamsObj(data, dummyBin);
        buildModel();
    }

    protected void setParamsObj(D data, boolean dummyBin) {
        super.setParamsObj(data);
        this.dummyBin = dummyBin;
    }

    protected void setConstraints() throws GRBException {
        setConstraintCapacity();
        setConstraintUnicity();
    }

    protected abstract void setConstraintCapacity();

    protected abstract void setConstraintUnicity();

    public int getNbBinsWithDummy() {
        return data.getNbBins() + (dummyBin ? 1 : 0);
    }

    public boolean isDummyBin() {
        return dummyBin;
    }
}
