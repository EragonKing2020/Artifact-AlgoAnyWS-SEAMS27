package org.nrabier.algoany.algo_any.results.result_instance_algo;

import org.nrabier.algoany.algo_any.algo.RunningAlgoVPSolver;
import org.nrabier.algoany.algo_any.config.ConfigAlgo;
import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.data.data_source.DataSource;
import org.nrabier.algoany.algo_any.limit_time.LimitTime;
import org.nrabier.algoany.algo_any.preprocessing.Preprocessor;
import org.nrabier.algoany.algo_any.results.result_solution.IFuncCreateResultSolution;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolutionVPSolver;
import org.nrabier.algoany.algo_any.warm_start.WarmStartBuilder;

public class ResultInstanceAlgoVPSolver<S extends ResultSolution> extends ResultInstanceAlgo<DataBinPacking1D, S, RunningAlgoVPSolver> {
    private static final IFuncCreateResultSolution<ResultSolutionVPSolver, ? super RunningAlgoVPSolver> funcCreateResSol = ResultSolutionVPSolver::new;

    private float timePresolving;

    public ResultInstanceAlgoVPSolver() {super(funcCreateResSol);}

    public ResultInstanceAlgoVPSolver(RunningAlgoVPSolver runAlgo, LimitTime limitTime, WarmStartBuilder warmStartBuilder, Preprocessor<?, ?, ?, ?, ?, ?, ?> preprocessor) {
        super(runAlgo, limitTime, warmStartBuilder, preprocessor, funcCreateResSol);
    }

    public ResultInstanceAlgoVPSolver(RunningAlgoVPSolver runAlgo, LimitTime limitTime, WarmStartBuilder warmStartBuilder, Preprocessor<?, ?, ?, ?, ?, ?, ?> preprocessor, IFuncCreateResultSolution<?, ? super RunningAlgoVPSolver> funcCreateResSol) {
        super(runAlgo, limitTime, warmStartBuilder, preprocessor, funcCreateResSol);
    }

    public ResultInstanceAlgoVPSolver(String dataName, String dataFileName, DataSource<? extends DataBinPacking1D> dataSource, String algoName, ConfigAlgo configAlgo, int limitTime,
                                      boolean solutionFound, boolean optimalityProven, float timeToBestSolution,
                                      float totalTimeRunning, int bestValueFound, float timePresolving, float initTime, WarmStartBuilder warmStartBuilder, Preprocessor<?, ?, ?, ?, ?, ?, ?> preprocessor){
        super(dataName, dataFileName, dataSource, algoName, configAlgo, limitTime, solutionFound, optimalityProven, timeToBestSolution, totalTimeRunning, bestValueFound, initTime, warmStartBuilder, preprocessor, funcCreateResSol);
        this.timePresolving = timePresolving;
    }

    public ResultInstanceAlgoVPSolver(ResultInstanceAlgoVPSolver rIA) {
        super(rIA);
        this.timePresolving = rIA.getTimePresolving();
    }

    @Override
    public <RI extends ResultInstanceAlgo<DataBinPacking1D, S, RunningAlgoVPSolver>> RI copy() {
        return (RI) new ResultInstanceAlgoVPSolver(this);
    }

    @Override
    public void addFinalsDatas(RunningAlgoVPSolver runAlgoVPSolver){
        super.addFinalsDatas(runAlgoVPSolver);
        this.setTimePresolving(runAlgoVPSolver.getTimePresolving());
    }


    public float getTimePresolving() {return timePresolving;}

    public void setTimePresolving(float timePresolving) {this.timePresolving = timePresolving;}
}
