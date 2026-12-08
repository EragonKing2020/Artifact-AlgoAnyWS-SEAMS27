package org.nrabier.algoany.algo_any.data;

import java.util.Collection;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;


/**
 * The different LB for BinPacking1D
 * @author Nathan RABIER
 *
 */
public enum BPLB {
	L1, L2, LLargeItems;
	
	public static int getLB(DataBinPacking1D data, BPLB lb) {
		return getLbsFunctions().get(lb).apply(data);
	}
	
	public static int getLBMax(DataBinPacking1D data) {
		Collection<Function<DataBinPacking1D, Integer>> lbs = getLbsFunctions().values();
		return lbs.stream().mapToInt(f -> f.apply(data)).max().getAsInt();
	}
	
	public static Map<BPLB, Function<DataBinPacking1D, Integer>> getLbsFunctions(){
		Map<BPLB, Function<DataBinPacking1D, Integer>> lbs = new HashMap<BPLB, Function<DataBinPacking1D, Integer>>();
		lbs.put(BPLB.L1, BPLB::getL1);
		lbs.put(BPLB.LLargeItems, BPLB::getLLargeItems);
		lbs.put(BPLB.L2, BPLB::getL2);
		return lbs;
	}
	
	public static Map<BPLB, Integer> getLbs(DataBinPacking1D data){
		Map<BPLB, Integer> lbs = new EnumMap<BPLB, Integer>(BPLB.class);
		getLbsFunctions().forEach((k, f) -> lbs.put(k, f.apply(data)));
		return lbs;
	}
	
	/**
	 * Compute the lower bound L1.
	 * @return the value of the lower bound.
	 */
	private static int getL1(DataBinPacking1D data) {
		int sumSize = 0;
		for (int size : data.getSizesItems()) sumSize += size;
		int lb = 0;
		int[] capaSorted = data.getPermCapas().getSortedTbl(data.getCapacitiesBins());
		for (lb = 0; sumSize > 0 && lb < capaSorted.length; lb ++) {
			sumSize -= capaSorted[lb];
		}
		return lb;
	}
	
	private static int getLLargeItems(DataBinPacking1D data) {
		int i = 0;
		int[] sizeSorted = data.getPermSizes().getSortedTbl(data.getSizesItems());
		int capaMax = data.getCapacityMax();
		for (; i < sizeSorted.length && sizeSorted[i] > capaMax / 2; i ++);
		return i;
	}
	
	private static int getL2(DataBinPacking1D data) {
		int lMax = getLLargeItems(data);
		int[] sizeSorted = data.getPermSizes().getSortedTbl(data.getSizesItems());
		int capaMax = data.getCapacityMax();
		for (int k = 0; k < capaMax / 2; k ++) {
			int l = getL2(k, sizeSorted, capaMax);
			if (l > lMax) lMax = l;
		}
		return lMax;
	}
	
	private static int getL2(int k, int[] sizeSorted, int capaMax) {
		int i = 0;
		for (; i < sizeSorted.length && sizeSorted[i] > capaMax - k; i ++);
		int iK = i;
		for (; i < sizeSorted.length && sizeSorted[i] > capaMax / 2; i ++);
		int iM = i;
		for (; i < sizeSorted.length && sizeSorted[i] >= k; i ++);
		int iK2 = i;
		int spaceLeftM = 0;
		for (int j = iK; j < iM; j ++) spaceLeftM += capaMax - sizeSorted[j];
		int sumK2 = 0;
		for (int j = iM; j < iK2; j ++) sumK2 += sizeSorted[j];
		if (sumK2 <= spaceLeftM) return iM;
		return iM + (sumK2 - spaceLeftM - 1) / capaMax + 1;
	}
}
