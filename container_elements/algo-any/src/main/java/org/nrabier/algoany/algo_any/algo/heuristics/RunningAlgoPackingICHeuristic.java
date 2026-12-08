package org.nrabier.algoany.algo_any.algo.heuristics;

import org.nrabier.algoany.algo_any.algo.RunningAlgo;
import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolutionPacking;

public class RunningAlgoPackingICHeuristic<D extends DataBinPacking1D, WS extends ResultSolutionPacking> extends RunningAlgoHeuristic<D, WS, AlgoPackingICHeuristic<D, WS>, RunningAlgoPackingICHeuristic<D, WS>> {
    protected int[] itemBinSol;

    public RunningAlgoPackingICHeuristic(D data, AlgoPackingICHeuristic<D, WS> algo, WS warmStart) {
        super(data, algo, warmStart);
    }

    public int[] getItemBinSol() {
        return itemBinSol;
    }

    public void setItemBinSol(int[] itemBinSol) {
        this.itemBinSol = itemBinSol;
    }
}
