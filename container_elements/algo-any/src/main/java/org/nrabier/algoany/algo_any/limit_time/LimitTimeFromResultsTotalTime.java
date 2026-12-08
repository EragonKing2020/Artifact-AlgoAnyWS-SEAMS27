package org.nrabier.algoany.algo_any.limit_time;

import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgo;

import java.util.function.Function;

public class LimitTimeFromResultsTotalTime extends LimitTimeFromResults{
    private static final Function<ResultInstanceAlgo<?, ?, ?>, Integer> funcGetTime = r -> (int) Math.ceil(r.getTotalTimeRunning());

    public LimitTimeFromResultsTotalTime() {
        super(funcGetTime);
    }

    public LimitTimeFromResultsTotalTime(String fileResults, float factor) {
        super(fileResults, factor, funcGetTime);
    }
}
