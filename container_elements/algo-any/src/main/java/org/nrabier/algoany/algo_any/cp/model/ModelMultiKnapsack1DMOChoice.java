package org.nrabier.algoany.algo_any.cp.model;

import org.chocosolver.solver.variables.BoolVar;
import org.chocosolver.solver.variables.IntVar;
import org.chocosolver.util.tools.ArrayUtils;
import org.nrabier.algoany.algo_any.data.DataMultiKnapsack1D;
import org.nrabier.algoany.algo_any.utils.Permutation;
import org.nrabier.algoany.algo_any.utils.Utils;

public class ModelMultiKnapsack1DMOChoice extends ModelMultiKnapsack1DMultOccs {
    BoolVar[] choiceBins;

    public ModelMultiKnapsack1DMOChoice(DataMultiKnapsack1D data) {
        super(data);
    }

    @Override
    protected void initialiseVars(){
        super.initialiseVars();
        choiceBins = this.model.boolVarArray("ChoiceBin", this.getData().getNbBins());
    }

    @Override
    protected void constraints(){
        super.constraints();
        constraintNbBinsUsed();
        constraintChoicesToLoad();
    }

    protected void constraintChoicesToLoad() {
        for (int i = 0; i < choiceBins.length; i++) {
            model.ifThen(choiceBins[i].not(), model.arithm(binLoads[i], "=", 0));
        }
    }

    protected void constraintNbBinsUsed() {
        model.count("nbBinsUsed", 1, choiceBins).le(this.getData().getMaxBinsToUse()).post();
    }

    @Override
    public IntVar[] getDecisionsVars() {
        return ArrayUtils.concat(choiceBins, this.getItemBin());
    }
}
