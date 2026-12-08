package org.nrabier.algoany.algo_any.results.result_solution;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.nrabier.algoany.algo_any.algo.Algo;
import org.nrabier.algoany.algo_any.algo.AlgoBipartiteMaxWeightedMatching;
import org.nrabier.algoany.algo_any.algo.RunningAlgo;
import org.nrabier.algoany.algo_any.algo.RunningAlgoBipartiteMaxWeightedMatching;
import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.data.DataBipartiteMaxWeightedMatching;
import org.nrabier.algoany.algo_any.utils.BijectiveHashMap;

@JsonIgnoreProperties(ignoreUnknown=true)
public class ResultSolutionBipartiteMatching extends ResultSolution {
	private int[] match;

	public ResultSolutionBipartiteMatching() {super();}

	public <D extends DataBipartiteMaxWeightedMatching, A extends AlgoBipartiteMaxWeightedMatching, RA extends RunningAlgoBipartiteMaxWeightedMatching> ResultSolutionBipartiteMatching(RA runAlgo) {
		super(runAlgo);
		this.match = runAlgo.getSolution();
	}

	public int[] getMatch() {
		return match;
	}

	public void setMatch(int[] match) {
		this.match = match;
	}
}