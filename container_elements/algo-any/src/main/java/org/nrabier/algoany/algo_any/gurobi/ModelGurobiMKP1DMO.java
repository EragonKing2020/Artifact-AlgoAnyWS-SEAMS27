package org.nrabier.algoany.algo_any.gurobi;

import com.gurobi.gurobi.*;
import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.data.DataMultiKnapsack1D;
import org.nrabier.algoany.algo_any.data.MKPUB;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolutionPacking;
import org.nrabier.algoany.algo_any.utils.GurobiUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

public class ModelGurobiMKP1DMO<D extends DataMultiKnapsack1D, WS extends ResultSolutionPacking> extends ModelGurobiPacking1DMO<D, WS> {
    protected int[] valuesItemsOccs;

    public ModelGurobiMKP1DMO(D data) {
        super(data, true, data.getItemsGroupedByType());
    }

    @Override
    protected void setParamsObj(D data, boolean dummyBin, Map<Integer, List<Integer>> itemsByType) {
        super.setParamsObj(data, dummyBin, itemsByType);
        valuesItemsOccs = IntStream.of(keysItemsByType).map(k -> getData().getValuesItems()[itemsByType.get(k).getFirst()]).toArray();
    }

    @Override
    protected GRBExpr objectiveExpr() throws GRBException {
        //System.out.println("Objective !");
        GRBLinExpr valInDummy = new GRBLinExpr();
        valInDummy.addTerms(IntStream.of(valuesItemsOccs).mapToDouble(p -> p).toArray(),nbOccs[nbOccs.length - 1]);
        GRBLinExpr[] occsInBins = IntStream.range(0, this.getNbTypesItems()).mapToObj(i -> {
            GRBLinExpr occsI = new GRBLinExpr();
            try {
                occsI.addTerms(IntStream.range(0, data.getNbBins()).mapToDouble(p -> 1).toArray(), IntStream.range(0, data.getNbBins()).mapToObj(j -> nbOccs[j][i]).toArray(GRBVar[]::new));
                //System.out.println(i + " : " + Arrays.toString(IntStream.range(0, data.getNbBins()).mapToDouble(p -> 1).toArray()));

            } catch (GRBException e) {
                throw new RuntimeException(e);
            }
            return occsI;
        }).toArray(GRBLinExpr[]::new);
        GRBLinExpr valInBins = new GRBLinExpr();
        for (int i = 0; i < this.getNbTypesItems(); i ++)
            valInBins.multAdd(valuesItemsOccs[i], occsInBins[i]);
        GRBLinExpr totLessDummy = new GRBLinExpr();
        totLessDummy.multAdd(-1, valInDummy);
        totLessDummy.addConstant(IntStream.range(0, this.getNbTypesItems()).map(i -> valuesItemsOccs[i] * itemsByType.get(keysItemsByType[i]).size()).sum());
        model.addConstr(valInBins, GRB.EQUAL, totLessDummy, "val dummy and bins");
        model.addConstr(valInBins, GRB.LESS_EQUAL, MKPUB.getUBMax(getData()), "calculated UB");
        //System.out.println(valInBins);
        //System.out.println(model.getObjective());
        //model.setObjective(totLessDummy);
        //model.addConstr(valInBins, GRB.GREATER_EQUAL, 38998, "Voilà");
        return valInBins;
    }

    @Override
    public boolean maximizeOptimisation() {
        return true;
    }

}
