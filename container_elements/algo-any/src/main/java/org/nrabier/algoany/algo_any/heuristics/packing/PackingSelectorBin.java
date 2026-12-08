package org.nrabier.algoany.algo_any.heuristics.packing;

import org.nrabier.algoany.algo_any.data.DataBinPacking1D;

public abstract class PackingSelectorBin<D extends DataBinPacking1D> implements IPackingSelectorBin<D> {
    D data;

    public void init(D data) {
        this.data = data;
    }
}
