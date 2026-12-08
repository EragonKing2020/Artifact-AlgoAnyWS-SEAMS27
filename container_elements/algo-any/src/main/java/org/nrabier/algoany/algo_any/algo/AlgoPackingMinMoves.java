package org.nrabier.algoany.algo_any.algo;

import org.nrabier.algoany.algo_any.config.ConfigAlgo;
import org.nrabier.algoany.algo_any.config.ConfigAlgoPackingMinMoves;
import org.nrabier.algoany.algo_any.data.DataBipartiteMaxWeightedMatching;
import org.nrabier.algoany.algo_any.data.DataPackingMinMoves;
import org.nrabier.algoany.algo_any.data.data_source.DataSourceFixedBMWM;
import org.nrabier.algoany.algo_any.limit_time.LimitTime;
import org.nrabier.algoany.algo_any.limit_time.LimitTimeConstant;
import org.nrabier.algoany.algo_any.results.result_instance_algo.IFuncCreateResultInstanceAlgo;
import org.nrabier.algoany.algo_any.results.result_instance_algo.IFuncCreateResultInstanceAlgoWithPreprocessor;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgo;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgoBuilder;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolutionBipartiteMatching;
import org.nrabier.algoany.algo_any.results.results.AResults;
import org.nrabier.algoany.algo_any.results.results.Results;
import org.nrabier.algoany.algo_any.utils.BijectiveHashMap;
import org.nrabier.algoany.algo_any.utils.PackingUtils;

import java.util.*;
import java.util.stream.IntStream;

public class AlgoPackingMinMoves extends Algo<DataPackingMinMoves, ResultSolution, RunningAlgoPackingMinMoves, AlgoPackingMinMoves> {

    public AlgoPackingMinMoves(ConfigAlgo configAlgo) {
        super(configAlgo);
    }

    public AlgoPackingMinMoves() {
        super(new ConfigAlgoPackingMinMoves());
    }

    /*@Override
    protected <RI extends ResultInstanceAlgo<D, ? extends ResultSolution, RunningAlgoCP<D, M>>, WS extends ResultSolution> RI solveSingleData(D data, LimitTime limitTime, WS warmStart, IFuncCreateResultInstanceAlgo<? super RunningAlgoCP<D, M>, RI> createResultInstanceAlgo) {
        long timeStart = System.currentTimeMillis();
        RunningAlgoCP<D, M> runAlgo = new RunningAlgoCP<>(data, this, modTestGenerator.apply(data));
        Solver solver = runAlgo.getSolver(); //Get solver object.
        M modTest = runAlgo.getModTest();
        if (consTest != null) consTest.setConstraints(modTest);
        if (strat!= null) ((Strategy<M, WS>)strat).setStrategy(modTest, warmStart); // Set search strategy
        //solver.showShortStatistics();
        //solver.showSolutions();
        //solver.showDecisions();
        //solver.showContradiction();
        RI resultInstanceAlgo = (createResultInstanceAlgo == null) ? null : createResultInstanceAlgo.apply(runAlgo, limitTime);
        resol.solve(runAlgo, limitTime, timeStart, resultInstanceAlgo); // Solve the instance.
        return resultInstanceAlgo;
    }*/

