package org.nrabier.algoany.algo_any.cp.constraint;

import org.nrabier.algoany.algo_any.cp.model.ModelMultiKnapsack1D;
import org.nrabier.algoany.algo_any.cp.model.ModelPackingItemBin1D;

public class ConstraintMKP1DBPValue<M extends ModelMultiKnapsack1D> extends ConstraintTest<M> {

	public ConstraintMKP1DBPValue() {
		super();
	}

	public ConstraintMKP1DBPValue(ConstraintTest<? super M> otherConstraint) {
		super(otherConstraint);
	}
	
	@Override
	protected void setConstraint(M mkpModel) {
        mkpModel.getModel().binPacking(mkpModel.getItemBin(), mkpModel.getData().getValuesItems(), mkpModel.getBinValues(), 0).post();
	}
}
