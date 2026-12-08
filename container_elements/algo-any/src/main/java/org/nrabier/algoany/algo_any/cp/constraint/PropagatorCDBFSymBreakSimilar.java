package org.nrabier.algoany.algo_any.cp.constraint;

import org.chocosolver.solver.exception.ContradictionException;
import org.nrabier.algoany.algo_any.cp.model.ModelPacking1D;
import org.nrabier.algoany.algo_any.cp.model.ModelPackingItemBin1D;
import org.nrabier.algoany.algo_any.utils.Permutation;
import org.nrabier.algoany.algo_any.utils.Utils;

import java.util.stream.IntStream;

/**
 * Implement CDBF strategy. It's also a dynamic constraint that will break some symmetries.
 * @author Nathan RABIER
 *
 */
public class PropagatorCDBFSymBreakSimilar<M extends ModelPackingItemBin1D<?>> extends PropagatorCDBFSymBreak<M> {

	public PropagatorCDBFSymBreakSimilar(M packingModel) {
        super(packingModel);
    }

    protected int getDeltaSizePossible(int iBin, int iItem) {
        int deltaCapaMax = capaBinBefore[permCapaBefore.getSorted(iBin)] - packingModel.getData().getSizesItems()[iItem];
        int minSize = packingModel.getData().getItemSizeMin();
        return (deltaCapaMax < minSize) ? minSize - deltaCapaMax - 1: 0;
    }

    @Override
    protected int[] getBinsSimilar(int iBin, int iItem) {
        int[] lbUb = Utils.getIndexAlmostSameThan(capaBinBefore, permCapaBefore.getSorted(iBin), 0, getDeltaSizePossible(iBin, iItem));
        return IntStream.range(lbUb[0], lbUb[1]).map(permCapaBefore::getUnsorted).toArray();
    }

    @Override
    protected int[] getItemsSimilar(int iBin, int iItem) {
        Permutation perm = packingModel.getData().getPermSizes();
        int[] sizeItemSorted = perm.getSortedTbl(packingModel.getData().getSizesItems());
        int[] lbUb = Utils.getIndexAlmostSameThan(sizeItemSorted, perm.getSorted(iItem), getDeltaSizePossible(iBin, iItem), 0);
        return IntStream.range(lbUb[0], lbUb[1]).map(perm::getUnsorted).toArray();
    }

    @Override
    protected void actionOnSimilarBinItem(int iBin, int iItem, int iLastBin, int iLastItem) throws ContradictionException {
        int[] sizeItems = packingModel.getData().getSizesItems();
        if (capaBinBefore[permCapaBefore.getSorted(iBin)] < packingModel.getData().getItemSizeMin() + sizeItems[iItem] || sizeItems[iItem] == sizeItems[iLastItem])
            vars[iItem].removeValue(iBin, this);
    }
}
