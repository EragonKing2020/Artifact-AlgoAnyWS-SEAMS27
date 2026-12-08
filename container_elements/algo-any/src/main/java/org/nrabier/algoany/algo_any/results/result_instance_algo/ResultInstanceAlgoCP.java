package org.nrabier.algoany.algo_any.results.result_instance_algo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.chocosolver.solver.Solver;
import org.nrabier.algoany.algo_any.algo.RunningAlgoCP;
import org.nrabier.algoany.algo_any.config.ConfigAlgo;
import org.nrabier.algoany.algo_any.data.Data;
import org.nrabier.algoany.algo_any.data.data_source.DataSource;
import org.nrabier.algoany.algo_any.limit_time.LimitTime;
import org.nrabier.algoany.algo_any.preprocessing.Preprocessor;
import org.nrabier.algoany.algo_any.results.result_solution.IFuncCreateResultSolution;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;
import org.nrabier.algoany.algo_any.warm_start.WarmStartBuilder;

@JsonIgnoreProperties(ignoreUnknown=true)
public class ResultInstanceAlgoCP<D extends Data, S extends ResultSolution, RA extends RunningAlgoCP<D, ?, ?>> extends ResultInstanceAlgo<D, S, RA> {
	private long nodeCount;
	private long backtrackCount;
	private long backJumpCount;
	private long failCount;
	private long restartCount;

	public ResultInstanceAlgoCP() {
	}

	public ResultInstanceAlgoCP(IFuncCreateResultSolution<?, ? super RA> funcCreateResSol) {
		super(funcCreateResSol);
	}

	public ResultInstanceAlgoCP(RA runAlgo, LimitTime limitTime, WarmStartBuilder warmStartBuilder, Preprocessor<?, ?, ?, ?, ?, ?, ?> preprocessor, IFuncCreateResultSolution<?, ? super RA> funcCreateResSol) {
		super(runAlgo, limitTime, warmStartBuilder, preprocessor, funcCreateResSol);
	}

	public ResultInstanceAlgoCP(RA runAlgo, LimitTime limitTime, WarmStartBuilder warmStartBuilder, Preprocessor<?, ?, ?, ?, ?, ?, ?> preprocessor) {
		super(runAlgo, limitTime, warmStartBuilder, preprocessor);
	}


	public ResultInstanceAlgoCP(String dataName, String dataFileName, DataSource<? extends D> dataSource, String algoName, ConfigAlgo configAlgo, int limitTime,
								boolean solutionFound, boolean optimalityProven, float timeToBestSolution,
								float totalTimeRunning, int bestValueFound, long nodeCount, long backtrackCount, long backJumpCount, long failCount,
								long restartCount, float initTime, WarmStartBuilder warmStartBuilder, Preprocessor<?, ?, ?, ?, ?, ?, ?> preprocessor) {
		super(dataName, dataFileName, dataSource, algoName, configAlgo, limitTime, solutionFound, optimalityProven, timeToBestSolution, totalTimeRunning, bestValueFound, initTime, warmStartBuilder, preprocessor);
		this.nodeCount = nodeCount;
		this.backtrackCount = backtrackCount;
		this.backJumpCount = backJumpCount;
		this.failCount = failCount;
		this.restartCount = restartCount;
	}

	public ResultInstanceAlgoCP(String dataName, String dataFileName, DataSource<? extends D> dataSource, String algoName, ConfigAlgo configAlgo, int limitTime,
								boolean solutionFound, boolean optimalityProven, float timeToBestSolution,
								float totalTimeRunning, int bestValueFound, long nodeCount, long backtrackCount, long backJumpCount, long failCount,
								long restartCount, float initTime, WarmStartBuilder warmStartBuilder, Preprocessor<?, ?, ?, ?, ?, ?, ?> preprocessor, IFuncCreateResultSolution<?, ? super RA> funcCreateResSol) {
		super(dataName, dataFileName, dataSource, algoName, configAlgo, limitTime, solutionFound, optimalityProven, timeToBestSolution, totalTimeRunning, bestValueFound, initTime, warmStartBuilder, preprocessor,  funcCreateResSol);
		this.nodeCount = nodeCount;
		this.backtrackCount = backtrackCount;
		this.backJumpCount = backJumpCount;
		this.failCount = failCount;
		this.restartCount = restartCount;
	}

	public ResultInstanceAlgoCP(ResultInstanceAlgoCP<D, S, RA> rIA) {
		super(rIA);
		this.nodeCount = rIA.getNodeCount();
		this.backtrackCount = rIA.getBacktrackCount();
		this.backJumpCount = rIA.getBackJumpCount();
		this.failCount = rIA.getBackJumpCount();
		this.restartCount = rIA.getRestartCount();
	}


	@Override
	public <RI extends ResultInstanceAlgo<D, S, RA>> RI copy() {
		return (RI) new ResultInstanceAlgoCP<D, S, RA>(this);
	}

	@Override
	public void addFinalsDatas(RA runningAlgo) {
		super.addFinalsDatas(runningAlgo);
		Solver solver = runningAlgo.getModTest().getObjectiveVar().getModel().getSolver();
		this.nodeCount = solver.getNodeCount();
		this.backtrackCount = solver.getBackTrackCount();
		this.backJumpCount = solver.getBackjumpCount();
		this.failCount = solver.getFailCount();
		this.restartCount = solver.getRestartCount();
	}

	public long getNodeCount() {
		return nodeCount;
	}

	public void setNodeCount(long nodeCount) {
		this.nodeCount = nodeCount;
	}

	public long getBacktrackCount() {
		return backtrackCount;
	}

	public void setBacktrackCount(long backtrackCount) {
		this.backtrackCount = backtrackCount;
	}

	public long getBackJumpCount() {
		return backJumpCount;
	}

	public void setBackJumpCount(long backJumpCount) {
		this.backJumpCount = backJumpCount;
	}

	public long getFailCount() {
		return failCount;
	}

	public void setFailCount(long failCount) {
		this.failCount = failCount;
	}

	public long getRestartCount() {
		return restartCount;
	}

	public void setRestartCount(long restartCount) {
		this.restartCount = restartCount;
	}
}
