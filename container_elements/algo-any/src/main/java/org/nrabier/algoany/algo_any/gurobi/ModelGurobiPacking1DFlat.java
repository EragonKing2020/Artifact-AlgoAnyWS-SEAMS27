package org.nrabier.algoany.algo_any.gurobi;

import com.gurobi.gurobi.GRB;
import com.gurobi.gurobi.GRBException;
import com.gurobi.gurobi.GRBLinExpr;
import com.gurobi.gurobi.GRBVar;
import org.chocosolver.util.tools.ArrayUtils;
import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolutionPacking;
import org.nrabier.algoany.algo_any.utils.GurobiUtils;
import org.nrabier.algoany.algo_any.utils.PackingUtils;

import java.util.stream.IntStream;

public abstract class ModelGurobiPacking1DFlat<D extends DataBinPacking1D, WS extends ResultSolutionPacking> extends ModelGurobiPacking1D<D, WS> {
    protected GRBVar[][] binHaveItem;

    public ModelGurobiPacking1DFlat(D data) {
        super(data, false);
    }

    protected void initialiseVars() {
        binHaveItem = GurobiUtils.addVarMatrix(model, this.getNbBinsWithDummy(), data.getNbItems(), 0.0, 1.0, GRB.BINARY, "BinHaveItem");
    }

    protected void setConstraintCapacity() {
        try {
            for (int j = 0; j < this.getNbBinsWithDummy(); j ++) {
                GRBLinExpr expr = new GRBLinExpr();
                expr.addTerms(IntStream.of(data.getSizesItems()).mapToDouble(k -> k).toArray(), binHaveItem[j]);
                model.addConstr(expr, GRB.LESS_EQUAL, data.getCapacitiesBins()[j], "Capacity bin " + j);
            }
        } catch (GRBException e) {
            throw new RuntimeException(e);
        }
    }

    protected void setConstraintUnicity() {
        try {
            for (int i = 0; i < data.getNbItems(); i ++) {
                    GRBLinExpr expr = new GRBLinExpr();
                    expr.addTerms(IntStream.range(0, this.getNbBinsWithDummy()).mapToDouble(k -> 1.0).toArray(), ArrayUtils.getColumn(binHaveItem, i));
                    model.addConstr(expr, GRB.EQUAL, 1, "Unicity Item " + i);
            }
        } catch (GRBException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void setWarmStart(WS warmStart) {
        if (warmStart == null) return;
        int[][] occsWS = PackingUtils.occsFromItemBin(warmStart.getItemBin(), data.getNbBins(), true);
        for (int j = 0; j < this.getNbBinsWithDummy(); j ++)
            for (int i = 0; i < data.getNbItems(); i ++) {
                try {
                    binHaveItem[j][i].set(GRB.DoubleAttr.Start, occsWS[j][i]);
                } catch (GRBException e) {
                    throw new RuntimeException(e);
                }
            }
    }
}
