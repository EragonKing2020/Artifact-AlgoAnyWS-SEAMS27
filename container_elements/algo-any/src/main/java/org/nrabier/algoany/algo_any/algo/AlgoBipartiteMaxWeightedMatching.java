package org.nrabier.algoany.algo_any.algo;

import org.nrabier.algoany.algo_any.config.ConfigAlgo;
import org.nrabier.algoany.algo_any.config.ConfigAlgoBipartiteMaxWeightedMatching;
import org.nrabier.algoany.algo_any.config.ConfigAlgoCP;
import org.nrabier.algoany.algo_any.cp.constraint.ConstraintBuilder;
import org.nrabier.algoany.algo_any.cp.constraint.ConstraintTest;
import org.nrabier.algoany.algo_any.cp.model.ModelTest;
import org.nrabier.algoany.algo_any.cp.model.ModelTestBuilder;
import org.nrabier.algoany.algo_any.cp.resolution.Resolution;
import org.nrabier.algoany.algo_any.cp.resolution.ResolutionBuilder;
import org.nrabier.algoany.algo_any.cp.strategy.Strategy;
import org.nrabier.algoany.algo_any.cp.strategy.StrategyBuilder;
import org.nrabier.algoany.algo_any.data.Data;
import org.nrabier.algoany.algo_any.data.DataBipartiteMaxWeightedMatching;
import org.nrabier.algoany.algo_any.limit_time.LimitTime;
import org.nrabier.algoany.algo_any.results.result_instance_algo.IFuncCreateResultInstanceAlgo;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgo;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;
import org.nrabier.algoany.algo_any.utils.BijectiveHashMap;

import java.util.*;
import java.util.stream.IntStream;

public class AlgoBipartiteMaxWeightedMatching extends Algo<DataBipartiteMaxWeightedMatching, ResultSolution, RunningAlgoBipartiteMaxWeightedMatching, AlgoBipartiteMaxWeightedMatching> {

    public AlgoBipartiteMaxWeightedMatching(ConfigAlgo configAlgo) {
        super(configAlgo);
    }

