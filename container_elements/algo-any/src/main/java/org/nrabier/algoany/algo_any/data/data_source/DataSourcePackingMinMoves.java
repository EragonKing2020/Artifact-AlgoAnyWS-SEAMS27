package org.nrabier.algoany.algo_any.data.data_source;

import org.nrabier.algoany.algo_any.data.DataPackingMinMoves;
import org.nrabier.algoany.algo_any.data.data_filter.DataFilter;
import org.nrabier.algoany.algo_any.results.Source;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolutionPacking;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

public class DataSourcePackingMinMoves extends DataSource<DataPackingMinMoves> {
    public static final String name = "PackingMinMoves";

    protected Source<? extends ResultSolutionPacking> initPacking;
    protected int nbInitBins;
    protected Source<? extends ResultSolutionPacking> actualPacking;
    protected int[] costMoveItems;

    public DataSourcePackingMinMoves(){
        super(name);
    }

    public DataSourcePackingMinMoves(Source<? extends ResultSolutionPacking> initPacking, int nbInitBins, Source<? extends ResultSolutionPacking> actualPacking, int[] costMoveItems) {
        super(name);
        this.initPacking = initPacking;
        this.nbInitBins = nbInitBins;
        this.actualPacking = actualPacking;
        this.costMoveItems = costMoveItems;
    }

    public DataSourcePackingMinMoves(Source<? extends ResultSolutionPacking> initPacking, Source<? extends ResultSolutionPacking> actualPacking, int[] costMoveItems) {
        this(initPacking, Arrays.stream(initPacking.read().getFirst().getItemBin()).max().getAsInt() + 1, actualPacking, costMoveItems);
    }

    public Source<? extends ResultSolutionPacking> getInitPacking() {
        return initPacking;
    }

    public void setInitPacking(Source<? extends ResultSolutionPacking> initPacking) {
        this.initPacking = initPacking;
    }

    public int getNbInitBins() {
        return nbInitBins;
    }

    public void setNbInitBins(int nbInitBins) {
        this.nbInitBins = nbInitBins;
    }

    public Source<? extends ResultSolutionPacking> getActualPacking() {
        return actualPacking;
    }

    public void setActualPacking(Source<? extends ResultSolutionPacking> actualPacking) {
        this.actualPacking = actualPacking;
    }

    public int[] getCostMoveItems() {
        return costMoveItems;
    }

    public void setCostMoveItems(int[] costMoveItems) {
        this.costMoveItems = costMoveItems;
    }

    @Override
    public List<DataPackingMinMoves> readDatas(DataFilter dataFilter) {
        return List.of(readData(null));
    }

    @Override
    public DataPackingMinMoves readData(Path singleDataPath) {
        return new DataPackingMinMoves(initPacking.read().getFirst().getItemBin(), nbInitBins, actualPacking.read().getFirst().getItemBin(), costMoveItems, null, null, this);
    }
}
