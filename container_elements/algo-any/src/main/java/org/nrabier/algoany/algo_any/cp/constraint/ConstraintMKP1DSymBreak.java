package org.nrabier.algoany.algo_any.cp.constraint;


import org.chocosolver.solver.constraints.Constraint;
import org.nrabier.algoany.algo_any.cp.model.ModelMultiKnapsack1D;

public class ConstraintMKP1DSymBreak<M extends ModelMultiKnapsack1D> extends ConstraintTest<M> {

	public ConstraintMKP1DSymBreak() {
		super();
	}

	public ConstraintMKP1DSymBreak(ConstraintTest<? super M> otherConstraint) {
		super(otherConstraint);
	}
	
	@Override
	protected void setConstraint(M bpModel) {
		(new Constraint("SymBreakPackingMKP", new PropagatorMKPSymBreak(bpModel))).post();
	}
}
