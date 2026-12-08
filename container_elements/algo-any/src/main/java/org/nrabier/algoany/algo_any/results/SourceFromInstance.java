package org.nrabier.algoany.algo_any.results;

import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgo;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;

import java.util.ArrayList;
import java.util.List;

public class SourceFromInstance<I> extends Source<I> {
    I instance;

    protected SourceFromInstance() {
    }

    public SourceFromInstance(I instance) {
        this.instance = instance;
    }

    @Override
    public List<I> read() {
        List<I> lst = new ArrayList<>();
        lst.add(instance);
        return lst;
    }

    protected void setInstance(I instance) {
        this.instance = instance;
    }
}
