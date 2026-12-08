package org.nrabier.algoany.algo_any.cp.model;

import org.chocosolver.solver.variables.IntVar;
import org.chocosolver.util.tools.ArrayUtils;
import org.nrabier.algoany.algo_any.cp.constraint.PropagatorOccsToOrdered;
import org.nrabier.algoany.algo_any.data.DataMultiKnapsack1D;
import org.nrabier.algoany.algo_any.utils.Permutation;
import org.nrabier.algoany.algo_any.utils.Utils;

import java.util.*;
import java.util.stream.IntStream;

public class ModelMultiKnapsack1DMultOccs extends ModelMultiKnapsack1D {
    protected Map<Integer, List<Integer>> itemsByType;
    protected int[] keysItemsByType;
    protected int[] sizesItemsOccs;
    protected Permutation permSizesItemsOccs;
    protected int[] valuesItemsOccs;
    protected Permutation permValuesItemsOccs;
    protected double[] efficienciesItemsOccs;
    protected Permutation permEfficienciesItemsOccs;


    public ModelMultiKnapsack1DMultOccs(DataMultiKnapsack1D data) {
        super(data);
    }

    @Override
    protected void initialiseVars(){
        this.itemsByType = getData().getItemsGroupedByType();
        keysItemsByType = itemsByType.keySet().stream().mapToInt(Integer::intValue).toArray();
        sizesItemsOccs = IntStream.range(0, itemsByType.size()).map(i -> getData().getSizesItems()[itemsByType.get(keysItemsByType[i]).getFirst()]).toArray();
        permSizesItemsOccs = new Permutation(Utils.getPerm(sizesItemsOccs, false));
        valuesItemsOccs = IntStream.range(0, itemsByType.size()).map(i -> getData().getValuesItems()[itemsByType.get(keysItemsByType[i]).getFirst()]).toArray();
        permValuesItemsOccs = new Permutation(Utils.getPerm(valuesItemsOccs, false));
        efficienciesItemsOccs = IntStream.range(0, itemsByType.size()).mapToDouble(i -> getData().getEfficienciesItems()[itemsByType.get(keysItemsByType[i]).getFirst()]).toArray();
        permEfficienciesItemsOccs = new Permutation(Utils.getPerm(efficienciesItemsOccs, false));
        super.initialiseVars();
    }

    @Override
    protected void initialiseNbOcc() {
        int nbBins = data.getNbBins() + 1;
        nbOcc = new IntVar[nbBins][itemsByType.size()];
        for (int i = 0; i < itemsByType.size(); i++) {
            int maxOccI = itemsByType.get(keysItemsByType[i]).size();
            for  (int j = 0; j < nbBins; j++) {
                nbOcc[j][i] = model.intVar("nbOcc[" + j + "," + i + "]", 0, maxOccI);
            }
        }
        //System.out.println(Arrays.toString(keysItemsByType));
        //System.out.println(itemsByType);
    }

    protected void constraintNbOcc(){
        for (int i = 0; i < itemsByType.size(); i++) {
            model.sum("sumOccItem[" + i + "]", ArrayUtils.getColumn(nbOcc, i)).eq(itemsByType.get(keysItemsByType[i]).size()).post();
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
        for (int i = 0; i < occs.length; i++) model.arithm(occs[i], "<=", itemsByType.get(keysItemsByType[i]).size()).post();
    }

    protected void constraintOccItemBin(){
        for (int i = 0; i < itemsByType.size(); i++) {
            IntVar[] occI = ArrayUtils.getColumn(nbOcc, i);
            IntVar[] itemsToBin = itemsByType.get(keysItemsByType[i]).stream().map(it -> itemBin[it]).toArray(IntVar[]::new);
            int[] values = IntStream.range(0, this.getBinLoads().length).toArray();
            model.globalCardinality(itemsToBin, values, occI, true).post();
            /*for (int k = 0; k < itemsToBin.length - 1; k++)
                model.arithm(itemsToBin[k], "<=", itemsToBin[k + 1]).post();
            new Constraint("occsToOrdered", new PropagatorOccsToOrdered(itemsToBin, occI, 0)).post();*/
        }
    }

    @Override
    public int[] getSizesItemsOccs(){
        return sizesItemsOccs;
    }

    @Override
    public Permutation getPermSizesItemsOccs() {
        return permSizesItemsOccs;
    }

    @Override
    public double[] getEfficiencyItemsOccs() {
        return efficienciesItemsOccs;
    }

    @Override
    public Permutation getPermEfficiencyItemsOccs() {
        return permEfficienciesItemsOccs;
    }

    @Override
    public int[] getValuesItemsOccs(){
        return valuesItemsOccs;
    }

    @Override
    public Permutation getPermValuesItemsOccs() {
        return permValuesItemsOccs;
    }

    public Map<Integer, List<Integer>> getItemsByType() {
        return itemsByType;
    }

    public int[] getKeysItemsByType() {
        return keysItemsByType;
    }

    public Map<Integer, List<Integer>> getTypesDominatedByType() {
        Map<Integer, List<Integer>> mapDominatedTypes = new HashMap<>();
        for (int t1 = 0; t1 < itemsByType.size(); t1++) {
            int t1Unsorted = permValuesItemsOccs.getUnsorted(t1);
            mapDominatedTypes.put(t1Unsorted, new ArrayList<Integer>());
            int tSameValue = t1 - 1;
            for (; tSameValue >= 0 && valuesItemsOccs[permValuesItemsOccs.getUnsorted(tSameValue)] == valuesItemsOccs[t1Unsorted]; tSameValue--);
            for (int t2 = tSameValue + 1; t2 < itemsByType.size(); t2++) {
                int t2Unsorted = permValuesItemsOccs.getUnsorted(t2);
                if (sizesItemsOccs[t1Unsorted] < sizesItemsOccs[t2Unsorted] || sizesItemsOccs[t1Unsorted] <= sizesItemsOccs[t2Unsorted] && valuesItemsOccs[t1Unsorted] > valuesItemsOccs[t2Unsorted]) {
                    mapDominatedTypes.get(t1Unsorted).add(t2Unsorted);
                }
            }
        }
        return mapDominatedTypes;
    }
}
