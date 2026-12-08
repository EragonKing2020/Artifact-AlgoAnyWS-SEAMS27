package org.nrabier.algoany.algo_any.cp.model;

import org.nrabier.algoany.algo_any.cp.constraint.ConstraintMKP1DBPSize;
import org.nrabier.algoany.algo_any.cp.constraint.ConstraintMKP1DBPValue;
import org.nrabier.algoany.algo_any.data.DataMultiKnapsack1D;
import org.nrabier.algoany.algo_any.utils.Permutation;

import java.util.*;
import java.util.stream.IntStream;

public class ModelMultiKnapsack1DFlatNOKP extends ModelMultiKnapsack1D {

    public ModelMultiKnapsack1DFlatNOKP(DataMultiKnapsack1D data) {
        super(data);
    }

    @Override
    protected void initialiseNbOcc(){}

    @Override
    protected void constraintNbOcc(){}

    @Override
    protected void constraintKnapsackIndividuals() {
        (new ConstraintMKP1DBPSize<ModelMultiKnapsack1DFlatNOKP>()).setConstraints(this);
        (new ConstraintMKP1DBPValue<ModelMultiKnapsack1DFlatNOKP>()).setConstraints(this);
    }

    @Override
    protected void constraintKnapsackLarge() {}

    @Override
    protected void constraintOccItemBin(){}

    @Override
    public Map<Integer, List<Integer>> getItemsByType() {
        Map<Integer, List<Integer>> itemsByType = new HashMap<>();
        IntStream.range(0, getData().getNbItems()).forEach(i -> {
            ArrayList<Integer> items = new ArrayList<>();
            items.add(i);
            itemsByType.put(i, items);
        });
        return itemsByType;
    }

    @Override
    public int[] getKeysItemsByType() {
        return IntStream.range(0, getData().getNbItems()).toArray();
    }

    public Map<Integer, List<Integer>> getTypesDominatedByType() {
        Map<Integer, List<Integer>> mapDominatedTypes = new HashMap<>();
        for (int t1 = 0; t1 < getData().getNbItems(); t1++) {
            int t1Unsorted = getData().getPermValues().getUnsorted(t1);
            mapDominatedTypes.put(t1Unsorted, new ArrayList<Integer>());
            int tSameValue = t1 - 1;
            for (; tSameValue >= 0 && getData().getValuesItems()[getData().getPermValues().getUnsorted(tSameValue)] == getData().getValuesItems()[t1Unsorted]; tSameValue--);
            for (int t2 = tSameValue + 1; t2 < getData().getNbItems(); t2++) {
                int t2Unsorted = getData().getPermValues().getUnsorted(t2);
                if (getData().getSizesItems()[t1Unsorted] < getData().getSizesItems()[t2Unsorted] || getData().getSizesItems()[t1Unsorted] <= getData().getSizesItems()[t2Unsorted] && getData().getValuesItems()[t1Unsorted] > getData().getValuesItems()[t2Unsorted]) {
                    mapDominatedTypes.get(t1Unsorted).add(t2Unsorted);
                }
            }
        }
        return mapDominatedTypes;
    }

    @Override
    public int[] getSizesItemsOccs() {
        return getData().getSizesItems();
    }

    @Override
    public Permutation getPermSizesItemsOccs() {
        return getData().getPermSizes();
    }

    @Override
    public double[] getEfficiencyItemsOccs() {
        return getData().getEfficienciesItems();
    }

    @Override
    public Permutation getPermEfficiencyItemsOccs() {
        return getData().getPermEfficiencies();
    }

    @Override
    public int[] getValuesItemsOccs() {
        return getData().getValuesItems();
    }

    @Override
    public Permutation getPermValuesItemsOccs() {
        return getData().getPermValues();
    }
}
