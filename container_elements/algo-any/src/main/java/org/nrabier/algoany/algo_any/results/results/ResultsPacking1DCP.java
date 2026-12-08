package org.nrabier.algoany.algo_any.results.results;

import org.nrabier.algoany.algo_any.algo.RunningAlgo;
import org.nrabier.algoany.algo_any.algo.RunningAlgoCP;
import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgoCP;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgoCPPacking1D;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolutionPacking;

import java.util.List;

public class ResultsPacking1DCP<D extends DataBinPacking1D> extends AResultsPacking1DCP<ResultsPacking1DCP<D>, ResultInstanceAlgoCPPacking1D<D, ? extends ResultSolutionPacking>, D> {

    public ResultsPacking1DCP() {
		super(ResultsPacking1DCP::new, ResultsPacking1DCP::new);
	}

	public ResultsPacking1DCP(String nameResults, List<ResultInstanceAlgoCPPacking1D<D, ? extends ResultSolutionPacking>> results) {
		super(nameResults, results, ResultsPacking1DCP::new, ResultsPacking1DCP::new);
	}

	public ResultsPacking1DCP(String nameResults) {
		super(nameResults,  ResultsPacking1DCP::new, ResultsPacking1DCP::new);
	}
}
