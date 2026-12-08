package org.nrabier.algoany.algo_any.external.parsed_data;

import org.nrabier.algoany.algo_any.data.DataBinPacking1D;

public class ParsedDataVPSolver extends ParsedData<DataBinPacking1D> {
    private int[] itemBin;
    private float timePresolving;

    public ParsedDataVPSolver() {
        super();
    }

    public int[] getItemBin() {
        return itemBin;
    }

    public void setItemBin(int[] itemBin) {
        this.itemBin = itemBin;
    }

    public float getTimePresolving() {return timePresolving;}

    public void setTimePresolving(float timePresolving) {this.timePresolving = timePresolving;}
}
