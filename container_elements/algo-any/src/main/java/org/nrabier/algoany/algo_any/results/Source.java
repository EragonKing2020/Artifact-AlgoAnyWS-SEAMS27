package org.nrabier.algoany.algo_any.results;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import org.nrabier.algoany.algo_any.utils.JsonIncludeSubTypes;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.WRAPPER_OBJECT)
@JsonIncludeSubTypes
public abstract class Source<R> {
    public Source(){}

    public abstract List<R> read();
}
