package org.nrabier.algoany.algo_any.results.result_instance_algo;

import org.nrabier.algoany.algo_any.algo.RunningAlgo;
import org.nrabier.algoany.algo_any.algo.RunningAlgoCP;
import org.nrabier.algoany.algo_any.config.ConfigAlgo;
import org.nrabier.algoany.algo_any.cp.model.ModelPacking1D;
import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.data.data_source.DataSource;
import org.nrabier.algoany.algo_any.limit_time.LimitTime;
import org.nrabier.algoany.algo_any.cp.model.ModelBinPacking1D;
import org.nrabier.algoany.algo_any.preprocessing.Preprocessor;
import org.nrabier.algoany.algo_any.results.result_solution.*;
import org.nrabier.algoany.algo_any.warm_start.WarmStartBuilder;

public class ResultInstanceAlgoCPPacking1D<D extends DataBinPacking1D, S extends ResultSolution> extends ResultInstanceAlgoCP<D, S, RunningAlgoCP<D, ?, ? extends ModelPacking1D<D>>> {
    private static final IFuncCreateResultSolution<ResultSolutionPacking, ? super RunningAlgoCP<?, ?, ? extends ModelPacking1D<?>>> funcCreateResSol = (rA -> ResultSolutionBuilder.buildResultSolution(ResultSolutionPackingCP.class, rA));


	public ResultInstanceAlgoCPPacking1D() {
        super(funcCreateResSol);
	}

    public ResultInstanceAlgoCPPacking1D(RunningAlgoCP<D, ?, ? extends ModelPacking1D<D>> runAlgo, LimitTime limitTime, WarmStartBuilder warmStartBuilder, Preprocessor<?, ?, ?, ?, ?, ?, ?> preprocessor) {
        super(runAlgo, limitTime, warmStartBuilder, preprocessor, funcCreateResSol);
    }

    public ResultInstanceAlgoCPPacking1D(RunningAlgoCP<D, ?, ? extends ModelPacking1D<D>> runAlgo, LimitTime limitTime, WarmStartBuilder warmStartBuilder, Preprocessor<?, ?, ?, ?, ?, ?, ?> preprocessor, IFuncCreateResultSolution<ResultSolutionPacking, ? super RunningAlgoCP<D, ?, ? extends ModelPacking1D<D>>> funcCreateResSol) {
        super(runAlgo, limitTime, warmStartBuilder, preprocessor, funcCreateResSol);
    }

    public ResultInstanceAlgoCPPacking1D(String dataName, String dataFileName, DataSource<? extends D> dataSource, String algoName, ConfigAlgo configAlgo, int limitTime,
                                         boolean solutionFound, boolean optimalityProven, float timeToBestSolution, float totalTimeRunning,
                                         int bestValueFound, long nodeCount, long backtrackCount, long backJumpCount, long failCount,
                                         long restartCount, float initTime, WarmStartBuilder warmStartBuilder, Preprocessor<?, ?, ?, ?, ?, ?, ?> preprocessor) {
        super(dataName, dataFileName, dataSource, algoName, configAlgo, limitTime, solutionFound, optimalityProven, timeToBestSolution,
                totalTimeRunning, bestValueFound, nodeCount, backtrackCount, backJumpCount, failCount, restartCount, initTime, warmStartBuilder, preprocessor, funcCreateResSol);
    }

    public ResultInstanceAlgoCPPacking1D(String dataName, String dataFileName, DataSource<? extends D> dataSource, String algoName, ConfigAlgo configAlgo, int limitTime,
                                         boolean solutionFound, boolean optimalityProven, float timeToBestSolution, float totalTimeRunning,
                                         int bestValueFound, long nodeCount, long backtrackCount, long backJumpCount, long failCount,
                                         long restartCount, float initTime, WarmStartBuilder warmStartBuilder, Preprocessor<?, ?, ?, ?, ?, ?, ?> preprocessor,
                                         IFuncCreateResultSolution<ResultSolutionPacking, ? super RunningAlgoCP<D, ?, ? extends ModelPacking1D<D>>> funcCreateResSol) {
        super(dataName, dataFileName, dataSource, algoName, configAlgo, limitTime, solutionFound, optimalityProven, timeToBestSolution,
                totalTimeRunning, bestValueFound, nodeCount, backtrackCount, backJumpCount, failCount, restartCount, initTime, warmStartBuilder, preprocessor, funcCreateResSol);
    }

	public ResultInstanceAlgoCPPacking1D(ResultInstanceAlgoCPPacking1D rIA){
		super(rIA);
	}

	@Override
	public <RI extends ResultInstanceAlgo<D, S, RunningAlgoCP<D, ?, ? extends ModelPacking1D<D>>>> RI copy() {
		return (RI) new ResultInstanceAlgoCPPacking1D(this);
	}
}
