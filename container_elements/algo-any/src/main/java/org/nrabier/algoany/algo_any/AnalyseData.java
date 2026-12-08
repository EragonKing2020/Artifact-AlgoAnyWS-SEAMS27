package org.nrabier.algoany.algo_any;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.nrabier.algoany.algo_any.algo.RunningAlgo;
import org.nrabier.algoany.algo_any.config.Config;
import org.nrabier.algoany.algo_any.data.*;
import org.nrabier.algoany.algo_any.data.data_source.*;
import org.nrabier.algoany.algo_any.limit_time.LimitTime;
import org.nrabier.algoany.algo_any.results.*;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgo;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgoSourceFromResults;
import org.nrabier.algoany.algo_any.results.result_solution.*;
import org.nrabier.algoany.algo_any.results.results.AResults;
import org.nrabier.algoany.algo_any.results.results.AResultsPacking1D;
import org.nrabier.algoany.algo_any.results.results.ResultsSourceFromFile;
import org.nrabier.algoany.algo_any.utils.PackingUtils;
import org.nrabier.algoany.algo_any.utils.Utils;

public class AnalyseData {
	
	public static void main(String[] args) {
		//String directory = "BinPacking" + File.separator + "results-CP-LarBin+SymBreak-FExact+CDBF" + File.separator;
        //String directory = "BinPacking" + File.separator + "results-MILP-MZGUROBI" + File.separator;
        //String directory = "BinPacking" + File.separator + "results-VPSolver-Gurobi" + File.separator;
        //String directory = "BinPacking" + File.separator + "results-LNSRandom-CDBF" + File.separator;
        //String directory = "BinPacking" + File.separator + "Huawei" + File.separator + "results-DBF-0.6-4" + File.separator;
		//String directory = "BinPacking" + File.separator + "results-VPSolver-Gurobi-core-28-100" + File.separator;
		String directory = "BinPacking" + File.separator + "results-Heur-BFDMKP-core-28-100" + File.separator;
		//String directory = "MultiKnapsack1D" + File.separator + "results-MKP-MZGUROBI-WSO-FromBFD" + File.separator;
		//String directory = "MultiKnapsack1D" + File.separator + "results-MKPMO-IB-BFD-SymBreak-LDS-LNS-WSPO_1-0.7" + File.separator;
		//String directory = "MultiKnapsack1D" + File.separator + "results-MKPFlatNoKP-SymBreak-LDS-LNS-WSE" + File.separator;
		//String directory = "MultiKnapsack1DAzure" + File.separator + "results-MKPMOWKP-BFD-SymBreak-LDS-LNS-WSEPO-FromBFDMKP-core-28-100" + File.separator;
		//String directory = "MultiKnapsack1DAzure" + File.separator + "results-MKP-MZGurobi-WSO-FromVP-core-28-100" + File.separator;
		String pref = "MultiKnapsack1DAzure" + File.separator;
		String[] directories = new String[]{pref + "results-MKPMOWKP-BFD-SymBreak-LDS-LNS-WSPO-FromVP-core-28-100" + File.separator,
				pref + "results-MKPMOWKP-BFD-SymBreak-LDS-LNS-WSEPO-FromVP-core-28-100" + File.separator,
				pref + "results-MKPMOWKP-BFD-SymBreak-LDS-LNS-WSO-FromVP-core-28-100" + File.separator,
				pref + "results-MKPMOWKP-BFD-SymBreak-LDS-LNS-WSEO-FromVP-core-28-100" + File.separator,};

        //String fileResultMerged = directory + "results0.json";

		//String directoryWS = "BinPacking" + File.separator + "results-Heuristic-BFD" + File.separator;
		//String directoryWS = "BinPacking" + File.separator + "results-VPSolver-Gurobi" + File.separator;
		//String directoryWS = "BinPacking" + File.separator + "results-Heur-BFD-core-28-100" + File.separator;
		//String directoryWS = "BinPacking" + File.separator + "results-Heur-BFDMKP-core-28-100" + File.separator;
		String directoryWS = "BinPacking" + File.separator + "results-VPSolver-Gurobi-core-28-100" + File.separator;

		analyseAllDirectories(directories, directoryWS);
		if (true) return;

        //analyseAllDirectories("MultiKnapsack1D", "results0.json");
        //if (true) return;

		/*test(directory);
		if (true) return;*/

        
		//if (true) return;
        //analyseBinAll(directory, fileResultMerged); //Huawei data
        /*ResultsDataSolution resKnown = new ResultsDataSolutionKnown("BinPacking1D/BPPLib/Solutions_Randomly_Generated.csv");
		analyseBinAllKnown(directory, fileResultMerged, resKnown, false);*/
        //analyseBinAllKnown(directory, directoryWS, true);

		analyseBinPackAllKnown(directory, "BinPacking" + File.separator + "results-VPSolver-Gurobi-core-28-100" + File.separator, false);

        //analyseDistrib(directory, fileResultMerged);
		//*/
		/*String pref = "BinPacking" + File.separator;
		//String[] directories = new String[]{pref + "results-CP-LarBin+SymBreak-FExact+CDBF" + File.separator, pref + "results-CP-LarBin+SymBreak-FExact+CDWF" + File.separator, pref + "results-CP-Null-CP" + File.separator};
		//String[] directories = new String[]{pref + "results-CP-LarBin+SymBreak-FExact+CDWF" + File.separator, pref + "results-CP-Null-CP" + File.separator};
		//String[] directories = new String[]{pref + "results-CP-LarBin+SymBreak-LNSRandom+FExact+CDBF" + File.separator, pref + "results-CP-LarBin+SymBreak-LNSRandom+FExact+CDWF" + File.separator, pref + "results-CP-LarBin+SymBreak-LNSRandBin+FExact+CDBF" + File.separator};
		String[] directories = new String[]{pref + "results-CP-LarBin+SymBreak-LNSRandom+FExact+CDBF" + File.separator, pref + "results-CP-LarBin+SymBreak-LNSRandom+BiLDS+FExact+CDBF" + File.separator};
		//String[] directories = new String[]{pref + "results-LDS-CDBF" + File.separator, pref + "results-LDS-CDWF" + File.separator};
		//compareAlgos(directories, 200);
		for (String directory : directories) {
			String fileResultMerged = directory + "results0.json";
			mergeFiles(directory, fileResultMerged);
			analyseBinAll(directory, fileResultMerged);
		}
		//System.out.println((new DataFilterFromResultsUnoptimal("BinPacking" + File.separator + "20250717-155155-results.json")).datasInResults());
		//*/
	}

	public static <R extends AResultsPacking1D<R, RI, DataBinPacking1D>, RI extends ResultInstanceAlgo<DataBinPacking1D, ? extends ResultSolutionPacking, ? extends RunningAlgo<DataBinPacking1D, ?, ?, ?>>> void test(String directory) {
		String directoryWS = "BinPacking" + File.separator + "results-VPSolver-Gurobi" + File.separator;
		csvMoveCurve((R) ResultsReader.readResults(directory + "dataBrut" + File.separator + "BPP_50_50_0.1_0.7_0.txt.json").ensureMonotoneResultSolution(true), directory, directoryWS, 0.1, null);

	}

    public static void analyseAllDirectories(String directory, String directoryWS) {
        Arrays.stream(new File(Config.resultFullPath + File.separator + directory).listFiles()).filter(File::isDirectory)
                .forEach(f -> analyseDir(directory + File.separator + f.getName() + File.separator, directoryWS));
    }

	public static void analyseAllDirectories(String[] directories, String directoryWS) {
		for (String dir : directories)
			analyseDir(dir, directoryWS);
	}

