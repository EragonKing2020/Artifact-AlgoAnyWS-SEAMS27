package org.nrabier.algoany.algo_any.heuristics.packing;

import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.data.DataMultiKnapsack1D;

import java.util.Arrays;

public class BPPackingProblem implements IPackingProblem<DataBinPacking1D> {
    @Override
    public int getValueSolution(DataBinPacking1D data, int[] itemBins) {
        return (int) Arrays.stream(itemBins).filter(i -> i >= 0 && i < data.getNbBins()).distinct().count();
    }
}
