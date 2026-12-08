package org.nrabier.algoany.algo_any.heuristics.packing;

import org.nrabier.algoany.algo_any.data.DataBinPacking1D;

public class PackingProblemBuilder {
    public static <D extends DataBinPacking1D> IPackingProblem<? super D> build(Class<? extends IPackingProblem<? super D>> packingProblemType) {
        try {
            return packingProblemType.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
