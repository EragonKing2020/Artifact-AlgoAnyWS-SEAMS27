package org.nrabier.algoany.algo_any.data.data_source;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import org.nrabier.algoany.algo_any.data.Data;
import org.nrabier.algoany.algo_any.data.data_filter.DataFilter;

import java.nio.file.Path;
import java.util.List;

//@JsonSerialize(using = DataSourceIntermediateSerializer.class)
public abstract class DataSourceIntermediate<D extends Data, D2 extends Data, DS extends DataSource<? extends D2>> extends DataSource<D>{
    @JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.WRAPPER_OBJECT)
    protected DS dataSourceUnder;

    public DataSourceIntermediate(String name) {
        super(name);
    }

    public DataSourceIntermediate(String name, DS dataSourceUnder) {
        super(name + "-" + dataSourceUnder.getName());
        this.dataSourceUnder = dataSourceUnder;
    }

    @Override
    public List<D> readDatas(DataFilter dataFilter) {
        return dataSourceUnder.readDatas(dataFilter).stream().map(this::transformSingleData).toList();
    }

    @Override
    public D readData(Path singleDataPath) {
        return transformSingleData(dataSourceUnder.readData(singleDataPath));
    }

    protected abstract D transformSingleData(D2 singleData);

    public DS getDataSourceUnder() {
        return dataSourceUnder;
    }

    public void setDataSourceUnder(DS dataSourceUnder) {
        this.dataSourceUnder = dataSourceUnder;
    }
}
