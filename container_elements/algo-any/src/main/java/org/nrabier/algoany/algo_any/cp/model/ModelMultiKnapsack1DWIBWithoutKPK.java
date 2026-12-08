package org.nrabier.algoany.algo_any.cp.model;

import org.nrabier.algoany.algo_any.data.DataMultiKnapsack1D;
import org.nrabier.algoany.algo_any.data.MKPUB;
import org.nrabier.algoany.algo_any.utils.Permutation;
import org.nrabier.algoany.algo_any.utils.Utils;

public class ModelMultiKnapsack1DWIBWithoutKPK extends ModelMultiKnapsack1DWithoutItemBin {

    public ModelMultiKnapsack1DWIBWithoutKPK(DataMultiKnapsack1D data) {
        super(data);
    }

    @Override
    protected void constraintKnapsackIndividuals(){
        int[] sizeItemsTypes = getSizesItemsOccs();
        int[] valueItemsTypes = getValuesItemsOccs();
        for (int j = 0; j < getData().getNbBins() + 1; j++) {
            model.scalar(nbOcc[j], sizeItemsTypes, "=" , binLoads[j]).post();
            model.scalar(nbOcc[j], valueItemsTypes, "=" , binValues[j]).post();
        }
    }
}
