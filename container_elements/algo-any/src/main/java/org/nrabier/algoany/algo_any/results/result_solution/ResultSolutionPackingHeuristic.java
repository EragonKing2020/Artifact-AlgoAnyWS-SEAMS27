package org.nrabier.algoany.algo_any.results.result_solution;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.nrabier.algoany.algo_any.algo.Algo;
import org.nrabier.algoany.algo_any.algo.RunningAlgo;
import org.nrabier.algoany.algo_any.algo.heuristics.AlgoHeuristic;
import org.nrabier.algoany.algo_any.algo.heuristics.AlgoPackingICHeuristic;
import org.nrabier.algoany.algo_any.algo.heuristics.RunningAlgoHeuristic;
import org.nrabier.algoany.algo_any.algo.heuristics.RunningAlgoPackingICHeuristic;
import org.nrabier.algoany.algo_any.data.DataBinPacking1D;

@JsonIgnoreProperties(ignoreUnknown=true)
public class ResultSolutionPackingHeuristic extends ResultSolutionPacking {
	public ResultSolutionPackingHeuristic() {super();}

	public ResultSolutionPackingHeuristic(RunningAlgoPackingICHeuristic<?, ?> runAlgo) {
		super(runAlgo, runAlgo.getItemBinSol());
	}
}