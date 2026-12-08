package org.nrabier.algoany.algo_any.results.results;

import org.nrabier.algoany.algo_any.algo.RunningAlgo;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgo;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;

import java.util.*;

public class Results<RI extends ResultInstanceAlgo<?, ? extends ResultSolution, ? extends RunningAlgo<?, ?, ?, ?>>> extends AResults<Results<RI>, RI> {


	public Results(String nameResults, List<RI> results) {
		super(nameResults, results, Results::new,  Results::new);
	}

	public Results() {
		super(Results::new,  Results::new);
	}

	public Results(String nameResults) {
		super(nameResults, Results::new,  Results::new);
	}
}
