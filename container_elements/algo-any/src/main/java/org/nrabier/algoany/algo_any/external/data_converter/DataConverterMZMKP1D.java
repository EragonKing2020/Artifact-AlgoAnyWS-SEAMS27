package org.nrabier.algoany.algo_any.external.data_converter;

import com.fasterxml.jackson.databind.JsonNode;
import org.nrabier.algoany.algo_any.algo.RunningAlgoMZ;
import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.data.DataMultiKnapsack1D;
import org.nrabier.algoany.algo_any.data.MKPUB;
import org.nrabier.algoany.algo_any.data.data_source.DataSource;
import org.nrabier.algoany.algo_any.external.parsed_data.ParsedDataMZPacking1D;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgo;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolutionPacking;
import org.nrabier.algoany.algo_any.utils.PackingUtils;
import org.nrabier.algoany.algo_any.utils.Utils;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

public class DataConverterMZMKP1D extends DataConverterMZ<DataMultiKnapsack1D, ParsedDataMZPacking1D, ResultSolutionPacking, DataConverterMZMKP1D> {
    protected Map<Integer, List<Integer>> itemsByType;
    int[] keysItemsByType;


    public DataConverterMZMKP1D() {
        super(new ParsedDataMZPacking1D());
    }

    @Override
    public Path convertData(RunningAlgoMZ<DataMultiKnapsack1D, ResultSolutionPacking, ParsedDataMZPacking1D, DataConverterMZMKP1D> runAlgo) {
        ResultSolutionPacking warmStart = runAlgo.getWarmStart();
        DataMultiKnapsack1D data = runAlgo.getData();
        itemsByType = data.getItemsGroupedByType();
        keysItemsByType = itemsByType.keySet().stream().mapToInt(Integer::intValue).toArray();
        String dataMinizinc = stringDataValue("nbTypesItems", itemsByType.size()) +
                stringDataValue("nbBins", data.getNbBins()) +
                stringDataValue("ubValue", MKPUB.getUBMax(data)) +
                stringDataArray("capacities", Arrays.stream(data.getCapacitiesBins()).boxed().toArray(Integer[]::new)) +
                stringDataArray("weight", Arrays.stream(keysItemsByType).map(i -> data.getSizesItems()[itemsByType.get(i).getFirst()]).boxed().toArray(Integer[]::new)) +
                stringDataArray("value", Arrays.stream(keysItemsByType).map(i -> data.getValuesItems()[itemsByType.get(i).getFirst()]).boxed().toArray(Integer[]::new)) +
                stringDataArray("maxOcc", Arrays.stream(keysItemsByType).map(i -> itemsByType.get(i).size()).boxed().toArray(Integer[]::new)) +
                stringDataMatrix("warmStart", warmStartMatrix(data, warmStart));
        return Utils.createTempFileData("minizinc", ".dzn", dataMinizinc);
    }

    protected String[][] warmStartMatrix(DataMultiKnapsack1D data, ResultSolutionPacking warmStart) {
        int nbTypesItems = keysItemsByType.length;
        int nbBins = data.getNbBins();
        if (warmStart == null) {
            String[] row = IntStream.range(0, nbTypesItems).mapToObj(i -> "<>").toArray(String[]::new);
            return IntStream.range(0, nbBins + 1).mapToObj(i -> row).toArray(String[][]::new);
        }
        return Arrays.stream(PackingUtils.occsFromItemBin(warmStart.getItemBin(), nbBins, true, itemsByType, keysItemsByType)).map(t -> Arrays.stream(t).boxed().map(i -> i < 0 ? "<>" : i.toString()).toArray(String[]::new)).toArray(String[][]::new);
    }

    @Override
    protected void parseSpecificSolution(JsonNode solution, RunningAlgoMZ<DataMultiKnapsack1D, ResultSolutionPacking, ParsedDataMZPacking1D, DataConverterMZMKP1D> runAlgo, ResultInstanceAlgo<DataMultiKnapsack1D, ?, RunningAlgoMZ<DataMultiKnapsack1D, ResultSolutionPacking, ParsedDataMZPacking1D, DataConverterMZMKP1D>> resultInstanceAlgo) {
        JsonNode occTypeItemInBin =  solution.at("/output/json/occTypeItemInBin");
        if (occTypeItemInBin == null || !occTypeItemInBin.isArray()) throw new RuntimeException("occTypeItemInBin is null or not an array : " + occTypeItemInBin);
        int[][] occs = new int[runAlgo.getData().getNbBins() + 1][itemsByType.size()];
        int iBin = 0;
        for (JsonNode bin : occTypeItemInBin) {
            if (bin == null || !bin.isArray()) throw new RuntimeException("bin is null or not an array : " + bin);
            for (int iItem = 0; iItem < bin.size(); iItem++) {
                occs[iBin][iItem] = bin.get(iItem).asInt();
            }
            iBin ++;
        }
        if (runAlgo.getWarmStart() == null)
            parsedData.setItemBin(PackingUtils.itemBinFromOccs(occs, itemsByType, keysItemsByType));
        else
            parsedData.setItemBin(PackingUtils.itemBinFromOccsWithWS(occs, true, itemsByType, keysItemsByType, runAlgo.getWarmStart().getItemBin()));
        JsonNode valTot = solution.at("/output/json/valTot");
        if (valTot == null || !valTot.isInt()) throw new RuntimeException("valTot is null or not an int : " + valTot);
        parsedData.setActualValueFound(valTot.asInt());
    }
}
