package org.nrabier.algoany.algo_any.results.result_solution;

import org.nrabier.algoany.algo_any.results.Source;
import org.nrabier.algoany.algo_any.results.SourceIntermediate;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgo;

public class ResultSolutionSourceFromRIAWS<S extends ResultSolution, RI extends ResultInstanceAlgo<?, ? extends S, ?>> extends SourceIntermediate<S, Source<? extends RI>, RI> {

    protected ResultSolutionSourceFromRIAWS() {super();}

    public ResultSolutionSourceFromRIAWS(Source<? extends RI> sourceRIAUnder) {
        super(sourceRIAUnder);
    }

    @Override
    public S transform(RI rIAUnder) {
        return rIAUnder.getWarmStart();
    }
}
