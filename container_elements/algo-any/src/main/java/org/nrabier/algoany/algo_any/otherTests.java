package org.nrabier.algoany.algo_any;

import java.io.*;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Consumer;
import java.util.stream.IntStream;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.chocosolver.solver.Model;
import org.chocosolver.solver.Solver;
import org.chocosolver.solver.search.limits.FailCounter;
import org.chocosolver.solver.search.loop.lns.INeighborFactory;
import org.chocosolver.solver.search.loop.move.MoveBinaryLDS;
import org.chocosolver.solver.search.strategy.Search;
import org.chocosolver.solver.search.strategy.strategy.WarmStart;
import org.chocosolver.solver.variables.IntVar;
import com.gurobi.gurobi.*;
import org.nrabier.algoany.algo_any.algo.*;
import org.nrabier.algoany.algo_any.config.Config;
import org.nrabier.algoany.algo_any.config.ConfigAlgoCP;
import org.nrabier.algoany.algo_any.config.ConfigAlgoGurobi;
import org.nrabier.algoany.algo_any.cp.constraint.ConstraintBP1DCDBFSymBreakSimilar;
import org.nrabier.algoany.algo_any.cp.constraint.ConstraintBP1DLargestBins;
import org.nrabier.algoany.algo_any.cp.constraint.PropagatorOccsToOrdered;
import org.nrabier.algoany.algo_any.cp.model.*;
import org.nrabier.algoany.algo_any.cp.strategy.*;
import org.nrabier.algoany.algo_any.data.*;
import org.nrabier.algoany.algo_any.cp.resolution.Resolution;
import org.nrabier.algoany.algo_any.cp.resolution.ResolutionDefault;
import org.nrabier.algoany.algo_any.cp.resolution.ResolutionFromLB;
import org.nrabier.algoany.algo_any.data.data_source.*;
import org.nrabier.algoany.algo_any.gurobi.ModelGurobi;
import org.nrabier.algoany.algo_any.gurobi.ModelGurobiMKP1DMO;
import org.nrabier.algoany.algo_any.limit_time.LimitTimeConstant;
import org.nrabier.algoany.algo_any.limit_time.LimitTimeFromResultsTimeBestSol;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.nrabier.algoany.algo_any.preprocessing.Preprocessor;
import org.nrabier.algoany.algo_any.preprocessing.PreprocessorBuilder;
import org.nrabier.algoany.algo_any.preprocessing.PreprocessorOrderWarmStartPacking1D;
import org.nrabier.algoany.algo_any.results.ResultsReader;
import org.nrabier.algoany.algo_any.results.result_instance_algo.*;
import org.nrabier.algoany.algo_any.results.result_solution.*;
import org.nrabier.algoany.algo_any.results.results.*;
import org.nrabier.algoany.algo_any.utils.PackingUtils;
import org.nrabier.algoany.algo_any.utils.Utils;
import org.nrabier.algoany.algo_any.warm_start.WarmStartBuilder;
import org.nrabier.algoany.algo_any.warm_start.WarmStartBuilderFromResults;


public class otherTests {

