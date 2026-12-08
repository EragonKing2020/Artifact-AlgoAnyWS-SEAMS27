package org.nrabier.algoany.algo_any.algo;

import org.nrabier.algoany.algo_any.config.ConfigAlgoMZ;
import org.nrabier.algoany.algo_any.data.Data;
import org.nrabier.algoany.algo_any.limit_time.LimitTime;
import org.nrabier.algoany.algo_any.external.data_converter.DataConverterMZ;
import org.nrabier.algoany.algo_any.external.parsed_data.ParsedDataMZ;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;

import java.nio.file.Path;

public class AlgoMZ<D extends Data, WS extends ResultSolution, P extends ParsedDataMZ<? super D>, DC extends DataConverterMZ<D, P, WS, DC>> extends AlgoExternal<D, WS, P, DC, RunningAlgoMZ<D, WS, P, DC>, AlgoMZ<D, WS, P, DC>>{
    protected Path minizincModel;
    protected String minizincSolver;
    protected String additionalParams;

    public AlgoMZ(Path minizincModel, String minizincSolver, String additionalParams, DC dataConverter) {
        super(dataConverter);
        this.minizincModel = minizincModel;
        this.minizincSolver = minizincSolver;
        this.additionalParams = additionalParams;
    }

    public AlgoMZ(ConfigAlgoMZ conf) {
        super(conf);
        this.minizincModel = conf.getMinizincModelPath();
        this.minizincSolver = conf.getMinizincSolver();
        this.additionalParams = conf.getAdditionalParams();
    }

    @Override
    protected RunningAlgoMZ<D, WS, P, DC> createRunningAlgo(D data, WS warmStart) {
        return new RunningAlgoMZ<D, WS, P, DC>(data, this, warmStart, dataConverter.getParsedData());
    }

    @Override
    protected String getCmd(Path fileDataTemp, LimitTime limitTime, D data){
        return "minizinc" +
                " -p 1" +
                " --solver " + minizincSolver + (additionalParams == null ? "" : " " + additionalParams) +
                " --time-limit " + limitTime.getLimitTimeSeconds(data) * 1000 +
                " --output-time -s -i --output-mode json --json-stream" +
                " " + minizincModel +
                " " + fileDataTemp;
    }

    @Override
    public String getName() {
        return minizincModel.getFileName().toString() + "-" + minizincSolver + (additionalParams == null ? "" : "_" + additionalParams);
    }

    public Path getMinizincModel() {
        return minizincModel;
    }

    public String getMinizincSolver() {
        return minizincSolver;
    }
}
