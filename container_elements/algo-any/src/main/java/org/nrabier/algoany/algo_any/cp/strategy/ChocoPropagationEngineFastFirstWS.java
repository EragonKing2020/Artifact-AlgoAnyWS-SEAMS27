package org.nrabier.algoany.algo_any.cp.strategy;

import org.chocosolver.solver.Model;
import org.chocosolver.solver.exception.ContradictionException;
import org.chocosolver.solver.propagation.PropagationEngine;
import org.chocosolver.solver.search.strategy.decision.RootDecision;
import org.chocosolver.solver.variables.Variable;

import java.util.Arrays;

public class ChocoPropagationEngineFastFirstWS extends PropagationEngine {

    protected Model model;
    /**
     * A seven-queue propagation engine.
     * Each of the seven queues deals with on priority.
     * When a propagator needs to be executed, it is scheduled in the queue corresponding to its priority.
     * The lowest priority queue is emptied before one element of the second lowest queue is popped, etc.
     *
     * @param model the declaring model
     */
    public ChocoPropagationEngineFastFirstWS(Model model) {
        super(model);
        this.model = model;
    }

    @Override
    public void propagate() throws ContradictionException {
        System.out.println(model.getSolver().getSolutionCount());
        System.out.println(model.getSolver().getSearch().getDecision());
        if (model.getSolver().getDecisionPath().getLastDecision() == RootDecision.ROOT || model.getSolver().getSolutionCount() > 0 || model.getSolver().getSearch().getDecision() == null) {
            super.propagate();
            System.out.println("Propagate");
        }
    }
}
