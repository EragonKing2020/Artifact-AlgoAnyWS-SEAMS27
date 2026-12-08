package org.nrabier.algoany.algo_any.algo;

import org.nrabier.algoany.algo_any.data.Data;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;

public abstract class RunningAlgo<D extends Data, WS extends ResultSolution, A extends Algo<D, WS, RA, A>, RA extends RunningAlgo<D, WS, A, RA>> {
    private D data;
    private A algo;
    private WS warmStart;
    private float initTime;

    public RunningAlgo(D data, A algo, WS warmStart) {
        this.data = data;
        this.algo = algo;
        this.warmStart = warmStart;
    }

    public abstract boolean isSolutionFound();

    public abstract boolean isOptimalityProven();

    public abstract float getTimeToBestSolution();

    public abstract float getTotalTimeRunning();

    public abstract int getBestValueFound();

    public abstract float getActualTimeRunning();

    public abstract int getActualValueSol();

    public D getData() {
        return data;
    }

    public A getAlgo() {
        return algo;
    }

    public WS getWarmStart() {
        return warmStart;
    }

    public float getInitTime() {return initTime;}

    public void setInitTime(float initTime) {this.initTime = initTime;}

    public void addToInitTime(float deltaTime) {this.initTime += deltaTime;}
}
