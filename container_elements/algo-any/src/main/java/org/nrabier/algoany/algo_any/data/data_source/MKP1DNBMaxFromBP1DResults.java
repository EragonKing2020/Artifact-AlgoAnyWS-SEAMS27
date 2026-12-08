package org.nrabier.algoany.algo_any.data.data_source;

import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.results.ResultsReader;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgo;
import org.nrabier.algoany.algo_any.results.results.AResults;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public class MKP1DNBMaxFromBP1DResults extends MKP1DNBMaxFromBP1D {
    float factor;
    String fileResults;

    public MKP1DNBMaxFromBP1DResults() {
        super();
    }

    public MKP1DNBMaxFromBP1DResults(float factor) {
        super();
        this.factor = factor;
    }

    @Override
    public Function<DataBinPacking1D, Integer> getFuncNBMax(){
        Map<String, Integer> mapDataBestValue = mapDataBestValue();
        return data -> (int) (mapDataBestValue.get(data.getName()) * factor);
    }

    protected <R extends AResults<R, ?>> Map<String, Integer> mapDataBestValue() {
        Map<String, R> mapGroupByData = (Map<String, R>) ResultsReader.readResults(fileResults).mapGroupByData();
        Map<String, Integer> mapDataBestValue = new HashMap<>();
        mapGroupByData.forEach((dataName, results) -> mapDataBestValue.put(dataName, results.getResults().stream().mapToInt(ResultInstanceAlgo::getBestValueFound).max().getAsInt()));
        return mapDataBestValue;
    }

    public float getFactor() {
        return factor;
    }

    public void setFactor(float factor) {
        this.factor = factor;
    }
}
