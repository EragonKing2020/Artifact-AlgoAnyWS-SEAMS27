package org.nrabier.algoany.algo_any.heuristics.packing;

import org.nrabier.algoany.algo_any.data.DataBinPacking1D;

public abstract class PackingSelectorItem<D extends DataBinPacking1D> implements IPackingSelectorItem<D> {
    D data;

    public void init(D data) {
        this.data = data;
    }
}
