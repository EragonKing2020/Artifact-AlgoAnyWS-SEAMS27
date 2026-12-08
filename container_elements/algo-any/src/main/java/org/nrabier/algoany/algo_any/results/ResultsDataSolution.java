package org.nrabier.algoany.algo_any.results;

import org.nrabier.algoany.algo_any.config.Config;
import org.nrabier.algoany.algo_any.data.Data;
import org.nrabier.algoany.algo_any.utils.Utils;

import java.util.HashMap;
import java.util.Map;

public class ResultsDataSolution {
    Map<String, Integer> valueUB;
    Map<String, Integer> valueLB;
    Map<String, Boolean> isOptimalProven;

    public ResultsDataSolution() {
        valueUB = new HashMap<String, Integer>();
        valueLB = new HashMap<String, Integer>();
        isOptimalProven = new HashMap<String, Boolean>();
    }

    public ResultsDataSolution(Map<String, Integer> valueUB, Map<String, Integer> valueLB, Map<String, Boolean> isOptimalProven) {
        this.valueUB = valueUB;
        this.valueLB = valueLB;
        this.isOptimalProven = isOptimalProven;
    }

    public Integer getB(String dataName, boolean maximizeOpti) {
        return maximizeOpti ? valueUB.get(dataName) : valueLB.get(dataName);
    }

    public Integer getB(Data data, boolean maximizeOpti) {
        return maximizeOpti ? valueUB.get(data.getName()) : valueLB.get(data.getName());
    }

    public Integer getUB(String dataName){
        return valueUB.get(dataName);
    }

    public Integer getUB(Data data){
        return getUB(data.getName());
    }

    public Integer getLB(String dataName){
        return valueLB.get(dataName);
    }

    public Integer getLB(Data data){
        return getLB(data.getName());
    }

    public Boolean isOptimalProven(String dataName){
        return isOptimalProven.get(dataName);
    }

    public Boolean isOptimalProven(Data data){
        return isOptimalProven(data.getName());
    }
}
