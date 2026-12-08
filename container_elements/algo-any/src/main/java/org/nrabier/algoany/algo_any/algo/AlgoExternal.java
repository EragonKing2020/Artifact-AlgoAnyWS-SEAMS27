package org.nrabier.algoany.algo_any.algo;

import org.nrabier.algoany.algo_any.config.ConfigAlgoExternal;
import org.nrabier.algoany.algo_any.data.Data;
import org.nrabier.algoany.algo_any.data.data_source.DataSource;
import org.nrabier.algoany.algo_any.limit_time.LimitTime;
import org.nrabier.algoany.algo_any.external.data_converter.DataConverter;
import org.nrabier.algoany.algo_any.external.data_converter.DataConverterBuilder;
import org.nrabier.algoany.algo_any.external.parsed_data.ParsedData;
import org.nrabier.algoany.algo_any.results.result_instance_algo.IFuncCreateResultInstanceAlgo;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgo;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;
import org.nrabier.algoany.algo_any.utils.ExecCmd;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

public abstract class AlgoExternal<D extends Data, WS extends ResultSolution, P extends ParsedData<? super D>, DC extends DataConverter<D, P, WS, RA, A, DC>, RA extends RunningAlgoExternal<D, WS, P, DC, A, RA>, A extends AlgoExternal<D, WS, P, DC, RA, A>> extends Algo<D, WS, RA, A>{
    protected DC dataConverter;

    public AlgoExternal(DC dataConverter) {
        super(null);
        this.dataConverter = dataConverter;
    }

    public AlgoExternal(ConfigAlgoExternal conf) {
        super(conf);
        this.dataConverter = (DC) DataConverterBuilder.buildResolution(conf.getDataConverterType());
    }

    @Override
    protected  <RI extends ResultInstanceAlgo<D, ? extends ResultSolution, RA>> RI solveSingleData(D data, LimitTime limitTime, WS warmStart, IFuncCreateResultInstanceAlgo<? super RA, RI> createResultInstanceAlgo) {
        RA runAlgo = createRunningAlgo(data, warmStart);
        Path fileDataTemp = null;
        Process cmdProcess = null;
        RI resultInstanceAlgo = (createResultInstanceAlgo == null) ? null : createResultInstanceAlgo.apply(runAlgo, limitTime);
        try {
            fileDataTemp = dataConverter.convertData(runAlgo);
            String cmd = getCmd(fileDataTemp, limitTime, data);
            dataConverter.startParse(runAlgo,  resultInstanceAlgo);
            System.out.println("Exec cmd : " + cmd);
            cmdProcess = ExecCmd.exec(cmd);
            BufferedReader cmdOutput = new BufferedReader(new InputStreamReader(cmdProcess.getInputStream()));
            BufferedReader cmdErr = new BufferedReader(new InputStreamReader(cmdProcess.getErrorStream()));
            cmdOutput.lines().forEachOrdered(line -> dataConverter.parseOutput(line, runAlgo, resultInstanceAlgo));
            cmdErr.lines().forEach(System.err::println);
            cmdProcess.onExit().get(limitTime.getLimitTimeSeconds(data) * 1500L, TimeUnit.MILLISECONDS);
            return resultInstanceAlgo;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        } finally {
            if (cmdProcess != null) cmdProcess.destroy();
            dataConverter.endParse(runAlgo, resultInstanceAlgo);
            if (resultInstanceAlgo != null) resultInstanceAlgo.addFinalsDatas(runAlgo);
        }
    }

    protected abstract RA createRunningAlgo(D data, WS warmStart);

    protected abstract String getCmd(Path fileDataTemp, LimitTime limitTime, D data);
}
