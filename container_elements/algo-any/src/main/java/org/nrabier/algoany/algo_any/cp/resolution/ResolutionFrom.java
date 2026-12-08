package org.nrabier.algoany.algo_any.cp.resolution;

import org.chocosolver.solver.Model;
import org.chocosolver.solver.Solver;
import org.chocosolver.solver.variables.IntVar;
import org.nrabier.algoany.algo_any.algo.RunningAlgoCP;
import org.nrabier.algoany.algo_any.cp.model.ModelTest;

/**
 * Abstract object that implements the common part between ResolutionFromLB and ResolutionFromUB.
 * @author Nathan RABIER
 *
 * @param <M>
 */
public abstract class ResolutionFrom<M extends ModelTest<?>> implements Resolution<M> {
	
	
	public ResolutionFrom() {
	}

	@Override
	public void solveLaunch(RunningAlgoCP<?, ?, M> runAlgo) {
		IntVar objective = runAlgo.getModTest().getObjectiveVar();
		Model model = objective.getModel();
		Solver solver = model.getSolver();
		setSearchFrom(runAlgo);
		solver.solve();
	}
	
	protected abstract void setSearchFrom(RunningAlgoCP<?, ?, M> runAlgo);
}
