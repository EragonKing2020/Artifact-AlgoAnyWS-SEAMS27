package org.nrabier.algoany.algo_any.data.data_source;

import org.nrabier.algoany.algo_any.data.Data;
import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.data.DataMultiKnapsack1D;

import java.util.Arrays;


public class DataSourceMKP1DLimitToMaxBin<D2 extends DataMultiKnapsack1D, DS extends DataSource<? extends D2>> extends DataSourceIntermediate<DataMultiKnapsack1D, D2, DS>{
    public static final String name = "LimitToMaxBin";

    public DataSourceMKP1DLimitToMaxBin() {
        super(name);
    }

    public  DataSourceMKP1DLimitToMaxBin(DS dataSourceUnder) {
        super(name, dataSourceUnder);
    }

    @Override
    protected DataMultiKnapsack1D transformSingleData(D2 singleData) {
        return new DataMultiKnapsack1D(Arrays.copyOfRange(singleData.getPermCapas().getSortedTbl(singleData.getCapacitiesBins()), 0, singleData.getMaxBinsToUse()),
                singleData.getMaxBinsToUse(), singleData.getSizesItems(), singleData.getValuesItems(), "LimitedToNBMax-" + singleData.getName(), singleData.getFileName(), this);
    }

}
