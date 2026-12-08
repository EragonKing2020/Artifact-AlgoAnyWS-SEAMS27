package org.nrabier.algoany.algo_any.cp.model;

import org.nrabier.algoany.algo_any.data.DataBinPacking1D;

/**
 * Basic BinPackingModel1D modelTest. Use the constraint binPacking in Choco.
 * @author Nathan RABIER
 *
 */
public class ModelBinPacking1DCP extends ModelBinPacking1D {

	public <D extends DataBinPacking1D> ModelBinPacking1DCP(D data) {
		super(data);
	}

	@Override
	protected void constraintBinPack() {
		model.binPacking(itemBin, data.getSizesItems(), binLoads, 0).post();
	}
}
