package org.nrabier.algoany.algo_any.cp.constraint;

import org.nrabier.algoany.algo_any.cp.model.ModelMultiKnapsack1D;
import org.nrabier.algoany.algo_any.cp.model.ModelPackingItemBin1D;

public class ConstraintMKP1DBPSize<M extends ModelPackingItemBin1D<?>> extends ConstraintTest<M> {

	public ConstraintMKP1DBPSize() {
		super();
	}

	public ConstraintMKP1DBPSize(ConstraintTest<? super M> otherConstraint) {
		super(otherConstraint);
	}
	
	@Override
	protected void setConstraint(M mkpModel) {
        mkpModel.getModel().binPacking(mkpModel.getItemBin(), mkpModel.getData().getSizesItems(), mkpModel.getBinLoads(), 0).post();
	}
}