    public static void analyseDir(String directory, String directoryWS) {
        System.out.println("Analysing " + directory);
        //analyseBinAll(directory, fileResultMerged); //Huawei data
        /*ResultsDataSolution resKnown = new ResultsDataSolutionKnown("BinPacking1D/BPPLib/Solutions_Randomly_Generated.csv");
		analyseBinAllKnown(directory, fileResultMerged, resKnown, false);*/
        //ResultsDataSolution resKnown = new ResultsDataSolutionFromB<DataMultiKnapsack1D>((AResults<?, ? extends ResultInstanceAlgo<DataMultiKnapsack1D, ?, ?>>) ResultsReader.readResults(fileResultMerged), MKPUB::getUBMax, true);
        //System.out.println(fileResultMerged);
        analyseBinAllKnown(directory, directoryWS, true);
    }

	public static <R extends AResults<R, RI>, RI extends ResultInstanceAlgo<?, ? extends ResultSolutionPacking, ?>> AResults mergeFiles(String directory) {
		List<R> results = new ArrayList<>();
		System.out.println(directory + "dataBrut");
		for (File file : new File(Config.resultFullPath + File.separator + directory + "dataBrut").listFiles()) {
			if (file.isFile()) {
				System.out.println(file);
				results.add((R) ResultsReader.readResults(directory + "dataBrut" + File.separator + file.getName()));
			}
		}
        return AResults.merge(results.getFirst().getFuncCreateResultsList(), results);
	}

	public static <R extends AResults<R, RI>, RI extends ResultInstanceAlgo<?, ? extends ResultSolutionPacking, ? extends RunningAlgo<?, ?, ?, ?>>> void compareAlgos(String[] directories, int limitTimeSecond){
		List<R> results =  new ArrayList<>();
		for (String directory : directories) {
			String fileResult = directory + "results0.json";
			results.add((R) ResultsReader.readResults(fileResult));
		}
		if (limitTimeSecond > 0)
			for (int i = 0; i < results.size(); i++){
				R res = results.remove(i);
				results.add(i, res.cutTime(rIA -> limitTimeSecond, LimitTime.convertToChoco(limitTimeSecond)));
			}
		Map<String, List<RI>> bestsResultsData = new HashMap<String, List<RI>>();
		for (RI res0 : results.get(0).getResults()) {
			List<RI> resData = new ArrayList<RI>();
			resData.add(res0);
			for (int i = 1; i < results.size(); i++)
				for (RI res : results.get(i).getResults())
					if (res.getDataName().equals(res0.getDataName()))
						resData.add(res);
			resData.sort(Comparator.comparing(RI::getBestValueFound));
			bestsResultsData.put(res0.getDataName(), resData);
		}
		Map<String, Integer> nbBest = new HashMap<String, Integer>();
		for (R res : results) nbBest.put(res.getResults().getFirst().getAlgoName(), 0);
		for (String dataName : bestsResultsData.keySet()) {
			int bestValueFound = bestsResultsData.get(dataName).getFirst().getBestValueFound();
			for (RI res : bestsResultsData.get(dataName)) {
				if (res.getBestValueFound() == bestValueFound)
					nbBest.put(res.getAlgoName(), nbBest.get(res.getAlgoName()) + 1);
				else if (res.getAlgoName().equals("ModelBinPacking1DCP-ConstraintBP1DLargestBins+BP1DCDBFSymBreak-StrategyCDBF+FillExact-ResolutionDefault")
						|| res.getAlgoName().equals("ModelBinPacking1DCP-ConstraintBP1DLargestBins+BP1DCDBFSymBreak-StrategyCDBF+FillExact+LNS-ResolutionDefault")) {
					System.out.println();
					System.out.println(dataName);
					System.out.println(bestsResultsData.get(dataName).getFirst().getAlgoName());
					for (RI res0 : bestsResultsData.get(dataName))
						System.out.println(res0.getAlgoName() + " : " + res0.getBestValueFound());
				}
			}
		}
		System.out.println("nbBest: " + nbBest);
	}

	public static <R extends AResultsPacking1D<R, RI, DataBinPacking1D>, RI extends ResultInstanceAlgo<DataBinPacking1D, ? extends ResultSolutionPacking, ? extends RunningAlgo<DataBinPacking1D, ?, ?, ?>>> void analyseDistrib(String directory, String fileResult){
		R results = (R) ResultsReader.readResults(fileResult);
		String fileResultsSolutionKnown = "BinPacking1D/BPPLib/Solutions_Randomly_Generated.csv";
		ResultsDataSolutionKnown resKnown = new ResultsDataSolutionKnown(fileResultsSolutionKnown);
		Collection<R> resNbItems = (Collection<R>) results.groupByNbItems();
		Collection<Collection<R>> resDistribs = resNbItems.parallelStream().map(r -> (Collection<R>) r.groupBy(rIA -> {String[] nameSplit = rIA.getDataName().split("_");return "Rand=" + nameSplit[3] + "_" + nameSplit[4];})).collect(Collectors.toCollection(ArrayList::new));
		resDistribs.forEach(rs -> {
			System.out.println();
			System.out.println("-------------------------------------------");
			List<R> rsList = rs.stream().toList();
			System.out.println(rsList.getFirst().getResults().getFirst().getDataName());
			rs.forEach(r -> {
				System.out.println("Data : " + r.getResults().getFirst().getDataName());
				System.out.println("NbValOpt : " + r.filter(rIA -> rIA.getBestValueFound() == resKnown.getUB(rIA.getDataName()), "valOpt").count());
				System.out.println("Stats delta opt first solution : " + Arrays.toString(r.minMaxMeanMedianQuartilesInt(rIA -> rIA.getResultSolutions().getFirst().getValSol() - resKnown.getUB(rIA.getDataName()))));
				System.out.println("Stats delta opt last solution : " + Arrays.toString(r.minMaxMeanMedianQuartilesInt(rIA -> rIA.getBestValueFound() - resKnown.getUB(rIA.getDataName()))));
				System.out.println("Stats nb Sol found : " + Arrays.toString(r.minMaxMeanMedianQuartilesInt(rIA -> rIA.getResultSolutions().size())));
				System.out.println("Stats remplissage opt : " + Arrays.toString(r.minMaxMeanMedianQuartilesDouble(rIA -> Arrays.stream(rIA.getData().getSizesItems()).sum() * 1. / (rIA.getData().getCapacityMax() * resKnown.getUB(rIA.getDataName())))));
				System.out.println("Stats largeItems : " + Arrays.toString(r.minMaxMeanMedianQuartilesDouble(rIA -> BPLB.getLB(rIA.getData(),BPLB.LLargeItems)*1./rIA.getData().getNbItems())));
				System.out.println("Stats nbItems Per Serv At Opt : " + Arrays.toString(r.minMaxMeanMedianQuartilesDouble(rIA -> rIA.getData().getNbItems()*1./resKnown.getUB(rIA.getDataName()))));
			});
		});
		analyseDistribCurves(directory, fileResult, resKnown);
		analyseDistribCurves2(directory, fileResult, resKnown);
	}

