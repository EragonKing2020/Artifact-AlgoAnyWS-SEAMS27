package org.nrabier.algoany.algo_any.data;

import java.io.File;
import java.io.FilenameFilter;

/**
 * Class to filter Instances in the RandomGenerated Benchmark.
 * @author Nathan RABIER
 *
 */
public class FilterRandomGenerated implements FilenameFilter {
	int nMin;
	int nMax;
	int cMin;
	int cMax;

	public FilterRandomGenerated(int nMin, int nMax, int cMin, int cMax) {
		super();
		this.nMin = nMin;
		this.nMax = nMax;
		this.cMin = cMin;
		this.cMax = cMax;
	}

	@Override
	public boolean accept(File dir, String name) {
		File file = new File(dir.getAbsolutePath() + File.pathSeparator + name);
		if (file.isDirectory()) return false;
		if (!name.endsWith(".txt")) return false;
		String[] splitedName = name.split("_");
		int nFile = Integer.parseInt(splitedName[1]);
		int cFile = Integer.parseInt(splitedName[2]);
		return (nFile >= nMin) && (nFile <= nMax) && (cFile >= cMin) && (cFile <= cMax);
	}

}
