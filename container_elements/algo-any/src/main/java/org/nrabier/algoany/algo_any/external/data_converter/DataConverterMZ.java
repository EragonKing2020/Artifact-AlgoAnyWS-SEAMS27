package org.nrabier.algoany.algo_any.external.data_converter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import org.nrabier.algoany.algo_any.algo.AlgoMZ;
import org.nrabier.algoany.algo_any.algo.RunningAlgoMZ;
import org.nrabier.algoany.algo_any.data.Data;
import org.nrabier.algoany.algo_any.external.parsed_data.ParsedDataMZ;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgo;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;
import org.nrabier.algoany.algo_any.utils.Utils;

public abstract class DataConverterMZ<D extends Data, P extends ParsedDataMZ<? super D>, WS extends ResultSolution, DC extends DataConverterMZ<D, P, WS, DC>> extends DataConverter<D, P, WS, RunningAlgoMZ<D, WS, P, DC>, AlgoMZ<D, WS, P, DC>, DC> {

    public DataConverterMZ(P parsedData) {
        super(parsedData);
    }

    protected static <T> String stringDataValue(String nameValue, T value) {
        return nameValue + " = " + value.toString() + ";\n";
    }

    @SafeVarargs
    protected static <T> String stringDataArray(String nameArray, T... array) {
        StringBuilder arrayString = new StringBuilder();
        for (int i = 0; i < array.length; i++) {
            arrayString.append(" ").append(array[i].toString());
            if (i < array.length - 1) arrayString.append(",");
        }
        return nameArray + " = [" + arrayString + " ];\n";
    }

    protected static <T> String stringDataMatrix(String nameMatrix, T[][] matrix) {
        StringBuilder matrixString = new StringBuilder();
        for (int i = 0; i < matrix.length; i++) {
            matrixString.append("|");
            for (int j = 0; j < matrix[i].length; j++) {
                matrixString.append(" ").append(matrix[i][j].toString());
                if (j < matrix[i].length - 1 || i < matrix.length - 1) matrixString.append(",");
            }
        }
        return nameMatrix + " = [" + matrixString + " |];\n";
    }

    @Override
    public void parseOutput(String lineOutput, RunningAlgoMZ<D, WS, P, DC> runAlgo, ResultInstanceAlgo<D, ?, RunningAlgoMZ<D, WS, P, DC>> resultInstanceAlgo){
        //System.out.println(lineOutput);
        try {
            JsonNode lineJson = Utils.readJsonNodeFromString(lineOutput);
            JsonNode typeJson = lineJson.get("type");
            if (typeJson != null)
                switch (typeJson.asText()) {
                    case "statistics": parseStatistics(lineJson, runAlgo, resultInstanceAlgo); break;
                    case "solution": parseSolution(lineJson, runAlgo, resultInstanceAlgo); break;
                    case "status": parseStatus(lineJson, runAlgo); break;
                    case "error": throw new RuntimeException(lineOutput);
                    default: break;
                }

        } catch (JsonProcessingException e) {
            System.out.println("not Json : " + lineOutput);
            return;
        }
    };

    protected void parseSolution(JsonNode solution, RunningAlgoMZ<D, WS, P, DC> runAlgo, ResultInstanceAlgo<D, ?, RunningAlgoMZ<D, WS, P, DC>> resultInstanceAlgo){
        //System.out.println("solution");
        parsedData.setTimeResolBestSolutionFound(parsedData.getActualTimeResol());
        parsedData.setSolutionFound(true);

        parseSpecificSolution(solution, runAlgo, resultInstanceAlgo);

        if (resultInstanceAlgo != null) resultInstanceAlgo.addResultSolution(runAlgo);
    }

    protected abstract void parseSpecificSolution(JsonNode solution, RunningAlgoMZ<D, WS, P, DC> runAlgo, ResultInstanceAlgo<D, ?, RunningAlgoMZ<D, WS, P, DC>> resultInstanceAlgo);

    protected void parseStatistics(JsonNode statistics, RunningAlgoMZ<D, WS, P, DC> runAlgo, ResultInstanceAlgo<D, ?, RunningAlgoMZ<D, WS, P, DC>> resultInstanceAlgo) {
        JsonNode statisticsJson = statistics.get("statistics");
        JsonNode flatTime = statisticsJson.get("flatTime");
        //System.out.println("Statistics");
        //System.out.println(statistics);
        if (flatTime != null && flatTime.isFloatingPointNumber()) {
            System.out.println("flatTime: " + flatTime.asDouble());
            parsedData.setFlatzincTime((float)flatTime.asDouble());
            runAlgo.setInitTime((float)flatTime.asDouble());
        }
        JsonNode objective = statisticsJson.get("objective");
        if  (objective != null && objective.isInt()) {
            parsedData.setSolutionFound(true);
            parsedData.setActualValueFound(objective.intValue());
        }
        JsonNode objectiveBound = statisticsJson.get("objectiveBound");
        if (objectiveBound != null && objectiveBound.isInt() && objective != null && objective.isInt() && objective.asInt() == objectiveBound.asInt()) {
            parsedData.setOptimalityProven(true);
        }
        JsonNode solveTime = statisticsJson.get("solveTime");
        if (solveTime != null && solveTime.isFloatingPointNumber()) {
            parsedData.setActualTimeResol((float)solveTime.asDouble() - parsedData.getFlatzincTime());
        }
    }

    protected void parseStatus(JsonNode status, RunningAlgoMZ<D, WS, P, DC> runAlgo) {
        //System.out.println("Status");
        JsonNode statusValue = status.get("status");
        if (statusValue != null && statusValue.isTextual()) parsedData.setStatus(statusValue.asText());
    }
}
