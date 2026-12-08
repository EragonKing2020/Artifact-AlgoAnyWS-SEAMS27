package org.nrabier.algoany.algo_any.data;

import java.util.*;

import org.nrabier.algoany.algo_any.data.data_source.DataSource;
import org.nrabier.algoany.algo_any.utils.Permutation;
import org.nrabier.algoany.algo_any.utils.Utils;

/**
 * Class that represent the data of a BinPacking problem. Implements Data.
 * @author Nathan RABIER
 *
 */
public class DataBinPacking1D extends Data{
	protected int[] capacitiesBins;
	protected int[] sizesItems;
	protected Permutation permCapas;
	protected Permutation permSizes;
	
	//////////////////////////////////////////////////////////////////////////////////////////////////////
	// Static methods                                                                                   //
	//////////////////////////////////////////////////////////////////////////////////////////////////////
	
	public static DataBinPacking1D data0() {
		int[] capacitiesBins = new int[] {6,7,7,4};
		int[] sizesItems = new int[] {5,2,2,2,2,2,2,2};
		return new DataBinPacking1D(capacitiesBins, sizesItems, "data0", "data0", null);
	}
	
	public static DataBinPacking1D data1() {
		int[] capacitiesBins = new int[] {5,4,6,10,8,6,6,7,10,8};
		int[] sizesItems = new int[] {5,4,5,3,2,4,2,3,3,4,5,5,1,6,2,7,4};
		return new DataBinPacking1D(capacitiesBins, sizesItems, "data1", "data1", null);
	}
	
	public static DataBinPacking1D data2() {
		int[] capacitiesBins = new int[] {9,6,10,8,6,6,7,10,10,5,6,8,4,5,9,6,9,5,1,2,4,10,4,7,8,9,6,9,6,7,4,9,9};
		int[] sizesItems = new int[] { 3, 1, 1, 6, 3, 6, 9, 2, 3, 4, 9, 4, 10, 1, 9, 6, 9, 9, 8, 3, 10, 4, 1, 6, 4, 8, 2, 10, 4, 9, 2, 1, 7, 2, 1, 4, 7, 3, 4, 7 };
		return new DataBinPacking1D(capacitiesBins, sizesItems, "data2", "data2", null);
	}
	
	public static DataBinPacking1D data3() {
		int[] capacitiesBins = new int[] {7,5,7,8};
		int[] sizesItems = new int[] {6,5,4,5};
		return new DataBinPacking1D(capacitiesBins, sizesItems, "data3", "data3", null);
	}
	
	public static DataBinPacking1D data4() {
		int[] capacitiesBins = new int[] {4,7};
		int[] sizesItems = new int[] {3,2};
		return new DataBinPacking1D(capacitiesBins, sizesItems, "data4", "data4", null);
	}
	
	public static DataBinPacking1D data5() {
		int[] capacitiesBins = new int[] {10,10,10,10,10,10,10,10,10,10,10,10};
		int[] sizesItems = new int[] {10,10,9,8,8,7,7,5,3,3,3,3,2,1,1};
		return new DataBinPacking1D(capacitiesBins, sizesItems, "data5", "data5", null);
	}
	
	public static DataBinPacking1D data6() {
		int[] capacitiesBins = new int[] {10,10,10,10,10,10,10,10,10,10};
		int[] sizesItems = new int[] {10,9,8,8,8,8,8,3,3,3};
		return new DataBinPacking1D(capacitiesBins, sizesItems, "data6", "data6", null);
	}
	
	public static DataBinPacking1D data7() {
		int[] capacitiesBins = new int[] {8,8,9,9,9,12,12,12};
		int[] sizesItems = new int[] {9,8,8,8,7,7,3,3,3};
		return new DataBinPacking1D(capacitiesBins, sizesItems, "data7", "data7", null);
	}

	
	
	
	
	
	//////////////////////////////////////////////////////////////////////////////////////////////////////
	// Object methods                                                                                   //
	//////////////////////////////////////////////////////////////////////////////////////////////////////
	
	
	public DataBinPacking1D(int[] capacitiesBins, int[] sizesItems, String name, String fileName, DataSource<? extends DataBinPacking1D> source) {
		super(name, fileName, source);
		this.capacitiesBins = capacitiesBins;
		this.sizesItems = sizesItems;
	}

	public void applyPermOnBins(Permutation perm) {
		if (perm == null) return;
		this.capacitiesBins = perm.getSortedTbl(this.capacitiesBins);
	}

	public void applyPermOnItems(Permutation perm) {
		this.sizesItems = perm.getSortedTbl(sizesItems);
	}

    /**
     * Decreasing order
     * @return The permutation representing the decreasing order of the capacities.
     */
	public Permutation getPermCapas() {
		if (permCapas == null) this.permCapas = new Permutation(Utils.getPerm(capacitiesBins, false));
		return permCapas;
	}

	/**
	 * Decreasing order
	 * @return The Permutation representing the decreasing order of the sizes.
	 */
	public Permutation getPermSizes() {
		if (permSizes == null) this.permSizes = new Permutation(Utils.getPerm(sizesItems, false));
		return permSizes;
	}

    public Map<Integer, Integer> getNumberItemsBySize() {
        Map<Integer, Integer> itemsNumber = new HashMap<Integer, Integer>();
        getItemsGroupedBySize().forEach((key, value) -> itemsNumber.put(key, value.size()));
        return itemsNumber;
    }

    public Map<Integer, List<Integer>> getItemsGroupedBySize(){
        return Utils.getIndicesGroupedBySameValue(getSizesItems(), getPermSizes());
    }
	
	public int getCapacityMax() {
		return this.getCapacitiesBins()[this.getPermCapas().getUnsorted(0)];
	}

    public int getItemSizeMin(){return getSizesItems()[getPermSizes().getUnsorted(getNbItems() - 1)];}

	public int[] getCapacitiesBins() {
		return capacitiesBins;
	}
	
	public int[] getSizesItems() {
		return sizesItems;
	}
	
	public int getNbBins() {
		return this.getCapacitiesBins().length;
	}
	
	public int getNbItems() {
		return this.getSizesItems().length;
	}

	@Override
	public String toString() {
		return getNbBins() + " Bins : " + Arrays.toString(getCapacitiesBins())+ "\r\n"
				+ getNbItems() + " Items : " + Arrays.toString(getSizesItems());
	}
}