	public static <R extends AResultsPacking1D<R, RI, DataBinPacking1D>, RI extends ResultInstanceAlgo<DataBinPacking1D, ? extends ResultSolutionPacking, ? extends RunningAlgo<DataBinPacking1D, ?, ?, ?>>> void analyseDistribCurves(String directory, String fileResult, ResultsDataSolutionKnown resKnown){
		String[] distribs = new String[]{"0.2_0.8","0.2_0.7","0.1_0.8","0.1_0.7"};
		R results = (R) ResultsReader.readResults(fileResult);
		Collection<R> resNbItems = results.groupByNbItems();
		String[][] tblCsv = new String[results.getResults().size() + 1][4];
		tblCsv[0][0] = "NBItems";
		tblCsv[0][1] = "Distrib";
		tblCsv[0][2] = "Remplissage";
		tblCsv[0][3] = "Ecart";
		int iTbl = 1;
		for (R res : resNbItems) {
			int nbItems = res.getResults().getFirst().getData().getNbItems();
			for (String distrib : distribs) {
				R resultsDist = res.filter(rIA -> rIA.getDataName().matches(".*" + distrib + ".*"), "Rand=" + distrib);
				List<List<Double>> remplToDelta = new ArrayList<List<Double>>();
				for (RI rIA : resultsDist.getResults()) {
					List<Double> vals = new ArrayList<Double>();
					vals.add(Arrays.stream(rIA.getData().getSizesItems()).sum() * 1. / (rIA.getData().getCapacityMax() * resKnown.getUB(rIA.getDataName())));
					vals.add(rIA.getResultSolutions().getFirst().getValSol() - resKnown.getUB(rIA.getDataName()) + 0.);
					remplToDelta.add(vals);
				}
				//remplToDelta.sort(Comparator.comparingDouble(lst -> lst.getFirst()));
				int iLocal = iTbl;
				for (; iLocal < iTbl + remplToDelta.size(); iLocal++) {
					tblCsv[iLocal][0] = nbItems + "";
					tblCsv[iLocal][1] = distrib;
					tblCsv[iLocal][2] = remplToDelta.get(iLocal - iTbl).getFirst() + "";
					tblCsv[iLocal][3] = remplToDelta.get(iLocal - iTbl).getLast() + "";
				}
				iTbl = iLocal;
			}
		}
		Utils.writeToFile(Config.resultFullPath + File.separator + directory + "analyseDistrib.csv", tblToCSV(tblCsv) ,false);
	}

	public static <R extends AResultsPacking1D<R, RI, DataBinPacking1D>, RI extends ResultInstanceAlgo<DataBinPacking1D, ? extends ResultSolutionPacking, ? extends RunningAlgo<DataBinPacking1D, ?, ?, ?>>> void analyseDistribCurves2(String directory, String fileResult, ResultsDataSolutionKnown resKnown){
		String[] distribs = new String[]{"0.2_0.8","0.2_0.7","0.1_0.8","0.1_0.7"};
		R results = (R) ResultsReader.readResults(fileResult);
		Collection<R> resCapaMax = results.groupByCapaMax();
		String[][] tblCsv = new String[resCapaMax.stream().mapToInt(r -> r.getResults().getFirst().getData().getCapacityMax() + 1).sum() * distribs.length + 1][4];
		tblCsv[0][0] = "CapaMax";
		tblCsv[0][1] = "Distrib";
		tblCsv[0][2] = "Size";
		tblCsv[0][3] = "Occ";
		int iTbl = 1;
		for (R res : resCapaMax) {
			int capaMax = res.getResults().getFirst().getData().getCapacityMax();
			for (String distrib : distribs) {
				R resultsDist = res.filter(rIA -> rIA.getDataName().matches(".*" + distrib + ".*"), "Rand=" + distrib);
				int[] distribSize = new int[capaMax + 1];
				for (RI rIA : resultsDist.getResults()) {
					for (int size : rIA.getData().getSizesItems()) {
						distribSize[size]++;
					}
				}
				int iLocal = 0;
				for (; iLocal < distribSize.length; iLocal++) {
					tblCsv[iTbl + iLocal][0] = capaMax + "";
					tblCsv[iTbl + iLocal][1] = distrib;
					tblCsv[iTbl + iLocal][2] = iLocal + "";
					tblCsv[iTbl + iLocal][3] = distribSize[iLocal] + "";
				}
				iTbl += iLocal;
			}
		}
		Utils.writeToFile(Config.resultFullPath + File.separator + directory + "analyseDistribData.csv", tblToCSV(tblCsv) ,false);
	}

    public static <R extends AResultsPacking1D<R, RI, DataBinPacking1D>, RI extends ResultInstanceAlgo<DataBinPacking1D, ? extends ResultSolutionPacking, ? extends RunningAlgo<DataBinPacking1D, ?, ?, ?>>> void analyseBinAll(String directory, String fileResult) {
        R results = (R) ResultsReader.readResults(fileResult);
        R res = results.filter(rIA -> rIA.getResultSolutions().size() != 1, "Not heuristic optimal");
        System.out.println("Nb unOpt at first result : " + res.filter(rIA -> rIA.isSolutionFound(), "solved").getResults().size());
        System.out.println("Nb no sol : " + res.filter(rIA -> !rIA.isSolutionFound(), "no sol").getResults().size());
        results.groupBy(rIA -> rIA.getDataName().substring(0, rIA.getDataName().indexOf("-"))).stream()
                .sorted(Comparator.comparingInt(r -> Integer.parseInt(r.getResults().getFirst().getDataName().substring(0, r.getResults().getFirst().getDataName().indexOf("-")))))
                .forEach(res1 -> {System.out.println(res1.getResults().getFirst().getDataName() + " : ");
                                                                System.out.println(Arrays.toString(Arrays.stream(res1.getFieldsTbl(rIA -> rIA.getTimeToBestSolution())).sorted().toArray()));
                                                                System.out.println(Arrays.toString(Arrays.stream(res1.getFieldsTbl(rIA -> rIA.getData().getNbItems())).sorted().toArray()));});
        results.getResults().stream().sorted(Comparator.comparingInt(rIA -> rIA.getData().getNbItems()))
                .forEach(rIA -> System.out.println(rIA.getData().getNbItems() + "-" + rIA.getDataName() + " : " + rIA.getTimeToBestSolution() + ", " + rIA.getTotalTimeRunning() + ", " + rIA.getInitTime() + " - " + rIA.getBestValueFound() + ", " + BPLB.getLB(rIA.getData(),BPLB.L1)));
        results.filter(rIA -> rIA.getBestValueFound() != BPLB.getLBMax(rIA.getData()), "Not on LB").getResults().forEach(rIA -> System.out.println(rIA.getDataName() + " : " + rIA.getBestValueFound() + ", " + BPLB.getLBMax(rIA.getData())));
        System.out.println("Unoptimal :");
        results.filter(rIA -> !rIA.isOptimalityProven(), "unoptimal").getResults().forEach(rIA -> System.out.println(rIA.getDataName()));
    }

	public static <R extends AResultsPacking1D<R, RI, DataBinPacking1D>, RI extends ResultInstanceAlgo<DataBinPacking1D, ? extends ResultSolutionPacking, ? extends RunningAlgo<DataBinPacking1D, ?, ?, ?>>> void analyseBinAllKnown(String directory, String directoryWS, boolean maximizeOpti) {
		R mergedFiles = (R) mergeFiles(directory);
		ResultsDataSolution resKnown = new ResultsDataSolutionFromB<>((AResults) mergedFiles, MKPUB::getUBMax, maximizeOpti);
		analyseBinAllKnown(directory, directoryWS, mergedFiles, resKnown, maximizeOpti);
	}

	public static <R extends AResultsPacking1D<R, RI, DataBinPacking1D>, RI extends ResultInstanceAlgo<DataBinPacking1D, ? extends ResultSolutionPacking, ? extends RunningAlgo<DataBinPacking1D, ?, ?, ?>>> void analyseBinPackAllKnown(String directory, String directoryRef, boolean maximizeOpti) {
		R mergedFiles = (R) mergeFiles(directory);
		ResultsDataSolution resKnown = new ResultsDataSolutionFromResults<>(mergeFiles(directoryRef), maximizeOpti);
		analyseBinAllKnown(directory, null, mergedFiles, resKnown, maximizeOpti);
	}


