package org.nrabier.algoany.algo_any.algo;

import org.chocosolver.solver.Solver;
import org.nrabier.algoany.algo_any.config.ConfigAlgoCP;
import org.nrabier.algoany.algo_any.cp.constraint.ConstraintBuilder;
import org.nrabier.algoany.algo_any.cp.constraint.ConstraintTest;
import org.nrabier.algoany.algo_any.data.Data;
import org.nrabier.algoany.algo_any.limit_time.LimitTime;
import org.nrabier.algoany.algo_any.cp.model.ModelTest;
import org.nrabier.algoany.algo_any.cp.model.ModelTestBuilder;
import org.nrabier.algoany.algo_any.cp.resolution.Resolution;
import org.nrabier.algoany.algo_any.cp.resolution.ResolutionBuilder;
import org.nrabier.algoany.algo_any.cp.strategy.Strategy;
import org.nrabier.algoany.algo_any.cp.strategy.StrategyBuilder;
import org.nrabier.algoany.algo_any.results.result_instance_algo.IFuncCreateResultInstanceAlgo;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgo;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;

import java.util.function.Function;

public class AlgoCP<D extends Data, WS extends ResultSolution, M extends ModelTest<D>> extends Algo<D, WS, RunningAlgoCP<D, WS, M>, AlgoCP<D, WS, M>> {
    private Function<D, M> modTestGenerator;
    private final String modelName;
    private ConstraintTest<M> consTest;
    private Strategy<M, WS> strat;
    private Resolution<M> resol;

    public AlgoCP(Function<D, M> modTestGenerator, String modelName, ConstraintTest<M> consTest, Strategy<M, WS> strat, Resolution<M> resol) {
        super(null);
        this.modTestGenerator = modTestGenerator;
        this.modelName = modelName;
        this.consTest = consTest;
        this.strat = strat;
        this.resol = resol;
    }

    public AlgoCP(ConfigAlgoCP conf) {
        super(conf);
        this.modTestGenerator = d -> ModelTestBuilder.buildModelTest(conf.modelType() ,d);
        this.modelName = conf.modelType().getSimpleName();
        this.consTest = (ConstraintTest<M>) ConstraintBuilder.buildConstraint(conf.constraintType());
        this.strat = (Strategy<M, WS>) StrategyBuilder.buildStrategy(conf.strategyType());
        this.resol = (Resolution<M>) ResolutionBuilder.buildResolution(conf.resolutionType());
    }

    @Override
    protected <RI extends ResultInstanceAlgo<D, ? extends ResultSolution, RunningAlgoCP<D, WS, M>>> RI solveSingleData(D data, LimitTime limitTime, WS warmStart, IFuncCreateResultInstanceAlgo<? super RunningAlgoCP<D, WS, M>, RI> createResultInstanceAlgo) {
        long timeStart = System.currentTimeMillis();
        RunningAlgoCP<D, WS, M> runAlgo = new RunningAlgoCP<>(data, this, warmStart, modTestGenerator.apply(data));
        Solver solver = runAlgo.getSolver(); //Get solver object.
        M modTest = runAlgo.getModTest();
        if (consTest != null) consTest.setConstraints(modTest);
        if (strat!= null) strat.setStrategy(modTest, warmStart); // Set search strategy

        //solver.showShortStatistics();
        //solver.showSolutions();
        //solver.showDecisions();
        //solver.showContradiction();
        RI resultInstanceAlgo = (createResultInstanceAlgo == null) ? null : createResultInstanceAlgo.apply(runAlgo, limitTime);
        resol.solve(runAlgo, limitTime, timeStart, resultInstanceAlgo); // Solve the instance.
        return resultInstanceAlgo;
    }

    @Override
    public String getName() {
        return modelName + "-" + ((consTest == null) ? "" : consTest.getName()  + "-") + ((strat == null)? "" : strat.getName()) + "-" + resol.getName();
    }

    public Function<D, M> getModTestGenerator() {
        return modTestGenerator;
    }

    public void setModTestGenerator(Function<D, M> modTestGenerator) {
        this.modTestGenerator = modTestGenerator;
    }

    public ConstraintTest<M> getConsTest() {
        return consTest;
    }

    public void setConsTest(ConstraintTest<M> consTest) {
        this.consTest = consTest;
    }

    public Strategy<M, ?> getStrat() {
        return strat;
    }

    public void setStrat(Strategy<M, WS> strat) {
        this.strat = strat;
    }

    public Resolution<M> getResol() {
        return resol;
    }

    public void setResol(Resolution<M> resol) {
        this.resol = resol;
    }
}
