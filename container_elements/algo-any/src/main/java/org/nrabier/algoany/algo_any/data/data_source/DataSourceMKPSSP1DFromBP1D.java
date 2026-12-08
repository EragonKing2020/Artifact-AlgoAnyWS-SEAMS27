package org.nrabier.algoany.algo_any.data.data_source;

import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.data.DataMultiKnapsack1D;


public class DataSourceMKPSSP1DFromBP1D<D extends DataBinPacking1D> extends DataSourceMKP1DFromBP1D<DataMultiKnapsack1D, D, DataSource<? extends D>> {
    private static final String name = "MKPSSPFromBP";

    public DataSourceMKPSSP1DFromBP1D() {
        super(name);
    }

    public DataSourceMKPSSP1DFromBP1D(DataSource<? extends D> dataSource, MKP1DNBMaxFromBP1D nbMaxBins) {
        super(name, dataSource, nbMaxBins);
    }

    public DataSourceMKPSSP1DFromBP1D(String name, DataSource<? extends D> dataSourceUnder,  MKP1DNBMaxFromBP1D nbMaxBins) {
        super(name, dataSourceUnder, nbMaxBins);
    }

    @Override
    protected DataMultiKnapsack1D transformSingleData(D dataBP) {
        return new DataMultiKnapsack1D(dataBP.getCapacitiesBins(), funcNbMaxBins.apply(dataBP), dataBP.getSizesItems(), dataBP.getSizesItems(), name + "-" + dataBP.getName(), dataBP.getFileName(), this);
    }
}
