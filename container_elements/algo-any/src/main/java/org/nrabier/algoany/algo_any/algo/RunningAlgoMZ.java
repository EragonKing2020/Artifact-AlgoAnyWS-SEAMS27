package org.nrabier.algoany.algo_any.algo;

import org.nrabier.algoany.algo_any.data.Data;
import org.nrabier.algoany.algo_any.external.data_converter.DataConverterMZ;
import org.nrabier.algoany.algo_any.external.parsed_data.ParsedDataMZ;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;

public class RunningAlgoMZ<D extends Data, WS extends ResultSolution, P extends ParsedDataMZ<? super D>, DC extends DataConverterMZ<D, P, WS, DC>> extends RunningAlgoExternal<D, WS, P, DC, AlgoMZ<D, WS, P, DC>, RunningAlgoMZ<D, WS, P, DC>>{

    public RunningAlgoMZ(D data, AlgoMZ<D, WS, P, DC> algo, WS warmStart, P parsedData) {
        super(data, algo, warmStart, parsedData);
    }

    public String getStatusResol() {
        return getParsedData().getStatus();
    }

    public float getFlatzincTime() {return getParsedData().getFlatzincTime();};
}
