package org.nrabier.algoany.algo_any.cp.resolution;

import org.chocosolver.solver.Model;
import org.chocosolver.solver.Solver;
import org.chocosolver.solver.variables.IntVar;
import org.nrabier.algoany.algo_any.algo.RunningAlgoCP;
import org.nrabier.algoany.algo_any.cp.model.ModelTest;

/**
 * Implements the default resolution in Choco i.e. seeking for a first solution,
 * then updating the upper bound of the objective to the value found, minus 1,
 * and then continue to solve until no more solution can be found.
 * @author Nathan RABIER
 *
 * @param <M> The modelTest.
 */
public class ResolutionDefault<M extends ModelTest<?>> implements Resolution<M> {

	@Override
	public void solveLaunch(RunningAlgoCP<?, ?, M>  runAlgo) {
		IntVar objective = runAlgo.getModTest().getObjectiveVar();
        System.out.println(objective);
        System.out.println(runAlgo.getModTest().maximizeOptimisation());
		Model model = objective.getModel();
		Solver solver = model.getSolver();
		solver.findOptimalSolution(objective, runAlgo.getModTest().maximizeOptimisation());
	}

}
