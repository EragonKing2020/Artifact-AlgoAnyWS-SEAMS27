package org.nrabier.algoany.algo_any.external.data_converter;

import com.fasterxml.jackson.databind.JsonNode;
import org.nrabier.algoany.algo_any.algo.RunningAlgoMZ;
import org.nrabier.algoany.algo_any.data.BPLB;
import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.data.data_source.DataSource;
import org.nrabier.algoany.algo_any.external.parsed_data.ParsedDataMZPacking1D;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgo;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolutionPacking;
import org.nrabier.algoany.algo_any.utils.PackingUtils;
import org.nrabier.algoany.algo_any.utils.Utils;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.stream.IntStream;

public class DataConverterMZBP1D extends DataConverterMZ<DataBinPacking1D, ParsedDataMZPacking1D, ResultSolutionPacking, DataConverterMZBP1D> {

    public DataConverterMZBP1D() {
        super(new ParsedDataMZPacking1D());
    }

    @Override
    public Path convertData(RunningAlgoMZ<DataBinPacking1D, ResultSolutionPacking, ParsedDataMZPacking1D, DataConverterMZBP1D> runAlgo) {
        ResultSolutionPacking warmStart = runAlgo.getWarmStart();
        DataBinPacking1D data = runAlgo.getData();
        String dataMinizinc = stringDataValue("nbItems", data.getNbItems()) +
                stringDataValue("nbBins", data.getNbBins()) +
                stringDataValue("minUsedBins", BPLB.getLBMax(data)) +
                stringDataArray("capacities", Arrays.stream(data.getCapacitiesBins()).boxed().toArray(Integer[]::new)) +
                stringDataArray("weight", Arrays.stream(data.getSizesItems()).boxed().toArray(Integer[]::new)) +
                stringDataMatrix("warmStart", warmStartMatrix(runAlgo));
        return Utils.createTempFileData("minizinc", ".dzn", dataMinizinc);
    }

    protected String[][] warmStartMatrix(RunningAlgoMZ<DataBinPacking1D, ResultSolutionPacking, ParsedDataMZPacking1D, DataConverterMZBP1D> runAlgo) {
        ResultSolutionPacking warmStart = runAlgo.getWarmStart();
        int nbItems = runAlgo.getData().getNbItems();
        int nbBins = runAlgo.getData().getNbBins();
        if (warmStart == null) {
            String[] row = IntStream.range(0, nbBins).mapToObj(i -> "<>").toArray(String[]::new);
            return IntStream.range(0, nbItems).mapToObj(i -> row).toArray(String[][]::new);
        }
        return Arrays.stream(PackingUtils.occsFromItemBin(warmStart.getItemBin(), runAlgo.getData().getNbBins(), false)).map(t -> Arrays.stream(t).boxed().map(i -> i < 0 ? "<>": i.toString()).toArray(String[]::new)).toArray(String[][]::new);
    }

    @Override
    protected void parseSpecificSolution(JsonNode solution, RunningAlgoMZ<DataBinPacking1D, ResultSolutionPacking, ParsedDataMZPacking1D, DataConverterMZBP1D> runAlgo, ResultInstanceAlgo<DataBinPacking1D, ?, RunningAlgoMZ<DataBinPacking1D, ResultSolutionPacking, ParsedDataMZPacking1D, DataConverterMZBP1D>> resultInstanceAlgo) {
        JsonNode itemInBin =  solution.at("/output/json/itemInBin");
        if (itemInBin == null || !itemInBin.isArray()) throw new RuntimeException("itemInBin is null or not an array : " + itemInBin);
        int[] itemBins = new int[itemInBin.size()];
        int iBin = 0;
        for (JsonNode bin : itemInBin) {
            if (bin == null || !bin.isArray()) throw new RuntimeException("Bin is null or not an array : " + bin);
            for (int iItem = 0; iItem < bin.size(); iItem++) {
                if (bin.get(iItem).asInt() == 1) {
                    itemBins[iItem] = iBin;
                }
            }
            iBin ++;
        }
        parsedData.setItemBin(itemBins);
        JsonNode nbUsedBins = solution.at("/output/json/nbUsedBins");
        if (nbUsedBins == null || !nbUsedBins.isInt()) throw new RuntimeException("nbUsedBins is null or not an int : " + nbUsedBins);
        parsedData.setActualValueFound(nbUsedBins.asInt());
    }
}
