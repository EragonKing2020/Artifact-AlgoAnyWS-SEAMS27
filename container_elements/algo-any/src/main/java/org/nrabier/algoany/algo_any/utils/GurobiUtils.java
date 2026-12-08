package org.nrabier.algoany.algo_any.utils;

import com.gurobi.gurobi.GRBException;
import com.gurobi.gurobi.GRBModel;
import com.gurobi.gurobi.GRBVar;

import java.util.stream.IntStream;

public class GurobiUtils {
    public static GRBVar[][] addVarMatrix(GRBModel model, int dim1, int dim2, double lb, double ub, char type, String name) {
        return IntStream.range(0, dim1).mapToObj(i -> IntStream.range(0, dim2).mapToObj(j ->
                GurobiUtils.addVar(model, lb, ub, type, name + "[" + i + "," + j + "]")
        ).toArray(GRBVar[]::new)).toArray(GRBVar[][]::new);
    }

    public static GRBVar[][] addVarMatrix(GRBModel model, int dim1, int dim2, double[][] lb, double[][] ub, char type, String name) {
        return IntStream.range(0, dim1).mapToObj(i -> IntStream.range(0, dim2).mapToObj(j ->
                GurobiUtils.addVar(model, lb[i][j], ub[i][j], type, name + "[" + i + "," + j + "]")
        ).toArray(GRBVar[]::new)).toArray(GRBVar[][]::new);
    }

    public static GRBVar addVar(GRBModel model, double lb, double ub, char type, String name) {
        try {
            return model.addVar(lb, ub, 0.0, type, name);
        } catch (GRBException e) {
            throw new RuntimeException(e);
        }
    }
}
