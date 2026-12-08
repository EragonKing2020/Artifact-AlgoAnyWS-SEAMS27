package org.nrabier.algoany.algo_any;

import java.io.File;
import java.util.List;

import org.chocosolver.solver.Model;
import org.chocosolver.solver.Solver;
import org.chocosolver.solver.variables.IntVar;
import org.nrabier.algoany.algo_any.algo.Algo;
import org.nrabier.algoany.algo_any.algo.AlgoBuilder;
import org.nrabier.algoany.algo_any.algo.RunningAlgo;
import org.nrabier.algoany.algo_any.config.Config;
import org.nrabier.algoany.algo_any.data.Data;
import org.nrabier.algoany.algo_any.data.data_source.DataSource;
import org.nrabier.algoany.algo_any.preprocessing.Preprocessor;
import org.nrabier.algoany.algo_any.preprocessing.PreprocessorBuilder;
import org.nrabier.algoany.algo_any.results.result_instance_algo.IFuncCreateResultInstanceAlgo;
import org.nrabier.algoany.algo_any.results.result_instance_algo.IFuncCreateResultInstanceAlgoWithPreprocessor;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgo;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgoBuilder;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;
import org.nrabier.algoany.algo_any.results.results.AResults;
import org.nrabier.algoany.algo_any.results.ResultsBuilder;
import org.nrabier.algoany.algo_any.utils.Utils;
import org.nrabier.algoany.algo_any.warm_start.WarmStartBuilder;

/**
 * Hello world!
 */
public class App {
    public static void main(String[] args) {
        try {
            Config config = Config.readConfig(args[0]);
            System.out.println("Results pre-path (ALGOANY_RESULTS) : " + Config.resultFullPath);
            System.out.println("Data pre-path (ALGOANY_DATA) : " + Config.dataFullPath);
            System.out.println("TMP directory (ALGOANY_TMP) : " + Config.tmpFullPath);
            testAlgo(config);
        } finally {
            Utils.deleteTmpFiles();
        }
    }

    public static void testAlgo(Config config) {
        testAlgo(config, config.resultSolutionType());
    }

    @SuppressWarnings("unchecked")
    protected static <D extends Data, WS extends ResultSolution, A extends Algo<D, WS, RA, A>, RA extends RunningAlgo<D, WS, A, RA>, S extends ResultSolution> void testAlgo(Config config, Class<S> resultSolutionType) {
        testAlgo(config, resultSolutionType, (Class<? extends ResultInstanceAlgo<D, S, RA>>) config.resultInstanceAlgoType());
    }

    @SuppressWarnings("unchecked")
    protected static <D extends Data, WS extends ResultSolution, A extends Algo<D, WS, RA, A>, RA extends RunningAlgo<D, WS, A, RA>, S extends ResultSolution, WS1 extends ResultSolution, RI extends ResultInstanceAlgo<D, S, RA>, R extends AResults<R, RI>> void testAlgo(Config config, Class<S> resultSolutionType, Class<RI> resultInstanceAlgoType) {
        if (config.getDataSource() == null) throw new IllegalArgumentException("No informations found for the data ! Verify having the field \"dataSource\" defined in the configuration file.");
        List<D> datas = config.getDataSource().readDatas(config.getDataFilter());
        if (datas == null || datas.isEmpty()) return;
        if (config.isWarmUp()) warmUp();
        WarmStartBuilder<D, WS1> warmStartBuilder = config.getWarmStartBuilder();
        System.out.println("WarmStartBuilder : " + warmStartBuilder);
        List<WS1> warmStarts = warmStartBuilder.getWarmStarts(datas);
        A algo = (A) AlgoBuilder.buildAlgo(config.getConfigAlgo());
        R results = null;
        IFuncCreateResultInstanceAlgoWithPreprocessor<? super RA, RI> funcCreateResultInstanceAlgo = null;
        if (config.getFileResults() != null && config.resultsType() != null && resultInstanceAlgoType != null) {
            results = (R) ResultsBuilder.buildResults(config.resultsType(), config.getFileResults().substring(config.getFileResults().lastIndexOf(File.separator) + 1));
            funcCreateResultInstanceAlgo = ((rA, lT, pP) -> (RI) ResultInstanceAlgoBuilder.buildResultInstanceAlgo(resultInstanceAlgoType, resultSolutionType, rA, lT, warmStartBuilder, pP));
        }
        else {
            System.out.println("WARN : Results not saved in a file !");
        }
        try {
            algo.solveData(datas, config.getLimitTime(), warmStarts, results, funcCreateResultInstanceAlgo, config.preprocessorType());
        }
        finally {
            System.out.println("File results : \"" + config.getFullFileResults() + "\".Timestamped : " + config.isTimestampResult());
            if (config.getFileResults() != null && results != null && !results.getResults().isEmpty()) Utils.writeObjectToFile(config.isTimestampResult() ? Utils.addTimeResult(config.getFullFileResults()) : config.getFullFileResults(), results);
        }
    }

