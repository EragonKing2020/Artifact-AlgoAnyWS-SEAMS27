package org.nrabier.algoany.algo_any.data.data_source;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.utils.JsonIncludeSubTypes;

import java.util.function.Function;


@JsonIgnoreProperties(ignoreUnknown = true)
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.WRAPPER_OBJECT)
@JsonIncludeSubTypes
public abstract class MKP1DNBMaxFromBP1D {
    @JsonIgnore
    public abstract Function<DataBinPacking1D, Integer> getFuncNBMax();
}
