package org.nrabier.algoany.algo_any.config;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.nrabier.algoany.algo_any.algo.AlgoMZ;

import java.nio.file.Path;
import java.nio.file.Paths;

@ConfigForAlgo(AlgoMZ.class)
public class ConfigAlgoMZ extends ConfigAlgoExternal {
    private String minizincSolver;
    private String additionalParams;
    private String minizincModelPathString;

    public ConfigAlgoMZ() {super();}

    public ConfigAlgoMZ(String minizincSolver, String additionalParams, String minizincModelPathString, String dataConverterTypeString) {
        super(dataConverterTypeString);
        this.minizincSolver = minizincSolver;
        this.additionalParams = additionalParams;
        this.minizincModelPathString = minizincModelPathString;
    }

    public String getMinizincSolver() {
        return minizincSolver;
    }

    public void setMinizincSolver(String minizincSolver) {
        this.minizincSolver = minizincSolver;
    }

    public String getAdditionalParams() {
        return additionalParams;
    }

    public void setAdditionalParams(String additionalParams) {
        this.additionalParams = additionalParams;
    }

    @JsonIgnore
    public Path getMinizincModelPath() {
        return Paths.get(minizincModelPathString);
    }

    public void setMinizincModelPath(Path minizincModelPath) {
        this.minizincModelPathString = minizincModelPath.toString();
    }

    public String getMinizincModelPathString() {
        return minizincModelPathString;
    }

    public void setMinizincModelPathString(String minizincModelPathString) {
        this.minizincModelPathString = minizincModelPathString;
    }
}
