package org.nrabier.algoany.algo_any.data.data_source;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.nrabier.algoany.algo_any.data.Data;
import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.data.DataMultiKnapsack1D;

import java.util.function.Function;


public abstract class DataSourceMKP1DFromBP1D<D extends DataMultiKnapsack1D, D2 extends DataBinPacking1D, DS extends DataSource<? extends D2>> extends DataSourceIntermediate<D, D2, DS>{
    protected MKP1DNBMaxFromBP1D nbMaxBins;
    @JsonIgnore
    protected Function<DataBinPacking1D, Integer> funcNbMaxBins;

    public DataSourceMKP1DFromBP1D(String name) {
        super(name);
    }

    public DataSourceMKP1DFromBP1D(String name, DS dataSourceUnder, MKP1DNBMaxFromBP1D nbMaxBins) {
        super(name, dataSourceUnder);
        setNbMaxBins(nbMaxBins);
    }

    public MKP1DNBMaxFromBP1D getNbMaxBins() {
        return nbMaxBins;
    }

    public void setNbMaxBins(MKP1DNBMaxFromBP1D nbMaxBins) {
        this.nbMaxBins = nbMaxBins;
        this.funcNbMaxBins = nbMaxBins.getFuncNBMax();
    }
}
