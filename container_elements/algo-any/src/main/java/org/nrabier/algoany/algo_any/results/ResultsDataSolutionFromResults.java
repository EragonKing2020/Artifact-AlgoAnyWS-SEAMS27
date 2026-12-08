package org.nrabier.algoany.algo_any.results;

import org.nrabier.algoany.algo_any.data.Data;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgo;
import org.nrabier.algoany.algo_any.results.results.AResults;

import java.util.List;
import java.util.function.Function;

public class ResultsDataSolutionFromResults<D extends Data> extends ResultsDataSolution {

    public ResultsDataSolutionFromResults(AResults<?, ? extends ResultInstanceAlgo<D, ?, ?>> results, boolean ub) {
        super();
        results.getResults().forEach(rIA -> {(ub ? this.valueUB : this.valueLB).put(rIA.getResultName(), rIA.getBestValueFound());
            this.isOptimalProven.put(rIA.getResultName(), false);});
    }

    public ResultsDataSolutionFromResults(List<D> datas, List<String> names, Function<? super D, Integer> dataLBUB, boolean ub) {
        super();
        throw new RuntimeException("Unimplemented");
        /*datas.forEach(d -> {(ub ? this.valueUB : this.valueLB).put(d.getName(), dataLBUB.apply(d));
            this.isOptimalProven.put(d.getName(), false);});*/
    }
}
