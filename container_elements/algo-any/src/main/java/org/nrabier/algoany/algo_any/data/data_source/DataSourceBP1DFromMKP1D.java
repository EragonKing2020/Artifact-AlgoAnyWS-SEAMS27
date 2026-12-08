package org.nrabier.algoany.algo_any.data.data_source;

import org.nrabier.algoany.algo_any.data.Data;
import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.data.DataMultiKnapsack1D;


public class DataSourceBP1DFromMKP1D<D extends DataBinPacking1D, D2 extends DataMultiKnapsack1D, DS extends DataSource<? extends D2>> extends DataSourceIntermediate<D, D2, DS>{
    private final static String name = "DataSourceBP1DFromMKP1D";

    public DataSourceBP1DFromMKP1D() {
        super(name);
    }

    public DataSourceBP1DFromMKP1D(DS dataSourceUnder) {
        super(name, dataSourceUnder);
    }

    @Override
    protected D transformSingleData(D2 singleData) {
        return (D) singleData;
    }

}