	public static <R extends AResultsPacking1D<R, RI, DataBinPacking1D>, RI extends ResultInstanceAlgo<DataBinPacking1D, ? extends ResultSolutionPacking, ? extends RunningAlgo<DataBinPacking1D, ?, ?, ?>>> void analyseBinAllKnown(String directory, String directoryWS, R results, ResultsDataSolution resKnown, boolean maximizeOpti) {
        results.ensureMonotoneResultSolution(maximizeOpti);
		if (results.filter(r -> r.getTimeToBestSolution() != r.getResultSolutions().getLast().getTimeResol(), "Not-good").count() > 0) {
			results.filter(r -> r.getTimeToBestSolution() != r.getResultSolutions().getLast().getTimeResol(), "Not-good").getResults().forEach(rIA -> {
				System.out.println("Modify TimeToBestSolution ! : " + rIA.getResultName());
				rIA.setTimeToBestSolution(rIA.getResultSolutions().getLast().getTimeResol());
			});
			//throw new  RuntimeException("Not good !");
		}
        /*R resIssue = results.filter(rIA -> rIA.isOptimalityProven() && rIA.getBestValueFound() != resKnown.getB(rIA.getResultName(), maximizeOpti), "Issue");
        if (!resIssue.getResults().isEmpty()) {
            resIssue.getResults().forEach(res -> System.out.println(res.getDataName() + "-" + res.getAlgoName() + " : " + res.getBestValueFound() + "/" +resKnown.getUB(res.getDataName())));
            System.out.println(resIssue.getResults().size());
            throw new RuntimeException("Issue in resolution !!!");
        }*/

		if (directoryWS == null) System.out.println("No directory for Warm Start ! Skip distance metrics");
		else /*if (false)*/ {
			//Stats moves first result
			List<Double> costMoves = calculateCostMoves(directory, directoryWS, new HashMap<String, Double>(), IntStream.range(0, results.getResults().size()).map(i -> 0).toArray(), results.getResults());
			DoubleSummaryStatistics stats = costMoves.stream().mapToDouble(Double::doubleValue).summaryStatistics();
			System.out.println("Stats Moves first result :");
			System.out.println(stats);
			//if (true) return;
			csvMoveCurve(results, directory, directoryWS, 0.1, null);
			//if (true) return;
			csvTimeValues(results, directory);
			csvScatterMoveAnytime(results, directory, directoryWS, resKnown, maximizeOpti, null);
		}
        //if (true) return;
        /*csvNbItemCapa(results, Config.resultFullPath + File.separator + directory + "resNbItemCapa10min.csv", resKnown);
        csvNbItemCapa(results.cutTime(ri -> 5*60, "5min"), Config.resultFullPath + File.separator + directory + "resNbItemCapa5min.csv", resKnown);
        csvNbItemCapa(results.cutTime(ri -> 60, "1min"), Config.resultFullPath + File.separator + directory + "resNbItemCapa1min.csv", resKnown);
        csvNbItemCapa(results.cutTime(ri -> 5, "5sec"), Config.resultFullPath + File.separator + directory + "resNbItemCapa5sec.csv", resKnown);
        csvNbItemCapa(results.cutTime(ri -> 1, "1sec"), Config.resultFullPath + File.separator + directory + "resNbItemCapa1sec.csv", resKnown);*/
        csvAnytimeCurve(results, directory, resKnown, maximizeOpti, 0.1, null);
        /*csvAnytimeCurve(results.filter(rIA -> rIA.getDataName().matches(".*0.2_0.8.*"), "Rand=0.2_0.8"), directory, resKnown, maximizeOpti, 0.1, "-Rand=0.2_0.8");
        csvAnytimeCurve(results.filter(rIA -> rIA.getDataName().matches(".*0.2_0.7.*"), "Rand=0.2_0.7"), directory, resKnown, maximizeOpti, 0.1, "-Rand=0.2_0.7");
        csvAnytimeCurve(results.filter(rIA -> rIA.getDataName().matches(".*0.1_0.8.*"), "Rand=0.1_0.8"), directory, resKnown, maximizeOpti, 0.1, "-Rand=0.1_0.8");
        csvAnytimeCurve(results.filter(rIA -> rIA.getDataName().matches(".*0.1_0.7.*"), "Rand=0.1_0.7"), directory, resKnown, maximizeOpti, 0.1, "-Rand=0.1_0.7");*/
        //statsBetterSolCP(results, resKnown, maximizeOpti);
        //analyseBin(results, resKnown, maximizeOpti);
        //System.out.println(results.filter(ria -> ria.getBestValueFound() == 9 + resKnown.getUB(ria.getDataName()), "tkt").getResults().getFirst().getDataName());
    }

	public static <R extends AResultsPacking1D<R, RI, DataBinPacking1D>, RI extends ResultInstanceAlgo<DataBinPacking1D, ? extends ResultSolutionPacking, ? extends RunningAlgo<DataBinPacking1D, ?, ?, ?>>> void statsBetterSolCP(R results, ResultsDataSolution resKnown, boolean maximizeOpti) {
		Collection<R> resNbItems = results.groupByNbItems();
		resNbItems.forEach(r -> {
			String nbItems = r.getNameResults().substring(r.getNameResults().lastIndexOf("-") + 1);
			R resultsUnimprovable = r.filter(ria -> ria.getResultSolutions().size() == 1 && ria.getBestValueFound() == resKnown.getB(ria.getResultName(), maximizeOpti), "-improvable");
			R resultsImprovable = r.filter(ria -> (maximizeOpti ? 1 : -1) * (resKnown.getB(ria.getResultName(), maximizeOpti) - ria.getResultSolutions().getFirst().getValSol()) > 0, "-improvable");
			R resultsImproved = resultsImprovable.filter(ria -> ria.getResultSolutions().size() > 1, "-improved");
			R resultsUnimproved = resultsImprovable.filter(ria -> ria.getResultSolutions().size() == 1, "-unimproved");
            System.out.println(nbItems + " Stats time first solution : " + Arrays.toString(r.minMaxMeanMedianQuartilesFloat(rIA -> rIA.getResultSolutions().getFirst().getTimeResol())));
            System.out.println(nbItems + " Stats time init : " + Arrays.toString(r.minMaxMeanMedianQuartilesFloat(rIA -> rIA.getInitTime())));
            Object[] timeFistSol = r.getFieldsTbl(rIA -> rIA.getResultSolutions().getFirst().getTimeResol());
            Arrays.sort(timeFistSol);
            System.out.println(nbItems + " Tbl time first sol : " + Arrays.toString(timeFistSol));
            System.out.println(nbItems + " Stats delta opt first solution : " + Arrays.toString(r.minMaxMeanMedianQuartilesInt(rIA -> rIA.getResultSolutions().getFirst().getValSol() - resKnown.getB(rIA.getResultName(), maximizeOpti))));
			System.out.println(nbItems + " Stats nb Sol found : " + Arrays.toString(r.minMaxMeanMedianQuartilesInt(rIA -> rIA.getResultSolutions().size())));
			System.out.println(nbItems + " Prop opt heuristic : " + (resultsUnimprovable.count() + 0.)/r.count());
			System.out.println(nbItems + " Prop opt heuristic with proof : " + (resultsUnimprovable.filter(ResultInstanceAlgo::isOptimalityProven, "-provedOptimal").count() +0.)/resultsUnimprovable.count());
			System.out.println(nbItems + " Prop Improved (among improvable) : " + (resultsImproved.count() + 0.) / resultsImprovable.count());
            System.out.println(nbItems + " Stats time second solution : " + Arrays.toString(resultsImproved.minMaxMeanMedianQuartilesFloat(rIA -> rIA.getResultSolutions().get(1).getTimeResol())));
			System.out.println(nbItems + " Stats distances first sol with opt unimproved : " + Arrays.toString(resultsUnimproved.minMaxMeanMedianQuartilesInt(ria -> ria.getBestValueFound() - resKnown.getB(ria.getResultName(), maximizeOpti))));
			System.out.println(nbItems + " Stats distances first sol with opt improved : " + Arrays.toString(resultsImproved.minMaxMeanMedianQuartilesInt(ria -> ria.getResultSolutions().getFirst().getValSol() - resKnown.getB(ria.getResultName(), maximizeOpti))));
		});

	}