	public static void main(String[] args) {
        //testMinizinc();
        //testMinizinc();
        //testGurobiJava();
        //testGurobiMKP()
        testDataSourceAzure();
		//testMod();
        //testItemBinFromOccsWithWS();
        //testBacktrackOpti();
		//testLNS();
        //testSerialize();
        //ResultsReader.readResults("Tests" + File.separator + "test" + File.separator + "ttt" + File.separator + "20260212-173019-results.json");
        //testHints();
        //testPropagationEngineFastFirstWS();
        //testMovesBetween();
        //testBipartiteMatching();
        //testMinMoves();
        //testPreprocessOrderPacking();
        //testPreprocessBuilder();
        //testWS5Min();
        ///ParallelPortfolio portfolio = new ParallelPortfolio();
        //testJson();
		//System.out.println((new ResultsDataSolutionKnown("BinPacking1D/BPPLib/Solutions_Randomly_Generated.csv")).isOptimalProven("BPP_50_50_0.1_0.7_1.txt"));
		/*
		int[] test = new int[] {1,3,2,7,5,2};
		System.out.println(Arrays.toString(Utils.getPerm(test, true)));
		*/
        /*try {
            System.out.println(Class.forName("org.sqlite.JDBC"));

        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }*/
        /*DriverManager.setLogWriter(new PrintWriter(System.out));
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:/home/nrabier/Thèse/Code/Instances/BinPacking2D/azurevmallocation_dataset2020_AzurePackingTraceV1/packing_trace_zone_a_v1.sqlite");
             Statement stmt = connection.createStatement();) {
                ResultSet rs = stmt.executeQuery("SELECT machineId, COUNT(vmTypeId) AS nbTypes FROM vmType GROUP BY machineId");
            while (rs.next()) {
                System.out.println(rs.getRow() + " : " + rs.getInt("machineId") + ", " + rs.getInt("nbTypes"));
            }
        }
        catch (SQLException e) {
            throw new RuntimeException(e);
        }*/
        /*
		ObjectMapper om = new ObjectMapper();
		ResultsCPBP1D results = new ResultsCPBP1D();
		ResultInstanceAlgoCPBP1D test = new ResultInstanceAlgoCPBP1D();
		ResultSolutionBPCP sol = new ResultSolutionBPCP();
		sol.setItemBin(new int[]{1,2,3});
		test.addResultSolution(sol);
		results.addResult(test);
        try {
            System.out.println(om.writeValueAsString(results));
			Utils.writeObjectToFile(ConfigTest.resultFullPath + File.separator + "test", results);
			ResultsCPBP1D read = (ResultsCPBP1D) Utils.readObjectFromFile(ConfigTest.resultFullPath + File.separator + "BinPacking" + File.separator + "Base" + File.separator + "results0-4.json", Results.class);
			System.out.println(read.getResults().getFirst().getResultSolutions().size());
			AnalyseData.analyseBin(read);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }*/
    }

    private static void testDataSourceAzure() {
        DataSourceAzurePackingMKP1D dsA = new DataSourceAzurePackingMKP1D("BinPacking2D" + File.separator + "azurevmallocation_dataset2020_AzurePackingTraceV1",
                "core", 12, 42, 16, 100, 100, 3, null);
        DataSource<DataMultiKnapsack1D> dsL = new DataSourceMKP1DLimitToMaxBin<DataMultiKnapsack1D, DataSource<DataMultiKnapsack1D>>(dsA);
        DataSource<DataMultiKnapsack1D> ds = new DataSourceMKP1DFromBP1DRandTriplePrio<>(dsL, new MKP1DNBMaxFromBP1DLB(0.7F), 0.1, 5, 0.2, 3, 42);
        DataMultiKnapsack1D data = ds.readData(Path.of("BinPacking2D" + File.separator + "azurevmallocation_dataset2020_AzurePackingTraceV1" + File.separator + "packing_trace_zone_a_v1.sqlite"));
        System.out.println(data.toString());
    }

