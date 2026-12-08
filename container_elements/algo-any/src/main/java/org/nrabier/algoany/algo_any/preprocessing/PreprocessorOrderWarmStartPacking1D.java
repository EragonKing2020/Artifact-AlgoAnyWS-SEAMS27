package org.nrabier.algoany.algo_any.preprocessing;

import org.nrabier.algoany.algo_any.data.DataMultiKnapsack1D;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolutionPacking;
import org.nrabier.algoany.algo_any.utils.PackingUtils;
import org.nrabier.algoany.algo_any.utils.Permutation;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class PreprocessorOrderWarmStartPacking1D<D extends DataMultiKnapsack1D, WS extends ResultSolutionPacking, S extends ResultSolutionPacking, P extends Preprocessor<?, D, ?, WS, S, ?, ?>> extends Preprocessor<D, D, WS, ResultSolutionPacking, S, S, P> {
    private Permutation permWS;

    public PreprocessorOrderWarmStartPacking1D(D data, WS warmStart) {
        super(data, warmStart);
    }

    public PreprocessorOrderWarmStartPacking1D(P preprocessorBefore) {
        super(preprocessorBefore);
    }

    @Override
    protected D preprocessThisData(D data) {
        //System.out.println("Preprocess Data !");
        // TODO Consider heterogenous case for servers (not same capacity for each server)
        //data.applyPermOnBins(getPermWS());
        return data;
    }


    @Override
    protected ResultSolutionPacking preprocessThisWarmStart(WS warmStart) {
        //System.out.println("Preprocess Warm Start !");
        if (getPermWS() == null) return null;
        return new ResultSolutionPacking(warmStart.getValSol(), warmStart.getTimeResol(), Arrays.stream(warmStart.getItemBin()).map(getPermWS()::getSorted).toArray());
    }

    @Override
    protected S postprocessThisResultSolution(S resultSolution) {
        //System.out.println("PostProcess ResultSolution !");
        if (getWarmStartBefore() == null) return resultSolution;
        resultSolution.setItemBin(Arrays.stream(resultSolution.getItemBin()).map(i -> i < 0 ? i : permWS.getUnsorted(i)).toArray());
        return resultSolution;
    }

    private Permutation calculatePerm() {
        WS warmStartBefore = getWarmStartBefore();
        if (warmStartBefore == null) return null;
        Map<Integer, List<Integer>> itemsByBins = PackingUtils.regroupByBins(warmStartBefore.getItemBin());
        int[] perm = itemsByBins.keySet().stream().sorted(Comparator.comparing(j -> -itemsByBins.get(j).stream().mapToInt(i -> getDataBefore().getValuesItems()[i]).sum() * getDataBefore().getCapacityMax() - itemsByBins.get(j).stream().mapToInt(i -> getDataBefore().getSizesItems()[i]).max().getAsInt())).mapToInt(k -> k).toArray();
        permWS = new Permutation(perm);
        return permWS;
    }

    public Permutation getPermWS() {
        return permWS == null ? calculatePerm() : permWS;
    }
}