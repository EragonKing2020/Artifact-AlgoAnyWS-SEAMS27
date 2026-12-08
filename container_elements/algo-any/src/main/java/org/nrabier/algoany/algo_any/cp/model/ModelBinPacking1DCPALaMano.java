package org.nrabier.algoany.algo_any.cp.model;

import org.chocosolver.solver.variables.IntVar;
import org.nrabier.algoany.algo_any.data.DataBinPacking1D;

/**
 * BinPackingModel that make the constraint binPacking without using the existing binPacking constraint in Choco.
 * @author Nathan RABIER
 *
 */
public class ModelBinPacking1DCPALaMano extends ModelBinPacking1D {
	
	public <D extends DataBinPacking1D> ModelBinPacking1DCPALaMano(D data) {
		super(data);
	}
	
	@Override
	protected void constraintBinPack() {
		//model.binPacking(Utils.mapToArray(itemBin), dataBin.getSizesItems(), Utils.mapToArray(binLoads), 0).post();
		int[] sizesItems = data.getSizesItems();
		int nbBins = data.getNbBins();
		int nbItems = data.getNbItems();
		IntVar[][] itemLoad = new IntVar[nbBins][nbItems];
		for (int j = 0; j < nbItems; j ++) {
			int[] vals = new int[] {0, sizesItems[j]};
			for (int i = 0; i < nbBins; i ++) 
				itemLoad[i][j] = model.intVar("itemLoad[" + i + "][" + j + "]", vals);
		}
		for (int i = 0; i < nbBins; i ++)
			model.sum(itemLoad[i], "=", getBinLoads()[i]).post();
		
		IntVar[] occs = new IntVar[] {model.intVar(nbBins - 1), model.intVar(1)};
		for (int j = 0; j < nbItems; j ++) {
			IntVar[] vars = new IntVar[nbBins];
			for (int i = 0; i < nbBins; i ++) vars[i] = itemLoad[i][j];
			model.element(model.intVar(sizesItems[j]), vars, getItemBin()[j], 0).post();
			model.globalCardinality(vars, new int[] {0, sizesItems[j]}, occs, true).post();
		}
		int sum = 0;
		for (int size : sizesItems) sum += size;
		model.sum(getBinLoads(), "=", sum).post();
	}
}
