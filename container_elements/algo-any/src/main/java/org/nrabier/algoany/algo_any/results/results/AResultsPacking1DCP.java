package org.nrabier.algoany.algo_any.results.results;

import org.nrabier.algoany.algo_any.cp.model.ModelPacking1D;
import org.nrabier.algoany.algo_any.cp.model.ModelPackingItemBin1D;
import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.data.data_source.DataSource;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgoCPPacking1D;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolutionPacking;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolutionVPSolver;

import java.util.List;

public class AResultsPacking1DCP<R extends AResultsPacking1DCP<R, RI, D>, RI extends ResultInstanceAlgoCPPacking1D<D, ? extends ResultSolutionPacking>, D extends DataBinPacking1D> extends AResultsPacking1D<R, RI, D> {

    public AResultsPacking1DCP(IFuncCreateResultsList<RI, R> funcCreateResultsList, IFuncCreateResults<R> funcCreateResults) {
		super(funcCreateResultsList, funcCreateResults);
	}

	public AResultsPacking1DCP(String nameResults, List<RI> results, IFuncCreateResultsList<RI, R> funcCreateResultsList, IFuncCreateResults<R> funcCreateResults) {
		super(nameResults, results, funcCreateResultsList, funcCreateResults);
	}

	public AResultsPacking1DCP(String nameResults, IFuncCreateResultsList<RI, R> funcCreateResultsList, IFuncCreateResults<R> funcCreateResults) {
		super(nameResults,  funcCreateResultsList, funcCreateResults);
	}
}
