package org.nrabier.algoany.algo_any.heuristics.packing;

import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.utils.Permutation;

public interface IPackingSelectorBin<D extends DataBinPacking1D> {

    public void init(D data);

    public int getBin(int[] itemBins, int[] remainingCapas, Permutation permRemainingCapas, int item);
}
