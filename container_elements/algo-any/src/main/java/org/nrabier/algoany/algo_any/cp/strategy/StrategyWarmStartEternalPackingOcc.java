package org.nrabier.algoany.algo_any.cp.strategy;

import org.chocosolver.solver.Solver;
import org.nrabier.algoany.algo_any.cp.model.IModelMultiKnapsack1D;
import org.nrabier.algoany.algo_any.cp.model.ModelPacking1D;
import org.nrabier.algoany.algo_any.cp.model.ModelPackingItemBin1D;
import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolutionPacking;
import org.nrabier.algoany.algo_any.utils.PackingUtils;

import java.util.Arrays;

public class StrategyWarmStartEternalPackingOcc<M extends ModelPacking1D<? extends DataBinPacking1D> & IModelMultiKnapsack1D, WS extends ResultSolutionPacking> extends StrategyIntermediate<M, WS> {

    public StrategyWarmStartEternalPackingOcc(Strategy<? super M, ? super WS> stratUnder) {
        super(stratUnder);
    }

    @Override
    public void setThisStrategy(M packingModel, WS warmStart) {
        int[] itemBin = Arrays.stream(warmStart.getItemBin()).map(i -> i < 0 || i > packingModel.getData().getNbBins() ? packingModel.getData().getNbBins(): i).toArray();
        int[][] occs = PackingUtils.occsFromItemBin(itemBin, packingModel.getData().getNbBins(), true, packingModel.getItemsByType(), packingModel.getKeysItemsByType());
        Solver solver = packingModel.getModel().getSolver();
        ChocoEternalWarmStart eternalWarmStart = new ChocoEternalWarmStart(solver);
        for (int j = 0; j < packingModel.getData().getNbBins() + (packingModel.isDummyBin() ? 1 : 0); j ++) {
            for (int i = 0; i < packingModel.getNbTypesItems(); i ++)
                eternalWarmStart.addHint(packingModel.getNbOcc()[j][i], occs[j][i]);
        }
        eternalWarmStart.setStrategy(solver.getSearch());
        solver.setSearch(eternalWarmStart);
    }
}
