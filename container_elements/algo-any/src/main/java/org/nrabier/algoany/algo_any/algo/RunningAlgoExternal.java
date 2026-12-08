package org.nrabier.algoany.algo_any.algo;

import org.nrabier.algoany.algo_any.data.Data;
import org.nrabier.algoany.algo_any.external.data_converter.DataConverter;
import org.nrabier.algoany.algo_any.external.parsed_data.ParsedData;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;

public class RunningAlgoExternal<D extends Data, WS extends ResultSolution, P extends ParsedData<? super D>, DC extends DataConverter<D, P, WS, RA, A, DC>, A extends AlgoExternal<D, WS, P, DC, RA, A>, RA extends RunningAlgoExternal<D, WS, P, DC, A, RA>> extends RunningAlgo<D, WS, A, RA>{
    private P parsedData;

    public RunningAlgoExternal(D data, A algo, WS warmStart, P parsedData) {
        super(data, algo, warmStart);
        this.parsedData = parsedData;
    }

    @Override
    public boolean isSolutionFound() {
        return getParsedData().isSolutionFound();
    }

    @Override
    public boolean isOptimalityProven() {
        return getParsedData().isOptimalityProven();
    }

    @Override
    public float getTimeToBestSolution() {
        return getParsedData().getTimeResolBestSolutionFound() + getInitTime();
    }

    @Override
    public float getTotalTimeRunning() {
        return getActualTimeRunning();
    }

    @Override
    public int getBestValueFound() {
        return getActualValueSol();
    }

    @Override
    public float getActualTimeRunning() {
        return getParsedData().getActualTimeResol() + getInitTime();
    }

    @Override
    public int getActualValueSol() {
        return getParsedData().getActualValueFound();
    }

    public P getParsedData() {
        return parsedData;
    }
}
