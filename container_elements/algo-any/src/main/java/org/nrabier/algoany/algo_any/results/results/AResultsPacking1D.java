package org.nrabier.algoany.algo_any.results.results;

import org.nrabier.algoany.algo_any.algo.RunningAlgo;
import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgo;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolutionPacking;

import java.util.Collection;
import java.util.List;

public class AResultsPacking1D<R extends AResultsPacking1D<R, RI, D>, RI extends ResultInstanceAlgo<D, ? extends ResultSolutionPacking, ? extends RunningAlgo<D, ?, ?, ?>>, D extends DataBinPacking1D> extends AResults<R, RI> {

    public AResultsPacking1D(IFuncCreateResultsList<RI, R> funcCreateResultsList, IFuncCreateResults<R> funcCreateResults) {
		super(funcCreateResultsList, funcCreateResults);
	}

	public AResultsPacking1D(String nameResults, List<RI> results, IFuncCreateResultsList<RI, R> funcCreateResultsList, IFuncCreateResults<R> funcCreateResults) {
		super(nameResults, results, funcCreateResultsList, funcCreateResults);
	}

	public AResultsPacking1D(String nameResults, IFuncCreateResultsList<RI, R> funcCreateResultsList, IFuncCreateResults<R> funcCreateResults) {
		super(nameResults, funcCreateResultsList, funcCreateResults);
	}
	
	public Collection<R> groupByCapaMax(){
		return groupBy(rIA -> "CapaMax=" + rIA.getData().getCapacityMax());
	}

	public Collection<R> groupByNbItems() {
        return groupBy(rIA -> "NBItems=" + rIA.getData().getNbItems());}
}
