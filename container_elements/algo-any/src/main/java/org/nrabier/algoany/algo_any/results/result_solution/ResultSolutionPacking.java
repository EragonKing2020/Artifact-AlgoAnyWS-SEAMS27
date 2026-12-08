package org.nrabier.algoany.algo_any.results.result_solution;

import org.nrabier.algoany.algo_any.algo.Algo;
import org.nrabier.algoany.algo_any.algo.RunningAlgo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.nrabier.algoany.algo_any.data.DataBinPacking1D;

@JsonIgnoreProperties(ignoreUnknown=true)
public class ResultSolutionPacking extends ResultSolution {
	private int[] itemBin;
	
	public ResultSolutionPacking() {super();}
	
	public <D extends DataBinPacking1D, A extends Algo<D, ?, RA, A>, RA extends RunningAlgo<D, ?, A, RA>> ResultSolutionPacking(RA runAlgo, int[] itemBin) {
		super(runAlgo);
		this.itemBin = itemBin;
	}

	public ResultSolutionPacking(int valSol, float timeResol, int[] itemBin) {
		super(valSol, timeResol);
		this.itemBin = itemBin;
	}

	public int[] getItemBin() {
		return itemBin;
	}

	public void setItemBin(int[] itemBin) {
		this.itemBin = itemBin;
	}
}