	public static <R extends AResultsPacking1D<R, RI, DataBinPacking1D>, RI extends ResultInstanceAlgo<DataBinPacking1D, ? extends ResultSolutionPacking, ? extends RunningAlgo<DataBinPacking1D, ?, ?, ?>>> void csvNbItemCapa(R results, String fileCsv, ResultsDataSolution resKnown) {
		List<R> resultsBP1DS = results.groupByCapaMax().stream().flatMap(lr -> lr.groupByNbItems().stream()).toList();
		String[][] tbl = new String[resultsBP1DS.size()+1][11];
		tbl[0] = new String[]{"Capa", "NBItems", "Total", "Proved Optimal", "Dist0", "Dist1", "Dist2", "Dist3", "Dist4", "Dist5", "Dist+"};
		for (int i = 0; i < resultsBP1DS.size(); i++) {
			int indexCapa = resultsBP1DS.get(i).getNameResults().indexOf("CapaMax=");
			int indexEndCapa = resultsBP1DS.get(i).getNameResults().indexOf("-",  indexCapa);
			tbl[i+1][0] = resultsBP1DS.get(i).getNameResults().substring(indexCapa + 8, indexEndCapa);
			int indexNb = resultsBP1DS.get(i).getNameResults().indexOf("NBItems=");
			tbl[i+1][1] = resultsBP1DS.get(i).getNameResults().substring(indexNb + 8);
			tbl[i+1][2] = "" + resultsBP1DS.get(i).count();
			int[] nbDist = new int[7];
			int nbOpt = 0;
			for (RI rIA : resultsBP1DS.get(i).getResults())
				if (rIA.isSolutionFound())
					if (rIA.isOptimalityProven()) nbOpt ++;
					else nbDist[(rIA.getBestValueFound() - resKnown.getUB(rIA.getResultName()) > 5) ? 6 : rIA.getBestValueFound() - resKnown.getUB(rIA.getResultName())] ++;
			tbl[i+1][3] = "" + nbOpt;
			for (int j = 0; j < 7; j ++) tbl[i + 1][j + 4] = "" + nbDist[j];
			R belowBest = resultsBP1DS.get(i).filter(rIA -> rIA.getBestValueFound() >= 0 && resKnown.getUB(rIA.getResultName()) > rIA.getBestValueFound(), "-Error !");
			if (belowBest.count() > 0) {
				System.out.println("!!!!!!!!! " + resultsBP1DS.get(i).getNameResults() + " have results below best known !!! Count : " + belowBest.count());
				RI res1 = belowBest.getResults().getFirst();
				System.out.println(res1.getResultName() + " : " + res1.getBestValueFound());
			}
			R optAboveBest = resultsBP1DS.get(i).optimalInstances().filter(rIA -> resKnown.getUB(rIA.getResultName()) != rIA.getBestValueFound(), "-ButAboveOpt");
			if (optAboveBest.count() > 0) {
				System.out.println("!!!!!!!!" + resultsBP1DS.get(i).getNameResults() + " have results said optimal but above value in fileOpt !!!! Count : " + optAboveBest.count());
				RI res1 = optAboveBest.getResults().getFirst();
				System.out.println(res1.getResultName() + " : " + res1.getBestValueFound() + "(value file : " + resKnown.getUB(res1.getResultName()) + ")");
				System.out.println("LB : " + BPLB.getLBMax(res1.getData()));
			}
		}
		Utils.writeToFile( fileCsv, tblToCSV(tbl),false);
	}

    private static <R extends AResultsPacking1D<R, RI, DataBinPacking1D>, RI extends ResultInstanceAlgo<DataBinPacking1D, ? extends ResultSolutionPacking, ? extends RunningAlgo<DataBinPacking1D, ?, ?, ?>>> void csvTimeValues(R results, String directoryCsv) {
        List<R> resultsBP1DS = results.groupByNbItems().stream().toList();
        String[][] csvTbl = new String[results.getResults().size() + 1][4];
        csvTbl[0][0] = "NbItems";
        csvTbl[0][1] = "TimeInit";
        csvTbl[0][2] = "TimeFirstSol";
        csvTbl[0][3] = "TimeBestSol";
        int iTbl = 1;
        for (R r : resultsBP1DS) {
            String nbItems = r.getNameResults().substring(r.getNameResults().lastIndexOf("=") + 1);
            for (RI result : r.getResults()) {
                csvTbl[iTbl][0] = nbItems;
                csvTbl[iTbl][1] = "" + result.getInitTime();
                csvTbl[iTbl][2] = "" + result.getResultSolutions().getFirst().getTimeResol();
                csvTbl[iTbl][3] = "" + result.getTimeToBestSolution();
                iTbl++;
            }
        }
        Utils.writeToFile(Config.resultFullPath + File.separator + directoryCsv + "timeValues.csv", tblToCSV(csvTbl), false);
    }

