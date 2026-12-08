package org.nrabier.algoany.algo_any.cp.model;

import org.chocosolver.solver.variables.IntVar;
import org.chocosolver.util.tools.ArrayUtils;
import org.nrabier.algoany.algo_any.data.DataMultiKnapsack1D;
import org.nrabier.algoany.algo_any.data.MKPUB;
import org.nrabier.algoany.algo_any.utils.Permutation;
import org.nrabier.algoany.algo_any.utils.Utils;

import java.util.*;
import java.util.stream.IntStream;

public class ModelMultiKnapsack1DWithoutItemBin extends ModelPacking1D<DataMultiKnapsack1D> implements IModelMultiKnapsack1D {
    IntVar valTot;
    IntVar[] binValues;
    IntVar[][] nbOcc;
    Map<Integer, List<Integer>> itemsByType;
    int[] keysItemsByType;
    int[] sizesItemsOccs;
    Permutation permSizesItemsOccs;
    int[] valuesItemsOccs;
    Permutation permValuesItemsOccs;
    double[] efficienciesItemsOccs;
    Permutation permEfficienciesItemsOccs;


    public ModelMultiKnapsack1DWithoutItemBin(DataMultiKnapsack1D data) {
        super(data);
    }

    @Override
    protected void initialiseVars(){
        int nbBins = data.getNbBins();
        int nbItems = data.getNbItems();
        this.binLoads = new IntVar[nbBins + 1];
        for (int i = 0; i < nbBins; i ++) this.binLoads[i] = model.intVar("binLoads[" + i + "]", 0, data.getCapacitiesBins()[i]);
        this.binLoads[nbBins] = model.intVar("binLoads[" + nbBins + "]", 0, Arrays.stream(data.getSizesItems()).sum());
        this.itemsByType = getData().getItemsGroupedByType();
        keysItemsByType = itemsByType.keySet().stream().mapToInt(Integer::intValue).toArray();
        nbOcc = new IntVar[nbBins + 1][itemsByType.size()];
        for (int i = 0; i < itemsByType.size(); i++) {
            int maxOccI = itemsByType.get(keysItemsByType[i]).size();
            for  (int j = 0; j < nbBins + 1; j++) {
                nbOcc[j][i] = model.intVar("nbOcc[" + j + "," + i + "]", 0, maxOccI);
            }
        }
        int sumValues = Arrays.stream(getData().getValuesItems()).sum();
        valTot = model.intVar("valTot", 0, sumValues);
        binValues = model.intVarArray("binValues", nbBins + 1, 0, sumValues);
        sizesItemsOccs = IntStream.range(0, itemsByType.size()).map(i -> getData().getSizesItems()[itemsByType.get(keysItemsByType[i]).getFirst()]).toArray();
        permSizesItemsOccs = new Permutation(Utils.getPerm(sizesItemsOccs, false));
        valuesItemsOccs = IntStream.range(0, itemsByType.size()).map(i -> getData().getValuesItems()[itemsByType.get(keysItemsByType[i]).getFirst()]).toArray();
        permValuesItemsOccs = new Permutation(Utils.getPerm(valuesItemsOccs, false));
        efficienciesItemsOccs = IntStream.range(0, itemsByType.size()).mapToDouble(i -> getData().getEfficienciesItems()[itemsByType.get(keysItemsByType[i]).getFirst()]).toArray();
        permEfficienciesItemsOccs = new Permutation(Utils.getPerm(efficienciesItemsOccs, false));
    }

    @Override
    protected void constraints() {
        constraintSumValues();
        constraintNbOcc();
        constraintKnapsackIndividuals();
        constraintKnapsackLarge();
        constraintUB();
    }

    protected void constraintUB() {
        model.arithm(valTot, "<=", MKPUB.getUBMax(getData())).post();
    }

