package org.nrabier.algoany.algo_any.algo;

import org.chocosolver.solver.ResolutionPolicy;
import org.chocosolver.solver.Solver;
import org.nrabier.algoany.algo_any.data.Data;
import org.nrabier.algoany.algo_any.cp.model.ModelTest;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;

public class RunningAlgoCP<D extends Data, WS extends ResultSolution, M extends ModelTest<D>> extends RunningAlgo<D, WS, AlgoCP<D, WS, M>, RunningAlgoCP<D, WS, M>> {
    private M modTest;

    public RunningAlgoCP(D data, AlgoCP<D, WS, M> algo, WS warmStart,  M modTest) {
        super(data, algo, warmStart);
        this.modTest = modTest;
    }

    public Solver getSolver(){
        return getModTest().getModel().getSolver();
    }

    public boolean isSolutionFound(){
        return getSolver().getSolutionCount() > 0;
    }

    public boolean isOptimalityProven(){
        boolean solFound = isSolutionFound();
        boolean satisfaction = getSolver().getModel().getResolutionPolicy() == ResolutionPolicy.SATISFACTION;
        return satisfaction ? solFound : getSolver().isObjectiveOptimal();
    }

    public float getTimeToBestSolution(){
        return getSolver().getTimeToBestSolution() + getInitTime();
    }

    public float getTotalTimeRunning(){
        return getSolver().getTimeCount() + getInitTime();
    }

    public int getBestValueFound(){
        boolean solFound = isSolutionFound();
        boolean satisfaction = getSolver().getModel().getResolutionPolicy() == ResolutionPolicy.SATISFACTION;
        return (solFound ? (int) (satisfaction ? getModTest().getObjectiveVar().getValue() : getSolver().getBestSolutionValue()) : -1);
    }

    public float getActualTimeRunning(){
        return getSolver().getTimeCount() + getInitTime();
    }

    public int getActualValueSol(){
        return getBestValueFound();
    }

    public M getModTest() {
        return modTest;
    }
}
