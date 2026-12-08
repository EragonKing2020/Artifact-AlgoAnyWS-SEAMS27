package org.nrabier.algoany.algo_any.algo;

import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.external.data_converter.DataConverterVPSolver;
import org.nrabier.algoany.algo_any.external.parsed_data.ParsedDataVPSolver;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolutionPacking;

public class RunningAlgoVPSolver extends RunningAlgoExternal<DataBinPacking1D, ResultSolutionPacking, ParsedDataVPSolver, DataConverterVPSolver, AlgoVPSolver, RunningAlgoVPSolver>{
    public RunningAlgoVPSolver(DataBinPacking1D data, AlgoVPSolver algo, ResultSolutionPacking warmStart, ParsedDataVPSolver parsedData) {
        super(data, algo, warmStart, parsedData);
    }

    public float getTimePresolving() {
        return getParsedData().getTimePresolving();
    }
}
