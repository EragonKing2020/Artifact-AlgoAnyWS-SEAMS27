package org.nrabier.algoany.algo_any.heuristics.packing;

import org.nrabier.algoany.algo_any.data.DataBinPacking1D;

public class PackingSelectorItemBuilder {
    public static <D extends DataBinPacking1D> IPackingSelectorItem<? super D> build(Class<? extends IPackingSelectorItem<? super D>> itemSelectorType) {
        try {
            return itemSelectorType.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
