package org.nrabier.algoany.algo_any.cp.constraint;

import org.chocosolver.solver.constraints.Constraint;
import org.chocosolver.solver.variables.IntVar;
import org.chocosolver.util.tools.ArrayUtils;
import org.nrabier.algoany.algo_any.cp.model.ModelMultiKnapsack1D;
import org.nrabier.algoany.algo_any.cp.model.ModelPackingItemBin1D;

public class ConstraintMKP1DOccToOrdered<M extends ModelMultiKnapsack1D> extends ConstraintTest<M> {

	public ConstraintMKP1DOccToOrdered() {
		super();
	}

	public ConstraintMKP1DOccToOrdered(ConstraintTest<? super M> otherConstraint) {
		super(otherConstraint);
	}
	
	@Override
	protected void setConstraint(M mkpModel) {
        for (int i = 0; i < mkpModel.getItemsByType().size(); i++) {
            IntVar[] occI = ArrayUtils.getColumn(mkpModel.getNbOcc(), i);
            IntVar[] itemsToBin = mkpModel.getItemsByType().get(mkpModel.getKeysItemsByType()[i]).stream().map(it -> mkpModel.getItemBin()[it]).toArray(IntVar[]::new);
            for (int k = 0; k < itemsToBin.length - 1; k++)
                mkpModel.getModel().arithm(itemsToBin[k], "<=", itemsToBin[k + 1]).post();
            new Constraint("occsToOrdered", new PropagatorOccsToOrdered(itemsToBin, occI, 0)).post();
        }
    }
}