    protected void constraintNbOcc(){
        //System.out.println(nbOcc.length);
        //System.out.println(nbOcc[0].length);
        for (int i = 0; i < itemsByType.size(); i++) {
            model.sum("sumOccItem[" + i + "]", ArrayUtils.getColumn(nbOcc, i)).eq(itemsByType.get(keysItemsByType[i]).size()).post();
        }
    }

    protected void constraintSumValues(){
        model.sum("valTotSum", Arrays.copyOfRange(binValues, 0, data.getNbBins())).eq(valTot).post();
        int sumValues = Arrays.stream(getData().getValuesItems()).sum();
        binValues[getData().getNbBins()].neg().add(sumValues).eq(valTot).post();
    }

    protected void constraintKnapsackIndividuals(){
        int[] sizeItemsTypes = getSizesItemsOccs();
        int[] valueItemsTypes = getValuesItemsOccs();
        for (int j = 0; j < getData().getNbBins() + 1; j++)
            model.knapsack(nbOcc[j], binLoads[j], binValues[j], sizeItemsTypes, valueItemsTypes).post();
    }

    protected void constraintKnapsackLarge(){
        int[] sizeItemsTypes = getSizesItemsOccs();
        int[] valueItemsTypes = getValuesItemsOccs();
        IntVar[] occs = IntStream.range(0, itemsByType.size())
                .mapToObj(i -> model.sum("sumOccItemPlaced[" + i + "]", Arrays.copyOfRange(ArrayUtils.getColumn(nbOcc, i), 0, getData().getNbBins())).intVar()).toArray(IntVar[]::new);
        IntVar sizeTotPlaced = model.sum("sizeTotPlaced", Arrays.copyOfRange(binLoads, 0, getData().getNbBins()));
        model.knapsack(occs, sizeTotPlaced, valTot,  sizeItemsTypes, valueItemsTypes).post();
        for (int i = 0; i < occs.length; i++) model.arithm(occs[i], "<=", itemsByType.get(keysItemsByType[i]).size()).post();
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

    public Map<Integer, List<Integer>> getTypesDominatedByType() {
        Map<Integer, List<Integer>> mapDominatedTypes = new HashMap<>();
        for (int t1 = 0; t1 < itemsByType.size(); t1++) {
            int t1Unsorted = permValuesItemsOccs.getUnsorted(t1);
            mapDominatedTypes.put(keysItemsByType[t1Unsorted], new ArrayList<Integer>());
            int tSameValue = t1 - 1;
            for (; tSameValue >= 0 && valuesItemsOccs[permValuesItemsOccs.getUnsorted(tSameValue)] == valuesItemsOccs[t1Unsorted]; tSameValue--);
            for (int t2 = tSameValue + 1; t2 < itemsByType.size(); t2++) {
                int t2Unsorted = permValuesItemsOccs.getUnsorted(t2);
                if (sizesItemsOccs[t1Unsorted] < sizesItemsOccs[t2Unsorted] || sizesItemsOccs[t1Unsorted] <= sizesItemsOccs[t2Unsorted] && valuesItemsOccs[t1Unsorted] > valuesItemsOccs[t2Unsorted]) {
                    mapDominatedTypes.get(keysItemsByType[t1Unsorted]).add(keysItemsByType[t2Unsorted]);
                }
            }
        }
        return mapDominatedTypes;
    }

    public IntVar getValTot() {
        return valTot;
    }

    public IntVar[][] getNbOcc() {
        return nbOcc;
    }

    public IntVar[] getBinValues() {
        return binValues;
    }

    public Map<Integer, List<Integer>> getItemsByType() {
        return itemsByType;
    }

    public int[] getKeysItemsByType() {
        return keysItemsByType;
    }

    public IntVar[] getDecisionsVars() {
        return ArrayUtils.flatten(nbOcc);
    }

    public IntVar getObjectiveVar() {
        return valTot;
    }

    public boolean maximizeOptimisation() {
        return true;
    }
}
