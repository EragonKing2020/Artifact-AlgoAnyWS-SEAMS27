package org.nrabier.algoany.algo_any.results.result_solution;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import org.nrabier.algoany.algo_any.algo.RunningAlgo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.nrabier.algoany.algo_any.utils.JsonIncludeSubTypes;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.WRAPPER_OBJECT)
@JsonIncludeSubTypes
public class ResultSolution {
	private int valSol;
	private float timeResol;
	
	public ResultSolution() {
	}
	
	public ResultSolution(RunningAlgo<?, ?, ?, ?> runAlgo) {
		this.valSol = runAlgo.getActualValueSol();
		this.timeResol = runAlgo.getTimeToBestSolution();
	}
	
	public ResultSolution(int valSol, float timeResol) {
		this.valSol = valSol;
		this.timeResol = timeResol;
	}

	public int getValSol() {
		return valSol;
	}

	public void setValSol(int valSol) {
		this.valSol = valSol;
	}

	public float getTimeResol() {
		return timeResol;
	}

	public void setTimeResol(float timeResol) {
		this.timeResol = timeResol;
	}
}
