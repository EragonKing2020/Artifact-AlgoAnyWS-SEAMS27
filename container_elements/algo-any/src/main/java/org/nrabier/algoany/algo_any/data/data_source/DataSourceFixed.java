package org.nrabier.algoany.algo_any.data.data_source;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.nrabier.algoany.algo_any.data.Data;
import org.nrabier.algoany.algo_any.data.data_filter.DataFilter;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public abstract class DataSourceFixed<D extends Data> extends DataSource<D> {
    @JsonIgnore
    protected D data;

    protected String dataName;

    public DataSourceFixed(String name){
        super(name);
    }

    public DataSourceFixed(String name, String dataName) {
        super(name);
        this.dataName = dataName;
    }

    public DataSourceFixed(String name, D data) {
        super(name);
        setData(data);
        data = null; // Force regenerate (to have the good dataSource in the data)
    }

    public D getData() {
        if (data == null) generateData();
        return data;
    }

    public abstract void generateData();

    public void setData(D data) {
        this.dataName = data.getName();
        this.data = data;
    }

    @Override
    public List<D> readDatas(DataFilter dataFilter) {
        return Stream.of(data).collect(Collectors.toCollection(ArrayList::new));
    }

    @Override
    public D readData(Path singleDataPath) {
        return data;
    }

    public String getDataName() {
        return dataName;
    }

    public void setDataName(String dataName) {
        this.dataName = dataName;
    }
}
