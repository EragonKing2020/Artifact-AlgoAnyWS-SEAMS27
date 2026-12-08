package org.nrabier.algoany.algo_any;

import org.nrabier.algoany.algo_any.algo.RunningAlgo;
import org.nrabier.algoany.algo_any.config.Config;
import org.nrabier.algoany.algo_any.data.*;
import org.nrabier.algoany.algo_any.data.data_source.DataSource;
import org.nrabier.algoany.algo_any.data.data_source.DataSourcePackingMinMoves;
import org.nrabier.algoany.algo_any.results.*;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgo;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolutionMinMoves;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolutionPacking;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolutionSourceFromRIA;
import org.nrabier.algoany.algo_any.results.results.AResults;
import org.nrabier.algoany.algo_any.results.results.AResultsPacking1D;
import org.nrabier.algoany.algo_any.results.results.ResultsSourceFromFile;
import org.nrabier.algoany.algo_any.utils.PackingUtils;
import org.nrabier.algoany.algo_any.utils.Utils;
import org.nrabier.algoany.algo_any.warm_start.WarmStartBuilder;
import org.nrabier.algoany.algo_any.warm_start.WarmStartBuilderFromResults;
import org.nrabier.algoany.algo_any.warm_start.WarmStartBuilderNull;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.IntStream;

public class AnalyseResultsPacking {
    public static void main(String[] args) {
        if (args.length < 1) {
            //throw new IllegalArgumentException("No args was given. Need at least a problem name (MKP or BP) and a ResultPath (Path relative to $ALGOANY_RESULTS = " + Config.resultFullPath + ") pointing a directory.");
            System.out.println("Usage : AnalyseResultsPacking [<options>] <MKP|BP> <resultPath>\nMore info with option \"--help\"");
        }

        parseArgs(args);
    }

