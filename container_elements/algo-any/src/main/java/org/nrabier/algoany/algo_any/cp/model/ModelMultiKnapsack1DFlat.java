package org.nrabier.algoany.algo_any.cp.model;

import org.chocosolver.solver.variables.IntVar;
import org.chocosolver.util.tools.ArrayUtils;
import org.nrabier.algoany.algo_any.data.DataMultiKnapsack1D;
import org.nrabier.algoany.algo_any.data.MKPUB;
import org.nrabier.algoany.algo_any.utils.Permutation;

import java.util.*;
import java.util.stream.IntStream;

public class ModelMultiKnapsack1DFlat extends ModelMultiKnapsack1D {

    public ModelMultiKnapsack1DFlat(DataMultiKnapsack1D data) {
        super(data);
    }

    @Override
    protected void initialiseNbOcc(){
        int nbBins = data.getNbBins() + 1;
        int nbItems = data.getNbItems();
        nbOcc = new IntVar[nbBins][nbItems];
        for (int i = 0; i < nbItems; i++) {
            for  (int j = 0; j < nbBins; j++) {
                nbOcc[j][i] = model.boolVar("nbOcc[" + j + "," + i + "]");
            }
        }
    }

    protected void constraintNbOcc(){
        for (int i = 0; i < data.getNbItems(); i++) {
            model.sum("sumOccItem[" + i + "]", ArrayUtils.getColumn(nbOcc, i)).eq(1).post();
        }
    }

    @Override
    protected void constraintKnapsackLarge() {
        int[] sizeItemsTypes = getSizesItemsOccs();
        int[] valueItemsTypes = getValuesItemsOccs();
        IntVar[] occs = IntStream.range(0, nbOcc[0].length)
                .mapToObj(i -> model.sum("sumOccItemPlaced[" + i + "]", Arrays.copyOfRange(ArrayUtils.getColumn(nbOcc, i), 0, getData().getNbBins()/*Exclude dummy*/)).intVar()).toArray(IntVar[]::new);
        IntVar sizeTotPlaced = model.sum("sizeTotPlaced", Arrays.copyOfRange(binLoads, 0, getData().getNbBins() /*Exclude dummy*/));
        model.knapsack(occs, sizeTotPlaced, valTot,  sizeItemsTypes, valueItemsTypes).post();
        for (IntVar occ : occs) model.arithm(occ, "<=", 1).post();
    }

    protected void constraintOccItemBin(){
        IntVar un = model.intVar("Cst", 1);
        for (int i = 0; i < getData().getNbItems(); i++) {
            IntVar[] occI = ArrayUtils.getColumn(nbOcc, i);
            model.element(un, occI, itemBin[i], 0).post();
        }
    }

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
