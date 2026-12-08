package org.nrabier.algoany.algo_any.results.result_solution;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.nrabier.algoany.algo_any.algo.RunningAlgoCP;
import org.nrabier.algoany.algo_any.cp.model.IModelMultiKnapsack1D;
import org.nrabier.algoany.algo_any.cp.model.ModelMultiKnapsack1DWithoutItemBin;
import org.nrabier.algoany.algo_any.cp.model.ModelPacking1D;
import org.nrabier.algoany.algo_any.data.DataMultiKnapsack1D;
import org.nrabier.algoany.algo_any.utils.PackingUtils;

import java.util.Arrays;

@JsonIgnoreProperties(ignoreUnknown=true)
public class ResultSolutionPackingCPMKP extends ResultSolutionPacking {

    public ResultSolutionPackingCPMKP() {super();}

    public <M extends ModelPacking1D<DataMultiKnapsack1D>&IModelMultiKnapsack1D> ResultSolutionPackingCPMKP(RunningAlgoCP<DataMultiKnapsack1D, ?, M> runAlgo) {
        super(runAlgo, null);
        this.setItemBin(convertOccToItemBin(runAlgo));
    }

    protected <M extends ModelPacking1D<DataMultiKnapsack1D>&IModelMultiKnapsack1D> int[] convertOccToItemBin(RunningAlgoCP<DataMultiKnapsack1D, ?, M> runAlgo){

        return PackingUtils.itemBinFromOccs(Arrays.stream(runAlgo.getModTest().getNbOcc()).map(a -> Arrays.stream(a).mapToInt(runAlgo.getSolver().defaultSolution()::getIntVal).toArray()).toArray(int[][]::new),
                    runAlgo.getModTest().getItemsByType(),
                    runAlgo.getModTest().getKeysItemsByType());
        /*int[] itemToBin = new int[runAlgo.getModTest().getData().getNbItems()];
        Map<Integer, List<Integer>> itemsByType = runAlgo.getModTest().getItemsByType();
        int[] keysTypes = runAlgo.getModTest().getKeysItemsByType();
        for (int i = 0; i < itemsByType.size(); i++) {
            int iItemList = 0;
            for (int j = 0; j < runAlgo.getModTest().getData().getNbBins() + 1; j++) {
                int nbOcc = runAlgo.getSolver().defaultSolution().getIntVal(runAlgo.getModTest().getNbOcc()[j][i]);
                for  (int k = 0; k < nbOcc; k++) {
                    itemToBin[itemsByType.get(keysTypes[i]).get(iItemList)] = j == runAlgo.getData().getNbBins() ? -1 : j;
                    iItemList++;
                }
            }
        }
        return itemToBin;*/
    }
}
