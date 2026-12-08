package org.nrabier.algoany.algo_any.cp.strategy;

import org.chocosolver.memory.IStateInt;
import org.chocosolver.solver.Solver;
import org.chocosolver.solver.search.strategy.assignments.DecisionOperatorFactory;
import org.chocosolver.solver.search.strategy.decision.Decision;
import org.chocosolver.solver.search.strategy.decision.IntDecision;
import org.chocosolver.solver.search.strategy.strategy.WarmStart;
import org.chocosolver.solver.variables.IntVar;
import org.chocosolver.solver.variables.Variable;
import org.chocosolver.util.PoolManager;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class ChocoPrioritaryEternalWarmStart extends ChocoPrioritaryWarmStart {

    public ChocoPrioritaryEternalWarmStart(Solver solver) {
        super(solver);
    }

    @Override
    public void onSolution() {}
}