    public static <D extends DataBinPacking1D, R extends AResultsPacking1D<R, RI, D>,
            RI extends ResultInstanceAlgo<D, ? extends ResultSolutionPacking, ? extends RunningAlgo<D, ?, ?, ?>>,
            D2 extends DataBinPacking1D, R2 extends AResults<R2, RI2>,
            RI2 extends ResultInstanceAlgo<D2, ? extends ResultSolutionPacking, ? extends RunningAlgo<D2, ?, ?, ?>>>
    void parseArgs(String[] args) {
        int iArg = 0;
        String namePB = null;
        String dir = null;
        String dirRef = null;
        String dirWS = null;
        String nextOpt = null;
        boolean moveCurve = true;
        while (iArg < args.length) {
            if (nextOpt != null) {
                switch (nextOpt) {
                    case "--refOpti":
                        if (dirRef != null) throw new IllegalArgumentException("--refOpti can be defined only once.");
                        dirRef = args[iArg];
                        nextOpt = null;
                        break;
                    case "--initState":
                        if (dirWS != null) throw new IllegalArgumentException("--initState can be defined only once.");
                        dirWS = args[iArg];
                        nextOpt = null;
                        break;
                    default:
                        throw new IllegalArgumentException("Unrecognized option \"" + nextOpt + "\". Can only be \"--refOpti <resultPath>\" or \"--initState <resultPath>\"");
                }
            }
            else if (args[iArg].startsWith("--")) {
                switch (args[iArg]) {
                    case "--noMoveCurve":
                        moveCurve = false;
                        break;
                    case "--help":
                        System.out.println("Usage : AnalyseResultsPacking [<options>] <MKP|BP> <resultPath>\n" +
                                "Analyse the results of <resultPath>, results of the packing problem MKP or BP." +
                                "Create csv files to draw the anytime curve and the move curve of theses results grouped by the number of items considered.\n\n" +
                                "Mandatory :\n" +
                                "<MKP|BP> : The problem type : MultiKnapsack (MKP) or BinPacking (BP) of the results to analyse.\n" +
                                "<resultPath> : The path to the directory of the results, in the format \"path/to/dir/\". This path is " +
                                            "relative to the directory $ALGOANY_RESULTS (here \"" + Config.resultFullPath + "\")." +
                                            " The results in the subdirectory \"dataBrut\" will be analysed.\n" +
                                "[Options] :\n" +
                                "--help : Display this message.\n" +
                                "--noMoveCurve : Do not generate moveCurve (only anytime curve will be calculated)\n" +
                                "--initState <rPathInit> : The path pointing on a directory containing the initial states " +
                                            "for all the instances considered. It is also relative to $ALGOANY_RESULTS." +
                                            "It is mandatory for results that was not considering an initial state, and overwrite " +
                                            "existing initial state in the calculation of the move curve. The calculation of the " +
                                            "proportion of movement is cached in the subdirectory \"dataMove\". Delete it to start the " +
                                            "calculation from scratch when running the analysis again.\n" +
                                "--refOpti <rPathRef> : The path pointing on a directory containing the reference values " +
                                            "(for the value the algorithm seek to optimise) for all the instances considered. " +
                                            "It is also relative to $ALGOANY_RESULTS. If not provided, the dantzig upper bound is used " +
                                            "for MKP, and the L2 bound is used for BP.");
                        return;
                    default: nextOpt = args[iArg];
                }
            } else if (namePB == null) {
                namePB = args[iArg];
            } else if (dir == null) {
                dir = args[iArg];
            } else {
                throw new IllegalArgumentException("A problem name and a resultDirectory are already provided (" + namePB + ", " + dir + "), but \"" + args[iArg] + "\" was found too.");
            }
            iArg ++;
        }
        if (nextOpt != null) throw new IllegalArgumentException("Unrecognized or uncompleted option \"" + nextOpt + "\". Can be \"--refOpti <rasultPath>\" or \"--initState <resultPath>\"");
        if (dir == null) throw new IllegalArgumentException("No resultDirectory was given. It need one.");
        if (namePB == null) throw new IllegalArgumentException("No problem name was given. It need one.");
        if (!namePB.equals("MKP") && !namePB.equals("BP")) throw new IllegalArgumentException("The problem name must be MKP or BP. Found " + namePB + ".");
        System.out.println("Read results (" + dir + ").");
        List<R> resultsLst = ResultsReader.readDirectory(dir + "dataBrut" + File.separator);
        R mergedResults = AResults.merge(resultsLst.getFirst().getFuncCreateResultsList(), resultsLst);
        System.out.println("Done.");
        if (moveCurve && dirWS == null && mergedResults.getResults().stream().anyMatch(rIA -> rIA.getWarmStartBuilder() == null || rIA.getWarmStartBuilder() instanceof WarmStartBuilderNull))
            throw new IllegalArgumentException("\"--initialState must be provided as results considered do not have one defined.\"");
        if (dirWS != null) {
            System.out.println("dirInit : " + dirWS);
            String dirWSf = dirWS;
            mergedResults.getResults().forEach(rIA -> {
                String fileWS = dirWSf + File.separator + rIA.getResultName() + ".json";
                rIA.setWarmStartBuilder(new WarmStartBuilderFromResults<D, ResultSolutionPacking>(new ResultsSourceFromFile<>(fileWS)));
            });
        }
        boolean maximizeOpti = namePB.equals("MKP");
        ResultsDataSolution bounds;
        if (dirRef == null) {
            Function<? super D, Integer> funcBound = getFuncBoundPB(namePB);
            bounds = new ResultsDataSolutionFromB<>(mergedResults, funcBound, maximizeOpti);
        }
        else {
            System.out.println("dirRefOpti : " + dirRef);
            List<R2> lstRefs = ResultsReader.readDirectory(dirRef);
            if (lstRefs.isEmpty()) throw new IllegalArgumentException("No references found in " + dirRef);
            bounds = new ResultsDataSolutionFromResults<>(AResults.merge(lstRefs), maximizeOpti);
        }
        analysePacking(dir, mergedResults, bounds, maximizeOpti, moveCurve);
    }

    public static <D extends DataBinPacking1D> Function<? super D, Integer> getFuncBoundPB(String namePB) {
        return namePB.equals("MKP") ? (Function<? super D, Integer>) funcBoundMKP() : BPLB::getLBMax;
    }

    protected static <D extends DataMultiKnapsack1D> Function<? super D, Integer> funcBoundMKP() {
        return MKPUB::getUBMax;
    }

    public static <D extends DataBinPacking1D, R extends AResultsPacking1D<R, RI, D>,
            RI extends ResultInstanceAlgo<D, ? extends ResultSolutionPacking, ? extends RunningAlgo<D, ?, ?, ?>>>
    void analysePacking(String dir, R results, ResultsDataSolution bounds, boolean maximizeOpti, boolean moveCurve) {
        results.ensureMonotoneResultSolution(maximizeOpti);
        results.filter(r -> r.getTimeToBestSolution() != r.getResultSolutions().getLast().getTimeResol(), "Not-good").getResults().forEach(rIA -> {
            System.out.println("Modify TimeToBestSolution ! : " + rIA.getResultName());
            rIA.setTimeToBestSolution(rIA.getResultSolutions().getLast().getTimeResol());
        });
        System.out.println("Calculation and CSV anytime curve.");
        csvAnytimeCurve(results, dir, bounds, maximizeOpti, 0.1, null);
        System.out.println("CSV Time first solution");
        csvTimeValues(results, dir);
        if (moveCurve) {
            System.out.println("Calculation and CSV Move Curve");
            csvMoveCurve(results, dir, 0.1, null);
            System.out.println("CSV Move Anytime");
            csvScatterMoveAnytime(results, dir, bounds, maximizeOpti, null);
        }
    }

