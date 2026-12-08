package org.nrabier.algoany.algo_any.algo;

import org.nrabier.algoany.algo_any.cp.model.ModelTest;
import org.nrabier.algoany.algo_any.data.Data;
import org.nrabier.algoany.algo_any.data.DataBipartiteMaxWeightedMatching;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;
import org.nrabier.algoany.algo_any.utils.BijectiveHashMap;

public class RunningAlgoBipartiteMaxWeightedMatching extends RunningAlgo<DataBipartiteMaxWeightedMatching, ResultSolution, AlgoBipartiteMaxWeightedMatching, RunningAlgoBipartiteMaxWeightedMatching> {
    protected boolean solutionFound;
    protected long timeStart;
    protected long timeStop;
    protected int valSol;
    protected int[] solution;


    public RunningAlgoBipartiteMaxWeightedMatching(DataBipartiteMaxWeightedMatching data, AlgoBipartiteMaxWeightedMatching algo) {
        super(data, algo, null);
    }

    public void setSolutionFound(boolean solutionFound) {
        this.solutionFound = solutionFound;
    }

    public boolean isSolutionFound(){
        return solutionFound;
    }

    public boolean isOptimalityProven(){
        return isSolutionFound();
    }

    public void setTimeStart(long timeStart) {
        this.timeStart = timeStart;
    }

    public void setTimeStop(long timeStop) {
        this.timeStop = timeStop;
    }

    public float getTimeToBestSolution(){
        return solutionFound ? (float) ((timeStop - timeStart) / 1000.) : getInitTime();
    }

    public float getTotalTimeRunning(){
        return getTimeToBestSolution();
    }

    public void setValSol(int valSol) {
        this.valSol = valSol;
    }

    public int getBestValueFound(){
        return solutionFound ? valSol : -1;
    }

    public float getActualTimeRunning(){
        return (float) ((System.currentTimeMillis() - timeStart) / 1000.);
    }

    public int getActualValueSol(){
        return getBestValueFound();
    }

    public void setSolution(int[] solution) {
        this.solution = solution;
    }

    public int[] getSolution() {
        return solution;
    }
}
