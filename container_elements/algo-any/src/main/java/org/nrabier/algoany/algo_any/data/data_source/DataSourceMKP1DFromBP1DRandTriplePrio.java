package org.nrabier.algoany.algo_any.data.data_source;

import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.data.DataMultiKnapsack1D;
import org.nrabier.algoany.algo_any.utils.Utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.IntStream;


public class DataSourceMKP1DFromBP1DRandTriplePrio<D extends DataBinPacking1D> extends DataSourceMKP1DFromBP1D<DataMultiKnapsack1D, D, DataSource<? extends D>> {
    private static final String name = "MKP1DFromBP1DRandTriplePrio";

    protected double proportionHigh;
    protected int factorHigh;
    protected double proportionLow;
    protected int factorLow;
    protected int randomSeed;

    public DataSourceMKP1DFromBP1DRandTriplePrio() {
        super(name);
    }

    public DataSourceMKP1DFromBP1DRandTriplePrio(DataSource<? extends D> dataSource, MKP1DNBMaxFromBP1D nbMaxBins, double proportionHigh, int factorHigh, double proportionLow, int factorLow, int randomSeed) {
        super(name, dataSource, nbMaxBins);
        this.proportionHigh = proportionHigh;
        this.factorHigh = factorHigh;
        this.proportionLow = proportionLow;
        this.factorLow = factorLow;
        this.randomSeed = randomSeed;
    }

    public DataSourceMKP1DFromBP1DRandTriplePrio(String name, DataSource<? extends D> dataSourceUnder, MKP1DNBMaxFromBP1D nbMaxBins, double proportionHigh, int factorHigh, double proportionLow, int factorLow, int randomSeed) {
        super(name, dataSourceUnder, nbMaxBins);
        this.proportionHigh = proportionHigh;
        this.factorHigh = factorHigh;
        this.proportionLow = proportionLow;
        this.factorLow = factorLow;
        this.randomSeed = randomSeed;
    }

    @Override
    protected DataMultiKnapsack1D transformSingleData(D dataBP) {
        Random randomGen = new Random(randomSeed);
        int[] valuesItems = new int[dataBP.getNbItems()];
        List<Integer> allItems = IntStream.range(0, dataBP.getNbItems()).boxed().collect(Collectors.toCollection(ArrayList::new));
        List<Integer> itemsLow = Utils.randomsIntsWithoutRepetition(randomGen, 0, allItems.size(), (int) (proportionLow * dataBP.getNbItems()));
        allItems.removeAll(itemsLow);
        List<Integer> itemsHigh = Utils.randomsIntsWithoutRepetition(randomGen, 0, allItems.size(), (int) (proportionHigh * dataBP.getNbItems()));
        allItems.removeAll(itemsHigh);
        itemsLow.forEach(i -> valuesItems[i] = dataBP.getSizesItems()[i]);
        allItems.forEach(i -> valuesItems[i] = dataBP.getSizesItems()[i] * factorLow);
        itemsHigh.forEach(i -> valuesItems[i] = dataBP.getSizesItems()[i] * factorLow * factorHigh);
        String dataName = dataBP.getName() + ":RandTriplePrio" + "-pH" + proportionHigh + "-fH" + factorHigh + "-pL" + proportionLow + "-fL" + factorLow + "-rSeed" + randomSeed;
        return new DataMultiKnapsack1D(dataBP.getCapacitiesBins(), funcNbMaxBins.apply(dataBP), dataBP.getSizesItems(), valuesItems, dataName, dataBP.getFileName(), this);
    }

    public double getProportionHigh() {
        return proportionHigh;
    }

    public int getFactorHigh() {
        return factorHigh;
    }

    public double getProportionLow() {
        return proportionLow;
    }

    public int getFactorLow() {
        return factorLow;
    }

    public int getRandomSeed() {
        return randomSeed;
    }
}
