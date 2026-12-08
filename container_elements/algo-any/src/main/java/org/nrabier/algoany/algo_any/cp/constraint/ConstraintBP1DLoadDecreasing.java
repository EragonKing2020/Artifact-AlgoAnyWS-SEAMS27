package org.nrabier.algoany.algo_any.cp.constraint;

import org.chocosolver.solver.Model;
import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.cp.model.ModelBinPacking1D;
import org.nrabier.algoany.algo_any.utils.Permutation;

public class ConstraintBP1DLoadDecreasing<M extends ModelBinPacking1D> extends ConstraintTest<M> {
	
	public ConstraintBP1DLoadDecreasing() {
		super();
	}
	
	public ConstraintBP1DLoadDecreasing(ConstraintTest<? super M> otherConstraint) {
		super(otherConstraint);
	}
	
	@Override
	protected void setConstraint(ModelBinPacking1D bpModel) {
		DataBinPacking1D data = bpModel.getData();
		Model model = bpModel.getModel();
		Permutation permBinLoad = data.getPermCapas();
		for (int i = 0; i < data.getNbBins() - 1; i ++) model.arithm(bpModel.getBinLoads()[permBinLoad.getUnsorted(i)], ">=", bpModel.getBinLoads()[permBinLoad.getUnsorted(i + 1)]).post();
	}
}
