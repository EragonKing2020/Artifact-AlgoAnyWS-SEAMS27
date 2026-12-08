package org.nrabier.algoany.algo_any.cp.constraint;

import org.chocosolver.solver.constraints.Propagator;
import org.chocosolver.solver.constraints.PropagatorPriority;
import org.chocosolver.solver.exception.ContradictionException;
import org.chocosolver.solver.variables.IntVar;
import org.chocosolver.solver.variables.events.IntEventType;
import org.chocosolver.util.ESat;
import org.chocosolver.util.tools.ArrayUtils;
import org.nrabier.algoany.algo_any.cp.model.ModelBinPacking1D;

/**
 * Propagator to ensure that if at most k bins can be used, then if we have a total of n bins, n - k bins will be forced to be empty.
 * @author Nathan RABIER
 *
 */
public class PropagatorOccsToOrdered extends Propagator<IntVar> {
    IntVar[] itemBinOrdered;
    IntVar[] occs;
    int offset;

	public PropagatorOccsToOrdered(IntVar[] itemBinOrdered, IntVar[] occs, int offset) {
		super(ArrayUtils.concat(itemBinOrdered, occs), PropagatorPriority.LINEAR, false);
        this.itemBinOrdered = itemBinOrdered;
        this.occs = occs;
        this.offset = offset;
	}
	
	@Override
    public int getPropagationConditions(int vIdx) {
        return IntEventType.ALL_EVENTS;
    }

	@Override
	public void propagate(int evtmask) throws ContradictionException {
        propagateFromBeginning();
        propagateFromEnding();
	}

    protected void propagateFromBeginning() throws ContradictionException {
        int sumLB = 0;
        int sumUB = 0;
        for (int j = 0; j < occs.length; j++) {
            if (occs[j].getLB() > 0) {
                if (sumLB +  occs[j].getUB() > itemBinOrdered.length) throw new ContradictionException().set(this, occs[j], "The sum of the lower bounds of occurrences is greater than the number of variables.");
                for (int i = sumLB; i < sumLB + occs[j].getLB(); i++) {
                    if (itemBinOrdered[i].getUB() > j + offset)
                        itemBinOrdered[i].updateUpperBound(j + offset, this);
                }
                sumLB += occs[j].getLB();
            }
            if (occs[j].getUB() > 0) {
                for (int i = sumUB; i < sumUB + occs[j].getUB() && i < itemBinOrdered.length; i ++) {
                    if (itemBinOrdered[i].getLB() < j + offset)
                        itemBinOrdered[i].updateLowerBound(j + offset, this);
                }
                sumUB += occs[j].getUB();
            }
        }
        if (sumUB < itemBinOrdered.length) throw new ContradictionException().set(this, itemBinOrdered[0], "The sum of the upper bounds of occurrences is smaller than the number of variables.");
    }

    protected void propagateFromEnding() throws ContradictionException {
        int sumLB = 0;
        int sumUB = 0;
        for (int j = occs.length - 1; j >= 0; j--) {
            if (occs[j].getLB() > 0) {
                for (int i = itemBinOrdered.length - 1 - sumLB; i > itemBinOrdered.length - 1 - (sumLB + occs[j].getLB()); i--) {
                    if (itemBinOrdered[i].getLB() < j + offset)
                        itemBinOrdered[i].updateLowerBound(j + offset, this);
                }
                sumLB += occs[j].getLB();
            }
            if (occs[j].getUB() > 0) {
                for (int i = itemBinOrdered.length - 1 - sumUB; i > itemBinOrdered.length - 1 - (sumUB + occs[j].getUB()) && i >= 0; i --) {
                    if (itemBinOrdered[i].getUB() > j + offset)
                        itemBinOrdered[i].updateUpperBound(j + offset, this);
                }
                sumUB += occs[j].getUB();
            }
        }
    }
	
	@Override
    public void propagate(int idxVarInProp, int mask) throws ContradictionException {
        //Nothing (at the moment)
	}
	
	@Override
	public ESat isEntailed() {
		return ESat.TRUE;
	}

}
