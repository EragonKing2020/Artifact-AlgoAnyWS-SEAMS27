package org.nrabier.algoany.algo_any.results.result_solution;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.nrabier.algoany.algo_any.algo.AlgoBipartiteMaxWeightedMatching;
import org.nrabier.algoany.algo_any.algo.AlgoPackingMinMoves;
import org.nrabier.algoany.algo_any.algo.RunningAlgoBipartiteMaxWeightedMatching;
import org.nrabier.algoany.algo_any.algo.RunningAlgoPackingMinMoves;
import org.nrabier.algoany.algo_any.data.DataBipartiteMaxWeightedMatching;
import org.nrabier.algoany.algo_any.data.DataPackingMinMoves;
import org.nrabier.algoany.algo_any.utils.BijectiveHashMap;

@JsonIgnoreProperties(ignoreUnknown=true)
public class ResultSolutionMinMoves extends ResultSolution {
	private int[] match;
	private int notMoveInIn;
	private int moveInIn;
	private int moveInOut;
	private int moveOutIn;
	private int notMoveOutOut;

	public ResultSolutionMinMoves() {super();}

	public <D extends DataPackingMinMoves, A extends AlgoPackingMinMoves, RA extends RunningAlgoPackingMinMoves> ResultSolutionMinMoves(RA runAlgo) {
		super(runAlgo);
		this.match = runAlgo.getMatching();
		this.notMoveInIn = runAlgo.getNotMoveInIn();
		this.moveInIn = runAlgo.getMoveInIn();
		this.moveOutIn = runAlgo.getMoveOutIn();
		this.moveInOut = runAlgo.getMoveInOut();
		this.notMoveOutOut = runAlgo.getNotMoveOutOut();
	}

	public int[] getMatch() {
		return match;
	}

	public void setMatch(int[] match) {
		this.match = match;
	}

	public int getNotMoveInIn() {
		return notMoveInIn;
	}

	public void setNotMoveInIn(int notMoveInIn) {
		this.notMoveInIn = notMoveInIn;
	}

	public int getMoveInIn() {
		return moveInIn;
	}

	public void setMoveInIn(int moveInIn) {
		this.moveInIn = moveInIn;
	}

	public int getMoveInOut() {
		return moveInOut;
	}

	public void setMoveInOut(int moveInOut) {
		this.moveInOut = moveInOut;
	}

	public int getMoveOutIn() {
		return moveOutIn;
	}

	public void setMoveOutIn(int moveOutIn) {
		this.moveOutIn = moveOutIn;
	}

	public int getNotMoveOutOut() {
		return notMoveOutOut;
	}

	public void setNotMoveOutOut(int notMoveOutOut) {
		this.notMoveOutOut = notMoveOutOut;
	}
}