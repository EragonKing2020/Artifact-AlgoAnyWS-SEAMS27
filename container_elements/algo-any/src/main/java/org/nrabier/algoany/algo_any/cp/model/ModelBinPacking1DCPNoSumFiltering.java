package org.nrabier.algoany.algo_any.cp.model;

import org.chocosolver.solver.Model;
import org.chocosolver.solver.constraints.Constraint;
import org.chocosolver.solver.constraints.Propagator;
import org.chocosolver.solver.constraints.nary.binPacking.PropBinPacking;
import org.chocosolver.solver.exception.SolverException;
import org.chocosolver.solver.variables.IntVar;
import org.nrabier.algoany.algo_any.data.DataBinPacking1D;

import java.util.ArrayList;
import java.util.List;

/**
 * Basic BinPackingModel1D modelTest. Use the constraint binPacking in Choco.
 * @author Nathan RABIER
 *
 */
public class ModelBinPacking1DCPNoSumFiltering extends ModelBinPacking1D {

	public <D extends DataBinPacking1D> ModelBinPacking1DCPNoSumFiltering(D data) {
		super(data);
	}

	@Override
	protected void constraintBinPack() {
		//model.binPacking(itemBin, , binLoads, 0).post();
		int[] itemSize = data.getSizesItems();
		if (itemBin.length != itemSize.length) {
			throw new SolverException("itemBin and itemSize arrays should have same size");
		} else {
			Model model = itemBin[0].getModel();
			int sum = 0;

            for (int k : itemSize) {
                sum += k;
            }

			int maxCapa = binLoads[0].getUB();

			for(int j = 1; j < binLoads.length; ++j) {
				maxCapa = Math.max(maxCapa, binLoads[j].getUB());
			}

			int thresholdCapa = (int)Math.ceil((double)maxCapa / (double)2.0F);
			List<IntVar> list = new ArrayList<IntVar>(itemBin.length);

			for(int i = 0; i < itemBin.length; ++i) {
				if (itemSize[i] > thresholdCapa) {
					list.add(itemBin[i]);
				}
			}

			Constraint.merge("BINPACKING", new Constraint[]{new Constraint("BINPACKING", new Propagator[]{new PropBinPacking(itemBin, itemSize, binLoads, 0,false)}), model.sum(binLoads, "=", sum), !list.isEmpty() ? model.allDifferent((IntVar[])list.toArray(new IntVar[0])) : null}).post();
		}
	}
}
