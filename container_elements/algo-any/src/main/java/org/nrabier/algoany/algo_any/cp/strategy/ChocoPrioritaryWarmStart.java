package org.nrabier.algoany.algo_any.cp.strategy;

import org.chocosolver.memory.IStateInt;
import org.chocosolver.solver.Solver;
import org.chocosolver.solver.search.loop.monitors.IMonitorSolution;
import org.chocosolver.solver.search.strategy.assignments.DecisionOperatorFactory;
import org.chocosolver.solver.search.strategy.decision.Decision;
import org.chocosolver.solver.search.strategy.decision.IntDecision;
import org.chocosolver.solver.search.strategy.strategy.AbstractStrategy;
import org.chocosolver.solver.variables.IntVar;
import org.chocosolver.solver.variables.Variable;
import org.chocosolver.util.PoolManager;

import java.util.ArrayList;
import java.util.List;

public class ChocoPrioritaryWarmStart extends AbstractStrategy<Variable> implements IMonitorSolution {
    // enables to recycle decision objects (good practice)
    protected PoolManager<IntDecision> pool = new PoolManager<IntDecision>();

    private AbstractStrategy<Variable> mainStrategy;

    protected Solver solver;

    protected List<IntVar> orderVarAdded = new ArrayList<>();
    protected List<Integer> orderValueAdded = new ArrayList<>();
    protected long solCount;

    protected IStateInt iVarSearch;

    public ChocoPrioritaryWarmStart(Solver solver) {
        super(new Variable[]{});
        this.solver = solver;
        this.iVarSearch = solver.getEnvironment().makeInt(0);
    }

    public AbstractStrategy<Variable> getStrategy() {
        return mainStrategy;
    }

    public void setStrategy(AbstractStrategy<Variable> mainStrategy) {
        this.mainStrategy = mainStrategy;
    }

    @Override
    public boolean init() {
        if (!solver.getSearchMonitors().contains(this)) {
            solver.plugMonitor(this);
        }
        return this.mainStrategy.init();
    }

    @Override
    public void remove() {
        this.mainStrategy.remove();
        if (solver.getSearchMonitors().contains(this)) {
            solver.unplugMonitor(this);
        }
    }

    public void addHint(IntVar var, int o) {
        if (var.isAConstant()) return;
        orderVarAdded.add(var);
        orderValueAdded.add(o);
    }

    public void clearHints() {
        orderVarAdded.clear();
        orderValueAdded.clear();
    }

    @SuppressWarnings({"rawtypes"})
    @Override
    public Decision getDecision() {
        IntDecision d = pool.getE();
        if(d==null) d = new IntDecision(pool);
        if (this.solCount < 1)
            while (iVarSearch.get() < orderVarAdded.size()) {
                IntVar var = orderVarAdded.get(iVarSearch.get());
                int value = orderValueAdded.get(iVarSearch.get());
                if (!var.isInstantiated() && var.contains(value)) {
                    d.set(var, value, DecisionOperatorFactory.makeIntEq());
                    return d;
                }
                iVarSearch.add(1);
            }
        return getStrategy().getDecision();
    }

    @Override
    public void onSolution() {
        this.solCount++;
    }

    @Override
    public Variable[] getVariables() {
        return mainStrategy.getVariables();
    }
}
