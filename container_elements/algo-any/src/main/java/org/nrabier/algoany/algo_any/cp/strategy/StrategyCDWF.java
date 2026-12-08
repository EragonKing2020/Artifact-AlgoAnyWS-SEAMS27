package org.nrabier.algoany.algo_any.cp.strategy;

import org.chocosolver.solver.Solver;
import org.nrabier.algoany.algo_any.cp.model.ModelBinPacking1D;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;

public class StrategyCDWF implements Strategy<ModelBinPacking1D, ResultSolution> {

    public StrategyCDWF() {
    }

    @Override
    public void setStrategy(ModelBinPacking1D bpMod, ResultSolution warmStart) {
        Solver solver = bpMod.getModel().getSolver();
        solver.setSearch(new ChocoStratCDWF(bpMod));
    }
}
