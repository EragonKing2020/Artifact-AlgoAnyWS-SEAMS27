package org.nrabier.algoany.algo_any.data;

import org.nrabier.algoany.algo_any.utils.Permutation;

import java.util.*;
import java.util.function.Function;


/**
 * The different LB for BinPacking1D
 * @author Nathan RABIER
 *
 */
public enum MKPUB {
	UDantzig;
	
	public static int getUB(DataMultiKnapsack1D data, MKPUB lb) {
		return getUbsFunctions().get(lb).apply(data);
	}
	
	public static int getUBMax(DataMultiKnapsack1D data) {
		Collection<Function<DataMultiKnapsack1D, Integer>> lbs = getUbsFunctions().values();
		return lbs.stream().mapToInt(f -> f.apply(data)).max().getAsInt();
	}
	
	public static Map<MKPUB, Function<DataMultiKnapsack1D, Integer>> getUbsFunctions(){
		Map<MKPUB, Function<DataMultiKnapsack1D, Integer>> lbs = new HashMap<MKPUB, Function<DataMultiKnapsack1D, Integer>>();
		lbs.put(MKPUB.UDantzig, MKPUB::getUDantzig);
		return lbs;
	}
	
	public static Map<MKPUB, Integer> getUbs(DataMultiKnapsack1D data){
		Map<MKPUB, Integer> lbs = new EnumMap<MKPUB, Integer>(MKPUB.class);
		getUbsFunctions().forEach((k, f) -> lbs.put(k, f.apply(data)));
		return lbs;
	}
	
	/**
	 * Compute the lower bound UDantzig, the Dantzig upper bound.
	 * @return the value of the upper bound.
	 */
	private static int getUDantzig(DataMultiKnapsack1D data) {
		int sumCapa = Arrays.stream(data.getCapacitiesBins()).sum();
        Permutation permEfficiencies = data.getPermEfficiencies();
        int i = -1;
        boolean done = false;
        int sumValue = 0;
        while (!done) {
            i ++;
            if (i >= data.getNbItems())
                done = true;
            else {
                int sizeI = data.getSizesItems()[permEfficiencies.getUnsorted(i)];
                int valueI = data.getValuesItems()[permEfficiencies.getUnsorted(i)];
                if (sizeI < sumCapa) {
                    sumCapa -= sizeI;
                    sumValue += valueI;
                }
                else done = true;
            }
        }
        if (i >= data.getNbItems()) return sumValue;
        int sizeI = data.getSizesItems()[permEfficiencies.getUnsorted(i)];
        int valueI = data.getValuesItems()[permEfficiencies.getUnsorted(i)];
        return sumValue + valueI * sumCapa / sizeI;
	}
}
