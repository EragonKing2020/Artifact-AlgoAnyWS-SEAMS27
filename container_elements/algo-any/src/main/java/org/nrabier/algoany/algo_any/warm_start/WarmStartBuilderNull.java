package org.nrabier.algoany.algo_any.warm_start;

import org.nrabier.algoany.algo_any.data.Data;
import org.nrabier.algoany.algo_any.results.ResultsReader;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;
import org.nrabier.algoany.algo_any.results.results.AResults;

public class WarmStartBuilderNull<D extends Data, WS extends ResultSolution> extends WarmStartBuilder<D, WS> {
    public WarmStartBuilderNull() {
    }

    @Override
    public WS getWarmStart(D data) {
        return null;
    }

    @Override
    public boolean equals(Object o) {
        return (o.getClass() == WarmStartBuilderNull.class);
    }
}
