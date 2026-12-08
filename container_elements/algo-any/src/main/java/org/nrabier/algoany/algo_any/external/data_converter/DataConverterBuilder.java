package org.nrabier.algoany.algo_any.external.data_converter;

public class DataConverterBuilder {

    public static DataConverter<?, ?, ?, ?, ?, ?> buildResolution(Class<? extends DataConverter<?, ?, ?, ?, ?, ?>> dataConverterType) {
        try {
            return dataConverterType.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
