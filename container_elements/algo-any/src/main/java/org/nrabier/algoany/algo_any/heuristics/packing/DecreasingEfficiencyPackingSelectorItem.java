package org.nrabier.algoany.algo_any.heuristics.packing;

import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.data.DataMultiKnapsack1D;
import org.nrabier.algoany.algo_any.utils.Permutation;

public class DecreasingEfficiencyPackingSelectorItem extends PackingSelectorItem<DataMultiKnapsack1D> {
    int indexSortedItem;

    public void init(DataMultiKnapsack1D data) {
        super.init(data);
        indexSortedItem = 0;
    }

    @Override
    public int getItem(int[] itemBins, int[] remainingCapas, Permutation permRemainingCapas, int bin) {
        for (;indexSortedItem < data.getNbItems() && itemBins[data.getPermEfficiencies().getUnsorted(indexSortedItem)] != -2; indexSortedItem ++);
        if (indexSortedItem >= data.getNbItems()) return -1;
        return data.getPermEfficiencies().getUnsorted(indexSortedItem);
    }
}
