package org.nrabier.algoany.algo_any.algo;

import org.nrabier.algoany.algo_any.config.ConfigAlgoGurobi;
import org.nrabier.algoany.algo_any.data.Data;
import org.nrabier.algoany.algo_any.gurobi.ModelGurobi;
import org.nrabier.algoany.algo_any.gurobi.ModelGurobiBuilder;
import org.nrabier.algoany.algo_any.limit_time.LimitTime;
import org.nrabier.algoany.algo_any.results.result_instance_algo.IFuncCreateResultInstanceAlgo;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgo;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;

import java.util.function.Function;

public class AlgoGurobi<D extends Data, WS extends ResultSolution, M extends ModelGurobi<D, WS>> extends Algo<D, WS, RunningAlgoGurobi<D, WS, M>, AlgoGurobi<D, WS, M>> {
    private Function<D, M> modTestGenerator;
    private final String modelName;

    public AlgoGurobi(Function<D, M> modTestGenerator, String modelName) {
        super(null);
        this.modTestGenerator = modTestGenerator;
        this.modelName = modelName;
    }

    public AlgoGurobi(ConfigAlgoGurobi conf) {
        super(conf);
        this.modTestGenerator = d -> ModelGurobiBuilder.buildModelGurobi(conf.modelType() ,d);
        this.modelName = conf.modelType().getSimpleName();
    }

    @Override
    protected <RI extends ResultInstanceAlgo<D, ? extends ResultSolution, RunningAlgoGurobi<D, WS, M>>> RI solveSingleData(D data, LimitTime limitTime, WS warmStart, IFuncCreateResultInstanceAlgo<? super RunningAlgoGurobi<D, WS, M>, RI> createResultInstanceAlgo) {
        long timeStart = System.currentTimeMillis();
        RunningAlgoGurobi<D, WS, M> runAlgo = new RunningAlgoGurobi<>(data, this, warmStart, modTestGenerator.apply(data));
        System.out.println("WarmStart : " + warmStart);
        //GRBModel model = runAlgo.getModel().getModel();
        runAlgo.getModel().setWarmStart(warmStart);

        RI resultInstanceAlgo = (createResultInstanceAlgo == null) ? null : createResultInstanceAlgo.apply(runAlgo, limitTime);

        runAlgo.getModel().solve(runAlgo, limitTime);

        return resultInstanceAlgo;
    }

    @Override
    public String getName() {
        return modelName;
    }

    public Function<D, M> getModTestGenerator() {
        return modTestGenerator;
    }

    public void setModTestGenerator(Function<D, M> modTestGenerator) {
        this.modTestGenerator = modTestGenerator;
    }
}
