package org.nrabier.algoany.algo_any.results.results;

import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgoCPPacking1D;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgoMZPacking1D;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolutionPacking;

import java.util.List;

public class AResultsPacking1DMZ<R extends AResultsPacking1DMZ<R, RI, D>, RI extends ResultInstanceAlgoMZPacking1D<D, ? extends ResultSolutionPacking>, D extends DataBinPacking1D> extends AResultsPacking1D<R, RI, D> {

    public AResultsPacking1DMZ(String nameResults, List<RI> results, IFuncCreateResultsList<RI, R> funcCreateResultsList, IFuncCreateResults<R> funcCreateResults) {
        super(nameResults, results,  funcCreateResultsList, funcCreateResults);
    }

    public AResultsPacking1DMZ(IFuncCreateResultsList<RI, R> funcCreateResultsList, IFuncCreateResults<R> funcCreateResults) {
        super(funcCreateResultsList, funcCreateResults);
    }

    public AResultsPacking1DMZ(String nameResults, IFuncCreateResultsList<RI, R> funcCreateResultsList, IFuncCreateResults<R> funcCreateResults) {
        super(nameResults,  funcCreateResultsList, funcCreateResults);
    }
}
