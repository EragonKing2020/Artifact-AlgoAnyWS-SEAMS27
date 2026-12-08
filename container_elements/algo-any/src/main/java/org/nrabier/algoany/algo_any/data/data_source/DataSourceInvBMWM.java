package org.nrabier.algoany.algo_any.data.data_source;

import org.nrabier.algoany.algo_any.data.Data;
import org.nrabier.algoany.algo_any.data.DataBipartiteMaxWeightedMatching;

public class DataSourceInvBMWM<DS extends DataSource<DataBipartiteMaxWeightedMatching>> extends DataSourceIntermediate<DataBipartiteMaxWeightedMatching, DataBipartiteMaxWeightedMatching, DS> {
    public static final String name = "InvBMWM";

    public DataSourceInvBMWM(DS dataSourceUnder) {
        super(name, dataSourceUnder);
    }

    @Override
    protected DataBipartiteMaxWeightedMatching transformSingleData(DataBipartiteMaxWeightedMatching singleData) {
        return singleData.invData();
    }
}
