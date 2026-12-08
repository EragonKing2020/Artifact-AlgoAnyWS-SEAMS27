package org.nrabier.algoany.algo_any.cp.strategy;

import org.chocosolver.solver.Model;
import org.chocosolver.solver.search.strategy.Search;
import org.chocosolver.solver.variables.IntVar;
import org.chocosolver.util.tools.ArrayUtils;
import org.nrabier.algoany.algo_any.cp.model.IModelMultiKnapsack1D;
import org.nrabier.algoany.algo_any.cp.model.ModelPacking1D;
import org.nrabier.algoany.algo_any.data.DataMultiKnapsack1D;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;

import java.util.Arrays;
import java.util.stream.IntStream;

/**
 * Decreasing First fit
 * @author Nathan RABIER
 *
 * @param <M> The type of the modelTest.
 */
public class StrategyMKPOccs<M extends ModelPacking1D<? extends DataMultiKnapsack1D> & IModelMultiKnapsack1D> implements Strategy<M, ResultSolution> {

	public StrategyMKPOccs() {
	}
	
	public void setStrategy(Model model, IntVar[] varDecision) {
		//model.getSolver().setSearch(Search.minDomUBSearch(varDecision));
		model.getSolver().setSearch(Search.inputOrderUBSearch(varDecision));
	}
	
	@Override
	public void setStrategy(M modTest, ResultSolution warmStart) {
        IntVar[][] occs = modTest.getNbOcc();
        IntVar[] varDec = IntStream.range(0, occs[0].length).boxed().sorted((i1, i2) -> compare(modTest, i1, i2)).map(i -> ArrayUtils.getColumn(occs, i)).flatMap(Arrays::stream).toArray(IntVar[]::new);
		//System.out.println(Arrays.toString(varDec));
        setStrategy(modTest.getModel(), varDec);
	}

    protected int compare(M modTest, int i1, int i2){
        double eff1 = (0. + modTest.getValuesItemsOccs()[i1]) / modTest.getSizesItemsOccs()[i1];
        double eff2 = (0. + modTest.getValuesItemsOccs()[i2]) / modTest.getSizesItemsOccs()[i2];
        if (eff1 != eff2) return eff1 > eff2 ? -1 : 1;
        int size1 = modTest.getSizesItemsOccs()[i1];
        int size2 = modTest.getSizesItemsOccs()[i2];
        return size2 - size1;
    }
}