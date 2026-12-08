package org.nrabier.algoany.algo_any.cp.strategy;

import org.nrabier.algoany.algo_any.cp.model.ModelTest;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;

public abstract class StrategyIntermediate<M extends ModelTest<?>, WS extends ResultSolution> implements Strategy<M, WS>{
    private final Strategy<? super M, ? super WS> stratUnder;

    public StrategyIntermediate(Strategy<? super M, ? super WS> stratUnder){
        this.stratUnder = stratUnder;
    }

    @Override
    public void setStrategy(M modTest,  WS warmStart) {
        this.stratUnder.setStrategy(modTest, warmStart);
        this.setThisStrategy(modTest, warmStart);
    }

    public abstract void setThisStrategy(M modTest, WS warmStart);

    public String getName() {
        return stratUnder.getName() + "+" + getThisName();
    }

    public String getThisName() {
        return this.getClass().getSimpleName();
    }
}
