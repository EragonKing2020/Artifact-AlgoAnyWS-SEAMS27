package org.nrabier.algoany.algo_any.warm_start;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.nrabier.algoany.algo_any.data.Data;
import org.nrabier.algoany.algo_any.results.ResultsReader;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;
import org.nrabier.algoany.algo_any.results.results.AResults;

import java.util.HashMap;
import java.util.Map;

public class WarmStartBuilderFromBestResult<D extends Data, WS extends ResultSolution> extends WarmStartBuilder<D, WS> {
    protected String fileResult;
    @JsonIgnore
    protected Map<String, ResultSolution> warmStarts;

    public WarmStartBuilderFromBestResult() {
    }

    public WarmStartBuilderFromBestResult(String fileResult) {
        this();
        this.fileResult = fileResult;
    }

    protected void initWarmStarts(){
        this.warmStarts = new HashMap<>();
        AResults<?, ?> results = ResultsReader.readResults(fileResult);
        //System.out.println(fileResult);
        results.getResults().forEach(result -> this.warmStarts.put(result.getDataFileName(), result.bestSolution()));
    }

    @Override
    public WS getWarmStart(D data) {
        if (warmStarts == null) initWarmStarts();
        return (WS) this.warmStarts.get(data.getFileName());
    }

    public String getFileResult() {
        return fileResult;
    }

    public void setFileResult(String fileResult) {
        this.fileResult = fileResult;
    }

    @Override
    public boolean equals(Object o) {
        if (o.getClass() != WarmStartBuilderFromBestResult.class) return false;
        return this.fileResult.equals(((WarmStartBuilderFromBestResult<?, ?>) o).fileResult);
    }
}
