package org.nrabier.algoany.algo_any.cp.constraint;

import org.chocosolver.solver.Model;
import org.chocosolver.solver.variables.IntVar;
import org.nrabier.algoany.algo_any.cp.model.IModelMultiKnapsack1D;
import org.nrabier.algoany.algo_any.cp.model.ModelPacking1D;
import org.nrabier.algoany.algo_any.cp.model.ModelPackingItemBin1D;
import org.nrabier.algoany.algo_any.data.DataMultiKnapsack1D;

import java.util.Map;
import java.util.List;

public class ConstraintMKP1DDominance<M extends ModelPacking1D<? extends DataMultiKnapsack1D> & IModelMultiKnapsack1D> extends ConstraintTest<M> {

	public ConstraintMKP1DDominance() {
		super();
	}

	public ConstraintMKP1DDominance(ConstraintTest<? super M> otherConstraint) {
		super(otherConstraint);
	}
	
	@Override
	protected void setConstraint(M mkpModel) {
        Map<Integer, List<Integer>> typesDominatedByType = mkpModel.getTypesDominatedByType();
        Model model = mkpModel.getModel();
        IntVar[][] occs = mkpModel.getNbOcc();
        typesDominatedByType.forEach((t1, t2s) -> t2s.forEach(t2 -> model.ifThen(model.arithm(occs[occs.length - 1][t1], ">", 0), model.arithm(occs[occs.length - 1][t2], "=", mkpModel.getItemsByType().get(mkpModel.getKeysItemsByType()[t2]).size()))));
	}
}