    private static <D extends DataBinPacking1D, R extends AResultsPacking1D<R, RI, D>,
            RI extends ResultInstanceAlgo<D, ? extends ResultSolutionPacking, ? extends RunningAlgo<D, ?, ?, ?>>>
    void csvTimeValues(R results, String directoryCsv) {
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
        Utils.writeToFile(Config.resultFullPath + File.separator + directoryCsv + "timeValues.csv", Utils.tblToCSV(csvTbl), false);
    }

    public static <D extends DataBinPacking1D, R extends AResultsPacking1D<R, RI, D>,
            RI extends ResultInstanceAlgo<D, ? extends ResultSolutionPacking, ? extends RunningAlgo<D, ?, ?, ?>>>
    void csvAnytimeCurve(R results, String directoryCsv, ResultsDataSolution bounds, boolean maximizeOpti, double resolution, String suffixeName) {
        BiFunction<int[], List<RI>, List<Double>> funcCalculationAnytime = (indexSol, rIs) -> calculateResSol(indexSol, rIs, bounds, maximizeOpti);
        csvCurveTime(results, directoryCsv, resolution, suffixeName, funcCalculationAnytime, "AnytimeCurve");
    }

    public static <D extends DataBinPacking1D, R extends AResultsPacking1D<R, RI, D>,
            RI extends ResultInstanceAlgo<D, ? extends ResultSolutionPacking, ? extends RunningAlgo<D, ?, ?, ?>>>
    void csvMoveCurve(R results, String directoryCsv, double resolution, String suffixeName) {
        Map<String, Double> nbMoves = new HashMap<>();
        BiFunction<int[], List<RI>, List<Double>> funcCalculationMove = (indexSol, rIs) -> calculateCostMoves(directoryCsv, nbMoves, indexSol, rIs).stream().filter(c -> c>= 0).toList();
        csvCurveTime(results, directoryCsv, resolution, suffixeName, funcCalculationMove, "MoveCurve");
    }

