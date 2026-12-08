package org.nrabier.algoany.algo_any.config;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.nrabier.algoany.algo_any.external.data_converter.DataConverter;
import org.nrabier.algoany.algo_any.utils.Utils;

import java.util.HashMap;
import java.util.Map;

public class ConfigAlgoExternal extends ConfigAlgo {
    @SuppressWarnings("rawtypes")
    private static final Class<DataConverter> dataConverterSuperType = DataConverter.class;
    @SuppressWarnings("rawtypes")
    private static final Map<String, Class<? extends DataConverter>> dataConverterStrToCls;

    static {
        dataConverterStrToCls = new HashMap<String, Class<? extends DataConverter>>();
        Utils.initStrToCls(dataConverterSuperType, dataConverterStrToCls);
    }


    private String dataConverterTypeString;

    public ConfigAlgoExternal() {
        super();
    }

    public ConfigAlgoExternal(String dataConverterTypeString) {
        this();
        this.dataConverterTypeString = dataConverterTypeString;
    }

    @SuppressWarnings("unchecked")
    @JsonIgnore
    public Class<? extends DataConverter<?, ?, ?, ?, ?, ?>> getDataConverterType() {
        return (Class<? extends DataConverter<?, ?, ?, ?, ?, ?>>) Utils.getClassOf(dataConverterStrToCls, dataConverterTypeString, Utils.msgErrorClass(dataConverterStrToCls, dataConverterTypeString, "dataConverter", "dataConverters"));
    }

    @SuppressWarnings("rawtypes")
    public void setDataConverterType(Class<? extends DataConverter> dataConverterType) {this.dataConverterTypeString = dataConverterType.getSimpleName();}

    public String getDataConverterTypeString() {
        return dataConverterTypeString;
    }

    public void setDataConverterTypeString(String dataConverterTypeString) {
        this.dataConverterTypeString = dataConverterTypeString;
    }
}
