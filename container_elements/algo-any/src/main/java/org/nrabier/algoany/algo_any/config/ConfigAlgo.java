package org.nrabier.algoany.algo_any.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import org.nrabier.algoany.algo_any.utils.JsonIncludeSubTypes;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.WRAPPER_OBJECT)
@JsonIncludeSubTypes
public abstract class ConfigAlgo {
    public ConfigAlgo() {}
}
