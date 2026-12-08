package org.nrabier.algoany.algo_any.cp.constraint;


import org.chocosolver.solver.constraints.Constraint;
import org.nrabier.algoany.algo_any.cp.model.IModelMultiKnapsack1D;
import org.nrabier.algoany.algo_any.cp.model.ModelMultiKnapsack1D;
import org.nrabier.algoany.algo_any.cp.model.ModelPacking1D;
import org.nrabier.algoany.algo_any.data.DataMultiKnapsack1D;

public class ConstraintMKP1DSymBreakOccs<M extends ModelPacking1D<? extends DataMultiKnapsack1D> & IModelMultiKnapsack1D> extends ConstraintTest<M> {

	public ConstraintMKP1DSymBreakOccs() {
		super();
	}

	public ConstraintMKP1DSymBreakOccs(ConstraintTest<? super M> otherConstraint) {
		super(otherConstraint);
	}
	
	@Override
	protected void setConstraint(M bpModel) {
		(new Constraint("SymBreakPackingMKPOccs", new PropagatorMKPSymBreakOccs<M>(bpModel))).post();
	}
}
