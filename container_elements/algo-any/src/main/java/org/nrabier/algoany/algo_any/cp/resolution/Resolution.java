package org.nrabier.algoany.algo_any.cp.resolution;

import org.chocosolver.solver.Solver;
import org.nrabier.algoany.algo_any.algo.RunningAlgoCP;
import org.nrabier.algoany.algo_any.limit_time.LimitTime;
import org.nrabier.algoany.algo_any.cp.model.ModelTest;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgo;

/**
 * Interface that define a Resolution. A resolution is the part that is in charge of the resolution of the problem (by calling Choco's methods).
 * @author Nathan RABIER
 *
 * @param <M> The type of the modelTest.
 */
public interface Resolution<M extends ModelTest<?>> {
	default public <RA extends RunningAlgoCP<?, ?, M>> void solve(RA runAlgo, LimitTime limitTime, long timeStart, ResultInstanceAlgo<?, ?, RA> result) {
		solveInit(runAlgo, result);
		long endInit = System.currentTimeMillis();
		float initTime = (endInit - timeStart) / ((float) 1000);
		runAlgo.setInitTime(initTime);
		limitTime(runAlgo, limitTime);
		solveLaunch(runAlgo);
		solveEnd(runAlgo, result);
	}

	default public void limitTime(RunningAlgoCP<?, ?, M> runAlgo, LimitTime limitTime) {
		if (limitTime != null) runAlgo.getSolver().limitTime(LimitTime.convertToChoco(limitTime.getLimitTimeSeconds(runAlgo.getData()) - (int) runAlgo.getInitTime())); // Set limitTime.
	    //runAlgo.getSolver().limitTime(100);
    }

	default public <RA extends RunningAlgoCP<?, ?, M>> void solveInit(RA runAlgo, ResultInstanceAlgo<?, ?, RA> result) {
		if (result == null) return;
		Solver solver = runAlgo.getModTest().getObjectiveVar().getModel().getSolver();
		solver.onSolution(() -> {
            solver.defaultSolution().record();
            result.addResultSolution(runAlgo);
			//System.out.println(runAlgo.getModTest().getModel().getSolver().getSolutionCount() + " : " + Arrays.toString(Arrays.stream(runAlgo.getModTest().getDecisionsVars()).mapToInt(IntVar::getValue).toArray()));
        });
	}

	default public <RA extends RunningAlgoCP<?, ?, M>> void solveEnd(RA runAlgo, ResultInstanceAlgo<?, ?, RA> result) {
		if (result == null) return;
		result.addFinalsDatas(runAlgo);
	}

	public void solveLaunch(RunningAlgoCP<?, ?, M> runAlgo);

	default public String getName() {
		return this.getClass().getSimpleName();
	}
}
