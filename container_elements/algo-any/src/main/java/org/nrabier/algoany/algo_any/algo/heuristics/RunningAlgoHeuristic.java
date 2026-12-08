package org.nrabier.algoany.algo_any.algo.heuristics;

import org.nrabier.algoany.algo_any.algo.RunningAlgo;
import org.nrabier.algoany.algo_any.data.Data;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolutionPacking;

public class RunningAlgoHeuristic<D extends Data, WS extends ResultSolution, A extends AlgoHeuristic<D, WS, RA, A>, RA extends RunningAlgoHeuristic<D, WS, A, RA>> extends RunningAlgo<D, WS, A, RA> {
    protected boolean solutionFound;
    protected boolean optimalityProven;
    protected float timeToBestSolution;
    protected float totalTimeRunning;
    protected int bestValueFound;
    protected float actualTimeRunning;
    protected int actualValueSol;

    public RunningAlgoHeuristic(D data, A algo, WS warmStart) {
        super(data, algo, warmStart);
    }

    public boolean isSolutionFound() {
        return solutionFound;
    }

    public void setSolutionFound(boolean solutionFound) {
        this.solutionFound = solutionFound;
    }

    public boolean isOptimalityProven() {
        return optimalityProven;
    }

    public void setOptimalityProven(boolean optimalityProven) {
        this.optimalityProven = optimalityProven;
    }

    public float getTimeToBestSolution() {
        return timeToBestSolution;
    }

    public void setTimeToBestSolution(float timeToBestSolution) {
        this.timeToBestSolution = timeToBestSolution;
    }

    public float getTotalTimeRunning() {
        return totalTimeRunning;
    }

    public void setTotalTimeRunning(float totalTimeRunning) {
        this.totalTimeRunning = totalTimeRunning;
    }

    public int getBestValueFound() {
        return bestValueFound;
    }

    public void setBestValueFound(int bestValueFound) {
        this.bestValueFound = bestValueFound;
    }

    public float getActualTimeRunning() {
        return actualTimeRunning;
    }

    public void setActualTimeRunning(float actualTimeRunning) {
        this.actualTimeRunning = actualTimeRunning;
    }

    public int getActualValueSol(){
        return actualValueSol;
    }

    public void setActualValueSol(int actualValueSol) {
        this.actualValueSol = actualValueSol;
    }
}
