package org.nrabier.algoany.algo_any.utils;

import org.nrabier.algoany.algo_any.algo.RunningAlgo;
import org.nrabier.algoany.algo_any.config.Config;
import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.data.DataMultiKnapsack1D;
import org.nrabier.algoany.algo_any.preprocessing.PreprocessorOrderWarmStartPacking1D;
import org.nrabier.algoany.algo_any.results.ResultsReader;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgo;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolutionPacking;
import org.nrabier.algoany.algo_any.results.results.AResults;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public class RepairMKPMZResults {
    public static void main(String[] args) {
        String directory = "MultiKnapsack1D" + File.separator + "results-MKP-MZGUROBI-WSO-FromBFD";
        //String directory = "Tests" + File.separator + "test" + File.separator + "MZWSO";
        try {
            Stream<Path> stream = Files.walk(Paths.get(Config.resultFullPath, directory, "dataBrut"));
            stream.filter(Files::isRegularFile).filter(p -> p.toString().endsWith(".json"))
                    .forEach(path -> {
                        System.out.println(path);
                        Utils.writeObjectToFile(path.toString(), repairResults(path));
                    });
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static AResults<?, ?> repairResults(Path fileResult) {
        try {
            AResults<?, ? extends ResultInstanceAlgo<? extends DataMultiKnapsack1D, ? extends ResultSolutionPacking, ? extends RunningAlgo<? extends DataBinPacking1D, ? extends ResultSolutionPacking, ?, ?>>> res = ResultsReader.readResults(fileResult.toString().replace(Config.resultFullPath + File.separator, ""), AResults.class);
            repairWSSameItems(res);
            repairDummyValue(res);
            return res;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static void repairWSSameItems(AResults<?, ? extends ResultInstanceAlgo<? extends DataMultiKnapsack1D, ? extends ResultSolutionPacking, ? extends RunningAlgo<? extends DataBinPacking1D, ? extends ResultSolutionPacking, ?, ?>>> res) {
        res.getResults().forEach(rIA -> {
            DataMultiKnapsack1D data = rIA.getData();
            Map<Integer, List<Integer>> itemsByType = data.getItemsGroupedByType();
            int[] keysItemsByType = itemsByType.keySet().stream().mapToInt(Integer::intValue).toArray();
            PreprocessorOrderWarmStartPacking1D<DataMultiKnapsack1D, ResultSolutionPacking, ?, ?> preprocessor = new PreprocessorOrderWarmStartPacking1D<>(data, rIA.getWarmStart());
            ResultSolutionPacking warmStart = preprocessor.preprocessWarmStart();

            System.out.println(itemsByType);
            System.out.println(Arrays.toString(keysItemsByType));
            System.out.println(data.getNbBins());
            System.out.println(Arrays.toString(((ResultSolutionPacking)rIA.getWarmStart()).getItemBin()));
            System.out.println(Arrays.toString(preprocessor.getPermWS().getSortedToUnsorted()));
            System.out.println();
            rIA.getResultSolutions()
                    .forEach(rs -> {
                        System.out.println(Arrays.toString(rs.getItemBin()));
                        int[][] occs = PackingUtils.occsFromItemBin(Arrays.stream(rs.getItemBin()).map(i -> i < 0 ? i : preprocessor.getPermWS().getSorted(i)).toArray(), data.getNbBins(), true, itemsByType, keysItemsByType);
                        System.out.println(Arrays.deepToString(occs));
                        rs.setItemBin(Arrays.stream(PackingUtils.itemBinFromOccsWithWS(occs, true, itemsByType, keysItemsByType, warmStart.getItemBin())).map(i -> i < 0 ? i : preprocessor.getPermWS().getUnsorted(i)).toArray());
                        System.out.println(Arrays.toString(rs.getItemBin()));
                        System.out.println();
                    });});
    }

    private static void repairDummyValue(AResults<?, ? extends ResultInstanceAlgo<? extends DataMultiKnapsack1D, ? extends ResultSolutionPacking, ? extends RunningAlgo<? extends DataBinPacking1D, ? extends ResultSolutionPacking, ?, ?>>> res) {
        res.getResults().forEach(rIA -> {
            DataMultiKnapsack1D data = rIA.getData();
            Permutation permWS = (new PreprocessorOrderWarmStartPacking1D<>(data, (ResultSolutionPacking)rIA.getWarmStart())).getPermWS();
            System.out.println(permWS);
            rIA.getResultSolutions()
                    .forEach(rs -> {
                        rs.setItemBin(Arrays.stream(rs.getItemBin()).map(i -> i < 0 ? i : permWS.getSorted(i)).map(i -> i >= data.getNbBins() ? -1 : i).map(i -> i < 0 ? i : permWS.getUnsorted(i)).toArray());});});
    }

}
