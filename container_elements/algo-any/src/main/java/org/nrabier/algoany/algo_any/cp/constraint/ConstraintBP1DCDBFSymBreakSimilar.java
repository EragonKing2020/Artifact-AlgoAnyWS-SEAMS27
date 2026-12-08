package org.nrabier.algoany.algo_any.cp.constraint;

import org.chocosolver.solver.constraints.Constraint;
import org.nrabier.algoany.algo_any.cp.model.ModelPacking1D;
import org.nrabier.algoany.algo_any.cp.model.ModelPackingItemBin1D;

public class ConstraintBP1DCDBFSymBreakSimilar<M extends ModelPackingItemBin1D<?>> extends ConstraintTest<M> {
	
	public ConstraintBP1DCDBFSymBreakSimilar() {
		super();
	}
	
	public ConstraintBP1DCDBFSymBreakSimilar(ConstraintTest<? super M> otherConstraint) {
		super(otherConstraint);
	}
	
	@Override
	protected void setConstraint(M bpModel) {
		(new Constraint("SymBreakSimilarPacking", new PropagatorCDBFSymBreakSimilar<M>(bpModel))).post();
	}
}
