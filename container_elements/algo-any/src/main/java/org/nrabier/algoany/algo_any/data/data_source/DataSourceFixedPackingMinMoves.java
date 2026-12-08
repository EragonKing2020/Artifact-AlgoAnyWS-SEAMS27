package org.nrabier.algoany.algo_any.data.data_source;

import org.nrabier.algoany.algo_any.data.DataPackingMinMoves;

public class DataSourceFixedPackingMinMoves extends DataSourceFixed<DataPackingMinMoves> {
    public static final String name = "FixedMinMoves";

    protected int[] initPacking;
    protected int nbInitBins;
    protected int[] actualPacking;
    protected int[] costMoveItems;

    public DataSourceFixedPackingMinMoves(){
        super(name);
    }

    public DataSourceFixedPackingMinMoves(int[] initPacking, int nbInitBins, int[] actualPacking, int[] costMoveItems, String dataName) {
        super(name, dataName);
        this.initPacking = initPacking;
        this.nbInitBins = nbInitBins;
        this.actualPacking = actualPacking;
        this.costMoveItems = costMoveItems;
    }

    public DataSourceFixedPackingMinMoves(DataPackingMinMoves data) {
        super(name, data);
    }

    @Override
    public void setData(DataPackingMinMoves data) {
        this.initPacking = data.getInitPacking();
        this.nbInitBins = data.getNbInitBins();
        this.actualPacking = data.getActualPacking();
        this.costMoveItems = data.getCostMoveItems();
        super.setData(data);
    }

    @Override
    public void generateData() {
        this.data = new DataPackingMinMoves(initPacking, nbInitBins, actualPacking, costMoveItems, dataName, null, this);
    }

    public int[] getInitPacking() {
        return initPacking;
    }

    public void setInitPacking(int[] initPacking) {
        this.initPacking = initPacking;
    }

    public int getNbInitBins() {
        return nbInitBins;
    }

    public void setNbInitBins(int nbInitBins) {
        this.nbInitBins = nbInitBins;
    }

    public int[] getActualPacking() {
        return actualPacking;
    }

    public void setActualPacking(int[] actualPacking) {
        this.actualPacking = actualPacking;
    }

    public int[] getCostMoveItems() {
        return costMoveItems;
    }

    public void setCostMoveItems(int[] costMoveItems) {
        this.costMoveItems = costMoveItems;
    }
}
