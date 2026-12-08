package org.nrabier.algoany.algo_any.utils;

import org.chocosolver.solver.Model;
import org.chocosolver.solver.Solution;
import org.chocosolver.solver.Solver;
import org.chocosolver.solver.variables.IntVar;
import org.nrabier.algoany.algo_any.algo.AlgoPackingMinMoves;
import org.nrabier.algoany.algo_any.algo.RunningAlgoPackingMinMoves;
import org.nrabier.algoany.algo_any.cp.resolution.ChocoStratFromLB;
import org.nrabier.algoany.algo_any.cp.strategy.ChocoStratOptiMoves;
import org.nrabier.algoany.algo_any.data.DataPackingMinMoves;
import org.nrabier.algoany.algo_any.data.data_source.DataSource;
import org.nrabier.algoany.algo_any.data.data_source.DataSourceFixedPackingMinMoves;
import org.nrabier.algoany.algo_any.data.data_source.DataSourcePackingMinMoves;
import org.nrabier.algoany.algo_any.results.Source;
import org.nrabier.algoany.algo_any.results.result_instance_algo.IFuncCreateResultInstanceAlgo;
import org.nrabier.algoany.algo_any.results.result_instance_algo.IFuncCreateResultInstanceAlgoWithPreprocessor;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgo;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgoBuilder;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolutionBipartiteMatching;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolutionMinMoves;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolutionPacking;
import org.nrabier.algoany.algo_any.results.results.AResults;
import org.nrabier.algoany.algo_any.results.results.Results;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class PackingUtils {

    public static int[] itemBinFromOccs(int[][] occs, Map<Integer, List<Integer>> itemsByType, int[] keyItemsByType) {
        int nbItems = itemsByType.keySet().stream().mapToInt(item -> itemsByType.get(item).size()).sum();
        int[] itemToBin = new int[nbItems];
        for (int i = 0; i < itemsByType.size(); i++) {
            int iItemList = 0;
            for (int j = 0; j < occs.length; j++) {
                for  (int k = 0; k < occs[j][i]; k++) {
                    itemToBin[itemsByType.get(keyItemsByType[i]).get(iItemList)] = (j == occs.length - 1) ? -1 : j;
                    iItemList++;
                }
            }
        }
        return itemToBin;
    }

    public static int[] itemBinFromOccsWithWS(int[][] occs, boolean dummy, Map<Integer, List<Integer>> itemsByType, int[] keyItemsByType, int[] itemBinWS) {
        int nbItems = itemsByType.values().stream().mapToInt(List::size).sum();
        int[] itemToBin = IntStream.range(0, nbItems).map(i -> -1).toArray();
        occs = Arrays.stream(occs).map(t -> Arrays.copyOf(t, t.length)).toArray(int[][]::new);
        for (int k = 0; k < keyItemsByType.length; k ++) {
            List<Integer> items = new ArrayList<>(itemsByType.get(keyItemsByType[k]));
            for (int item : itemsByType.get(keyItemsByType[k])) {
                int wsBin = itemBinWS[item];
                if (dummy && wsBin == -1) wsBin = occs.length - 1;
                if (wsBin >= 0 && wsBin < occs.length - 1 && itemBinWS[item] < occs.length - 1 - (dummy ? 1 : 0)) //Take into account case itemBinWS[item] = occs.length - 1 and dummy true.
                    if (occs[wsBin][k] > 0) {
                        occs[wsBin][k] --;
                        itemToBin[item] = dummy && itemBinWS[item] == -1 ? -1 : wsBin;
                        items.remove((Integer) item);
                    }
            }
            int iItem = 0;
            for (int j = 0; j < occs.length; j ++)
                for (int i = 0; i < occs[j][k]; i ++) {
                    itemToBin[items.get(iItem)] = dummy && j == occs.length - 1 ? -1 : j;
                    iItem ++;
                }
        }
        return itemToBin;
    }

    public static int[] itemBinFromOccsBinary(int[][] occs) {
        int nbItems = occs[0].length;
        int[] itemToBin = new int[nbItems];
        for (int i = 0; i < nbItems; i++) {
            boolean found = false;
            for (int j = 0; j < occs.length && !found; j++) {
                if (occs[j][i] == 1) {
                    itemToBin[i] = j;
                    found = true;
                }
            }
        }
        return itemToBin;
    }

    public static int[][] occsFromItemBin(int[] itemBin, int nbBins, boolean dummy, Map<Integer, List<Integer>> itemsByType, int[] keyItemsByType) {
        int[][] occs = new int[nbBins + (dummy ? 1 : 0)][keyItemsByType.length];
        for (int i = 0; i < keyItemsByType.length; i++) {
            if (dummy)
                for (int k : itemsByType.get(keyItemsByType[i])) {
                    if (itemBin[k] < 0 || itemBin[k] >= nbBins)
                        occs[nbBins][i] ++;
                    else
                        occs[itemBin[k]][i] ++;
                }
            else {
                boolean allPlaced = itemsByType.get(keyItemsByType[i]).stream().reduce(true, (b, k) -> b && itemBin[k] >= 0 && itemBin[k] <=nbBins, Boolean::logicalAnd);
                if (allPlaced)
                    for (int k : itemsByType.get(keyItemsByType[i])) {
                        occs[itemBin[k]][i] ++;
                    }
                else
                    throw new UnsupportedOperationException("All items can't be placed and no dummy bin is allowed");//for (int iBin = 0; iBin < nbBins; iBin++) occs[iBin][i] = -1;
            }
        }
        return occs;
    }

    public static int[][] occsFromItemBin(int[] itemBin, int nbBins, boolean dummy) {
        int[][] occs = new int[nbBins + (dummy ? 1 : 0)][itemBin.length];
        for (int i = 0; i < itemBin.length; i++) {
            if (itemBin[i] == -1 || itemBin[i] >= nbBins)
                if (dummy)
                    occs[nbBins][i] ++;
                else
                    for (int iBin = 0; iBin < nbBins; iBin++) occs[iBin][i] = -1;
            else
                occs[itemBin[i]][i] ++;
        }
        return occs;
    }

    public static int costMoves(int[] initStart, int[] itemBin, int[] costItem) {
        return costMoves(initStart, itemBin, costItem, movesBetween(initStart, itemBin, costItem));
    }

    public static int costMoves(int[] initStart, int[] itemBin, int nbBins, int[] costItem) {
        return costMoves(initStart, itemBin, costItem, movesBetween(initStart, itemBin, nbBins, costItem));
    }

    public static int costMoves(int[] initStart, int[] itemBin, int[] costItem, int[] initToNow) {
        return IntStream.range(0, initStart.length).filter(i -> initStart[i] >= 0 && itemBin[i] >= 0).map(i -> initToNow[initStart[i]] == itemBin[i] ? 0 : costItem[i]).sum();
    }

    public static int[] movesBetween(int[] initState, int[] itemBin, int[] costItem) {
        return movesBetween(initState, itemBin, Arrays.stream(initState).max().getAsInt() + 1, costItem);
    }

    /**
     * Calculate the optimal way to map the olds serveurs with the new ones to minimize the cost.
     * @param initState initial state
     * @param itemBin actual state
     * @param nbBins the number of bins in the init state
     * @param costItem the cost to move each item
     * @return the mapping from the initial state to the new state.
     */
    public static int[] movesBetween(int[] initState, int[] itemBin, int nbBins, int[] costItem) {
        Map<Integer, List<Integer>> itemsByBinsInit = regroupByBins(initState);
        itemsByBinsInit.remove(-1);
        //System.out.println("itemsByBins : " +  itemsByBinsInit);
        int[] keysInit = itemsByBinsInit.keySet().stream().mapToInt(i -> i).toArray();
        BijectiveHashMap<Integer, Integer> mapKeysInit =  new BijectiveHashMap<>(IntStream.range(0, keysInit.length).boxed().toList(), Arrays.stream(keysInit).boxed().toList());
        //System.out.println("mapKeysInit : " + mapKeysInit);
        Map<Integer, List<Integer>> itemsByBinsFinal = regroupByBins(itemBin);
        itemsByBinsFinal.remove(-1);
        //System.out.println("itemsByBins : " +  itemsByBinsFinal);
        int[] keysFinal = itemsByBinsFinal.keySet().stream().mapToInt(i -> i).toArray();
        BijectiveHashMap<Integer, Integer> mapKeysFinal =  new BijectiveHashMap<>(IntStream.range(0, keysFinal.length).boxed().toList(), Arrays.stream(keysFinal).boxed().toList());
        //System.out.println("mapKeysFinal : " + mapKeysFinal);
        Set<Integer> fromOrToNotPlaced = IntStream.range(0, initState.length).filter(i -> initState[i] == -1).boxed().collect(Collectors.toSet());
        fromOrToNotPlaced.addAll(IntStream.range(0, itemBin.length).filter(i -> itemBin[i] == -1).boxed().toList());
        //System.out.println("fromOrToNotPlaced: " + fromOrToNotPlaced);
        int[] warmStartReduced = IntStream.range(0, initState.length).filter(i -> !fromOrToNotPlaced.contains(i)).map(i -> mapKeysInit.getKey(initState[i])).toArray();
        int[] itemBinReduced = IntStream.range(0, itemBin.length).filter(i -> !fromOrToNotPlaced.contains(i)).map(i -> mapKeysFinal.getKey(itemBin[i])).toArray();
        int[] costItemReduced = IntStream.range(0, costItem.length).filter(i -> !fromOrToNotPlaced.contains(i)).map(i -> costItem[i]).toArray();
        int[] oldToNewReduced = new int[mapKeysInit.size()];
        //System.out.println("itemBinReduced: " + Arrays.toString(itemBinReduced));
        //System.out.println("warmStartReduced: " + Arrays.toString(warmStartReduced));
        if (keysInit.length <= keysFinal.length) {
            int[] warmStartAssociation = IntStream.range(0, mapKeysInit.size()).map(mapKeysInit::getValue).map(k -> mapKeysFinal.containsValue(k) ? mapKeysFinal.getKey(k) : -1).toArray();
            oldToNewReduced = modelMovesBetween(warmStartReduced, mapKeysInit.size(), itemBinReduced, mapKeysFinal.size(), costItemReduced, warmStartAssociation);
        }
        else {
            int[] warmStartAssociation = IntStream.range(0, mapKeysFinal.size()).map(mapKeysFinal::getValue).map(k -> mapKeysInit.containsValue(k) ? mapKeysInit.getKey(k) : -1).toArray();
            //System.out.println("warmStartAssociation : " + Arrays.toString(warmStartAssociation));
            int[] newToOldReduced = modelMovesBetween(itemBinReduced, mapKeysFinal.size(), warmStartReduced, mapKeysInit.size(), costItemReduced, warmStartAssociation);
            Arrays.fill(oldToNewReduced, -1);
            for (int i = 0; i < newToOldReduced.length; i ++) oldToNewReduced[newToOldReduced[i]] = i;
        }

        int[] finalOldToNewReduced = oldToNewReduced;
        //System.out.println("finalOldToNewReduced : " + Arrays.toString(finalOldToNewReduced));
        return IntStream.range(0, nbBins).map(i -> mapKeysInit.containsValue(i) && finalOldToNewReduced[mapKeysInit.getKey(i)] >= 0 ? mapKeysFinal.getValue(finalOldToNewReduced[mapKeysInit.getKey(i)]) : -1).toArray();
    }


    public static <R extends AResults<R, RI>, RI extends ResultInstanceAlgo<DataPackingMinMoves, ? extends ResultSolutionMinMoves, RunningAlgoPackingMinMoves>> AResults<?, RI> solveCostMoves(DataSource<? extends DataPackingMinMoves> dataSource) {
        AlgoPackingMinMoves algo = new AlgoPackingMinMoves();
        //DataSourceFixedPackingMinMoves dataSource = new DataSourcePackingMinMoves(initPacking, nbBins, actualPacking, costMoveItems, "DataMinMoves");
        DataPackingMinMoves data = dataSource.readDatas().getFirst();

        R results = (R) new Results<RI>("Results-Tests");
        IFuncCreateResultInstanceAlgoWithPreprocessor<RunningAlgoPackingMinMoves, RI> funcCreateResultInstanceAlgo = ((rA, lT, pP) -> (RI) ResultInstanceAlgoBuilder.buildResultInstanceAlgo(ResultInstanceAlgo.class, ResultSolutionMinMoves.class, rA, lT, null, pP));
        algo.solveData(data, null, null, results, funcCreateResultInstanceAlgo, null);

        return results;
    }

    public static Map<Integer, List<Integer>> regroupByBins(int[] itemBin) {
        Map<Integer, List<Integer>> itemsByBins = new HashMap<>();
        for (int i = 0; i < itemBin.length; i++) {
            itemsByBins.computeIfAbsent(itemBin[i], k -> new ArrayList<Integer>()).add(i);
        }
        return itemsByBins;
    }

    /**
     * Needs nbBins1 <= nbBins2.
     * @param itemBin1
     * @param nbBins1
     * @param itemBin2
     * @param nbBins2
     * @param costItem
     * @return
     */
    private static int[] modelMovesBetween(int[] itemBin1, int nbBins1, int[] itemBin2, int nbBins2, int[] costItem, int[] warmStartAssociation) {
        if (nbBins1 == 0) return new int[0];
        Model model = new Model();
        Solver solver = model.getSolver();

        IntVar[] association = model.intVarArray("association", nbBins1, 0, nbBins2 - 1);
        //System.out.println("association: " + Arrays.toString(association));
        //System.out.println("itemBin1: " + Arrays.toString(itemBin1));
        IntVar[] moved = new IntVar[costItem.length];
        model.allDifferent(association).post();
        for (int i = 0; i < costItem.length; i++) {
            moved[i] = model.arithm(model.element("associationOldBinOfItem[" + i + "]", association, model.intVar(itemBin1[i]), 0), "!=", model.intVar(itemBin2[i])).reify();
        }
        IntVar totalCost = model.intVar("totalCost", 0, Arrays.stream(costItem).sum());
        model.scalar(moved, costItem, "=",  totalCost).post();

        /*for (int i = 0; i < warmStartAssociation.length; i++)
            solver.addHint(association[i], warmStartAssociation[i]);*/

        int[][] avoidedCosts = new int[nbBins1][nbBins2];
        for (int i = 0; i < itemBin1.length; i++) avoidedCosts[itemBin1[i]][itemBin2[i]] += costItem[i];

        int lb = 0;
        for (int i = 0; i < nbBins1; i++) {
            lb += Arrays.stream(avoidedCosts[i]).sum() - Arrays.stream(avoidedCosts[i]).max().getAsInt();
        }
        //System.out.println("lb: " + lb);

        totalCost.ge(lb).post();

        //System.out.println("totalCost: " + totalCost);

        //System.out.println("avoidedCosts: " + Arrays.deepToString(avoidedCosts));

        solver.setSearch(new ChocoStratOptiMoves(association, avoidedCosts));
        //solver.setSearch(new ChocoStratFromLB(totalCost), Search.activityBasedSearch(association));
        //solver.setSearch(Search.activityBasedSearch(association));
        //solver.setObjectiveManager(ObjectiveFactory.makeObjectiveManager(totalCost, ResolutionPolicy.MINIMIZE));
        //solver.setDDS(nbBins1 * nbBins2);
        //solver.setLNS(INeighborFactory.random(association));
        //solver.showDecisions();
        //solver.showContradiction();
        //solver.showSolutions();
        solver.showShortStatistics();
        solver.limitTime(1000);
        Solution solution = solver.findOptimalSolution(totalCost, false);
        //Solution solution = solver.findSolution();
        return IntStream.range(0, nbBins1).map(i -> solution.getIntVal(association[i])).toArray();
    }
}
