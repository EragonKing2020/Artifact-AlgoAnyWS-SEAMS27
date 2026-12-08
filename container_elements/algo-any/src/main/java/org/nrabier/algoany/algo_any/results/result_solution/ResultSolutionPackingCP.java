package org.nrabier.algoany.algo_any.results.result_solution;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.nrabier.algoany.algo_any.algo.RunningAlgoCP;
import org.nrabier.algoany.algo_any.cp.model.ModelBinPacking1D;
import org.nrabier.algoany.algo_any.cp.model.ModelPackingItemBin1D;
import org.nrabier.algoany.algo_any.data.DataBinPacking1D;

import java.util.Arrays;

@JsonIgnoreProperties(ignoreUnknown=true)
public class ResultSolutionPackingCP extends ResultSolutionPacking {

    public ResultSolutionPackingCP() {super();}

    public <D extends DataBinPacking1D, M extends ModelPackingItemBin1D<D>> ResultSolutionPackingCP(RunningAlgoCP<D, ?, M> runAlgo) {
        super(runAlgo, Arrays.stream(runAlgo.getModTest().getItemBin()).mapToInt(runAlgo.getSolver().defaultSolution()::getIntVal).map(i -> runAlgo.getData().getNbBins() <= i ? -1 : i).toArray());
    }
}
