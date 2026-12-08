package org.nrabier.algoany.algo_any.config;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.nrabier.algoany.algo_any.algo.AlgoVPSolver;

import java.nio.file.Path;
import java.nio.file.Paths;

@ConfigForAlgo(AlgoVPSolver.class)
public class ConfigAlgoVPSolver extends ConfigAlgoExternal {
    private static final String dataConverterTypeString = "DataConverterVPSolver";
    String pathVPSolverString;

    public ConfigAlgoVPSolver(){
        super(ConfigAlgoVPSolver.dataConverterTypeString);
    }

    public ConfigAlgoVPSolver(String pathVPSolverString) {
        super(ConfigAlgoVPSolver.dataConverterTypeString);
        this.pathVPSolverString = pathVPSolverString;
    }

    public String getPathVPSolverString() {return pathVPSolverString;}

    public void setPathVPSolverString(String pathVPSolverString) {this.pathVPSolverString = pathVPSolverString;}

    @JsonIgnore
    public Path getPathVPSolver() {return Paths.get(pathVPSolverString);}

    public void setPathVPSolver(Path pathVPSolver) {this.pathVPSolverString = pathVPSolver.toString();}

    @Override
    @JsonIgnore
    public String getDataConverterTypeString(){
        return super.getDataConverterTypeString();
    }
}
