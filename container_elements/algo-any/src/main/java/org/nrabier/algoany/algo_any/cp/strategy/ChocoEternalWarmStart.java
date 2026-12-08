package org.nrabier.algoany.algo_any.cp.strategy;

import org.chocosolver.solver.Solver;
import org.chocosolver.solver.search.strategy.strategy.WarmStart;

public class ChocoEternalWarmStart extends WarmStart {
    public ChocoEternalWarmStart(Solver solver) {
        super(solver);
    }

    @Override
    public void onSolution() {
    }
}
