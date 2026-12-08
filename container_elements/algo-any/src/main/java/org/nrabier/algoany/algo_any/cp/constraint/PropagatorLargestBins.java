package org.nrabier.algoany.algo_any.cp.constraint;

import org.chocosolver.solver.constraints.Propagator;
import org.chocosolver.solver.constraints.PropagatorPriority;
import org.chocosolver.solver.exception.ContradictionException;
import org.chocosolver.solver.variables.IntVar;
import org.chocosolver.solver.variables.events.IntEventType;
import org.chocosolver.util.ESat;
import org.nrabier.algoany.algo_any.cp.model.ModelBinPacking1D;

/**
 * Propagator to ensure that if at most k bins can be used, then if we have a total of n bins, n - k bins will be forced to be empty.
 * @author Nathan RABIER
 *
 */
public class PropagatorLargestBins extends Propagator<IntVar> {
	ModelBinPacking1D bpModel;
	
	public PropagatorLargestBins(ModelBinPacking1D bpModel) {
		super(new IntVar[] {bpModel.getObjectiveVar()}, PropagatorPriority.UNARY, true);
		this.bpModel = bpModel;
	}
	
	@Override
    public int getPropagationConditions(int vIdx) {
        return IntEventType.upperBoundAndInst();
    }

	@Override
	public void propagate(int evtmask) throws ContradictionException {
		// Do nothing (not called);
	}
	
	@Override
    public void propagate(int idxVarInProp, int mask) throws ContradictionException {
		int ub = vars[0].getUB();
		IntVar[] loads = bpModel.getData().getPermCapas().getSortedTbl(bpModel.getBinLoads());
		int nbInstantiated = 0;
        for (int i = loads.length - 1; nbInstantiated < loads.length - ub && i >= 0; i --) {
        	if (loads[i].contains(0)) {
        		loads[i].instantiateTo(0, this);
        		nbInstantiated ++;
        	}
    	}
        if (nbInstantiated < loads.length - ub) throw (new ContradictionException()).set(this, vars[0], "The upper bound on nbBins is lower than the number of non-empty bins");
	}
	
	@Override
	public ESat isEntailed() {
		int ub = vars[0].getUB();
		IntVar[] loads = bpModel.getData().getPermCapas().getSortedTbl(bpModel.getBinLoads());
		int nbInstantiated = 0;
        for (int i = loads.length - 1; i >= 0; i --) {
        	if (loads[i].isInstantiatedTo(0)) {
        		nbInstantiated ++;
        	}
        }
        if (nbInstantiated < loads.length - ub) return ESat.FALSE;
		return ESat.TRUE;
	}

}
