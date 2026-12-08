package org.nrabier.algoany.algo_any.limit_time;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.nrabier.algoany.algo_any.data.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
public class LimitTimeConstant implements LimitTime{
    private int limitTimeSecond;

    public LimitTimeConstant(){}

    public LimitTimeConstant(int limitTimeSecond) {
        this.limitTimeSecond = limitTimeSecond;
    }

    public String getLimitTimeChoco(Data data) {
        return LimitTime.convertToChoco(limitTimeSecond);
    }

    public int getLimitTimeSeconds(Data data) {
        return limitTimeSecond;
    }

    public int getLimitTimeSecond() {
        return limitTimeSecond;
    }

    public void setLimitTimeSecond(int limitTimeSecond) {
        this.limitTimeSecond = limitTimeSecond;
    }

}
