package org.nrabier.algoany.algo_any.cp.model;

import org.chocosolver.solver.variables.IntVar;
import org.nrabier.algoany.algo_any.utils.Permutation;

import java.util.List;
import java.util.Map;

public interface IModelMultiKnapsack1D {

    public IntVar[] getBinValues();

    public IntVar[][] getNbOcc();

    public IntVar getValTot();

    public Map<Integer, List<Integer>> getItemsByType();

    public int[] getKeysItemsByType();

    public int[] getValuesItemsOccs();

    public Permutation getPermValuesItemsOccs();

    public int[] getSizesItemsOccs();

    public Permutation getPermSizesItemsOccs();

    public double[] getEfficiencyItemsOccs();

    public Permutation getPermEfficiencyItemsOccs();

    public Map<Integer, List<Integer>> getTypesDominatedByType();

    public default int getNbTypesItems() {
        return getKeysItemsByType().length;
    }
}
