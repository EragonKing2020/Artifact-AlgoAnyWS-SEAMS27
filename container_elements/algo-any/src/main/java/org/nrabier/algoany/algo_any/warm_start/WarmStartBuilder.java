package org.nrabier.algoany.algo_any.warm_start;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import org.nrabier.algoany.algo_any.data.Data;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;
import org.nrabier.algoany.algo_any.utils.JsonIncludeSubTypes;

import java.util.List;


@JsonIgnoreProperties(ignoreUnknown = true)
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.WRAPPER_OBJECT)
@JsonIncludeSubTypes
public abstract class WarmStartBuilder<D extends Data, WS extends ResultSolution> {

    public WarmStartBuilder() {
    }

    public abstract WS getWarmStart(D data);

    public List<WS> getWarmStarts(List<? extends D> datas) {
        return datas.stream().map(this::getWarmStart).toList();
    }
}
