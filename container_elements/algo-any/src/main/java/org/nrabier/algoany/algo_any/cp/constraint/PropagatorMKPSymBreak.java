package org.nrabier.algoany.algo_any.cp.constraint;

import org.nrabier.algoany.algo_any.cp.model.ModelMultiKnapsack1D;
import org.nrabier.algoany.algo_any.utils.Permutation;
import org.nrabier.algoany.algo_any.utils.Utils;

import java.util.stream.IntStream;

/**
 * Implement CDBF strategy. It's also a dynamic constraint that will break some symmetries.
 * @author Nathan RABIER
 *
 */
public class PropagatorMKPSymBreak extends PropagatorCDBFSymBreak<ModelMultiKnapsack1D> {


	public PropagatorMKPSymBreak(ModelMultiKnapsack1D mkpModel) {
        super(mkpModel);
    }
    @Override
    protected int[] getBinsSimilar(int iBin, int iItem) {
        if (iBin == packingModel.getData().getNbBins()) return new int[]{iBin};
        int[] lbUb = Utils.getIndexSameThan(capaBinBefore, permCapaBefore.getSorted(iBin));
        return IntStream.range(lbUb[0], lbUb[1]).map(permCapaBefore::getUnsorted).filter(i -> i != packingModel.getData().getNbBins()).toArray();
    }

    @Override
    protected int[] getItemsSimilar(int iBin, int iItem) {
        Permutation perm = packingModel.getData().getPermTypes();
        int[] typeItemsSorted = perm.getSortedTbl(packingModel.getData().getTypesItems());
        int[] lbUb = Utils.getIndexSameThan(typeItemsSorted, perm.getSorted(iItem));
        return IntStream.range(lbUb[0], lbUb[1]).map(perm::getUnsorted).toArray();
    }
}
