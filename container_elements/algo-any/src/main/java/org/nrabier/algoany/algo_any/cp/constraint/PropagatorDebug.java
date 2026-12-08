package org.nrabier.algoany.algo_any.cp.constraint;

import org.chocosolver.solver.constraints.Propagator;
import org.chocosolver.solver.exception.ContradictionException;
import org.chocosolver.solver.search.loop.monitors.*;
import org.chocosolver.solver.variables.Variable;
import org.chocosolver.util.ESat;

import java.util.Arrays;

public class PropagatorDebug extends Propagator<Variable> implements IMonitorOpenNode, IMonitorUpBranch, IMonitorDownBranch, IMonitorClose, IMonitorContradiction, IMonitorRestart {

    public PropagatorDebug(Variable[] vars) {
        super(vars);
        vars[0].getModel().getSolver().plugMonitor(this);
    }

    @Override
    public void propagate(int evtmask) throws ContradictionException {
        System.out.println("propagate");
    }

    @Override
    public ESat isEntailed() {
        return ESat.TRUE;
    }

    @Override
    public void beforeDownBranch(boolean left) {
        System.out.println("beforeDownBranch : " + left);
    }

    @Override
    public void afterDownBranch(boolean left) {
        System.out.println("afterDownBranch : " + left);
    }

    @Override
    public void beforeUpBranch(){
        System.out.println("beforeUpBranch");
    }

    @Override
    public void afterUpBranch(){
        System.out.println("afterUpBranch");
    }

    @Override
    public void beforeOpenNode() {
        System.out.println("beforeOpenNode");
        //System.out.println(Arrays.deepToString(vars));
    }
    @Override
    public void afterOpenNode() {
        System.out.println("afterOpenNode");
    }

    @Override
    public void beforeClose(){
        System.out.println("beforeClose");
    }

    @Override
    public void afterClose() {
        System.out.println("afterClose");
    }

    @Override
    public void onContradiction(ContradictionException cex) {
        System.out.println("onContradiction : " + cex);
    }

    @Override
    public void beforeRestart(){
        System.out.println("beforeRestart");
    }

    @Override
    public void afterRestart() {
        System.out.println("afterRestart");
    }
}