	public static <R extends AResultsPacking1D<R, RI, DataBinPacking1D>, RI extends ResultInstanceAlgo<DataBinPacking1D, ? extends ResultSolutionPacking, ? extends RunningAlgo<DataBinPacking1D, ?, ?, ?>>> void csvAnytimeCurve(R results, String directoryCsv, ResultsDataSolution resKnown, boolean maximizeOpti, double resolution, String suffixeName) {
		List<R> resultsBP1DS = results.groupByNbItems().stream().toList();
		for (int i = 0; i < resultsBP1DS.size(); i++) {
			List<Double> x =  new ArrayList<>();
            List<Double> yMean =  new ArrayList<>();
            List<Double> yMax =  new ArrayList<>();
            List<Double> y9D =  new ArrayList<>();
            List<Double> y3Q =  new ArrayList<>();
            List<Double> y1Q =  new ArrayList<>();
            List<Double> y1D =  new ArrayList<>();
			List<Double> yMin =  new ArrayList<>();
			List<RI> resultsInstance = resultsBP1DS.get(i).getResults();
			int[] maxIndex = resultsInstance.stream().mapToInt(rIA -> rIA.getResultSolutions().size() - 1).toArray();
			int[] indexSol = IntStream.range(0, resultsBP1DS.get(i).getResults().size()).map(a -> -1).toArray();
			double t = 0;
			while (Utils.compareTbl(indexSol, maxIndex)){
				x.add(t);
				updateIndexResSol(indexSol, resultsInstance, t);
				yMean.add(calculateResSol(indexSol, resultsInstance, resKnown, maximizeOpti));
				int finalI = i;
				double[] sortedDistance = IntStream.range(0, indexSol.length).mapToDouble(a -> {
					if (indexSol[a] == -1) return -1;
					int boundValue = resKnown.getB(resultsInstance.get(a).getResultName(), maximizeOpti);
					return (resultsBP1DS.get(finalI).getResults().get(a).getResultSolutions().get(indexSol[a]).getValSol() - boundValue + 0.)/boundValue*100;
				}).filter(a -> a != -1).sorted().toArray();
				if (sortedDistance.length > 0) {
                    yMax.add(sortedDistance[sortedDistance.length - 1]);
                    y9D.add(sortedDistance[(9 * (sortedDistance.length - 1))/10]);
                    y3Q.add(sortedDistance[(3 * (sortedDistance.length - 1))/4]);
                    y1Q.add(sortedDistance[(sortedDistance.length - 1)/4]);
                    y1D.add(sortedDistance[(sortedDistance.length - 1)/10]);
					yMin.add(sortedDistance[0]);
				}
				else {
                    yMax.add(0.);
                    y9D.add(0.);
                    y3Q.add(0.);
                    y1Q.add(0.);
                    y1D.add(0.);
					yMin.add(0.);
				}
				t += resolution;
			}
			String[][] csvTbl = new String[x.size() + 1][8];
			csvTbl[0][0] = "x";
            csvTbl[0][1] = "yMean";
            csvTbl[0][2] = "yMax";
            csvTbl[0][3] = "y9D";
            csvTbl[0][4] = "y3Q";
            csvTbl[0][5] = "y1Q";
            csvTbl[0][6] = "y1D";
			csvTbl[0][7] = "yMin";
			for (int j = 1; j <= x.size(); j ++){
				csvTbl[j][0] = "" +  x.get(j-1);
                csvTbl[j][1] = "" + yMean.get(j-1);
                csvTbl[j][2] = "" + yMax.get(j-1);
                csvTbl[j][3] = "" + y9D.get(j-1);
                csvTbl[j][4] = "" + y3Q.get(j-1);
                csvTbl[j][5] = "" + y1Q.get(j-1);
                csvTbl[j][6] = "" + y1D.get(j-1);
				csvTbl[j][7] = "" + yMin.get(j-1);
			}
			if (suffixeName == null) suffixeName = "";
			Utils.writeToFile(Config.resultFullPath + File.separator + directoryCsv + "AnytimeCurve-" + resultsBP1DS.get(i).getNameResults().substring(resultsBP1DS.get(i).getNameResults().lastIndexOf('-') + 1) + suffixeName + ".csv", tblToCSV(csvTbl), false);
		}
	}

	private static <RI extends ResultInstanceAlgo<DataBinPacking1D, ? extends ResultSolutionPacking, ? extends RunningAlgo<DataBinPacking1D, ?, ?, ?>>> void updateIndexResSol(int[] indexSol, List<RI> resultsInstance, double t) {
		for (int i = 0; i < indexSol.length; i++)
			for(;indexSol[i] + 1<resultsInstance.get(i).getResultSolutions().size()
					&& resultsInstance.get(i).getResultSolutions().get(indexSol[i] + 1).getTimeResol() <= t;indexSol[i]++);
	}

	private static <RI extends ResultInstanceAlgo<DataBinPacking1D, ? extends ResultSolutionPacking, ? extends RunningAlgo<DataBinPacking1D, ?, ?, ?>>> double calculateResSol(int[] indexSol, List<RI> resultsInstance, ResultsDataSolution resKnown, boolean maximizeOpti) {
		List<Double> deltaRelative =  new ArrayList<>();
		for (int i  = 0; i < indexSol.length; i++)
			if (indexSol[i] > -1) {
				int optimalSol = resKnown.getB(resultsInstance.get(i).getResultName(), maximizeOpti);
				deltaRelative.add(calculateAnytimeValue(resultsInstance.get(i).getResultSolutions().get(indexSol[i]), optimalSol));
			}
		return deltaRelative.isEmpty() ? 0 : deltaRelative.stream().mapToDouble(Double::doubleValue).sum()/deltaRelative.size();
	}

	private static double calculateAnytimeValue(ResultSolution solution, int optimalSol) {
		return ((solution.getValSol() - optimalSol + 0.)/optimalSol*100);
	}

    public static <R extends AResultsPacking1D<R, RI, DataBinPacking1D>, RI extends ResultInstanceAlgo<DataBinPacking1D, ? extends ResultSolutionPacking, ? extends RunningAlgo<DataBinPacking1D, ?, ?, ?>>> void csvMoveCurve(R results, String directoryCsv, String directoryWS, double resolution, String suffixeName) {
        List<R> resultsBP1DS = results.groupByNbItems().stream().toList();
        for (int i = 0; i < resultsBP1DS.size(); i++) {
            Map<String, Double> nbMoves = new HashMap<>();
            List<Double> x =  new ArrayList<>();
            List<Double> yMean =  new ArrayList<>();
            List<Double> yMax =  new ArrayList<>();
            List<Double> y9D =  new ArrayList<>();
            List<Double> y3Q =  new ArrayList<>();
            List<Double> y1Q =  new ArrayList<>();
            List<Double> y1D =  new ArrayList<>();
            List<Double> yMin =  new ArrayList<>();
            List<RI> resultsInstance = resultsBP1DS.get(i).getResults();
            int[] maxIndex = resultsInstance.stream().mapToInt(rIA -> rIA.getResultSolutions().size() - 1).toArray();
            int[] indexSol = IntStream.range(0, resultsBP1DS.get(i).getResults().size()).map(a -> -1).toArray();
            double t = 0;
            while (Utils.compareTbl(indexSol, maxIndex)){
                x.add(t);
                updateIndexResSol(indexSol, resultsInstance, t);
                List<Double> costMoves = calculateCostMoves(directoryCsv, directoryWS, nbMoves, indexSol, resultsInstance).stream().filter(c -> c>= 0).sorted().toList();
                DoubleSummaryStatistics stats = costMoves.stream().mapToDouble(Double::doubleValue).summaryStatistics();
                yMean.add((stats.getCount() == 0 ? 0. : stats.getAverage()));
                yMax.add(0. + (stats.getCount() == 0 ? 0. : stats.getMax()));
                y9D.add(stats.getCount() == 0 ? 0. : costMoves.get(9*(costMoves.size() - 1)/10));
                y3Q.add(stats.getCount() == 0 ? 0. : costMoves.get(3*(costMoves.size() - 1)/4));
                y1Q.add(stats.getCount() == 0 ? 0. : costMoves.get((costMoves.size() - 1)/4));
                y1D.add(stats.getCount() == 0 ? 0. : costMoves.get((costMoves.size() - 1)/10));
                yMin.add(0. + (stats.getCount() == 0 ? 0. : stats.getMin()));
                t += resolution;
            }
            String[][] csvTbl = new String[x.size() + 1][8];
            csvTbl[0][0] = "x";
            csvTbl[0][1] = "yMean";
            csvTbl[0][2] = "yMax";
            csvTbl[0][3] = "y9D";
            csvTbl[0][4] = "y3Q";
            csvTbl[0][5] = "y1Q";
            csvTbl[0][6] = "y1D";
            csvTbl[0][7] = "yMin";
            for (int j = 1; j <= x.size(); j ++){
                csvTbl[j][0] = "" +  x.get(j-1);
                csvTbl[j][1] = "" + yMean.get(j-1);
                csvTbl[j][2] = "" + yMax.get(j-1);
                csvTbl[j][3] = "" + y9D.get(j-1);
                csvTbl[j][4] = "" + y3Q.get(j-1);
                csvTbl[j][5] = "" + y1Q.get(j-1);
                csvTbl[j][6] = "" + y1D.get(j-1);
                csvTbl[j][7] = "" + yMin.get(j-1);
            }
            if (suffixeName == null) suffixeName = "";
            Utils.writeToFile(Config.resultFullPath + File.separator + directoryCsv + "MoveCurve-" + resultsBP1DS.get(i).getNameResults().substring(resultsBP1DS.get(i).getNameResults().lastIndexOf('-') + 1) + suffixeName + ".csv", tblToCSV(csvTbl), false);
        }
    }

