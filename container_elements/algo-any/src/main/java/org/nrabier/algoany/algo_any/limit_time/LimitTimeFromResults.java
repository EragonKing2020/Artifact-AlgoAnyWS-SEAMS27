package org.nrabier.algoany.algo_any.limit_time;

import org.nrabier.algoany.algo_any.data.Data;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgo;
import org.nrabier.algoany.algo_any.results.results.AResults;
import org.nrabier.algoany.algo_any.results.ResultsReader;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public class LimitTimeFromResults implements LimitTime{
    private String fileResults;
    private float factor;
    private final Function<ResultInstanceAlgo<?, ?, ?>, Integer> funcGetTime;
    private Map<String,Integer> limitTime;

    public LimitTimeFromResults(Function<ResultInstanceAlgo<?, ?, ?>, Integer>  funcGetTime) {
        this.funcGetTime = funcGetTime;
    }

    public LimitTimeFromResults(String fileResults, float factor, Function<ResultInstanceAlgo<?, ?, ?>, Integer>  funcGetTime) {
        this(funcGetTime);
        this.fileResults = fileResults;
        this.factor = factor;
        calculateLimitTime();
    }

    private void calculateLimitTime() {
        this.limitTime = new HashMap<String,Integer>();
        AResults<?, ?> results = ResultsReader.readResults(fileResults);
        for (ResultInstanceAlgo<?, ?, ?> result : results.getResults()) {
            if (limitTime.containsKey(result.getDataName())){
                System.out.println("Duplicate Data in result " + fileResults + ": " + result.getDataName() + ". Only first occurrence will be taken into account for limitTime");
            }
            else {
                limitTime.put(result.getDataName(), funcGetTime.apply(result));
            }
        }
    }

    @Override
    public String getLimitTimeChoco(Data data) {
        return LimitTime.convertToChoco(getLimitTimeSeconds(data));
    }

    @Override
    public int getLimitTimeSeconds(Data data) {
        return (int) Math.ceil(factor * limitTime.get(data.getName()));
    }

    public String getFileResults() {
        return fileResults;
    }

    public void setFileResults(String fileResults) {
        this.fileResults = fileResults;
        calculateLimitTime();
    }

    public float getFactor() {
        return factor;
    }

    public void setFactor(float factor) {
        this.factor = factor;
    }
}