    @Override
    protected <RI extends ResultInstanceAlgo<DataPackingMinMoves, ? extends ResultSolution, RunningAlgoPackingMinMoves>> RI solveSingleData(DataPackingMinMoves data, LimitTime limitTime, ResultSolution warmStart, IFuncCreateResultInstanceAlgo<? super RunningAlgoPackingMinMoves, RI> createResultInstanceAlgo) {
        long timeStart = System.currentTimeMillis();
        RunningAlgoPackingMinMoves runAlgo = new RunningAlgoPackingMinMoves(data, this);
        runAlgo.setTimeStart(timeStart);
        RI resultInstanceAlgo = (createResultInstanceAlgo == null) ? null : createResultInstanceAlgo.apply(runAlgo, limitTime);

        runAlgo.setInitTime((float) ((System.currentTimeMillis() - timeStart) / 1000.));

        List<Integer> itemsInIn = new ArrayList<Integer>();
        List<Integer> itemsInOut = new ArrayList<Integer>();
        List<Integer> itemsOutIn = new ArrayList<Integer>();
        List<Integer> itemsOutOut = new ArrayList<Integer>();

        for (int i = 0; i < data.getInitPacking().length; i ++)
            if (data.getInitPacking()[i] == -1)
                (data.getActualPacking()[i] == -1 ? itemsOutOut : itemsOutIn).add(i);
            else
                (data.getActualPacking()[i] == -1 ? itemsInOut : itemsInIn).add(i);

        /*List<Integer> itemsNotOutOut = new ArrayList<Integer>(itemsInIn);
        itemsNotOutOut.addAll(itemsInOut);
        itemsNotOutOut.addAll(itemsOutIn);*/

        int[] initPackingReduced = itemsInIn.stream().mapToInt(i -> data.getInitPacking()[i]).toArray();
        Map<Integer, List<Integer>> itemsByBinsInit = PackingUtils.regroupByBins(initPackingReduced);
        int[] keysInit = itemsByBinsInit.keySet().stream().mapToInt(i -> i).filter(i -> i >= 0).toArray();
        BijectiveHashMap<Integer, Integer> mapKeysInit =  new BijectiveHashMap<>(IntStream.range(0, keysInit.length).boxed().toList(), Arrays.stream(keysInit).boxed().toList());

        int[] actualPackingReduced = itemsInIn.stream().mapToInt(i -> data.getActualPacking()[i]).toArray();
        Map<Integer, List<Integer>> itemsByBinsActual = PackingUtils.regroupByBins(actualPackingReduced);
        int[] keysActual = itemsByBinsActual.keySet().stream().mapToInt(i -> i).filter(i -> i >= 0).toArray();
        BijectiveHashMap<Integer, Integer> mapKeysActual =  new BijectiveHashMap<>(IntStream.range(0, keysActual.length).boxed().toList(), Arrays.stream(keysActual).boxed().toList());


        int[][] valueAssociation = new int[keysInit.length][keysActual.length];
        for (int i : itemsInIn) {
            valueAssociation[mapKeysInit.getKey(data.getInitPacking()[i])][mapKeysActual.getKey(data.getActualPacking()[i])] += data.getCostMoveItems()[i];
        }

        ResultSolutionBipartiteMatching solMatching = solveMatching(keysInit.length, keysActual.length, valueAssociation, "Matching packingMinMoves " + data.getName());

        int[] matchingReduced = solMatching.getMatch();
        /*System.out.println(mapKeysInit);
        System.out.println(Arrays.toString(keysInit));
        System.out.println(data.getNbInitBins());
        System.out.println(Arrays.toString(matchingReduced));*/

        int[] matching = IntStream.range(0, data.getNbInitBins()).map(i -> mapKeysInit.containsValue(i) && matchingReduced[mapKeysInit.getKey(i)] >= 0 ? mapKeysActual.getValue(matchingReduced[mapKeysInit.getKey(i)]) : -1).toArray();
        int notMovesInIn = solMatching.getValSol();
        int movesInIn = sumCosts(itemsInIn, data.getCostMoveItems()) - notMovesInIn;
        int movesInOut = sumCosts(itemsInOut, data.getCostMoveItems());
        int movesOutIn = sumCosts(itemsOutIn, data.getCostMoveItems());
        int notMovesOutOut = sumCosts(itemsOutOut, data.getCostMoveItems());

        runAlgo.setTimeStop(System.currentTimeMillis());

        runAlgo.setSolutionFound(true);
        runAlgo.setMatching(matching);
        runAlgo.setNotMoveInIn(notMovesInIn);
        runAlgo.setMoveInIn(movesInIn);
        runAlgo.setMoveInOut(movesInOut);
        runAlgo.setMoveOutIn(movesOutIn);
        runAlgo.setNotMoveOutOut(notMovesOutOut);

        if (resultInstanceAlgo != null) {
            resultInstanceAlgo.addResultSolution(runAlgo);
            resultInstanceAlgo.addFinalsDatas(runAlgo);
        }
        return resultInstanceAlgo;
    }

    protected int sumCosts(List<Integer> items, int[] costItems) {
        return items.stream().mapToInt(i -> costItems[i]).sum();
    }

    protected <R extends AResults<R, RI>, RI extends ResultInstanceAlgo<DataBipartiteMaxWeightedMatching, ? extends ResultSolutionBipartiteMatching, RunningAlgoBipartiteMaxWeightedMatching>> ResultSolutionBipartiteMatching solveMatching(int nbBins1, int nbBins2, int[][] valueAssociation, String name) {
        AlgoBipartiteMaxWeightedMatching algoMatching = new AlgoBipartiteMaxWeightedMatching();
        DataSourceFixedBMWM dataSourceMatching = new DataSourceFixedBMWM(nbBins1, nbBins2, valueAssociation, name);
        DataBipartiteMaxWeightedMatching dataMatching = dataSourceMatching.getData();
        R results = (R) new Results<RI>("Results " + name);
        IFuncCreateResultInstanceAlgoWithPreprocessor<RunningAlgoBipartiteMaxWeightedMatching, RI> funcCreateResultInstanceAlgo = ((rA, lT, pP) -> (RI) ResultInstanceAlgoBuilder.buildResultInstanceAlgo(ResultInstanceAlgo.class, ResultSolutionBipartiteMatching.class, rA, lT, null, pP));

        algoMatching.solveData(dataMatching, null, null, results, funcCreateResultInstanceAlgo, null);

        return results.getResults().getFirst().getResultSolutions().getFirst();
    }

    @Override
    public String getName() {
        return "AlgoBipartiteMaxWeightedMatching";
    }
}