    private static <RI extends ResultInstanceAlgo<DataBinPacking1D, ? extends ResultSolutionPacking, ? extends RunningAlgo<DataBinPacking1D, ?, ?, ?>>>
	List<Double> calculateCostMoves(String directory, String directoryWS, Map<String, Double> nbMovesCalculated, int[] indexSol, List<RI> resultsInstance) {
        List<Double> costMoves = new ArrayList<>();
        for (int i = 0; i < resultsInstance.size(); i++) {
			costMoves.add(calculateCostMoves(directory, directoryWS, nbMovesCalculated, indexSol[i], resultsInstance.get(i), i + ""));
        }

        return costMoves;
    }

	private static <R1 extends AResults<R1, RI1>,
			R2 extends AResults<R2, RI2>,
			RI2 extends ResultInstanceAlgo<DataPackingMinMoves, ? extends ResultSolutionMinMoves, ? extends RunningAlgo<DataPackingMinMoves, ?, ?, ?>>,
			RI1 extends ResultInstanceAlgo<DataBinPacking1D, ? extends ResultSolutionPacking, ? extends RunningAlgo<DataBinPacking1D, ?, ?, ?>>>
	Double calculateCostMoves(String directory, String directoryWS, Map<String, Double> nbMovesCalculated, int indexSol, RI1 resultsInstance, String nameResultInstance) {
		if (nbMovesCalculated.get(nameResultInstance + "-" + indexSol) == null) {
			if (indexSol == -1)
				nbMovesCalculated.put(nameResultInstance + "-" + indexSol, -1.);
			else {
				String resultName = resultsInstance.getResultName();
				String fileResults =  directory + "dataMove" + File.separator + resultName + "-" + indexSol + ".json";
				R2 results;
				ResultSolutionSourceFromRIA<ResultSolutionPacking, RI1> wsSource = new ResultSolutionSourceFromRIA<>(new ResultInstanceAlgoSourceFromResults<RI1, R1>(new ResultsSourceFromFile<R1>(directoryWS + "dataBrut" + File.separator + resultName + ".json"), 0));
				if (Files.exists(Paths.get(Config.resultFullPath, fileResults))) {
					results = (R2) ResultsReader.readResults(fileResults);
				}
				else {
					ResultInstanceAlgoSourceFromResults<RI1, R1> riaSource = new ResultInstanceAlgoSourceFromResults<RI1, R1>(new ResultsSourceFromFile<R1>(directory + "dataBrut" + File.separator + resultName + ".json"), 0);
					int[] costItems = resultsInstance.getData().getSizesItems();
					DataSource<DataPackingMinMoves> dataSource = new DataSourcePackingMinMoves(wsSource, new ResultSolutionSourceFromRIA<>(riaSource, indexSol), costItems);
						/*int[] initPacking = ((ResultSolutionPacking) resultsInstance.get(i).getWarmStart()).getItemBin();
						int[] actualPacking = resultsInstance.get(i).getResultSolutions().get(indexSol[i]).getItemBin();*/
					results = (R2) PackingUtils.solveCostMoves(dataSource);
					Utils.writeObjectToFile(Config.resultFullPath + File.separator + fileResults, results);
				}

				ResultSolutionMinMoves sol = results.getResults().getFirst().getResultSolutions().getFirst();
				int costInIn = 2*sol.getMoveInIn();
				int costInOut = sol.getMoveInOut();
				int costOutIn = sol.getMoveOutIn();
				int cost = costInIn + costInOut + costOutIn;
				//int cost = sol.getMoveInIn();
				int nbBins = wsSource.read().getFirst().getValSol();
				//int nbBins = ((DataMultiKnapsack1D) resultsInstance.get(i).getData()).getMaxBinsToUse();
				nbMovesCalculated.put(nameResultInstance + "-" + indexSol, (cost + 0.)/ (resultsInstance.getData().getCapacityMax() * nbBins));
				/*if (nbMovesCalculated.get(nameResultInstance + "-" + indexSol) < 0.3) {
					System.out.println();
					System.out.println(resultsInstance.getResultName() + "-" + indexSol + ":" + nbMovesCalculated.get(nameResultInstance + "-" + indexSol));
					System.out.println("nbBins : " + nbBins);
					System.out.println("nbBinsSol : " + Arrays.stream(resultsInstance.getResultSolutions().get(indexSol).getItemBin()).distinct().count());
					System.out.println("CostInIn : " + costInIn);
					System.out.println("CostInOut : " + costInOut);
					System.out.println("CostOutIn : " + costOutIn);
					System.out.println("Cost : " + cost);
				}*/
			}
		}
		return nbMovesCalculated.get(nameResultInstance + "-" + indexSol);
	}

	public static <R extends AResultsPacking1D<R, RI, DataBinPacking1D>, RI extends ResultInstanceAlgo<DataBinPacking1D, ? extends ResultSolutionPacking, ? extends RunningAlgo<DataBinPacking1D, ?, ?, ?>>> void csvScatterMoveAnytime(R results, String directoryCsv, String directoryWS, ResultsDataSolution resKnown, boolean maximizeOpti, String suffixeName) {
		List<R> resultsBP1DS = results.groupByNbItems().stream().toList();
		for (int i = 0; i < resultsBP1DS.size(); i++) {
			Map<String, Double> nbMoves = new HashMap<>();
			List<String> nameResult = new ArrayList<String>();
			List<Integer> numSol = new ArrayList<Integer>();
			List<Double> anytimeValue = new ArrayList<Double>();
			List<Double> moveProportion = new ArrayList<Double>();
			for (RI resultInstance : resultsBP1DS.get(i).getResults()) {
				for (int iSol = 0; iSol < resultInstance.getResultSolutions().size(); iSol ++) {
					String resultName = resultInstance.getResultName();
					ResultSolutionPacking sol = resultInstance.getResultSolutions().get(iSol);
					nameResult.add(resultName);
					numSol.add(iSol);
					anytimeValue.add(calculateAnytimeValue(sol, resKnown.getB(resultName, maximizeOpti)));
					moveProportion.add(calculateCostMoves(directoryCsv, directoryWS, nbMoves, iSol, resultInstance, resultInstance.fullName()));
				}
			}
			String[][] csvTbl = new String[nameResult.size() + 1][4];
			csvTbl[0][0] = "nameResult";
			csvTbl[0][1] = "numSol";
			csvTbl[0][2] = "anytimeValue";
			csvTbl[0][3] = "moveProportion";
			for (int j = 1; j <= nameResult.size(); j ++){
				csvTbl[j][0] = nameResult.get(j-1);
				csvTbl[j][1] = "" + numSol.get(j-1);
				csvTbl[j][2] = "" + anytimeValue.get(j-1);
				csvTbl[j][3] = "" + moveProportion.get(j-1);
			}
			if (suffixeName == null) suffixeName = "";
			Utils.writeToFile(Config.resultFullPath + File.separator + directoryCsv + "ScatterMoveAnytime-" + resultsBP1DS.get(i).getNameResults().substring(resultsBP1DS.get(i).getNameResults().lastIndexOf('-') + 1) + suffixeName + ".csv", tblToCSV(csvTbl), false);
		}
	}


