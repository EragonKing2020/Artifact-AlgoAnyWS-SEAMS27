package org.nrabier.algoany.algo_any.cp.model;

import org.chocosolver.solver.Model;
import org.chocosolver.solver.variables.IntVar;
import org.nrabier.algoany.algo_any.data.Data;

/**
 * Represent the implementation of the initialization of choco variables and the definition of constraints between them.
 * @author Nathan RABIER
 *
 * @param <D> The type of Data the ModelTest take.
 */
public abstract class ModelTest<D extends Data> {
	protected D data;
	protected Model model = new Model();

    public ModelTest() {}

	public ModelTest(D data) {
		setParamsObj(data);
		setConstraints();
	}

    protected void setParamsObj(D data) {
        this.data = data;
    }

	/**
	 * Create variables and set constraints between them.
	 */
	protected abstract void setConstraints();
	
	/**
	 * Get the choco model.
	 * @return The choco model.
	 */
	public Model getModel() {
		return this.model;
	}

	/**
	 * Get the data used to generate the model (variables and constraints).
	 * @return The data.
	 */
	public D getData() {
		return this.data;
	}
	
	/**
	 * Get the decisions variables. Decisions variables are the ones instantiated during the resolution.
	 * @return The decisions variables.
	 */
	public abstract IntVar[] getDecisionsVars();
	
	/**
	 * Get the objective variable. The objective variable is the variable we want to find its extremum.
	 * @return The objective variable.
	 */
	public abstract IntVar getObjectiveVar();
	
	/**
	 * Get the boolean indicating if the objective variable need to be maximized or minimized.
	 * @return The boolean, true to maximize, false to minimize.
	 */
	public abstract boolean maximizeOptimisation();
	
	/**
	 * Get the name of this model.
	 * @return the name of this model.
	 */
	public String getName() {
		return this.getClass().getSimpleName();
	}
}
