package org.nrabier.algoany.algo_any.utils;

import java.util.Arrays;
import java.util.Set;

import org.chocosolver.solver.variables.IntVar;

public class Permutation {
	BijectiveHashMap<Integer, Integer> perm;
	
	
	public Permutation() {
		this.perm = new BijectiveHashMap<Integer, Integer>();
	}
	
	/**
	 * 
	 * @param perm The permutation from sorted view to unsorted view.
	 */
	public Permutation(int[] perm) {
		this();
		for(int i = 0; i < perm.length; i ++) this.put(perm[i], i);
	}

	public Permutation(Permutation perm) {
		this(perm.getSortedToUnsorted());
	}

	public Permutation invPerm() {
		return new Permutation(this.getUnsortedToSorted());
	}

	public void put(int indexUnsorted, int indexSorted) {
		this.perm.put(indexUnsorted, indexSorted);
	}
	
	public int getSorted(int unsorted) {
		return this.perm.getValue(unsorted);
	}
	
	public int[] getSortedTbl(int[] unsortedTbl) {
		int[] sorted = new int[unsortedTbl.length];
		for (int i = 0; i < unsortedTbl.length; i ++)
			sorted[i] = unsortedTbl[getUnsorted(i)];
		return sorted;
	}
	
	public Boolean[] getSortedTbl(Boolean[] unsortedTbl) {
		Boolean[] sorted = new Boolean[unsortedTbl.length];
		for (int i = 0; i < unsortedTbl.length; i ++)
			sorted[i] = unsortedTbl[getUnsorted(i)];
		return sorted;
	}
	
	public IntVar[] getSortedTbl(IntVar[] unsortedTbl) {
		IntVar[] sorted = new IntVar[unsortedTbl.length];
		for (int i = 0; i < unsortedTbl.length; i ++)
			sorted[i] = unsortedTbl[getUnsorted(i)];
		return sorted;
	}
	
	public int[] getUnsortedTbl(int[] sortedTbl) {
		int[] unsorted = new int[sortedTbl.length];
		for (int i = 0; i < sortedTbl.length; i ++)
			unsorted[i] = sortedTbl[getSorted(i)];
		return unsorted;
	}
	
	public Boolean[] getUnsortedTbl(Boolean[] sortedTbl) {
		Boolean[] unsorted = new Boolean[sortedTbl.length];
		for (int i = 0; i < sortedTbl.length; i ++)
			unsorted[i] = sortedTbl[getSorted(i)];
		return unsorted;
	}
	
	public IntVar[] getUnsortedTbl(IntVar[] sortedTbl) {
		IntVar[] unsorted = new IntVar[sortedTbl.length];
		for (int i = 0; i < sortedTbl.length; i ++)
			unsorted[i] = sortedTbl[getSorted(i)];
		return unsorted;
	}
	
	public int getUnsorted(int sorted) {
		return this.perm.getKey(sorted);
	}
	
	public int[] getSortedToUnsorted() {
		Set<Integer> sorteds = this.perm.valueSet();
		int[] sortedToUnsorted = new int[sorteds.size()];
		for (Integer sorted : this.perm.valueSet()) {
			sortedToUnsorted[sorted] = this.getUnsorted(sorted);
		}
		return sortedToUnsorted;
	}
	
	public int[] getUnsortedToSorted() {
		Set<Integer> unsorteds = this.perm.keySet();
		int[] unsortedToSorted = new int[unsorteds.size()];
		for (Integer unsorted : this.perm.keySet()) {
			unsortedToSorted[unsorted] = this.getSorted(unsorted);
		}
		return unsortedToSorted;
	}

	@Override
	public String toString() {
		return "Permutation : " + Arrays.toString(this.getSortedToUnsorted());
	}
}
