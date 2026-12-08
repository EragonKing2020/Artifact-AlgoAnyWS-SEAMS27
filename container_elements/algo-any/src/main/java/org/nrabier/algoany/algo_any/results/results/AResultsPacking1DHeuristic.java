package org.nrabier.algoany.algo_any.results.results;

import org.nrabier.algoany.algo_any.algo.heuristics.RunningAlgoHeuristic;
import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgo;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgoCPPacking1D;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolutionPacking;

import java.util.List;

public class AResultsPacking1DHeuristic<R extends AResultsPacking1DHeuristic<R, RI, D>, RI extends ResultInstanceAlgo<D, ? extends ResultSolutionPacking, ?>, D extends DataBinPacking1D> extends AResultsPacking1D<R, RI, D> {

    public AResultsPacking1DHeuristic(IFuncCreateResultsList<RI, R> funcCreateResultsList, IFuncCreateResults<R> funcCreateResults) {
		super(funcCreateResultsList, funcCreateResults);
	}

	public AResultsPacking1DHeuristic(String nameResults, List<RI> results, IFuncCreateResultsList<RI, R> funcCreateResultsList, IFuncCreateResults<R> funcCreateResults) {
		super(nameResults, results, funcCreateResultsList, funcCreateResults);
	}

	public AResultsPacking1DHeuristic(String nameResults, IFuncCreateResultsList<RI, R> funcCreateResultsList, IFuncCreateResults<R> funcCreateResults) {
		super(nameResults,  funcCreateResultsList, funcCreateResults);
	}
}
