package org.nrabier.algoany.algo_any.external.parsed_data;

import org.nrabier.algoany.algo_any.data.DataBinPacking1D;

public class ParsedDataMZPacking1D extends ParsedDataMZ<DataBinPacking1D> {
    private int[] itemBin;

    public ParsedDataMZPacking1D() {
        super();
    }

    public int[] getItemBin() {
        return itemBin;
    }

    public void setItemBin(int[] itemBin) {
        this.itemBin = itemBin;
    }
}
