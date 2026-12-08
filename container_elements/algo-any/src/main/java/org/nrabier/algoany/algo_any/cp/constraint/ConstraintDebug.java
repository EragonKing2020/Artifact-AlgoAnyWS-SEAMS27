package org.nrabier.algoany.algo_any.cp.constraint;

import org.chocosolver.solver.Solver;
import org.chocosolver.solver.constraints.Constraint;
import org.nrabier.algoany.algo_any.cp.model.ModelTest;

public class ConstraintDebug <M extends ModelTest<?>> extends ConstraintTest<M> {

    public ConstraintDebug() {}

    public ConstraintDebug(ConstraintTest<? super M> otherConstraint) {super(otherConstraint);}

    @Override
    protected void setConstraint(M modelTest) {
        (new Constraint("Debug", new PropagatorDebug(modelTest.getModel().getVars()))).post();
        Solver solver = modelTest.getModel().getSolver();
        solver.showShortStatistics();
        solver.showDecisions();
    }

}
