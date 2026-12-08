package org.nrabier.algoany.algo_any.data;

import org.nrabier.algoany.algo_any.data.data_source.DataSource;

import java.util.Arrays;

/**
 * Interface that represent what is a data.
 * @author Nathan RABIER
 *
 */
public class DataPackingMinMoves extends Data {
	protected final int[] initPacking;
	protected final int nbInitBins;
	protected final int[] actualPacking;
	protected final int[] costMoveItems;


	public DataPackingMinMoves(int[] initPacking, int nbInitBins, int[] actualPacking, int[] costMoveItems, String name, String fileName, DataSource<? extends DataPackingMinMoves> source) {
		super(name, fileName, source);
		this.initPacking = initPacking;
		this.nbInitBins = nbInitBins;
		this.actualPacking = actualPacking;
		this.costMoveItems = costMoveItems;
	}

	public int[] getInitPacking() {
		return initPacking;
	}

	public int getNbInitBins() {
		return nbInitBins;
	}

	public int[] getActualPacking() {
		return actualPacking;
	}

	public int[] getCostMoveItems() {
		return costMoveItems;
	}

	@Override
	public String toString(){
		return "nbInitBins : " + nbInitBins + ", initPacking : " + Arrays.toString(initPacking) + ", actualPacking : " + Arrays.toString(actualPacking) + ", costMoveItems : " + Arrays.toString(costMoveItems);
	}
}
