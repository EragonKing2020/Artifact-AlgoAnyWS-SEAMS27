package org.nrabier.algoany.algo_any.data;

import org.chocosolver.util.tools.ArrayUtils;
import org.nrabier.algoany.algo_any.data.data_source.DataSource;
import org.nrabier.algoany.algo_any.data.data_source.DataSourceFixed;
import org.nrabier.algoany.algo_any.data.data_source.DataSourceInvBMWM;

import java.util.Arrays;

/**
 * Interface that represent what is a data.
 * @author Nathan RABIER
 *
 */
public class DataBipartiteMaxWeightedMatching extends Data {
	protected final int nbBins1;
	protected final int nbBins2;
	protected final int[][] valueAssociation;

	public DataBipartiteMaxWeightedMatching(int nbBins1, int nbBins2, int[][] valueAssociation, String name, String fileName, DataSource<? extends DataBipartiteMaxWeightedMatching> source) {
		super(name, fileName, source);
		this.nbBins1 = nbBins1;
		this.nbBins2 = nbBins2;
		this.valueAssociation = valueAssociation;
	}

	public int getNbBins1() {
		return nbBins1;
	}

	public int getNbBins2() {
		return nbBins2;
	}

	public int[][] getValueAssociation() {
		return valueAssociation;
	}

	@Override
	public String toString(){
		return "NbBins1 : " + getNbBins1() + ", NbBins2 : " + getNbBins2() + ", valueAssociation : " + Arrays.deepToString(valueAssociation);
	}

	public DataBipartiteMaxWeightedMatching invData(){
		return new DataBipartiteMaxWeightedMatching(nbBins2, nbBins1, ArrayUtils.transpose(valueAssociation), getName() + "-inv", getFileName(), new DataSourceInvBMWM<DataSource<DataBipartiteMaxWeightedMatching>>(this.getSource()));
	}
}
