package org.nrabier.algoany.algo_any.results.results;

import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.data.data_source.DataSource;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgoVPSolver;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolutionPacking;

import java.util.List;

public class ResultsVPSolver extends AResultsPacking1D<ResultsVPSolver, ResultInstanceAlgoVPSolver<? extends ResultSolutionPacking>, DataBinPacking1D> {

    public ResultsVPSolver() {super(ResultsVPSolver::new, ResultsVPSolver::new);}

    public ResultsVPSolver(String nameResults) {
        super(nameResults, ResultsVPSolver::new, ResultsVPSolver::new);
    }

    public ResultsVPSolver(String nameResults, List<ResultInstanceAlgoVPSolver<? extends ResultSolutionPacking>> results) {
        super(nameResults, results, ResultsVPSolver::new, ResultsVPSolver::new);
    }
}
