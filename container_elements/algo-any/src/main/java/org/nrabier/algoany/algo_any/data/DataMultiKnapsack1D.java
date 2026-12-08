package org.nrabier.algoany.algo_any.data;

import org.nrabier.algoany.algo_any.cp.model.ModelMultiKnapsack1D;
import org.nrabier.algoany.algo_any.data.data_source.DataSource;
import org.nrabier.algoany.algo_any.utils.Permutation;
import org.nrabier.algoany.algo_any.utils.Utils;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

public class DataMultiKnapsack1D extends DataBinPacking1D {
    protected int maxBinsToUse;
    protected int[] valuesItems;
    protected Permutation permValues;
    protected Permutation permTypes;
    protected Permutation permEfficiencies;

    public static DataMultiKnapsack1D data0(){
        int[] capacitiesBins = new int[] {7,7};
        int maxBinsToUse = 2;
        int[] sizesItems = new int[] {5,2,2,2,2,2,2,2};
        int[] valueItems = new int[] {9,3,1,4,2,3,2,1};
        return new DataMultiKnapsack1D(capacitiesBins, maxBinsToUse, sizesItems, valueItems, "data0", "data0", null);
    }






    public DataMultiKnapsack1D(int[] capacitiesBins, int maxBinsToUse, int[] sizesItems, int[] valuesItems, String name, String fileName, DataSource<? extends DataMultiKnapsack1D> source) {
        super(capacitiesBins, sizesItems, name, fileName, source);
        this.maxBinsToUse = maxBinsToUse;
        this.valuesItems = valuesItems;
    }

    @Override
    public void applyPermOnItems(Permutation perm) {
        super.applyPermOnItems(perm);
        this.valuesItems = perm.getSortedTbl(this.valuesItems);
    }

    /**
     * Decreasing order
     * @return The permutation representing the decreasing order of the values.
     */
    public Permutation getPermValues() {
        if (permValues == null) permValues = new Permutation(Utils.getPerm(getValuesItems(), false));
        return permValues;
    }

    public Map<Integer, Integer> getNumberItemsByValue() {
        return Utils.getNBOccValues(getValuesItems(), getPermValues());
    }

    public Map<Integer, List<Integer>> getItemsGroupedByValue() {
        return Utils.getIndicesGroupedBySameValue(getValuesItems(), getPermValues());
    }

    public int getTypeItem(int item) {
        int maxValue = valuesItems[getPermValues().getUnsorted(0)];
        return (maxValue + 1) * sizesItems[item] + valuesItems[item];
    }

    public int[] getTypesItems() {
        return IntStream.range(0, valuesItems.length).map(this::getTypeItem).toArray();
    }

    public Permutation getPermTypes() {
        if (permTypes == null) permTypes = new Permutation(Utils.getPerm(getTypesItems(), false));
        return permTypes;
    }

    public Map<Integer, List<Integer>> getItemsGroupedByType() {
        return Utils.getIndicesGroupedBySameValue(IntStream.range(0, sizesItems.length).map(this::getTypeItem).toArray());
    }

    public double getEfficiencyItem(int item) {
        return ( 0.f + valuesItems[item]) / sizesItems[item];
    }

    public double[] getEfficienciesItems() {return IntStream.range(0, getNbItems()).mapToDouble(this::getEfficiencyItem).toArray();}

    public Permutation getPermEfficiencies() {
        if (permEfficiencies == null) permEfficiencies = new Permutation(IntStream.range(0, getNbItems()).boxed().sorted(this::compareEfficiencies).mapToInt(Integer::intValue).toArray());
        return permEfficiencies;
    }

    protected int compareEfficiencies(int i1, int i2){
        int val1 = this.getValuesItems()[i1];
        int val2 = this.getValuesItems()[i2];
        int size1 = this.getSizesItems()[i1];
        int size2 = this.getSizesItems()[i2];
        if (val1 * size2 != val2 * size1) return val2 * size1 - val1 * size2;
        return size2 - size1;
    }

    public int getMaxBinsToUse() {return maxBinsToUse;}

    public int[] getValuesItems() {return valuesItems;}

    @Override
    public String toString() {
        return getNbBins() + " Bins : " + Arrays.toString(getCapacitiesBins())+ "\r\n"
                + getNbItems() + " Items (size, value) : [" + IntStream.range(0, getSizesItems().length).mapToObj(i -> "(" + getSizesItems()[i] + "," + getValuesItems()[i] + "), ").reduce("", String::concat).concat(":").replace(", :", "") + "]";
    }
}
