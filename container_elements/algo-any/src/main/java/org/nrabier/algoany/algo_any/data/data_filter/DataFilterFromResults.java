package org.nrabier.algoany.algo_any.data.data_filter;

import org.nrabier.algoany.algo_any.algo.RunningAlgo;
import org.nrabier.algoany.algo_any.data.Data;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgo;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;
import org.nrabier.algoany.algo_any.results.results.AResults;
import org.nrabier.algoany.algo_any.results.ResultsReader;

import java.io.FileFilter;
import java.util.Set;

/**
 * Filter datas to keep only the ones not being in the result file.
 */
public class DataFilterFromResults extends DataFilter{
    String fileResults;

    public DataFilterFromResults(String fileResults) {
        this.fileResults = fileResults;
    }

    public DataFilterFromResults() {
    }

    @Override
    public FileFilter getFileFilter() {
        AResults<?, ?> results = readResults();
        if (results == null) return f -> true;
        Set<String> datas = readResults().datasInResults();
        return fileFilter(datas);
    }

    protected FileFilter fileFilter(Set<String> datas) {
        return f -> !datas.contains(f.getName());
    }

    protected <R extends AResults<R, RI>, RI extends ResultInstanceAlgo<? extends Data, ? extends ResultSolution, ? extends RunningAlgo<?, ?, ?, ?>>> R readResults() {
        return (R) ResultsReader.readResults(fileResults);
    }

    public String getFileResults() {
        return fileResults;
    }

    public void setFileResults(String fileResults) {
        this.fileResults = fileResults;
    }
}
