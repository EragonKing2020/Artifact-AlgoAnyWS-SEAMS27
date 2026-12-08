package org.nrabier.algoany.algo_any.results;

import org.nrabier.algoany.algo_any.results.results.AResults;

public class ResultsBuilder {
	
	public static AResults<?, ?> buildResults(Class<? extends AResults<?, ?>> resultsType, String nameResults) {
		try {
			return resultsType.getDeclaredConstructor(String.class).newInstance(nameResults);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}
}
