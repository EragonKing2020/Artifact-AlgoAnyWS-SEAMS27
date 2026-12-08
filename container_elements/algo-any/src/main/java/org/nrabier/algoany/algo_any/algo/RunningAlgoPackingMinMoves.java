package org.nrabier.algoany.algo_any.algo;

import org.nrabier.algoany.algo_any.data.DataBipartiteMaxWeightedMatching;
import org.nrabier.algoany.algo_any.data.DataPackingMinMoves;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;
import org.nrabier.algoany.algo_any.utils.BijectiveHashMap;

public class RunningAlgoPackingMinMoves extends RunningAlgo<DataPackingMinMoves, ResultSolution, AlgoPackingMinMoves, RunningAlgoPackingMinMoves> {
    protected boolean solutionFound;
    protected long timeStart;
    protected long timeStop;
    protected int notMoveInIn;
    protected int moveInIn;
    protected int moveInOut;
    protected int moveOutIn;
    protected int notMoveOutOut;
    protected int[] matching;


    public RunningAlgoPackingMinMoves(DataPackingMinMoves data, AlgoPackingMinMoves algo) {
        super(data, algo, null);
    }

    public void setSolutionFound(boolean solutionFound) {
        this.solutionFound = solutionFound;
    }

    public boolean isSolutionFound(){
        return solutionFound;
    }

    public boolean isOptimalityProven(){
        return isSolutionFound();
    }

    public void setTimeStart(long timeStart) {
        this.timeStart = timeStart;
    }

    public void setTimeStop(long timeStop) {
        this.timeStop = timeStop;
    }

    public float getTimeToBestSolution(){
        return solutionFound ? (float) ((timeStop - timeStart) / 1000.) : getInitTime();
    }

    public float getTotalTimeRunning(){
        return getTimeToBestSolution();
    }

    public int getBestValueFound(){
        return solutionFound ? moveInIn : -1;
    }

    public float getActualTimeRunning(){
        return (float) ((System.currentTimeMillis() - timeStart) / 1000.);
    }

    public int getActualValueSol(){
        return getBestValueFound();
    }

    public void setMatching(int[] matching) {
        this.matching = matching;
    }

    public int[] getMatching() {
        return matching;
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
