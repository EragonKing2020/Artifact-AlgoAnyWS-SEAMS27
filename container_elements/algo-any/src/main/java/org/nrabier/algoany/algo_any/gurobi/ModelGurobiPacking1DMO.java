package org.nrabier.algoany.algo_any.gurobi;

import com.gurobi.gurobi.GRB;
import com.gurobi.gurobi.GRBException;
import com.gurobi.gurobi.GRBLinExpr;
import com.gurobi.gurobi.GRBVar;
import org.chocosolver.util.tools.ArrayUtils;
import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolutionPacking;
import org.nrabier.algoany.algo_any.utils.GurobiUtils;
import org.nrabier.algoany.algo_any.utils.PackingUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

public abstract class ModelGurobiPacking1DMO<D extends DataBinPacking1D, WS extends ResultSolutionPacking> extends ModelGurobiPacking1D<D, WS> {
    protected GRBVar[][] nbOccs;
    protected Map<Integer, List<Integer>> itemsByType;
    protected int[] keysItemsByType;
    protected int[] sizesItemsOccs;

    public ModelGurobiPacking1DMO(D data, boolean dummyBin, Map<Integer, List<Integer>> itemsByType) {
        super();
        setParamsObj(data, dummyBin, itemsByType);
        buildModel();
    }

    protected void setParamsObj(D data, boolean dummyBin, Map<Integer, List<Integer>> itemsByType) {
        super.setParamsObj(data, dummyBin);
        this.itemsByType = itemsByType;
        keysItemsByType = itemsByType.keySet().stream().mapToInt(Integer::intValue).toArray();
        sizesItemsOccs = IntStream.of(keysItemsByType).map(k -> getData().getSizesItems()[itemsByType.get(k).getFirst()]).toArray();
    }

    protected void initialiseVars() {
        double[][] lbs = new double[this.getNbBinsWithDummy()][this.getNbTypesItems()];
        double[] ubOccs = IntStream.of(keysItemsByType).mapToDouble(k -> itemsByType.get(k).size()).toArray();
        double[][] ubs = IntStream.range(0, this.getNbBinsWithDummy()).mapToObj(j -> ubOccs).toArray(double[][]::new);
        nbOccs = GurobiUtils.addVarMatrix(model, this.getNbBinsWithDummy(), this.getNbTypesItems(), lbs, ubs, GRB.INTEGER, "BinHaveItem");
    }

    protected void setConstraintCapacity() {
        try {
            //System.out.println("Constraint Capacities");
            for (int j = 0; j < data.getNbBins(); j ++) {
                GRBLinExpr expr = new GRBLinExpr();
                expr.addTerms(IntStream.of(sizesItemsOccs).mapToDouble(k -> k).toArray(), nbOccs[j]);
                //System.out.println(j + " : " + Arrays.toString(sizesItemsOccs));
                //System.out.println(j + " : " + data.getCapacitiesBins()[j]);
                model.addConstr(expr, GRB.LESS_EQUAL, data.getCapacitiesBins()[j], "Capacity bin " + j);
            }
        } catch (GRBException e) {
            throw new RuntimeException(e);
        }
    }

    protected void setConstraintUnicity() {
        try {
            //System.out.println("Constraint Unicity");
            //System.out.println("itemsByType : " + itemsByType);
            //System.out.println("Keys : " + Arrays.toString(keysItemsByType));
            for (int i = 0; i < getNbTypesItems(); i ++) {
                    GRBLinExpr expr = new GRBLinExpr();
                    expr.addTerms(IntStream.range(0, this.getNbBinsWithDummy()).mapToDouble(k -> 1.0).toArray(), ArrayUtils.getColumn(nbOccs, i));
                    //System.out.println(i + " : " + itemsByType.get(keysItemsByType[i]).size());
                    model.addConstr(expr, GRB.EQUAL, itemsByType.get(keysItemsByType[i]).size(), "Occs Item " + i);
            }
        } catch (GRBException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void setWarmStart(WS warmStart) {
        System.out.println("Warm Start ?");
        if (warmStart == null) return;
        int[][] occsWS = PackingUtils.occsFromItemBin(warmStart.getItemBin(), data.getNbBins(), true, itemsByType, keysItemsByType);
        for (int j = 0; j < this.getNbBinsWithDummy() - 1; j ++)
            for (int i = 0; i < this.getNbTypesItems(); i ++) {
                try {
                    nbOccs[j][i].set(GRB.DoubleAttr.Start, occsWS[j][i]);
                } catch (GRBException e) {
                    throw new RuntimeException(e);
                }
            }
        System.out.println("Warm Start !");
    }

    public int getNbTypesItems() {
        return keysItemsByType.length;
    }
}
