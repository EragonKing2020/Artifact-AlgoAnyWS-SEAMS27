package org.nrabier.algoany.algo_any.cp.constraint;

import org.nrabier.algoany.algo_any.cp.model.ModelTest;

public abstract class ConstraintTest<M extends ModelTest<?>> {
	protected ConstraintTest<? super M> otherConstraint;
	
	public ConstraintTest() {
	}
	
	public ConstraintTest(ConstraintTest<? super M> otherConstraint) {
		this.otherConstraint = otherConstraint;
	}
	
	public void setConstraints(M modelTest) {
		if (otherConstraint != null) otherConstraint.setConstraints(modelTest);
		this.setConstraint(modelTest);
	}
	
	protected abstract void setConstraint(M modelTest);
	
	public String getName() {
		return this.getClass().getSimpleName() + ((otherConstraint == null) ? "" : "+" + otherConstraint.getName().replaceFirst("Constraint", ""));
	}
}
