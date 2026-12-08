package org.nrabier.algoany.algo_any.algo;

import org.nrabier.algoany.algo_any.config.ConfigAlgo;
import org.nrabier.algoany.algo_any.data.Data;
import org.nrabier.algoany.algo_any.limit_time.LimitTime;
import org.nrabier.algoany.algo_any.preprocessing.Preprocessor;
import org.nrabier.algoany.algo_any.preprocessing.PreprocessorBuilder;
import org.nrabier.algoany.algo_any.results.result_instance_algo.IFuncCreateResultInstanceAlgo;
import org.nrabier.algoany.algo_any.results.result_instance_algo.IFuncCreateResultInstanceAlgoWithPreprocessor;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgo;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;
import org.nrabier.algoany.algo_any.results.results.AResults;

import java.util.List;

public abstract class Algo<D extends Data, WS extends ResultSolution, RA extends RunningAlgo<D, WS, A, RA>, A extends Algo<D, WS, RA, A>> {
    protected ConfigAlgo configAlgo;

    protected Algo(ConfigAlgo configAlgo) {
        this.configAlgo = configAlgo;
    }

    protected abstract <RI extends ResultInstanceAlgo<D, ? extends ResultSolution, RA>> RI solveSingleData(D data, LimitTime limitTime, WS warmStart, IFuncCreateResultInstanceAlgo<? super RA, RI> createResultInstanceAlgo);

    public <D1 extends Data, WS1 extends ResultSolution, RI extends ResultInstanceAlgo<D, ? extends ResultSolution, RA>, R extends AResults<R, RI>> void solveData(D1 data, LimitTime limitTime, WS1 warmStart, R results, IFuncCreateResultInstanceAlgoWithPreprocessor<? super RA, RI> createResultInstanceAlgo, List<Class<? extends Preprocessor<?, ?, ?, ?, ?, ?, ?>>> preprocessorType) {
        System.out.println("WarmStart : " + warmStart);
        Preprocessor<?, D, ?, WS, ?, ?, ?> preprocessor = (Preprocessor<?, D, ?, WS, ?, ?, ?>) PreprocessorBuilder.buildPreprocessor(preprocessorType, data, warmStart);
        D dataPreprocess = preprocessor == null ? (D) data : preprocessor.preprocessData();
        WS warmStartPreprocess = preprocessor == null ? (WS) warmStart : preprocessor.preprocessWarmStart();
        RI resultInstanceAlgo = solveSingleData(dataPreprocess, limitTime, warmStartPreprocess, createResultInstanceAlgo == null ? null : (rA, lT) -> createResultInstanceAlgo.apply(rA, lT, preprocessor));
        System.out.println(createResultInstanceAlgo);
        System.out.println("ResultInstanceAlgo : " + resultInstanceAlgo);
        System.out.println(results);
        if (results != null && resultInstanceAlgo != null) {
            results.addResult(resultInstanceAlgo);
        }
    }

    public <WS1 extends ResultSolution, RI extends ResultInstanceAlgo<D, ? extends ResultSolution, RA>, R extends AResults<R, RI>> void solveData(List<D> data, LimitTime limitTime, List<WS1> warmStarts, R results, IFuncCreateResultInstanceAlgoWithPreprocessor<? super RA, RI> createResultInstanceAlgo, List<Class<? extends Preprocessor<?, ?, ?, ?, ?, ?, ?>>> preprocessorType){
        System.out.println("Solve " + data.size() + " instance(s).");
        for (int i = 0; i < data.size(); i++) {
            System.out.println("Instance " + i + " : " + data.get(i).getName());
            solveData(data.get(i), limitTime, warmStarts.get(i), results, createResultInstanceAlgo, preprocessorType);
        }
    }

    public abstract String getName();

    public ConfigAlgo getConfigAlgo() {
        return configAlgo;
    }
}
