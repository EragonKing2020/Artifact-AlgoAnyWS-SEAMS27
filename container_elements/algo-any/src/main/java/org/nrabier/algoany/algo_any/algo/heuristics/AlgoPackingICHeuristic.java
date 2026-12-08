package org.nrabier.algoany.algo_any.algo.heuristics;

import org.nrabier.algoany.algo_any.config.heuristics.ConfigAlgoPackingICHeuristic;
import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.heuristics.packing.*;
import org.nrabier.algoany.algo_any.limit_time.LimitTime;
import org.nrabier.algoany.algo_any.results.result_instance_algo.IFuncCreateResultInstanceAlgo;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgo;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolutionPacking;
import org.nrabier.algoany.algo_any.utils.Permutation;

import java.util.Arrays;
import java.util.function.Supplier;
import java.util.stream.IntStream;

public class AlgoPackingICHeuristic<D extends DataBinPacking1D, WS extends ResultSolutionPacking> extends AlgoHeuristic<D, WS, RunningAlgoPackingICHeuristic<D, WS>, AlgoPackingICHeuristic<D, WS>> {
    Supplier<? extends IPackingSelectorItem<? super D>> itemSelectorProvider;
    Supplier<? extends IPackingSelectorBin<? super D>> binSelectorProvider;
    IPackingProblem<? super D> packingProblem;


    public AlgoPackingICHeuristic(ConfigAlgoPackingICHeuristic configAlgo) {
        super(configAlgo);
        this.itemSelectorProvider = () -> PackingSelectorItemBuilder.build((Class<? extends IPackingSelectorItem<? super D>>) configAlgo.itemSelectorType());
        this.binSelectorProvider = () -> PackingSelectorBinBuilder.build((Class<? extends IPackingSelectorBin<? super D>>) configAlgo.binSelectorType());
        this.packingProblem = PackingProblemBuilder.build((Class<? extends IPackingProblem<? super D>>) configAlgo.packingProblemType());
    }

    public AlgoPackingICHeuristic(Class<? extends IPackingSelectorItem<? super D>> itemSelectorClass, Class<? extends IPackingSelectorBin<? super D>> binSelectorClass, Class<? extends IPackingProblem<? super D>> packingProblemClass) {
        super(null);
        this.itemSelectorProvider = () -> PackingSelectorItemBuilder.build(itemSelectorClass);
        this.binSelectorProvider = () -> PackingSelectorBinBuilder.build(binSelectorClass);
        this.packingProblem = PackingProblemBuilder.build(packingProblemClass);
    }

    @Override
    protected <RI extends ResultInstanceAlgo<D, ? extends ResultSolution, RunningAlgoPackingICHeuristic<D, WS>>> RI solveSingleData(D data, LimitTime limitTime, WS warmStart, IFuncCreateResultInstanceAlgo<? super RunningAlgoPackingICHeuristic<D, WS>, RI> createResultInstanceAlgo) {
        long initTime = System.currentTimeMillis();
        IPackingSelectorItem<? super D> itemSelector = itemSelectorProvider.get();
        IPackingSelectorBin<? super D> binSelector = binSelectorProvider.get();
        RunningAlgoPackingICHeuristic<D, WS> runAlgo = new RunningAlgoPackingICHeuristic<>(data, this, warmStart);
        RI resultInstanceAlgo = (createResultInstanceAlgo == null) ? null : createResultInstanceAlgo.apply(runAlgo, limitTime);
        int[] itemBins = IntStream.range(0, data.getNbItems()).map(i -> -2).toArray();
        int[] remainingCapaBins = Arrays.copyOf(data.getCapacitiesBins(), data.getNbBins());
        Permutation permRemainingCapa = new Permutation(data.getPermCapas());
        itemSelector.init(data);
        binSelector.init(data);

        long startTime = System.currentTimeMillis();
        for (int i = 0; i < data.getNbItems(); i ++) {
            /*System.out.println("Loop " + i);
            System.out.println("Remaining Capa : " + Arrays.toString(permRemainingCapa.getSortedTbl(remainingCapaBins)));
            System.out.println("Perm remaining Capa : " + Arrays.toString(permRemainingCapa.getSortedToUnsorted()));
            System.out.println("itemBins : " + Arrays.toString(itemBins));*/
            int item = itemSelector.getItem(itemBins, remainingCapaBins, permRemainingCapa, -2);
            /*System.out.println("Item : " + item);
            System.out.println("Size Item : " + data.getSizesItems()[i]);*/
            if (item < 0 || item >= data.getNbItems()) {
                //System.out.println("Sortie !");
                break;
            }
            int bin = binSelector.getBin(itemBins, remainingCapaBins, permRemainingCapa, item);
            //System.out.println("Bin : " + bin);
            itemBins[item] = bin;
            if (bin >= 0 && bin < data.getNbBins()) {
                remainingCapaBins[bin] -= data.getSizesItems()[item];
                int indexSortedBin = permRemainingCapa.getSorted(bin);
                for (; indexSortedBin < data.getNbBins() - 1 && remainingCapaBins[bin] < remainingCapaBins[permRemainingCapa.getUnsorted(indexSortedBin + 1)] ; indexSortedBin ++)
                    permRemainingCapa.put(permRemainingCapa.getUnsorted(indexSortedBin + 1), indexSortedBin);
                permRemainingCapa.put(bin, indexSortedBin);
            }
        }
        long stopTime = System.currentTimeMillis();
        for (int i = 0; i < data.getNbItems(); i ++)
            if (itemBins[i] < -1 || itemBins[i] >= data.getNbBins())
                itemBins[i] = -1;
        runAlgo.setInitTime((float) ((startTime - initTime)/1000.));
        float timeRunning = (float) ((stopTime - startTime) / 1000.);
        int valueSol = packingProblem.getValueSolution(data, itemBins);
        runAlgo.setSolutionFound(true);
        runAlgo.setOptimalityProven(false);
        runAlgo.setTimeToBestSolution(timeRunning);
        runAlgo.setTotalTimeRunning(timeRunning);
        runAlgo.setBestValueFound(valueSol);
        runAlgo.setActualTimeRunning(timeRunning);
        runAlgo.setActualValueSol(valueSol);
        runAlgo.setItemBinSol(itemBins);
        resultInstanceAlgo.addResultSolution(runAlgo);
        resultInstanceAlgo.addFinalsDatas(runAlgo);
        return resultInstanceAlgo;
    }

    @Override
    public String getName() {
        return "";
    }
}
