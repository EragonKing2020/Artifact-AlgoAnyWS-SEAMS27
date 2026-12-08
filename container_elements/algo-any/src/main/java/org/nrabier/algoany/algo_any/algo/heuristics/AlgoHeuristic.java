package org.nrabier.algoany.algo_any.algo.heuristics;

import org.nrabier.algoany.algo_any.algo.Algo;
import org.nrabier.algoany.algo_any.config.heuristics.ConfigAlgoHeuristic;
import org.nrabier.algoany.algo_any.data.Data;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;

public abstract class AlgoHeuristic<D extends Data, WS extends ResultSolution, RA extends RunningAlgoHeuristic<D, WS, A, RA>, A extends AlgoHeuristic<D, WS, RA, A>> extends Algo<D, WS, RA, A> {

    protected AlgoHeuristic(ConfigAlgoHeuristic configAlgo) {
        super(configAlgo);
    }
}
