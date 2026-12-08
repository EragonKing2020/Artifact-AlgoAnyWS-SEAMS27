package org.nrabier.algoany.algo_any.algo;

import org.nrabier.algoany.algo_any.config.ConfigAlgoVPSolver;
import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.limit_time.LimitTime;
import org.nrabier.algoany.algo_any.external.data_converter.DataConverterVPSolver;
import org.nrabier.algoany.algo_any.external.parsed_data.ParsedDataVPSolver;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolutionPacking;

import java.nio.file.Path;

public class AlgoVPSolver extends AlgoExternal<DataBinPacking1D, ResultSolutionPacking, ParsedDataVPSolver, DataConverterVPSolver, RunningAlgoVPSolver, AlgoVPSolver>{
    protected Path pathVPSolver;


    public AlgoVPSolver(Path pathVPSolver, DataConverterVPSolver dataConverter){
        super(dataConverter);
        this.pathVPSolver = pathVPSolver;
    }

    public AlgoVPSolver(ConfigAlgoVPSolver config) {
        super(config);
        this.pathVPSolver = config.getPathVPSolver();
    }

    @Override
    protected RunningAlgoVPSolver createRunningAlgo(DataBinPacking1D data, ResultSolutionPacking warmStart) {
        return new RunningAlgoVPSolver(data, this, warmStart, dataConverter.getParsedData());
    }

    @Override
    protected String getCmd(Path fileDataTemp, LimitTime limitTime, DataBinPacking1D data) {
        return "gurobi_cl Threads=1 Presolve=1 Method=2 MIPFocus=1 Heuristics=1 MIPGap=0 MIPGapAbs=0.99999 Seed=1234 SolFiles=" +
                dataConverter.getResultDirectory().resolve("result") + " TimeLimit=" +
                limitTime.getLimitTimeSeconds(data) +
                " " + fileDataTemp;
    }

    @Override
    public String getName() {
        return "VPSolver-Gurobi";
    }

    public Path getPathVPSolver() {
        return pathVPSolver;
    }
}