    public static <D extends DataBinPacking1D, R extends AResultsPacking1D<R, RI, D>,
            RI extends ResultInstanceAlgo<D, ? extends ResultSolutionPacking, ? extends RunningAlgo<D, ?, ?, ?>>>
    void csvCurveTime(R results, String directoryCsv, double resolution, String suffixeName, BiFunction<int[], List<RI>, List<Double>> valueTime, String nameCurve) {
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
                List<Double> values = valueTime.apply(indexSol, resultsInstance).stream().sorted().toList();//calculateCostMoves(directoryCsv, nbMoves, indexSol, resultsInstance).stream().filter(c -> c>= 0).sorted().toList();
                DoubleSummaryStatistics stats = values.stream().mapToDouble(Double::doubleValue).summaryStatistics();
                yMean.add((stats.getCount() == 0 ? 0. : stats.getAverage()));
                yMax.add(0. + (stats.getCount() == 0 ? 0. : stats.getMax()));
                y9D.add(stats.getCount() == 0 ? 0. : values.get(9*(values.size() - 1)/10));
                y3Q.add(stats.getCount() == 0 ? 0. : values.get(3*(values.size() - 1)/4));
                y1Q.add(stats.getCount() == 0 ? 0. : values.get((values.size() - 1)/4));
                y1D.add(stats.getCount() == 0 ? 0. : values.get((values.size() - 1)/10));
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
            Utils.writeToFile(Config.resultFullPath + File.separator + directoryCsv + nameCurve +  "-" + resultsBP1DS.get(i).getNameResults().substring(resultsBP1DS.get(i).getNameResults().lastIndexOf('-') + 1) + suffixeName + ".csv", Utils.tblToCSV(csvTbl), false);
        }
    }

    private static <D extends DataBinPacking1D,
            RI extends ResultInstanceAlgo<D, ? extends ResultSolutionPacking, ? extends RunningAlgo<D, ?, ?, ?>>>
    void updateIndexResSol(int[] indexSol, List<RI> resultsInstance, double t) {
        for (int i = 0; i < indexSol.length; i++)
            for(;indexSol[i] + 1<resultsInstance.get(i).getResultSolutions().size()
                    && resultsInstance.get(i).getResultSolutions().get(indexSol[i] + 1).getTimeResol() <= t;indexSol[i]++);
    }

    private static <D extends DataBinPacking1D,
            RI extends ResultInstanceAlgo<D, ? extends ResultSolutionPacking, ? extends RunningAlgo<D, ?, ?, ?>>>
    List<Double> calculateResSol(int[] indexSol, List<RI> resultsInstance, ResultsDataSolution resKnown, boolean maximizeOpti) {
        List<Double> deltaRelative =  new ArrayList<>();
        for (int i  = 0; i < indexSol.length; i++)
            if (indexSol[i] > -1) {
                int boundValue = resKnown.getB(resultsInstance.get(i).getResultName(), maximizeOpti);
                deltaRelative.add(calculateAnytimeValue(resultsInstance.get(i).getResultSolutions().get(indexSol[i]), boundValue));
            }
        return deltaRelative;
    }

    private static double calculateAnytimeValue(ResultSolution solution, int boundValue) {
        return ((solution.getValSol() - boundValue + 0.)/boundValue*100);
    }

    private static <D extends DataBinPacking1D,
            RI extends ResultInstanceAlgo<D, ? extends ResultSolutionPacking, ? extends RunningAlgo<D, ?, ?, ?>>>
    List<Double> calculateCostMoves(String directory, Map<String, Double> nbMovesCalculated, int[] indexSol, List<RI> resultsInstance) {
        List<Double> costMoves = new ArrayList<>();
        int nbItems = resultsInstance.getFirst().getData().getNbItems();
        for (int i = 0; i < resultsInstance.size(); i++) {
            costMoves.add(calculateCostMoves(directory, nbMovesCalculated, indexSol[i], new SourceFromInstance<>(resultsInstance.get(i)), nbItems + "-" + i));
        }

        return costMoves;
    }

    private static <R2 extends AResults<R2, RI2>,
            RI2 extends ResultInstanceAlgo<DataPackingMinMoves, ? extends ResultSolutionMinMoves, ? extends RunningAlgo<DataPackingMinMoves, ?, ?, ?>>,
            D extends DataBinPacking1D,
            RI1 extends ResultInstanceAlgo<D, ? extends ResultSolutionPacking, ? extends RunningAlgo<D, ?, ?, ?>>>
    Double calculateCostMoves(String directory, Map<String, Double> nbMovesCalculated, int indexSol, Source<RI1> riaSource, String nameResultInstance) {
        RI1 resultsInstance = riaSource.read().getFirst();
        if (nbMovesCalculated.get(nameResultInstance + "-" + indexSol) == null) {
            if (indexSol == -1)
                nbMovesCalculated.put(nameResultInstance + "-" + indexSol, -1.);
            else {
                String resultName = resultsInstance.getResultName();
                String fileResults =  directory + "dataMove" + File.separator + resultName + "-" + indexSol + ".json";
                R2 results;
                Source<ResultSolutionPacking> wsSource = new SourceFromInstance<>(resultsInstance.getWarmStart());
                if (Files.exists(Paths.get(Config.resultFullPath, fileResults))) {
                    results = (R2) ResultsReader.readResults(fileResults);
                }
                else {
                    int[] costItems = resultsInstance.getData().getSizesItems();
                    DataSource<DataPackingMinMoves> dataSource = new DataSourcePackingMinMoves(wsSource, new ResultSolutionSourceFromRIA<>(riaSource, indexSol), costItems);
					results = (R2) PackingUtils.solveCostMoves(dataSource);
                    Utils.writeObjectToFile(Config.resultFullPath + File.separator + fileResults, results);
                }

                ResultSolutionMinMoves sol = results.getResults().getFirst().getResultSolutions().getFirst();
                int costInIn = 2*sol.getMoveInIn();
                int costInOut = sol.getMoveInOut();
                int costOutIn = sol.getMoveOutIn();
                int cost = costInIn + costInOut + costOutIn;
                int nbBins = Math.max(wsSource.read().getFirst().getValSol(), resultsInstance.getData().getNbBins());
                nbMovesCalculated.put(nameResultInstance + "-" + indexSol, (cost + 0.)/ (resultsInstance.getData().getCapacityMax() * nbBins));
            }
        }
        return nbMovesCalculated.get(nameResultInstance + "-" + indexSol);
    }

    public static <D extends DataBinPacking1D, R extends AResultsPacking1D<R, RI, D>,
            RI extends ResultInstanceAlgo<D, ? extends ResultSolutionPacking, ? extends RunningAlgo<D, ?, ?, ?>>>
    void csvScatterMoveAnytime(R results, String directoryCsv, ResultsDataSolution resKnown, boolean maximizeOpti, String suffixeName) {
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
                    moveProportion.add(calculateCostMoves(directoryCsv, nbMoves, iSol, new SourceFromInstance<>(resultInstance), resultInstance.fullName()));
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
            Utils.writeToFile(Config.resultFullPath + File.separator + directoryCsv + "ScatterMoveAnytime-" + resultsBP1DS.get(i).getNameResults().substring(resultsBP1DS.get(i).getNameResults().lastIndexOf('-') + 1) + suffixeName + ".csv", Utils.tblToCSV(csvTbl), false);
        }
    }
}
