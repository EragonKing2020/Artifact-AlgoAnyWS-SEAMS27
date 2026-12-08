package org.nrabier.algoany.algo_any.data.data_source;

import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.data.DataBipartiteMaxWeightedMatching;
import org.nrabier.algoany.algo_any.data.data_filter.DataFilter;
import org.nrabier.algoany.algo_any.utils.Utils;

public class DataSourceFixedBMWM extends DataSourceFixed<DataBipartiteMaxWeightedMatching> {
    public static final String name = "FixedBMWM";

    protected int nbBins1;
    protected int nbBins2;
    protected int[][] valueAssociation;

    public DataSourceFixedBMWM(){
        super(name);
    }

    public DataSourceFixedBMWM(int nbBins1, int nbBins2, int[][] valueAssociation, String dataName) {
        super(name, dataName);
        this.nbBins1 = nbBins1;
        this.nbBins2 = nbBins2;
        this.valueAssociation = valueAssociation;
    }

    public DataSourceFixedBMWM(DataBipartiteMaxWeightedMatching data) {
        super(name, data);
    }

    @Override
    public void setData(DataBipartiteMaxWeightedMatching data) {
        this.nbBins1 = data.getNbBins1();
        this.nbBins2 = data.getNbBins2();
        this.valueAssociation = data.getValueAssociation();
        super.setData(data);
    }

    @Override
    public void generateData() {
        this.data = new DataBipartiteMaxWeightedMatching(nbBins1, nbBins2, valueAssociation, dataName, null, this);
    }

    public int getNbBins1() {
        return nbBins1;
    }

    public void setNbBins1(int nbBins1) {
        this.nbBins1 = nbBins1;
    }

    public int getNbBins2() {
        return nbBins2;
    }

    public void setNbBins2(int nbBins2) {
        this.nbBins2 = nbBins2;
    }

    public int[][] getValueAssociation() {
        return valueAssociation;
    }

    public void setValueAssociation(int[][] valueAssociation) {
        this.valueAssociation = valueAssociation;
    }
}
