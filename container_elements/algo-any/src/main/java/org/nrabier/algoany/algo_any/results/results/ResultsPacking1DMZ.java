package org.nrabier.algoany.algo_any.results.results;

import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.data.data_source.DataSource;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgoMZPacking1D;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolutionPacking;

import java.util.List;

public class ResultsPacking1DMZ<D extends DataBinPacking1D> extends AResultsPacking1DMZ<ResultsPacking1DMZ<D>, ResultInstanceAlgoMZPacking1D<D, ? extends ResultSolutionPacking>, D> {

    public ResultsPacking1DMZ(String nameResults, List<ResultInstanceAlgoMZPacking1D<D, ? extends ResultSolutionPacking>> results) {
        super(nameResults, results,  ResultsPacking1DMZ::new, ResultsPacking1DMZ::new);
    }

    public ResultsPacking1DMZ() {
        super(ResultsPacking1DMZ::new, ResultsPacking1DMZ::new);
    }

    public ResultsPacking1DMZ(String nameResults) {
        super(nameResults,  ResultsPacking1DMZ::new, ResultsPacking1DMZ::new);
    }
}
