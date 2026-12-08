package org.nrabier.algoany.algo_any.utils;

import java.util.Arrays;

import org.chocosolver.memory.IEnvironment;
import org.chocosolver.memory.IStateInt;

public class PermutationIStateInt {
	IStateInt[] sortedToUnsorted;
	IStateInt[] unsortedToSorted;
	
	
	public PermutationIStateInt(IEnvironment env, int size) {
		sortedToUnsorted = new IStateInt[size];
		unsortedToSorted = new IStateInt[size];
		for (int i = 0; i < size; i ++) {
			sortedToUnsorted[i] = env.makeInt(i);
			unsortedToSorted[i] = env.makeInt(i);
		}
	}
	
	public void put(int iUnsorted, int iSorted) {
		int iSorted2 = unsortedToSorted[iUnsorted].get();
		int iUnsorted2 = sortedToUnsorted[iSorted].get();
		unsortedToSorted[iUnsorted].set(iSorted);
		sortedToUnsorted[iSorted].set(iUnsorted);
		unsortedToSorted[iUnsorted2].set(iSorted2);
		sortedToUnsorted[iSorted2].set(iUnsorted2);
	}
	
	public void putFromSorted(int[] sortedView) {
		for (int i = 0; i < sortedView.length; i ++) {
			sortedToUnsorted[i].set(sortedView[i]);
			unsortedToSorted[sortedView[i]].set(i);
		}
	}
	
	public void putFromUnsorted(int[] unsortedView) {
		for (int i = 0; i < unsortedView.length; i ++) {
			unsortedToSorted[i].set(unsortedView[i]);
			sortedToUnsorted[unsortedView[i]].set(i);
		}
	}
	
	public void composeWithSorted(int[] perm) {
		int[] sorteds = getSortedToUnsorted();
		int[] composition = new int[sorteds.length];
		for (int i = 0; i < sorteds.length; i ++) {
			composition[i] = sorteds[perm[i]];
		}
		this.putFromSorted(composition);
	}
	
	public Permutation getPermutation() {
		return new Permutation(getSortedToUnsorted());
	}
	
	public int getSorted(int unsorted) {
		return unsortedToSorted[unsorted].get();
	}
	
	public int getUnsorted(int sorted) {
		return sortedToUnsorted[sorted].get();
	}
	
	public int[] getSortedToUnsorted() {
		return Arrays.stream(sortedToUnsorted).mapToInt(is -> is.get()).toArray();
	}
	
	public int[] getUnsortedToSorted() {
		return Arrays.stream(unsortedToSorted).mapToInt(is -> is.get()).toArray();
	}
}