    public AlgoBipartiteMaxWeightedMatching() {
        super(new ConfigAlgoBipartiteMaxWeightedMatching());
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
    protected <RI extends ResultInstanceAlgo<DataBipartiteMaxWeightedMatching, ? extends ResultSolution, RunningAlgoBipartiteMaxWeightedMatching>> RI solveSingleData(DataBipartiteMaxWeightedMatching data, LimitTime limitTime, ResultSolution warmStart, IFuncCreateResultInstanceAlgo<? super RunningAlgoBipartiteMaxWeightedMatching, RI> createResultInstanceAlgo) {
        long timeStart = System.currentTimeMillis();
        //System.out.println("1 : " + data.getNbBins1());
        //System.out.println("2 : " + data.getNbBins2());
        boolean inv = data.getNbBins1() > data.getNbBins2();
        RunningAlgoBipartiteMaxWeightedMatching runAlgo = new RunningAlgoBipartiteMaxWeightedMatching(data, this);
        if (inv) data = data.invData();
        runAlgo.setTimeStart(timeStart);
        RI resultInstanceAlgo = (createResultInstanceAlgo == null) ? null : createResultInstanceAlgo.apply(runAlgo, limitTime);

        DataBipartiteMaxWeightedMatching finalData = data;
        int[] u = IntStream.range(0, data.getNbBins1()).map(i -> Arrays.stream(finalData.getValueAssociation()[i]).max().getAsInt()).toArray();
        int[] v = new int[data.getNbBins2()];
        int[] p = IntStream.range(0, data.getNbBins2()).map(i -> -1).toArray();
        BijectiveHashMap<Integer, Integer> associations = new BijectiveHashMap<Integer, Integer>();
        int[] labels = IntStream.range(0, data.getNbBins1() + data.getNbBins2()).map(i -> -2).toArray();
        Set<Integer> unchecked = new HashSet<Integer>();
        Set<Integer> priorityUnchecked = new HashSet<Integer>();
        boolean done = false;
        int step = 1;

        runAlgo.setInitTime((float) ((System.currentTimeMillis() - timeStart) / 1000.));
        //System.out.println(Arrays.deepToString(data.getValueAssociation()));
        int i = -1;
        while (!done){
            //System.out.println(step);
            switch (step){
                case 1 :
                    for (int k = 0; k < data.getNbBins1(); k ++)
                        if (!associations.containsKey(k)) {
                            labels[k] = -1;
                            unchecked.add(k);
                            //System.out.println("Label -1 for " + k);
                        }
                    step = 11;
                    break;
                case 11 :
                    if (priorityUnchecked.isEmpty() && unchecked.isEmpty())
                        step = 3;
                    else
                        step = 12;
                    break;
                case 12 :

                    i = (priorityUnchecked.isEmpty() ? unchecked : priorityUnchecked).stream().findFirst().get();
                    //System.out.println("Check i : " + i);
                    (priorityUnchecked.isEmpty() ? unchecked : priorityUnchecked).remove(i);
                    if (i < data.getNbBins1())
                        step = 13;
                    else {
                        step = 14;
                        i -= data.getNbBins1();
                    }
                    break;
                case 13 :
                    for (int j = 0; j < data.getNbBins2(); j ++)
                        if (!associations.contains(i, j) && (p[j] < 0 || u[i] + v[j] - data.getValueAssociation()[i][j] < p[j])) {
                            p[j] = u[i] + v[j] - data.getValueAssociation()[i][j];
                            labels[j + data.getNbBins1()] = i;
                            if (p[j] == 0)
                                priorityUnchecked.add(j + data.getNbBins1());
                            //System.out.println("Update " + j + " with label " + i + ". p[" + j + "] = " + p[j]);
                        }
                    step = 11;
                    break;
                case 14 :
                    if (associations.containsValue(i)) {
                        int j = associations.getKey(i);
                        //System.out.println("Update " + j + " with label " + i + ". Set unchecked.");
                        labels[j] = i;
                        unchecked.add(j);
                        step = 11;
                    }
                    else {
                        step = 2;
                    }
                    break;
                case 2 :
                    int next = i;
                    /*System.out.println("Before : " + associations);
                    System.out.println("Labels : " + Arrays.toString(labels));
                    System.out.println("i : " + i);*/
                    while (next >= 0){
                        int next2 = labels[next + data.getNbBins1()];
                        associations.put(next2, next);
                        next = labels[next2];
                    }
                    //System.out.println("After : " + associations);
                    for (int k = 0; k < data.getNbBins2(); k ++)
                        p[k] = -1;
                    Arrays.fill(labels, -2);
                    unchecked.clear();
                    priorityUnchecked.clear();
                    step = 1;
                    break;
                case 3 :
                    int d = Arrays.stream(p).filter(k -> k > 0).min().orElseGet(() -> -1);
                    //System.out.println("Delta : " + d);
                    if (associations.size() == data.getNbBins1() || d == -1)
                        done = true;
                    else {
                        /*System.out.println("u : " + Arrays.toString(u));
                        System.out.println("v : " + Arrays.toString(v));
                        System.out.println("p : " + Arrays.toString(p));
                        System.out.println("unchecked : " + unchecked);
                        System.out.println("priorityUnchecked : " + priorityUnchecked);*/
                        for (int k = 0; k < data.getNbBins1(); k ++)
                            if (labels[k] != -2)
                                u[k] -= d;
                        for (int k = 0; k < data.getNbBins2(); k ++)
                            if (p[k] == 0)
                                v[k] += d;
                            else
                                if (labels[k + data.getNbBins1()] != -2) {
                                    p[k] -= d;
                                    if (p[k] == 0)
                                        priorityUnchecked.add(k + data.getNbBins1());
                                }
                        /*System.out.println("u : " + Arrays.toString(u));
                        System.out.println("v : " + Arrays.toString(v));
                        System.out.println("p : " + Arrays.toString(p));
                        System.out.println("unchecked : " + unchecked);
                        System.out.println("priorityUnchecked : " + priorityUnchecked);*/
                        step = 11;
                    }
                    break;
            }
        }

        runAlgo.setTimeStop(System.currentTimeMillis());

        BijectiveHashMap<Integer, Integer> finalAssociations = associations;
        int valSol = associations.keySet().stream().mapToInt(k -> finalData.getValueAssociation()[k][finalAssociations.getValue(k)]).sum();
        if (inv) {
            associations = associations.invMap();
        }

        BijectiveHashMap<Integer, Integer> finalAssociations1 = associations;
        int[] sol = IntStream.range(0, inv ? data.getNbBins2() : data.getNbBins1()).map(k -> finalAssociations1.containsKey(k) ? finalAssociations1.getValue(k) : -1).toArray();

        //System.out.println(associations);

        runAlgo.setSolutionFound(true);
        runAlgo.setSolution(sol);
        runAlgo.setValSol(valSol);

        if (resultInstanceAlgo != null) {
            resultInstanceAlgo.addResultSolution(runAlgo);
            resultInstanceAlgo.addFinalsDatas(runAlgo);
        }
        return resultInstanceAlgo;
    }


    @Override
    public String getName() {
        return "AlgoBipartiteMaxWeightedMatching";
    }
}
