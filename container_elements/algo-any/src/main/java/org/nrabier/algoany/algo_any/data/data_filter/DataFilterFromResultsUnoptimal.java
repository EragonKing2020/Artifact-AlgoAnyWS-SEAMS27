package org.nrabier.algoany.algo_any.data.data_filter;

import org.nrabier.algoany.algo_any.algo.RunningAlgo;
import org.nrabier.algoany.algo_any.data.Data;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgo;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;
import org.nrabier.algoany.algo_any.results.results.AResults;

import java.io.FileFilter;
import java.util.Set;

/**
 * Filter datas to keep only thoses that are unoptimal in the result file.
 */
public class DataFilterFromResultsUnoptimal extends DataFilterFromResults {
    public DataFilterFromResultsUnoptimal() {
        super();
    }

    public DataFilterFromResultsUnoptimal(String fileResults) {
        super(fileResults);
    }

    @Override
    protected FileFilter fileFilter(Set<String> datas) {
        return f -> datas.contains(f.getName());
    }

    @Override
    protected <R extends AResults<R, RI>, RI extends ResultInstanceAlgo<? extends Data, ? extends ResultSolution, ? extends RunningAlgo<?, ?, ?, ?>>> R readResults() {
        return (R) super.readResults().filter(ria -> !ria.isOptimalityProven(), "-Unoptimal");
    }
}