    public static void testSerialize() {
        DataSourceBPPLib dataSourceBPPLib = new DataSourceBPPLib("BinPacking1D/BPPLib/Randomly_Generated/BPP_50_50_0.1_0.8_0.txt");
        MKP1DNBMaxFromBP1DLB nbMaxBins = new MKP1DNBMaxFromBP1DLB(0.5F);
        DataSourceMKPSSP1DFromBP1D<DataBinPacking1D> dataSourceMKP = new DataSourceMKPSSP1DFromBP1D(dataSourceBPPLib, nbMaxBins);
        DataSourceMKPSSP1DFromBP1D<DataBinPacking1D> dataSourceMKP2 = dataSourceMKP;
        for (int i = 0; i < 5; i ++)
            dataSourceMKP2 = new DataSourceMKPSSP1DFromBP1D(new DataSourceBP1DFromMKP1D(dataSourceMKP2), nbMaxBins);
        DataSourceMKP1DLimitToMaxBin<DataMultiKnapsack1D, DataSourceMKPSSP1DFromBP1D<DataBinPacking1D>> dataSourceMKP1D = new DataSourceMKP1DLimitToMaxBin<>(dataSourceMKP2);
        DataBinPacking1D dataBP = dataSourceBPPLib.readData(Paths.get("BinPacking1D", "BPPLib", "Randomly_Generated", "BPP_50_50_0.1_0.8_0.txt"));
        DataMultiKnapsack1D dataMKP = dataSourceMKP1D.readData(Paths.get("BinPacking1D", "BPPLib", "Randomly_Generated", "BPP_50_50_0.1_0.8_0.txt"));
        System.out.println(dataMKP.toString());
        System.out.println(Arrays.toString(dataMKP.getValuesItems()));
        System.out.println(dataMKP.getMaxBinsToUse());
        System.out.println("LBMax : " + BPLB.getLBMax(dataMKP));
        System.out.println("LBMax : " + BPLB.getLBMax(dataBP));
        try {
            String json = Utils.om.writeValueAsString(dataSourceMKP1D);
            System.out.println(json);
            Utils.om.readValue(json, DataSourceMKP1DLimitToMaxBin.class);
            ResultInstanceAlgoCP rIA = new ResultInstanceAlgoCP(dataMKP.getName(), dataMKP.getFileName(), dataSourceMKP1D, "", null, 0, false, false, 0, 0, 0, 0, 0, 0, 0, 0, 0, null, null);
            String json2 = Utils.om.writeValueAsString(rIA);
            System.out.println(json);
            Utils.om.readValue(json2, ResultInstanceAlgo.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    public static void testFinally(){
        try {
            System.out.println("Test");
            if (true) return;
            System.out.println("Pas Test");
        } finally {
            System.out.println("TestF");
        }
    }

    public static void testMinizinc(){
        ExecutorService executorService = Executors.newSingleThreadExecutor();

        ProcessBuilder builder = new ProcessBuilder();
        builder.command("sh", "-c", "ls -a");
        //builder.directory(new File(System.getProperty("user.home")));
        StringBuilder strBuilder = new StringBuilder();
        strBuilder.append("minizinc");
        Process process = null;
        try {
            process = builder.start();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        StreamGobbler streamGobbler =
                new StreamGobbler(process.getInputStream(), (String str) -> strBuilder.append(str).append("\n"));
        executorService.execute(streamGobbler);
        try {
            process.waitFor();
            executorService.shutdown();
            //executorService.awaitTermination(10, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        /*Future<?> future = executorService .submit(streamGobbler);
        int exitCode = 0;
        try {
            exitCode = process.waitFor();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        try {
            future.get(10, TimeUnit.SECONDS);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }*/
        System.out.println(strBuilder.toString());
        executorService.shutdown();
        //assertDoesNotThrow(() -> future.get(10, TimeUnit.SECONDS));
        //assertEquals(0, exitCode);*/
    }

    public static void testGurobiJava() {
        try {
            GRBEnv env = new GRBEnv(true);
            env.set("logFile", "testmip.log");
            env.start();

            GRBModel model = new GRBModel(env);
            GRBVar x = model.addVar(0.0, 1.0, 0.0, GRB.BINARY, "x");
            GRBVar y = model.addVar(0.0, 1.0, 0.0, GRB.BINARY, "y");
            GRBVar z = model.addVar(0.0, 1.0, 0.0, GRB.BINARY, "z");
            GRBLinExpr expr = new GRBLinExpr();
            expr.addTerm(-3.0, x); expr.addTerm(2.0, y); expr.addTerm(-3.0, z);
            x.set(GRB.DoubleAttr.Start, 0);
            y.set(GRB.DoubleAttr.Start, 1);
            z.set(GRB.DoubleAttr.Start, 1);
            model.setObjective(expr, GRB.MINIMIZE);
            //model.setObjective(model.getObjective(), GRB.MAXIMIZE);
            model.addConstr(expr, GRB.GREATER_EQUAL, -1.0, "c0");
            model.optimize();
            System.out.println(Arrays.stream(model.getVars()).map(v -> {
                try {
                    return v.get(GRB.StringAttr.VarName) + " " + v.get(GRB.DoubleAttr.X);
                } catch (GRBException e) {
                    throw new RuntimeException(e);
                }
            }).toList());
            model.dispose();
            env.dispose();
        } catch (GRBException e) {
            throw new RuntimeException(e);
        }
    }

    public static void testGurobiMKP() {
        DataMultiKnapsack1D data = DataMultiKnapsack1D.data0();
        AlgoGurobi<DataMultiKnapsack1D, ?, ModelGurobiMKP1DMO<DataMultiKnapsack1D, ResultSolutionPacking>> algoGub = new AlgoGurobi<>(new ConfigAlgoGurobi("ModelGurobiMKP1DMO"));
        algoGub.solveData(data, null, null, null, null, null);
    }

	public static void testMod() {
		Model model = new Model();
		Solver solver = model.getSolver();
		
		ModelBinPacking1D bpModel = new ModelBinPacking1DCP(DataBinPacking1D.data6());
		//Strategy<BinPackingModel> strat = new StrategyCP<BinPackingModel>();
		Strategy<ModelBinPacking1D, ?> strat = new StrategyFillExactCapacityPacking1D<ModelBinPacking1D, ResultSolution>(new StrategyCDBF());
		bpModel.setConstraints();
		strat.setStrategy(bpModel, null);
		//solver.setSearch(new ChocoStratDBFSoft(bpModel));
		solver.showShortStatistics();
		solver.showContradiction();
		solver.showDecisions();
		//Resolution<BinPackingModel> resolution = new ResolutionDefault<BinPackingModel>();
		Resolution<ModelBinPacking1D> resolution = new ResolutionFromLB<ModelBinPacking1D>();
		//resolution.solve(bpModel, "1 min", null);
		System.out.println(model);
	}

    public static void testHints() {
        Model model = new Model();
        Solver solver = model.getSolver();

        IntVar[] vars = model.intVarArray(5, 0,3);
        IntVar sum = model.sum("sum", vars);
        model.setObjective(true, sum);
        ChocoEternalWarmStart warmStart = new ChocoEternalWarmStart(solver);
        warmStart.addHint(vars[0], 1);
        warmStart.addHint(vars[4], 2);
        warmStart.addHint(vars[2], 5);
        solver.setSearch(Search.inputOrderUBSearch(vars));
        warmStart.setStrategy(solver.getSearch());
        solver.setSearch(warmStart);
        solver.showDecisions();
        solver.showShortStatistics();
        solver.showContradiction();
        while(solver.solve());

    }

    public static void testPriorityWarmStart() {
        Model model = new Model();
        Solver solver = model.getSolver();

        IntVar[] vars = model.intVarArray(5, 0,3);
        IntVar sum = model.sum("sum", vars);
        model.setObjective(true, sum);
        ChocoPrioritaryWarmStart warmStart = new ChocoPrioritaryEternalWarmStart(solver);
        warmStart.addHint(vars[0], 1);
        warmStart.addHint(vars[4], 2);
        warmStart.addHint(vars[2], 5);
        warmStart.addHint(vars[0], 2);
        solver.setSearch(Search.inputOrderUBSearch(vars));
        warmStart.setStrategy(solver.getSearch());
        solver.setSearch(warmStart);
        solver.showDecisions();
        solver.showShortStatistics();
        solver.showContradiction();
        while(solver.solve());

    }

    public static void testPropagationEngineFastFirstWS() {
        Model model = new Model();
        Solver solver = model.getSolver();

        IntVar[] vars = model.intVarArray(5, 0,3);
        IntVar sum = model.sum("sum", vars);
        model.setObjective(true, sum);
        //ChocoPrioritaryWarmStart warmStart = new ChocoPrioritaryEternalWarmStart(solver);
        WarmStart warmStart = new WarmStart(solver);
        warmStart.addHint(vars[0], 1);
        warmStart.addHint(vars[4], 2);
        warmStart.addHint(vars[2], 5);
        warmStart.addHint(vars[0], 2);
        solver.setSearch(Search.inputOrderUBSearch(vars));
        solver.setLNS(INeighborFactory.random(vars), new FailCounter(solver, 100));
        solver.setEngine(new ChocoPropagationEngineFastFirstWS(model));
        //solver.setEngine(new PropagationEngine(model));
        warmStart.setStrategy(solver.getSearch());
        solver.setSearch(warmStart);
        solver.showDecisions();
        solver.showShortStatistics();
        solver.showContradiction();
        while (solver.solve());

    }

    public static void testPreprocessOrderPacking() {
        DataMultiKnapsack1D data = DataMultiKnapsack1D.data0();
        /*
        int[] sizesItems = new int[] {5,2,2,2,2,2,2,2};
        int[] valueItems = new int[] {9,3,1,4,2,3,2,1};*/
        ResultSolutionPacking warmStart = new ResultSolutionPacking(0, 0, new int[]{0,4,6,4,4,5,6,7});
        PreprocessorOrderWarmStartPacking1D<DataMultiKnapsack1D, ResultSolutionPacking, ResultSolutionPacking, ?> preprocess = new PreprocessorOrderWarmStartPacking1D<>(data, warmStart);
        System.out.println(Arrays.toString(preprocess.preprocessWarmStart().getItemBin()));
        System.out.println(Arrays.toString(((ResultSolutionPacking) preprocess.postprocessResultSolution(new ResultSolutionPacking(0, 0, new int[]{0,1,-1,2,-1,1,-1,4,-1}))).getItemBin()));
        AlgoCP<DataMultiKnapsack1D, ResultSolutionPacking, ?> algo = new AlgoCP<DataMultiKnapsack1D, ResultSolutionPacking, ModelMultiKnapsack1D>(new ConfigAlgoCP("ResolutionDefault", new String[]{"StrategyWarmStartPacking" ,"StrategyCDBF"}, new String[]{"ConstraintDebug", "ConstraintMKP1DSymBreak", "ConstraintMKP1DBPSize", "ConstraintMKP1DBPValue"}, "ModelMultiKnapsack1DMultOccs"));
        Config conf = new Config();
        conf.setPreprocessorTypeString(new String[]{"PreprocessorOrderWarmStartPacking1D"});
        algo.solveData(data, new LimitTimeConstant(60), warmStart, null, null, conf.preprocessorType());
    }

    public static void testPreprocessBuilder() {
        DataMultiKnapsack1D data = DataMultiKnapsack1D.data0();
        ResultSolutionPacking warmStart = new ResultSolutionPacking(0, 0, new int[]{0,4,2,3,4,5,6,7});
        Class<? extends Preprocessor<?, ?, ?, ?, ?, ?, ?>>[] cls = new Class[]{PreprocessorOrderWarmStartPacking1D.class};
        Preprocessor<?, ? super DataMultiKnapsack1D, ?, ? super ResultSolutionPacking, ?, ?, ?> preprocessor = (Preprocessor<?, ? super DataMultiKnapsack1D, ?, ? super ResultSolutionPacking, ?, ?, ?>) PreprocessorBuilder.buildPreprocessor( Arrays.stream(cls).toList(), data, warmStart);
        preprocessor.preprocessWarmStart();
    }

    public static <R extends AResultsPacking1D<R, RI, DataBinPacking1D>, RI extends ResultInstanceAlgo<DataBinPacking1D, ? extends ResultSolutionPacking, ? extends RunningAlgo<DataBinPacking1D, ?, ?, ?>>> void testWS5Min() {
        try {
            WarmStartBuilderFromResults<?, ? extends ResultSolutionPacking> wsB = new WarmStartBuilderFromResults<>(new ResultsSourceCutTimeConstant<R>(new ResultsSourceFromFile<R>("BinPacking" + File.separator + "results-VPSolver-Gurobi" + File.separator + "results0.json"), 5*60));
            System.out.println(((ResultsSourceCutTimeConstant) wsB.getResultsSource()));
            String t = Utils.om.writeValueAsString(wsB);
            System.out.println(t);
            System.out.println(Utils.om.writeValueAsString(Utils.om.readValue(t, WarmStartBuilder.class)));
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    public static <R extends AResults<R, RI>, RI extends ResultInstanceAlgo<DataBipartiteMaxWeightedMatching, ? extends ResultSolutionBipartiteMatching, RunningAlgoBipartiteMaxWeightedMatching>> void testBipartiteMatching(){
        AlgoBipartiteMaxWeightedMatching algo = new AlgoBipartiteMaxWeightedMatching();
        DataSourceFixedBMWM dataSource = new DataSourceFixedBMWM(4, 4, new int[][]{{32, 18, 32, 26}, {22, 24, 12, 16}, {24, 30, 26, 24}, {26, 30, 28, 20}}, "Test 1");
        DataBipartiteMaxWeightedMatching data = dataSource.getData();

        R results = (R) new Results<RI>("Results-Tests");
        IFuncCreateResultInstanceAlgoWithPreprocessor<RunningAlgoBipartiteMaxWeightedMatching, RI> funcCreateResultInstanceAlgo;
        funcCreateResultInstanceAlgo = ((rA, lT, pP) -> (RI) ResultInstanceAlgoBuilder.buildResultInstanceAlgo(ResultInstanceAlgo.class, ResultSolutionBipartiteMatching.class, rA, lT, null, pP));
        algo.solveData(data, new LimitTimeConstant(60), null, results, funcCreateResultInstanceAlgo, null);
        try {
            System.out.println(Utils.om.writeValueAsString(results));
            System.out.println(Utils.om.writeValueAsString(dataSource));
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    public static <R extends AResults<R, RI>, RI extends ResultInstanceAlgo<DataPackingMinMoves, ? extends ResultSolutionBipartiteMatching, RunningAlgoPackingMinMoves>> void testMinMoves() {
        AlgoPackingMinMoves algo = new AlgoPackingMinMoves();
        DataSourceFixedPackingMinMoves dataSource = new DataSourceFixedPackingMinMoves(new int[]{0,-1,0}, 3, new int[]{3,1,1}, new int[]{5,3,4}, "DataTestMinMoves");
        DataPackingMinMoves data = dataSource.getData();

        R results = (R) new Results<RI>("Results-Tests");
        IFuncCreateResultInstanceAlgoWithPreprocessor<RunningAlgoPackingMinMoves, RI> funcCreateResultInstanceAlgo = ((rA, lT, pP) -> (RI) ResultInstanceAlgoBuilder.buildResultInstanceAlgo(ResultInstanceAlgo.class, ResultSolutionMinMoves.class, rA, lT, null, pP));
        algo.solveData(data, null, null, results, funcCreateResultInstanceAlgo, null);
        try {
            System.out.println(Utils.om.writeValueAsString(results));
            System.out.println(Utils.om.writeValueAsString(dataSource));
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    public static <R extends AResultsPacking1D<R, RI, DataBinPacking1D>, RI extends ResultInstanceAlgo<DataBinPacking1D, ? extends ResultSolutionPacking, ? extends RunningAlgo<DataBinPacking1D, ?, ?, ?>>> void testMovesBetween() {
        int[] old = new int[]{0,1,-1,5,1};
        int[] new0 = new int[]{1,5,-1,1,3};
        int[] cost = new int[]{1,4,2,3,2};
        int[] oldToNew = PackingUtils.movesBetween(old, new0, 6, cost);
        System.out.println(Arrays.toString(oldToNew));
        System.out.println(PackingUtils.costMoves(old, new0, cost, oldToNew));
        //System.out.println(PackingUtils.costMoves(old, new0, cost, new int[]{-1,0,1,2}));
        R resultsMKP = (R) ResultsReader.readResults("MultiKnapsack1D" + File.separator + "20260220-153351-results.json");
        R resultsBP = (R) ResultsReader.readResults("BinPacking" + File.separator + "results-LNSRandom-CDBF" + File.separator + "dataBrut" + File.separator + "BPP_1000_500_0.1_0.7_5.txt.json");
        //R resultsMKP = (R) ResultsReader.readResults("MultiKnapsack1D" + File.separator + "results.json");
        //R resultsBP = (R) ResultsReader.readResults("BinPacking" + File.separator + "results-LNSRandom-CDBF" + File.separator + "dataBrut" + File.separator + "BPP_50_50_0.1_0.7_2.txt.json");
        RI resMKP = resultsMKP.getResults().getFirst();
        RI resBP = resultsBP.getResults().getFirst();
        int[] n = resMKP.getResultSolutions().getLast().getItemBin();
        int[] o = resBP.getResultSolutions().getLast().getItemBin();
        int nbBins = Arrays.stream(o).max().getAsInt() + 1;
        int[] c = resMKP.getData().getSizesItems();
        int[] otn = PackingUtils.movesBetween(o, n, nbBins, c);
        System.out.println("New ids Servers : " + Arrays.toString(otn));
        System.out.println("Cost moves : " + PackingUtils.costMoves(o, n, c, otn));
        System.out.println("Total cost if all moves : " + Arrays.stream(c).sum());
        System.out.println("Total cost if all moves only remaining : " + IntStream.range(0, o.length).filter(i -> o[i] >= 0 && n[i] >= 0).map(i -> c[i]).sum());
    }

    public static void testItemBinFromOccsWithWS() {
        int[][] occs = new int[][] {{1, 0}, {1, 2}, {0, 1}, {1,1}};
        Map<Integer, List<Integer>> itemsByType = new HashMap<>();
        itemsByType.put(0, IntStream.range(0,3).boxed().toList());
        itemsByType.put(1, IntStream.range(0,4).map(i -> i + 3).boxed().toList());
        int[] keysItemsByType = IntStream.range(0, 2).toArray();
        int[] itemBinWS = new int[] {-1, 0, 2, 2, 0, 1, 2};
        System.out.println(Arrays.toString(PackingUtils.itemBinFromOccsWithWS(occs, true, itemsByType, keysItemsByType, itemBinWS)));
    }

	public static void testBacktrackOpti() {
		Model model = new Model();
		Solver solver = model.getSolver();
		
		IntVar a = model.intVar(0,1);
		IntVar obj = a.mul(0).intVar();
		solver.setSearch(Search.inputOrderLBSearch(a));
		solver.showDecisions();
		solver.showShortStatistics();
		solver.showContradiction();
		solver.findOptimalSolution(obj, false);
		
	}

	public static void testLNS(){
		Model model = new Model();
		Solver solver = model.getSolver();

		IntVar[] vars = model.intVarArray(3,0,2);
		IntVar obj = model.sum("obj", vars);
		solver.setMove(new MoveBinaryLDS(Search.inputOrderLBSearch(vars),3,model.getEnvironment()));
		solver.showShortStatistics();
		solver.showContradiction();
		solver.showDecisions();
		solver.showRestarts();
		solver.findOptimalSolution(obj, true);
	}

	public static void testJson() {
		ObjectMapper om = new ObjectMapper();
		Config ct = new Config();
		ConfigAlgoCP configTestAlgo = new ConfigAlgoCP();
		configTestAlgo.setModelType(ModelBinPacking1DCP.class);
		configTestAlgo.setConstraintType(new Class[] {ConstraintBP1DLargestBins.class, ConstraintBP1DCDBFSymBreakSimilar.class});
		configTestAlgo.setStrategyType(new Class[] {StrategyFillExactCapacityPacking1D.class, StrategyCDBF.class});
		configTestAlgo.setResolutionType(ResolutionDefault.class);
		ct.setConfigAlgo(configTestAlgo);
		/*ct.setModelType(BinPackingModel1DCPLargestBins.class);
		ct.setStrategyType(StrategyCP.class);
		ct.setResolutionType(ResolutionDefault.class);*/
		ct.setResultInstanceAlgoType(ResultInstanceAlgoCPPacking1D.class);
		ct.setResultsType(AResultsPacking1DCP.class);
		//ct.setDataPath("/home/n22rabie/Stage/Code/Instances/BinPacking2D/Minizinc/class_test");
		//ct.setDataSource(DataSource.Minizinc2D);
		ct.setLimitTime(new LimitTimeFromResultsTimeBestSol("/home/n22rabie/Stage/Code/sandbox-internship/Résultats comparaisons/BinPacking/resultsLimit.json", 5.F));
		ct.setFileResults("/home/n22rabie/Stage/Code/sandbox-internship/Résultats comparaisons/BinPacking/results.json");
		try {
			System.out.println(om.writeValueAsString(ct));
			App.testAlgo(om.readValue(om.writeValueAsString(ct), Config.class));
			return;
		} catch (IOException e) {
			e.printStackTrace();
		}
		try {
			//ConfigTest.read(ct.dataType(), "a");
		} catch (Exception e) {
			e.printStackTrace();
		}
		try {
			System.out.println(Class.forName("org.nrabier.algoany.algo_any.data.DataBinPacking1D"));
			Config t = om.readValue(om.writeValueAsString(ct), Config.class);
			System.out.println(t.getConfigAlgo().getClass().getSimpleName());
			System.out.println(((ConfigAlgoCP)t.getConfigAlgo()).modelType());
			System.out.println(t.getLimitTime().getClass().getSimpleName());
			System.out.println(t.getLimitTime().getLimitTimeSeconds(null));
			/*System.out.println(t.getDataDirectory());
			System.out.println(t.getDataType());
			Object[] a = (Object[]) ConfigTest.read(t.getDataType(), "o");
			System.out.println(a.getClass().getComponentType());
			ModelTest<?> m = t.getModelType().getDeclaredConstructor(DataBinPacking1D.class).newInstance(a[0]);
			Strategy strat = t.getStrategyType().getDeclaredConstructor().newInstance();
			Results results = t.getResultsType().getDeclaredConstructor(String.class, String.class).newInstance("nameRes", "1m");
			Resolution resol = t.getResolutionType().getDeclaredConstructor().newInstance();
			ResultInstanceAlgo ri = t.getResultInstanceAlgoType().getDeclaredConstructor(BinPackingModel1D.class, Strategy.class, Resolution.class).newInstance(m, strat, resol);
			/*strat.setStrategy(m);
			resol.solve(m, "1m", ri);*/
			/*System.out.println(m.getName());
			TestBinKnap.testInstanceAlgo(m, strat, resol, "1m", ri);
			results.addResult(ri);
			AnalyseData.analyseBin((ResultsBP1D) results);*/
		} catch (Exception e) {
			e.printStackTrace();
		}
	}


    private static class StreamGobbler implements Runnable {
        private InputStream inputStream;
        private Consumer<String> consumer;

        public StreamGobbler(InputStream inputStream, Consumer<String> consumer) {
            this.inputStream = inputStream;
            this.consumer = consumer;
        }

        @Override
        public void run() {
            new BufferedReader(new InputStreamReader(inputStream)).lines()
                    .forEach(consumer);
        }
    }
}
