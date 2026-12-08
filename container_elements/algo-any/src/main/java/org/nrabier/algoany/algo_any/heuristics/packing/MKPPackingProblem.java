package org.nrabier.algoany.algo_any.heuristics.packing;

import org.nrabier.algoany.algo_any.data.DataMultiKnapsack1D;

import java.util.stream.IntStream;

public class MKPPackingProblem implements IPackingProblem<DataMultiKnapsack1D> {
    @Override
    public int getValueSolution(DataMultiKnapsack1D data, int[] itemBins) {
        return IntStream.range(0, itemBins.length).filter(i -> itemBins[i] >= 0 && itemBins[i] < data.getNbBins()).reduce(0, (r, i) -> r + data.getValuesItems()[i]);
    }
}
