package org.nrabier.algoany.algo_any.cp.strategy;

import org.nrabier.algoany.algo_any.cp.model.ModelTest;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;

public class StrategyPropagationFastFirstWS<M extends ModelTest<?>, WS extends ResultSolution> implements Strategy<M, WS> {
    @Override
    public void setStrategy(M modTest, WS warmStart) {
        modTest.getModel().getSolver().setEngine(new ChocoPropagationEngineFastFirstWS(modTest.getModel()));
    }
}
