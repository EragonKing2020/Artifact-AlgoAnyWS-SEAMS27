package org.nrabier.algoany.algo_any.cp.model;

import org.chocosolver.solver.variables.IntVar;
import org.nrabier.algoany.algo_any.data.DataMultiKnapsack1D;
import org.nrabier.algoany.algo_any.data.MKPUB;

import java.util.Arrays;

public abstract class ModelMultiKnapsack1D extends ModelPackingItemBin1D<DataMultiKnapsack1D> implements IModelMultiKnapsack1D{
    protected IntVar valTot;
    protected IntVar[] binValues;
    protected IntVar[][] nbOcc;

    public <D extends DataMultiKnapsack1D> ModelMultiKnapsack1D(D data) {
        super(data, true);
    }

    @Override
    protected void initialiseVars(){
        super.initialiseVars();
        int nbBins = data.getNbBins() + 1;
        initialiseNbOcc();
        int sumValues = Arrays.stream(getData().getValuesItems()).sum();
        valTot = model.intVar("valTot", 0, sumValues);
        binValues = model.intVarArray("binValues", nbBins, 0, sumValues);
    }

    protected abstract void initialiseNbOcc();

    @Override
    protected void constraints() {
        constraintSumValues();
        constraintNbOcc();
        constraintKnapsackIndividuals();
        constraintKnapsackLarge();
        constraintOccItemBin();
        constraintUB();
        /*System.out.println(Arrays.deepToString(itemBin));
        System.out.println(Arrays.deepToString(nbOcc));
        System.out.println(Arrays.toString(getData().getSizesItems()));*/
    }

    protected abstract void constraintNbOcc();

    protected void constraintSumValues(){
        int sumValues = Arrays.stream(getData().getValuesItems()).sum();
        binValues[getData().getNbBins()].neg().add(sumValues).eq(valTot).post();
    }

    protected void constraintKnapsackIndividuals(){
        int[] sizeItemsTypes = getSizesItemsOccs();
        int[] valueItemsTypes = getValuesItemsOccs();
        for (int j = 0; j < this.getBinLoads().length; j++)
            model.knapsack(nbOcc[j], binLoads[j], binValues[j], sizeItemsTypes, valueItemsTypes).post();
    }

    protected abstract void constraintKnapsackLarge();

    protected abstract void constraintOccItemBin();

    protected void constraintUB() {
        //System.out.println("UB : " + MKPUB.getLBMax(getData()));
        model.arithm(valTot, "<=", MKPUB.getUBMax(getData())).post();
    }

    public abstract int[] getSizesItemsOccs();

    public abstract int[] getValuesItemsOccs();

    public IntVar getValTot() {
        return valTot;
    }

    public IntVar[][] getNbOcc() {
        return nbOcc;
    }

    public IntVar[] getBinValues() {
        return binValues;
    }

    public IntVar[] getDecisionsVars() {
        return itemBin;
    }

    public IntVar getObjectiveVar() {
        return valTot;
    }

    public boolean maximizeOptimisation() {
        return true;
    }
}
