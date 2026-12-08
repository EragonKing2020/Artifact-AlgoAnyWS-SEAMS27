package org.nrabier.algoany.algo_any.heuristics.packing;

import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.utils.Permutation;

public class BestFitPackingSelectorBin extends PackingSelectorBin<DataBinPacking1D> {

    @Override
    public void init(DataBinPacking1D data) {
        super.init(data);
    }

    @Override
    public int getBin(int[] itemBins, int[] remainingCapas, Permutation permRemainingCapas, int item) {
        if (item < 0 || item >= data.getNbItems()) return -2;
        int sizeItem = data.getSizesItems()[item];
        if (remainingCapas[permRemainingCapas.getUnsorted(0)] < sizeItem) return -1;
        int inf = 0;
        int sup = remainingCapas.length;
        while (sup - inf > 1) {
            int mid = (sup - inf) / 2 + inf;
            int capaMid = remainingCapas[permRemainingCapas.getUnsorted(mid)];
            if (capaMid == sizeItem)
                return permRemainingCapas.getUnsorted(mid);
            if (capaMid > sizeItem) {
                inf = mid;
            } else {
                sup = mid;
            }
        }
        return permRemainingCapas.getUnsorted(inf);
    }
}