    public static void warmUp() {
        System.out.println("Warming up ...");
        System.out.println(System.currentTimeMillis());
        Model model = new Model();
        Solver solver = model.getSolver();
        IntVar[] vars = model.intVarArray(50, 0, 10);
        for (int i = 0; i < vars.length - 1; i++)
            for (int j = i + 1; j < vars.length; j++)
                model.arithm(vars[i], "!=", vars[j]).post();
        solver.limitTime("2s");
        solver.findAllSolutions();
        System.out.println(System.currentTimeMillis());
    }

    /*
    @SuppressWarnings("unchecked")
	private static <D extends Data, M extends ModelTest<D>, R extends ResultInstanceAlgo<D, ?, ?>> void testAlgo(ConfigTest config, Class<D> dataType, Class<M> modelType, Class<R> resultInstanceAlgoType) {
        List<D> datas = DataReader.readData(dataType, config.getDataPath(), config.getDataSource());
    	Function<D, M> funcCreateModel = (d -> ModelTestBuilder.buildModelTest(modelType, d));
        ConstraintTest<M> constraints = (ConstraintTest<M>) ConstraintBuilder.buildConstraint(config.constraintType());
    	Strategy<M> strategy = (Strategy<M>) StrategyBuilder.buildStrategy(config.strategyType());
        Resolution<M> resolution = (Resolution<M>) ResolutionBuilder.buildResolution(config.resolutionType());
        Results<R> results = (Results<R>) ResultsBuilder.buildResults(config.resultsType(), config.getFileResults().substring(config.getFileResults().lastIndexOf(File.separator) + 1), config.getLimitTime());
        IFuncCreateResultInstanceAlgo<M, R> funcCreateResultInstanceAlgo = ((mod,strat,resol) -> ResultInstanceAlgoBuilder.buildResultInstanceAlgo(resultInstanceAlgoType, mod, strat, resol));
        testAlgoOnData(datas, funcCreateModel, constraints, strategy, resolution, config.getLimitTime(), results, funcCreateResultInstanceAlgo,  Utils.addTimeResult(config.getFileResults()));
    }
    
    public static <D extends Data, M extends ModelTest<D>, RI extends ResultInstanceAlgo<D, ?, ?>> void
    		testAlgoOnData(List<D> datas, Function<D, M> funcCreateModel, ConstraintTest<M> constraint,
    			Strategy<M> strategy, Resolution<M> resolution, String limitTime,
    			Results<RI> results, IFuncCreateResultInstanceAlgo<?, RI> funcCreateResultInstanceAlgo,
    			String resultFileName){
        for (D data : datas) {
            M modelTest = funcCreateModel.apply(data);
            RI result = (funcCreateResultInstanceAlgo == null) ? null : funcCreateResultInstanceAlgo.apply(modelTest, strategy, resolution);
            testInstanceAlgo(modelTest, constraint, strategy, resolution, limitTime, result);
            if (results != null && funcCreateResultInstanceAlgo != null) results.addResult(result);
            if (resultFileName != null) Utils.writeObjectToFile(resultFileName, results);
        }
    }
	
	public static <M extends ModelTest<?>>
		void testInstanceAlgo(M modTest, ConstraintTest<M> constraints, Strategy<M> strategy,
						Resolution<M> resolution, String limitTime,
						ResultInstanceAlgo<?, M> result) {
		Solver solver = modTest.getModel().getSolver(); //Get solver object.
		if (constraints != null) constraints.setConstraints(modTest);
		if (strategy != null) strategy.setStrategy(modTest); // Set search strategy
		solver.showShortStatistics();
		resolution.solve(modTest, new LimitTimeConstant(0), result); // Solve the instance.
	}*/
}
