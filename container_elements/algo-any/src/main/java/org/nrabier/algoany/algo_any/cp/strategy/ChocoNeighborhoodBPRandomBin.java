package org.nrabier.algoany.algo_any.cp.strategy;

import org.chocosolver.solver.Solution;
import org.chocosolver.solver.exception.ContradictionException;
import org.chocosolver.solver.search.loop.lns.neighbors.IntNeighbor;
import org.chocosolver.solver.variables.IntVar;
import org.nrabier.algoany.algo_any.cp.model.ModelBinPacking1D;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.Random;

public class ChocoNeighborhoodBPRandomBin extends IntNeighbor {
    private final Random rd;

    private int nbCall;

    private final int level;

    private final int nbVars;

    private final int maxBins;

    private final IntVar varNbUsedBins;

    private int nbUsedBins;

    private final IntVar[] binLoads;

    private int[] valBinLoads;

    private final float propRemoveMax;

    private int limit;

    private double nbFixedVariables = 0d;

    private ArrayList<ArrayList<Integer>> binToItems;

    protected BitSet fragment;

    protected ChocoNeighborhoodBPRandomBin(ModelBinPacking1D modelBinPacking1d) {
        this(modelBinPacking1d, 0, 0.33f, 3);
    }

    protected ChocoNeighborhoodBPRandomBin(ModelBinPacking1D modelBinPacking1d, long seed, float propRemoveMax, int level) {
        super(modelBinPacking1d.getItemBin());
        this.rd = new Random(seed);
        this.level = level;
        this.nbVars = modelBinPacking1d.getData().getNbItems();
        this.varNbUsedBins = modelBinPacking1d.getNbUsedBins();
        this.maxBins = modelBinPacking1d.getBinLoads().length;
        this.binLoads = modelBinPacking1d.getBinLoads();
        this.valBinLoads = new int[this.maxBins];
        this.propRemoveMax = propRemoveMax;
        this.fragment = new BitSet(maxBins);
        this.binToItems = new ArrayList<ArrayList<Integer>>(maxBins);
        for (int j = 0; j < this.maxBins; j++) binToItems.add(new ArrayList<Integer>());
    }

    @Override
    public void recordSolution() {
        super.recordSolution();
        nbCall = 0;
        limit = 0;
        nbUsedBins = varNbUsedBins.getValue();
        nbFixedVariables = calculateNbFixedVariables();
        for (int j = 0; j < maxBins; j++) {
            valBinLoads[j] = binLoads[j].getValue();
        }
        updateBinToItems();
    }

    @Override
    public void loadFromSolution(Solution solution) {
        super.loadFromSolution(solution);
        nbCall = 0;
        limit = 0;
        nbUsedBins = solution.getIntVal(varNbUsedBins);
        nbFixedVariables = calculateNbFixedVariables();
        for (int j = 0; j < maxBins; j++) {
            valBinLoads[j] = solution.getIntVal(binLoads[j]);
        }
        updateBinToItems();
    }

    private double calculateNbFixedVariables(){
        return (1d - propRemoveMax) * nbUsedBins + 1;
    }

    private void updateBinToItems() {
        for (int j = 0; j < maxBins; j++) binToItems.get(j).clear();
        for (int i = 0; i < nbVars; i++) binToItems.get(values[i]).add(i);
    }

    @Override
    public void fixSomeVariables() throws ContradictionException {
        nbCall ++;
        restrictLess();
        fragment.set(0, fragment.size());
        for (int j = 0; j < maxBins; j ++) if (valBinLoads[j] == 0) fragment.clear(j);
        for (int i = 0; i < nbFixedVariables; i++) {
            int idBin = selectBin(i);
            for (int idItem : binToItems.get(idBin)) {
                if (variables[idItem].contains(values[idItem])) {  // to deal with objective variable and related
                    freeze(idItem);
                }
            }
            fragment.clear(idBin);
        }
    }

    private int selectBin(int iteration) {
        int id = 0;
        int cc = rd.nextInt(nbUsedBins - iteration);
        for (id = fragment.nextSetBit(0); id >= 0 && cc > 0; id = fragment.nextSetBit(id + 1)) {
            cc--;
        }
        return id;
    }

    @Override
    public void restrictLess() {
        if (nbCall > limit) {
            limit = nbCall + level;
            nbFixedVariables = rd.nextDouble() * nbUsedBins;
        }
    }
}
