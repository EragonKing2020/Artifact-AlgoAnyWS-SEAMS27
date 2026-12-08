package org.nrabier.algoany.algo_any.algo;

import org.nrabier.algoany.algo_any.cp.model.ModelTest;
import org.nrabier.algoany.algo_any.data.Data;
import org.nrabier.algoany.algo_any.gurobi.ModelGurobi;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;

public class RunningAlgoGurobi<D extends Data, WS extends ResultSolution, M extends ModelGurobi<D, WS>> extends RunningAlgo<D, WS, AlgoGurobi<D, WS, M>, RunningAlgoGurobi<D, WS, M>> {
    private M model;

    public RunningAlgoGurobi(D data, AlgoGurobi<D, WS, M> algo, WS warmStart, M model) {
        super(data, algo, warmStart);
        this.model = model;
    }

    public boolean isSolutionFound() {
        return true;
    }

    public boolean isOptimalityProven() {
        return false;
    }

    public float getTimeToBestSolution() {
        return 0f;
    }

    public float getTotalTimeRunning() {
        return 0f;
    }

    public int getBestValueFound() {
        return 0;
    }

    public float getActualTimeRunning() {
        return 0f;
    }

    public int getActualValueSol(){
        return 0;
    }

    public M getModel() {
        return model;
    }
}
