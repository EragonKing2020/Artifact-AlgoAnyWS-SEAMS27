package org.nrabier.algoany.algo_any.cp.strategy;

import org.chocosolver.solver.search.loop.move.MoveBinaryLDS;
import org.nrabier.algoany.algo_any.cp.model.ModelTest;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;

import java.util.Arrays;

public class StrategyBinaryLDS<M extends ModelTest<?>, WS extends ResultSolution> extends StrategyIntermediate<M, WS> {

    public StrategyBinaryLDS(Strategy<M, WS> stratUnder) {
        super(stratUnder);
    }

    @Override
    public void setThisStrategy(M modTest, WS warmStart) {
        modTest.getModel().getSolver().setMove(new MoveBinaryLDS(modTest.getModel().getSolver().getSearch(),
                modTest.getDecisionsVars().length * Arrays.stream(modTest.getDecisionsVars()).reduce(1, (m,v) -> Math.max(m, v.getRange()), Math::max),
                modTest.getModel().getEnvironment()));
    }

    @Override
    public String getThisName() {
         return "LDS";
    }
}
