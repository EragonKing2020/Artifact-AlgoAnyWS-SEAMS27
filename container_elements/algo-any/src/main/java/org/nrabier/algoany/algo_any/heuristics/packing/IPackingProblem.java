package org.nrabier.algoany.algo_any.heuristics.packing;

import org.nrabier.algoany.algo_any.data.DataBinPacking1D;

public interface IPackingProblem<D extends DataBinPacking1D> {
    public int getValueSolution(D data, int[] itemBins);
}
