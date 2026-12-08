package org.nrabier.algoany.algo_any.cp.strategy;

import org.chocosolver.solver.Solver;
import org.nrabier.algoany.algo_any.cp.model.ModelPackingItemBin1D;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolutionPacking;

import java.util.Arrays;

public class StrategyWarmStartEternalPacking<M extends ModelPackingItemBin1D<?>, WS extends ResultSolutionPacking> extends StrategyIntermediate<M, WS> {

    public StrategyWarmStartEternalPacking(Strategy<? super M, ? super WS> stratUnder) {
        super(stratUnder);
    }

    @Override
    public void setThisStrategy(M packingModel, WS warmStart) {
        int[] itemBin = Arrays.stream(warmStart.getItemBin()).map(i -> i < 0 || i >= packingModel.getData().getNbBins() ? -1: i).toArray();
        Solver solver = packingModel.getModel().getSolver();
        ChocoEternalWarmStart eternalWarmStart = new ChocoEternalWarmStart(solver);
        for (int i = 0; i < packingModel.getData().getNbItems(); i ++) {
            if (itemBin[i] > -1)
                eternalWarmStart.addHint(packingModel.getItemBin()[i], itemBin[i]);
        }
        eternalWarmStart.setStrategy(solver.getSearch());
        solver.setSearch(eternalWarmStart);
    }
}
