package org.nrabier.algoany.algo_any.results.result_solution;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.nrabier.algoany.algo_any.algo.RunningAlgoMZ;
import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.external.parsed_data.ParsedDataMZPacking1D;

import java.util.Arrays;

@JsonIgnoreProperties(ignoreUnknown=true)
public class ResultSolutionPackingMZ extends ResultSolutionPacking {

    public ResultSolutionPackingMZ(){super();}

    public ResultSolutionPackingMZ(RunningAlgoMZ<DataBinPacking1D, ?, ParsedDataMZPacking1D, ?> runAlgoMinizinc){
        super(runAlgoMinizinc, Arrays.stream(runAlgoMinizinc.getParsedData().getItemBin()).map(i -> i >= runAlgoMinizinc.getData().getNbBins() ? -1 : i).toArray());
    }
}
