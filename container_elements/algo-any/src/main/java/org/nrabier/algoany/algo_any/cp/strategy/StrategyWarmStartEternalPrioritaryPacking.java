package org.nrabier.algoany.algo_any.cp.strategy;

import org.chocosolver.solver.Solver;
import org.nrabier.algoany.algo_any.cp.model.ModelPackingItemBin1D;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolutionPacking;
import org.nrabier.algoany.algo_any.utils.Permutation;

import java.util.Arrays;

public class StrategyWarmStartEternalPrioritaryPacking<M extends ModelPackingItemBin1D<?>, WS extends ResultSolutionPacking> extends StrategyIntermediate<M, WS> {
    public StrategyWarmStartEternalPrioritaryPacking(Strategy<? super M, ? super WS> stratUnder) {
        super(stratUnder);
    }

    @Override
    public void setThisStrategy(M packingModel, WS warmStart) {
        int[] itemBin = Arrays.stream(warmStart.getItemBin()).map(i -> i < 0 || i >= packingModel.getData().getNbBins() ? -1: i).toArray();
        Solver solver = packingModel.getModel().getSolver();
        ChocoPrioritaryEternalWarmStart warmStartStrat = new ChocoPrioritaryEternalWarmStart(solver);
        Permutation permSize = packingModel.getData().getPermSizes();
        for (int i = 0; i < packingModel.getData().getNbItems(); i ++) {
            int iItem = permSize.getUnsorted(i);
            if (itemBin[iItem] > -1)
                warmStartStrat.addHint(packingModel.getItemBin()[iItem], itemBin[iItem]);
        }
        warmStartStrat.setStrategy(solver.getSearch());
        solver.setSearch(warmStartStrat);
    }
}
