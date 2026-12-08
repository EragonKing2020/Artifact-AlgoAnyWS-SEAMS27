package org.nrabier.algoany.algo_any.data.data_source;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import org.nrabier.algoany.algo_any.data.Data;
import org.nrabier.algoany.algo_any.data.data_filter.DataFilter;
import org.nrabier.algoany.algo_any.utils.JsonIncludeSubTypes;

import java.nio.file.Path;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.WRAPPER_OBJECT)
@JsonIncludeSubTypes
public abstract class DataSource<D extends Data> {
    @JsonIgnore
    String name;

    public DataSource(String name){
        this.name = name;
    }

    public List<D> readDatas() {
        return readDatas(null);
    }

    public abstract List<D> readDatas(DataFilter dataFilter);

    public abstract D readData(Path singleDataPath);

    public String getName() {
        return name;
    }
}
