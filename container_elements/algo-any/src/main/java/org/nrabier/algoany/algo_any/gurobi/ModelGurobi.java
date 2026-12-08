package org.nrabier.algoany.algo_any.gurobi;

import com.gurobi.gurobi.*;
import org.nrabier.algoany.algo_any.algo.RunningAlgoGurobi;
import org.nrabier.algoany.algo_any.data.Data;
import org.nrabier.algoany.algo_any.limit_time.LimitTime;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;

public abstract class ModelGurobi<D extends Data, WS extends ResultSolution> {
    protected D data;
    protected GRBEnv env;
    protected GRBModel model;

    public ModelGurobi() {}

    public ModelGurobi(D data) {
        setParamsObj(data);
        buildModel();
    }

    protected void setParamsObj(D data) {
        this.data = data;
        try {
            this.env = new GRBEnv(true);
            env.set(GRB.IntParam.ThreadLimit, 1);
            //env.set(GRB.DoubleParam.OptimalityTol, 1e-9);
            //env.set(GRB.DoubleParam.FeasibilityTol, 1e-9);
            //env.set(GRB.DoubleParam.IntFeasTol, 1e-9);
            env.set(GRB.DoubleParam.MIPGap, 0);
            env.set(GRB.IntParam.Seed, 0);
            env.start();
            this.model = new GRBModel(env);
        } catch (GRBException e) {
            throw new RuntimeException(e);
        }
    }
    
    protected void buildModel() {
        try {
            initialiseVars();
            setConstraints();
            model.setObjective(objectiveExpr(), this.maximizeOptimisation() ? GRB.MAXIMIZE : GRB.MINIMIZE);
    } catch (GRBException e) {
        throw new RuntimeException(e);
    }
    }

    protected abstract void initialiseVars() throws GRBException;

    protected abstract void setConstraints() throws GRBException;

    protected abstract GRBExpr objectiveExpr() throws GRBException;

    public void solve(RunningAlgoGurobi<? super D, ? super WS, ?> runAlgo, LimitTime limitTime) {
        try {
            if (limitTime != null) model.set(GRB.DoubleParam.TimeLimit, limitTime.getLimitTimeSeconds(data));
            model.optimize();
            System.out.println("Status : " + model.get(GRB.IntAttr.Status));
            //TODO CallBack solutions !!!!
        } catch (GRBException e) {
            throw new RuntimeException(e);
        }
    }

    public D getData() {
        return data;
    }

    public GRBEnv getEnv() {
        return env;
    }

    public GRBModel getModel() {
        return model;
    }

    public GRBExpr getObjective() throws GRBException {
        return model.getObjective();
    }

    public abstract boolean maximizeOptimisation();

    public String getName() {
        return this.getClass().getSimpleName();
    }

    public abstract void setWarmStart(WS warmStart);
}
