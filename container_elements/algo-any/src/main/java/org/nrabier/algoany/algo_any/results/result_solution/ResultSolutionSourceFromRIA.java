package org.nrabier.algoany.algo_any.results.result_solution;

import org.nrabier.algoany.algo_any.results.Source;
import org.nrabier.algoany.algo_any.results.SourceIntermediate;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgo;

public class ResultSolutionSourceFromRIA<S extends ResultSolution, RI extends ResultInstanceAlgo<?, ? extends S, ?>> extends SourceIntermediate<S, Source<? extends RI>, RI> {
    protected int resultSolution;

    protected ResultSolutionSourceFromRIA() {super();}

    public ResultSolutionSourceFromRIA(Source<? extends RI> sourceRIAUnder, int resultSolution) {
        super(sourceRIAUnder);
        this.resultSolution = resultSolution;
    }

    public ResultSolutionSourceFromRIA(Source<? extends RI> sourceRIAUnder) {
        super(sourceRIAUnder);
        this.resultSolution = -1;
    }

    @Override
    public S transform(RI rIAUnder) {
        return resultSolution < 0 ? rIAUnder.getResultSolutions().getLast() : rIAUnder.getResultSolutions().get(resultSolution);
    }

    public int getResultSolution() {
        return resultSolution;
    }

    public void setResultSolution(int resultSolution) {
        this.resultSolution = resultSolution;
    }
}
