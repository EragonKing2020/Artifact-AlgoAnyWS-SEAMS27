package org.nrabier.algoany.algo_any.results.results;

import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgo;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgoCPPacking1D;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolutionPacking;

import java.util.List;

public class ResultsPacking1DHeuristic<D extends DataBinPacking1D> extends AResultsPacking1DHeuristic<ResultsPacking1DHeuristic<D>, ResultInstanceAlgo<D, ? extends ResultSolutionPacking, ?>, D> {

    public ResultsPacking1DHeuristic() {
		super(ResultsPacking1DHeuristic::new, ResultsPacking1DHeuristic::new);
	}

	public ResultsPacking1DHeuristic(String nameResults, List<ResultInstanceAlgo<D, ? extends ResultSolutionPacking, ?>> results) {
		super(nameResults, results, ResultsPacking1DHeuristic::new, ResultsPacking1DHeuristic::new);
	}

	public ResultsPacking1DHeuristic(String nameResults) {
		super(nameResults,  ResultsPacking1DHeuristic::new, ResultsPacking1DHeuristic::new);
	}
}
