package org.nrabier.algoany.algo_any.results.result_instance_algo;

import org.nrabier.algoany.algo_any.algo.RunningAlgoMZ;
import org.nrabier.algoany.algo_any.config.ConfigAlgo;
import org.nrabier.algoany.algo_any.data.Data;
import org.nrabier.algoany.algo_any.data.data_source.DataSource;
import org.nrabier.algoany.algo_any.limit_time.LimitTime;
import org.nrabier.algoany.algo_any.preprocessing.Preprocessor;
import org.nrabier.algoany.algo_any.results.result_solution.IFuncCreateResultSolution;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;
import org.nrabier.algoany.algo_any.warm_start.WarmStartBuilder;

public class ResultInstanceAlgoMZ<D extends Data, S extends ResultSolution, RA extends RunningAlgoMZ<D, ?, ?, ?>> extends ResultInstanceAlgo<D, S, RA> {
    String status;
    float flatzincTime;

    public ResultInstanceAlgoMZ() {
    }


    public ResultInstanceAlgoMZ(IFuncCreateResultSolution<?, ? super RA> funcCreateResSol) {
        super(funcCreateResSol);
    }

    public ResultInstanceAlgoMZ(RA runningAlgo, LimitTime limitTime, WarmStartBuilder warmStartBuilder, Preprocessor<?, ?, ?, ?, ?, ?, ?> preprocessor, IFuncCreateResultSolution<?, ? super RA> funcCreateResSol) {
        super(runningAlgo, limitTime, warmStartBuilder, preprocessor, funcCreateResSol);
    }

    public ResultInstanceAlgoMZ(RA runningAlgo, LimitTime limitTime, WarmStartBuilder warmStartBuilder, Preprocessor<?, ?, ?, ?, ?, ?, ?> preprocessor) {
        super(runningAlgo, limitTime, warmStartBuilder, preprocessor);
    }

    public ResultInstanceAlgoMZ(String dataName, String dataFileName, DataSource<? extends D> dataSource, String algoName, ConfigAlgo configAlgo, int limitTime,
                                boolean solutionFound, boolean optimalityProven, float timeToBestSolution, float totalTimeRunning, int bestValueFound, float initTime,
                                String status, float flatzincTime, WarmStartBuilder warmStartBuilder, Preprocessor<?, ?, ?, ?, ?, ?, ?> preprocessor) {
        super(dataName, dataFileName, dataSource, algoName, configAlgo, limitTime, solutionFound, optimalityProven, timeToBestSolution, totalTimeRunning, bestValueFound, initTime, warmStartBuilder, preprocessor);
        this.status = status;
        this.flatzincTime = flatzincTime;
    }

    public ResultInstanceAlgoMZ(String dataName, String dataFileName, DataSource<? extends D> dataSource, String algoName, ConfigAlgo configAlgo, int limitTime,
                                boolean solutionFound, boolean optimalityProven, float timeToBestSolution, float totalTimeRunning, int bestValueFound, float initTime,
                                String status, float flatzincTime, WarmStartBuilder warmStartBuilder, Preprocessor<?, ?, ?, ?, ?, ?, ?> preprocessor, IFuncCreateResultSolution<?, ? super RA> funcCreateResSol) {
        super(dataName, dataFileName, dataSource, algoName, configAlgo, limitTime, solutionFound, optimalityProven, timeToBestSolution, totalTimeRunning, bestValueFound, initTime, warmStartBuilder, preprocessor, funcCreateResSol);
        this.status = status;
        this.flatzincTime = flatzincTime;
    }

    public ResultInstanceAlgoMZ(ResultInstanceAlgoMZ<D, S, RA> rIA) {
        super(rIA);
        this.status = rIA.getStatus();
        this.flatzincTime = rIA.getFlatzincTime();
    }

    @Override
    public <RI extends ResultInstanceAlgo<D, S, RA>> RI copy() {return (RI) new ResultInstanceAlgoMZ<D, S, RA>(this);}

    @Override
    public void addFinalsDatas(RA runningAlgo) {
        super.addFinalsDatas(runningAlgo);
        this.status = runningAlgo.getStatusResol();
        this.flatzincTime = runningAlgo.getFlatzincTime();
    }



    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public float getFlatzincTime() {return flatzincTime;}

    public void setFlatzincTime(float flatzincTime) {this.flatzincTime = flatzincTime;}
}
