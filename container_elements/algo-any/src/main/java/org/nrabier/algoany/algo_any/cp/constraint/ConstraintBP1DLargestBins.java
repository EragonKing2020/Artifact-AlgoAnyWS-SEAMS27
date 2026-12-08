package org.nrabier.algoany.algo_any.cp.constraint;

import org.chocosolver.solver.constraints.Constraint;
import org.nrabier.algoany.algo_any.cp.model.ModelBinPacking1D;

public class ConstraintBP1DLargestBins<M extends ModelBinPacking1D> extends ConstraintTest<M> {
	
	public ConstraintBP1DLargestBins() {
		super();
	}
	
	public ConstraintBP1DLargestBins(ConstraintTest<? super M> otherConstraint) {
		super(otherConstraint);
	}
	
	@Override
	protected void setConstraint(ModelBinPacking1D bpModel) {
		(new Constraint("ChooseLargestBins", new PropagatorLargestBins(bpModel))).post();
	}
}
