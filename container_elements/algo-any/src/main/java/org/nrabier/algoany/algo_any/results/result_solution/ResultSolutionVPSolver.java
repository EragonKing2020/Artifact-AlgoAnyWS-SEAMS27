package org.nrabier.algoany.algo_any.results.result_solution;

import org.nrabier.algoany.algo_any.algo.RunningAlgoVPSolver;

public class ResultSolutionVPSolver extends ResultSolutionPacking {
    public ResultSolutionVPSolver() {super();}

    public ResultSolutionVPSolver(RunningAlgoVPSolver runAlgoVPSolver) {
        super(runAlgoVPSolver, runAlgoVPSolver.getParsedData().getItemBin());
    }
}
