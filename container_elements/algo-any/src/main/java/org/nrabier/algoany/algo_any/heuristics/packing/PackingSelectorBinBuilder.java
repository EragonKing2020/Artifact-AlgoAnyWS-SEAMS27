package org.nrabier.algoany.algo_any.heuristics.packing;

import org.nrabier.algoany.algo_any.data.DataBinPacking1D;

public class PackingSelectorBinBuilder {
    public static <D extends DataBinPacking1D> IPackingSelectorBin<? super D> build(Class<? extends IPackingSelectorBin<? super D>> binSelectorType) {
        try {
            return binSelectorType.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
