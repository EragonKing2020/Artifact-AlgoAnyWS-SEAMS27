package org.nrabier.algoany.algo_any.external.data_converter;

import org.nrabier.algoany.algo_any.algo.AlgoExternal;
import org.nrabier.algoany.algo_any.algo.RunningAlgoExternal;
import org.nrabier.algoany.algo_any.data.Data;
import org.nrabier.algoany.algo_any.data.data_source.DataSource;
import org.nrabier.algoany.algo_any.external.parsed_data.ParsedData;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgo;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;

import java.nio.file.Path;

public abstract class DataConverter<D extends Data, P extends ParsedData<? super D>, WS extends ResultSolution, RA extends RunningAlgoExternal<D, WS, P, DC, A, RA>, A extends AlgoExternal<D, WS, P, DC, RA, A>, DC extends DataConverter<D, P, WS, RA, A, DC>> {
    P parsedData = null;

    public DataConverter(P parsedData) {
        this.parsedData = parsedData;
    }

    public Path convertData(RA runAlgo) {throw new RuntimeException("Not implemented");};

    public abstract void parseOutput(String lineOutput, RA runAlgo, ResultInstanceAlgo<D, ?, RA> resultInstanceAlgo);

    public void startParse(RA runAlgo, ResultInstanceAlgo<D, ?, RA> resultInstanceAlgo) {
    }

    public void endParse(RA runAlgo, ResultInstanceAlgo<D, ?, RA> resultInstanceAlgo){
    }

    public P getParsedData() {
        return parsedData;
    }
}
