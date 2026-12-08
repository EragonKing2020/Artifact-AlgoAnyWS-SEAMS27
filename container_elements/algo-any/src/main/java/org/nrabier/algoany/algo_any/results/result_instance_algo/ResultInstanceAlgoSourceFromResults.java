package org.nrabier.algoany.algo_any.results.result_instance_algo;

import org.nrabier.algoany.algo_any.results.Source;
import org.nrabier.algoany.algo_any.results.SourceIntermediate;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;
import org.nrabier.algoany.algo_any.results.results.AResults;

public class ResultInstanceAlgoSourceFromResults<RI extends ResultInstanceAlgo<?, ? extends ResultSolution, ?>, R extends AResults<R, RI>> extends SourceIntermediate<RI, Source<? extends R>, R> {
    protected int resultInstanceAlgo;

    protected ResultInstanceAlgoSourceFromResults() {super();}

    public ResultInstanceAlgoSourceFromResults(Source<? extends R> sourceResultsUnder, int resultInstanceAlgo) {
        super(sourceResultsUnder);
        this.resultInstanceAlgo = resultInstanceAlgo;
    }

    @Override
    public RI transform(R valUnder) {
        return valUnder.getResults().get(resultInstanceAlgo);
    }

    public int getResultInstanceAlgo() {
        return resultInstanceAlgo;
    }

    public void setResultInstanceAlgo(int resultInstanceAlgo) {
        this.resultInstanceAlgo = resultInstanceAlgo;
    }
}
