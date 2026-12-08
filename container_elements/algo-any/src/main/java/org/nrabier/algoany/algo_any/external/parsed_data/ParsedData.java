package org.nrabier.algoany.algo_any.external.parsed_data;

import org.nrabier.algoany.algo_any.data.Data;

public class ParsedData<D extends Data> {
    private boolean solutionFound = false;
    private boolean optimalityProven = false;
    private float actualTimeResol;
    private float timeResolBestSolutionFound;
    private int actualValueFound;

    public ParsedData() {
    }

    public boolean isSolutionFound() {
        return solutionFound;
    }

    public void setSolutionFound(boolean solutionFound) {
        this.solutionFound = solutionFound;
    }

    public boolean isOptimalityProven() {
        return optimalityProven;
    }

    public void setOptimalityProven(boolean optimalityProven) {
        this.optimalityProven = optimalityProven;
    }

    public float getActualTimeResol() {
        return actualTimeResol;
    }

    public void setActualTimeResol(float actualTime) {
        this.actualTimeResol = actualTime;
    }

    public float getTimeResolBestSolutionFound() {
        return timeResolBestSolutionFound;
    }

    public void setTimeResolBestSolutionFound(float timeResolBestSolutionFound) {
        this.timeResolBestSolutionFound = timeResolBestSolutionFound;
    }

    public int getActualValueFound() {
        return actualValueFound;
    }

    public void setActualValueFound(int actualValueFound) {
        this.actualValueFound = actualValueFound;
    }
}
