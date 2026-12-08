package org.nrabier.algoany.algo_any.results.result_instance_algo;

import org.nrabier.algoany.algo_any.algo.RunningAlgoMZ;
import org.nrabier.algoany.algo_any.config.ConfigAlgo;
import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.data.data_source.DataSource;
import org.nrabier.algoany.algo_any.limit_time.LimitTime;
import org.nrabier.algoany.algo_any.external.parsed_data.ParsedDataMZPacking1D;
import org.nrabier.algoany.algo_any.preprocessing.Preprocessor;
import org.nrabier.algoany.algo_any.results.result_solution.*;
import org.nrabier.algoany.algo_any.warm_start.WarmStartBuilder;

public class ResultInstanceAlgoMZPacking1D<D extends DataBinPacking1D, S extends ResultSolution> extends ResultInstanceAlgoMZ<D, S, RunningAlgoMZ<D, ?, ParsedDataMZPacking1D, ?>> {
    private static final IFuncCreateResultSolution<ResultSolutionPackingMZ, ? super RunningAlgoMZ<?, ?, ?, ?>> funcCreateResSol = (rA -> ResultSolutionBuilder.buildResultSolution(ResultSolutionPackingMZ.class, rA));

    public ResultInstanceAlgoMZPacking1D() {
        super(funcCreateResSol);
    }

    public ResultInstanceAlgoMZPacking1D(RunningAlgoMZ<D, ?, ParsedDataMZPacking1D, ?> runAlgo, LimitTime limitTime, WarmStartBuilder warmStartBuilder, Preprocessor<?, ?, ?, ?, ?, ?, ?> preprocessor) {
        super(runAlgo, limitTime, warmStartBuilder, preprocessor, funcCreateResSol);
    }

    public ResultInstanceAlgoMZPacking1D(RunningAlgoMZ<D, ?, ParsedDataMZPacking1D, ?> runAlgo, LimitTime limitTime, WarmStartBuilder warmStartBuilder, Preprocessor<?, ?, ?, ?, ?, ?, ?> preprocessor, IFuncCreateResultSolution<ResultSolutionPackingMZ, ? super RunningAlgoMZ<D, ?, ParsedDataMZPacking1D, ?>> funcCreateResSol) {
        super(runAlgo, limitTime, warmStartBuilder, preprocessor, funcCreateResSol);
    }

    public ResultInstanceAlgoMZPacking1D(String dataName, String dataFileName, DataSource<? extends D> dataSource, String algoName, ConfigAlgo configAlgo, int limitTime,
                                         boolean solutionFound, boolean optimalityProven, float timeToBestSolution, float totalTimeRunning, int bestValueFound, float initTime,
                                         String status, float flatzincTime, WarmStartBuilder warmStartBuilder, Preprocessor<?, ?, ?, ?, ?, ?, ?> preprocessor) {
        super(dataName, dataFileName, dataSource, algoName, configAlgo, limitTime, solutionFound, optimalityProven, timeToBestSolution, totalTimeRunning, bestValueFound, initTime, status, flatzincTime, warmStartBuilder, preprocessor, funcCreateResSol);
    }

    public ResultInstanceAlgoMZPacking1D(String dataName, String dataFileName, DataSource<? extends D> dataSource, String algoName, ConfigAlgo configAlgo, int limitTime,
                                         boolean solutionFound, boolean optimalityProven, float timeToBestSolution, float totalTimeRunning, int bestValueFound, float initTime,
                                         String status, float flatzincTime, WarmStartBuilder warmStartBuilder, Preprocessor<?, ?, ?, ?, ?, ?, ?> preprocessor,
                                         IFuncCreateResultSolution<ResultSolutionPackingMZ, ? super RunningAlgoMZ<D, ?, ParsedDataMZPacking1D, ?>> funcCreateResSol) {
        super(dataName, dataFileName, dataSource, algoName, configAlgo, limitTime, solutionFound, optimalityProven, timeToBestSolution, totalTimeRunning, bestValueFound, initTime, status, flatzincTime, warmStartBuilder, preprocessor, funcCreateResSol);
    }

    public ResultInstanceAlgoMZPacking1D(ResultInstanceAlgoMZPacking1D<D, S> rIA) {super(rIA);}

    @Override
    public <RI extends ResultInstanceAlgo<D, S, RunningAlgoMZ<D, ?, ParsedDataMZPacking1D, ?>>> RI copy() {
        return (RI) new ResultInstanceAlgoMZPacking1D<D, S>(this);
    }
}
