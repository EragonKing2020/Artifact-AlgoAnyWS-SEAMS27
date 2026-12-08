package org.nrabier.algoany.algo_any.data.data_filter;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import org.nrabier.algoany.algo_any.utils.JsonIncludeSubTypes;

import java.io.FileFilter;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.WRAPPER_OBJECT)
@JsonIncludeSubTypes
public abstract class DataFilter {
    @JsonIgnore
    public abstract FileFilter getFileFilter();
}
