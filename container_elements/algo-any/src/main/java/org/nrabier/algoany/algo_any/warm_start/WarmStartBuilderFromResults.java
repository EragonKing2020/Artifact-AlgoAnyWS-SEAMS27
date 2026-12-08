package org.nrabier.algoany.algo_any.warm_start;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.nrabier.algoany.algo_any.data.Data;
import org.nrabier.algoany.algo_any.results.Source;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;
import org.nrabier.algoany.algo_any.results.results.AResults;

import java.util.HashMap;
import java.util.Map;

public class WarmStartBuilderFromResults<D extends Data, WS extends ResultSolution> extends WarmStartBuilder<D, WS> {
    protected Source<? extends AResults<?, ?>> resultsSource;
    @JsonIgnore
    protected Map<String, ResultSolution> warmStarts;

    public WarmStartBuilderFromResults() {
    }

    public WarmStartBuilderFromResults(Source<? extends AResults<?, ?>> resultsSource) {
        this();
        this.resultsSource = resultsSource;
    }

    protected void initWarmStarts(){
        this.warmStarts = new HashMap<>();
        resultsSource.read().forEach(res -> res.getResults().forEach(result -> this.warmStarts.put(result.getDataFileName(), result.bestSolution())));
    }

    @Override
    public WS getWarmStart(D data) {
        if (warmStarts == null) initWarmStarts();
        return (WS) this.warmStarts.get(data.getFileName());
    }

    public Source<? extends AResults<?, ?>> getResultsSource() {
        return resultsSource;
    }

    public void setResultsSource(Source<? extends AResults<?, ?>> resultsSource) {
        this.resultsSource = resultsSource;
    }
}