    public static <R extends AResultsPacking1D<R, RI, DataBinPacking1D>, RI extends ResultInstanceAlgo<DataBinPacking1D, ? extends ResultSolutionPacking, ? extends RunningAlgo<DataBinPacking1D, ?, ?, ?>>> void analyseBin(R results, ResultsDataSolution resKnown, boolean maximizeOpti) {
		System.out.println("Total count : " + results.count());
		R solvedInstances = results.solvedInstances();
		System.out.println("Solved Instances : " + solvedInstances.count());
		System.out.println("Stats time to best : " + Arrays.toString(solvedInstances.statsTimeToBest()));
		System.out.println("Stats time tot resol : " + Arrays.toString(solvedInstances.statsTimeTotResol()));
		R bestValueInstances = solvedInstances.filter(rIA -> rIA.getBestValueFound() == resKnown.getB(rIA.getResultName(), maximizeOpti), "bestValue");
		System.out.println("Stats delta best-opt : " + Arrays.toString(solvedInstances.minMaxMeanMedianQuartilesInt(rIA -> rIA.getBestValueFound() - resKnown.getB(rIA.getResultName(), maximizeOpti))));
		System.out.println("Stats delta relat best-opt : " + Arrays.toString(solvedInstances.minMaxMeanMedianQuartilesDouble(rIA -> (rIA.getBestValueFound() - resKnown.getB(rIA.getResultName(), maximizeOpti) + 0.)/resKnown.getB(rIA.getResultName(), maximizeOpti))));
		System.out.println("Best Value Instances : " + bestValueInstances.count());
		R optimalInstances = solvedInstances.optimalInstances();
		System.out.println("Optimal instances : " + optimalInstances.count());
		if (optimalInstances.count() > 0) System.out.println("Stats time to optimal : " + Arrays.toString(optimalInstances.statsTimeToBest()));
		if (optimalInstances.count() > 0) System.out.println("Stats resol time : " + Arrays.toString(optimalInstances.statsTimeTotResol()));
		System.out.println("Name Results : " + results.getNameResults());
		System.out.println("Name Results : " + optimalInstances.getNameResults());
		R res1sec = results.cutTime(ri -> 1, "1sec");
		System.out.println("Name Results : " + res1sec.getNameResults());
		System.out.print(" Count : " + res1sec.count() + " Solved : " + res1sec.solvedInstances().count() + " Optimals : " + res1sec.optimalInstances().count());
		System.out.println(results.getResults().getFirst().getResultName() + " : " + results.getResults().getFirst().getResultSolutions().size());
		System.out.println(res1sec.getResults().getFirst().getResultName() + " : " + res1sec.getResults().getFirst().getResultSolutions().size());
		Collection<R> groupsByAlgo = results.groupByAlgo();
		//Collection<Results> groupsByCapa = results.groupBy(r -> "Capa=" + r.getResultName().split("_")[2]);
		groupsByAlgo.forEach(r -> System.out.println(r.getNameResults() + " Count : " + r.count() + " Solved : " + r.solvedInstances().count() + " Optimals : " + r.optimalInstances().count()));
		results.groupByCapaMax().stream().flatMap(lr -> lr.groupByNbItems().stream()).forEach(r -> System.out.println(r.getNameResults().substring(results.getNameResults().length() + 1) + " Count : " + r.count() + " Solved : " + r.solvedInstances().count() + " Optimals : " + r.optimalInstances().count()));
		
		List<Function<RI, ?>> fieldsInTbl = new ArrayList<Function<RI, ?>>();
		List<String> nameFields = new ArrayList<String>();
		nameFields.add("Name");
		fieldsInTbl.add(ResultInstanceAlgo::fullName);
		nameFields.add("isSolutionFound");
		fieldsInTbl.add(ResultInstanceAlgo::isSolutionFound);
		nameFields.add("isOptimalityProven");
		fieldsInTbl.add(ResultInstanceAlgo::isOptimalityProven);
		nameFields.add("TimeToBestSolution");
		fieldsInTbl.add(ResultInstanceAlgo::getTimeToBestSolution);
		nameFields.add("TotalTimeRunning");
		fieldsInTbl.add(ResultInstanceAlgo::getTotalTimeRunning);
		nameFields.add("BestValueFound");
		fieldsInTbl.add(ResultInstanceAlgo::getBestValueFound);
		nameFields.add("CapaMax");
		fieldsInTbl.add(r -> r.getData().getCapacityMax());
		Set<BPLB> lbs = BPLB.getLbsFunctions().keySet();
		for (BPLB lb : lbs) {
			nameFields.add(lb.toString());
			fieldsInTbl.add(r -> BPLB.getLbs(r.getData()).get(lb));
		}
		nameFields.add("Ecart bestSol LMax");
		fieldsInTbl.add(r -> r.getBestValueFound() - BPLB.getLBMax(r.getData()));
		nameFields.add("Ecart bestSol Optimal");
		fieldsInTbl.add(r -> r.getBestValueFound() - resKnown.getB(r.getResultName(), maximizeOpti));
		System.out.print(tblToPrettyCSV(makeTbl(results, fieldsInTbl, nameFields)));
		
		//System.out.println(results.filter(r -> r.getStratName().equals("StrategyCP"), "SimpleCP").optimalInstances().filter(r -> r.getData().getLBMax() == r.getBestValueFound(), "LBOptimalFound"));
		//System.out.println(results.filter(r -> r.getStratName().equals("StrategyCP"), "SimpleCP").filter(r -> !r.isOptimalityProven(), "notOptimal").filter(r -> r.getData().getLBMax() == r.getBestValueFound(), "LBOptimalFound"));
	}
	
	public static <R extends AResults<R, RI>, RI extends ResultInstanceAlgo<?, ? extends ResultSolution, ? extends RunningAlgo<?, ?, ?, ?>>> void printTbl(R results, List<Function<RI, ?>> fieldsInTbl, List<String> nameFields) {
		nameFields.forEach(s -> System.out.print(s + ", "));
		System.out.println();
		results.getResults().forEach(r -> {fieldsInTbl.forEach(f -> System.out.print(f.apply(r) + ", ")); System.out.println();});
	}
	
	public static <R extends AResults<R, RI>, RI extends ResultInstanceAlgo<?, ? extends ResultSolution, ? extends RunningAlgo<?, ?, ?, ?>>> String[][] makeTbl(R results, List<Function<RI, ?>> fieldsInTbl, List<String> nameFields) {
		String[][] tbl = new String[results.count() + 1][fieldsInTbl.size()];
		for (int j = 0; j < nameFields.size(); j ++) {
			tbl[0][j] = nameFields.get(j);
		}
		for (int i = 0; i < results.count(); i ++)
			for (int j = 0; j < fieldsInTbl.size(); j ++) {
				tbl[i + 1][j] = "" + fieldsInTbl.get(j).apply(results.getResults().get(i));
			}
		
		return tbl;
	}
	
	public static String tblToPrettyCSV(String[][] tbl) {
		int[] maxSize = new int[tbl[0].length];
		StringBuilder csv = new StringBuilder();
		
		for (int j = 0; j < tbl[0].length; j ++)
            for (String[] strings : tbl)
                if (maxSize[j] < strings[j].length())
                    maxSize[j] = strings[j].length();

        for (String[] strings : tbl)
            for (int j = 0; j < tbl[0].length; j++) {
                csv.append(Utils.addSpaceEnd(strings[j], maxSize[j]));
                if (j == tbl[0].length - 1) csv.append("\n");
                else csv.append(", ");
            }
		
		return csv.toString();
	}

	public static String tblToCSV(String[][] tbl) {
		StringBuilder csv = new StringBuilder();

		for (String[] strings : tbl)
			for (int j = 0; j < tbl[0].length; j++) {
				csv.append(strings[j]);
				if (j == tbl[0].length - 1) csv.append("\n");
				else csv.append(",");
			}

		return csv.toString();
	}
}
