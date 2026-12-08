package org.nrabier.algoany.algo_any.external.data_converter;

import org.nrabier.algoany.algo_any.algo.AlgoVPSolver;
import org.nrabier.algoany.algo_any.algo.RunningAlgoVPSolver;
import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.data.data_source.DataSource;
import org.nrabier.algoany.algo_any.external.parsed_data.ParsedDataVPSolver;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgo;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolutionPacking;
import org.nrabier.algoany.algo_any.utils.ExecCmd;
import org.nrabier.algoany.algo_any.utils.Utils;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;

public class DataConverterVPSolver extends DataConverter<DataBinPacking1D, ParsedDataVPSolver, ResultSolutionPacking, RunningAlgoVPSolver, AlgoVPSolver, DataConverterVPSolver> {
    protected Path graphFile;
    protected Path resultDirectory;

    protected Future<?> directoryWatcher;
    protected WatcherVPSolver watcher;
    protected ExecutorService executorWatcher;
    protected AtomicBoolean stopDirWatcher;
    protected Future<?> convResult;
    protected ExecutorService executorConvResults;
    protected long timeStart;
    protected float totalTimeRunning;

    public DataConverterVPSolver() {
        super(new ParsedDataVPSolver());
        resultDirectory = Utils.createTempDirData("vpSolver-results", "");
        graphFile = Utils.createTempFileData("vpSolver-graph", ".afg", "");
    }

    @Override
    public Path convertData(RunningAlgoVPSolver runAlgo) {
        DataBinPacking1D data = runAlgo.getData();
        ResultSolutionPacking warmStart = runAlgo.getWarmStart();
        Map<Integer, Integer> itemsByType = data.getNumberItemsBySize();
        String dataVBP = "1\n" + data.getCapacityMax() + "\n" + itemsByType.size() + "\n";
        StringBuilder sb = new StringBuilder();
        itemsByType.entrySet().stream().sorted(Comparator.comparingInt(Map.Entry::getKey)).forEach(e -> sb.append(e.getKey()).append(" ").append(e.getValue()).append("\n"));
        dataVBP += sb.toString();
        Path dataFile = null;
        Path modelFile = null;
        try {
            dataFile = Utils.createTempFileData("vpSolver-data", ".vbp", dataVBP);
            modelFile = Utils.createTempFileData("vpSolver-model", ".mps", "");
            long timeStart = System.currentTimeMillis();
            ExecCmd.execAndWait(runAlgo.getAlgo().getPathVPSolver().toString() + File.separator + "vbp2afg " + dataFile.toString() + " " + graphFile.toString());
            ExecCmd.execAndWait(runAlgo.getAlgo().getPathVPSolver().toString() + File.separator + "afg2mps " + graphFile.toString() + " " + modelFile.toString());
            long timeStop = System.currentTimeMillis();
            runAlgo.setInitTime((timeStop -  timeStart) / 1000F);
        } catch (IOException | ExecutionException | InterruptedException e) {
            throw new RuntimeException(e);
        }
        return modelFile;
    }

    @Override
    public void startParse(RunningAlgoVPSolver runAlgo, ResultInstanceAlgo<DataBinPacking1D, ?, RunningAlgoVPSolver> resultInstanceAlgo){
        try {
            WatchService watcher = FileSystems.getDefault().newWatchService();
            getResultDirectory().register(watcher, StandardWatchEventKinds.ENTRY_CREATE);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        PipedInputStream in = new PipedInputStream();
        PipedOutputStream out;
        try {
            out = new PipedOutputStream(in);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        BufferedReader reader = new BufferedReader(new InputStreamReader(in));
        stopDirWatcher = new AtomicBoolean(false);
        executorWatcher =  Executors.newSingleThreadExecutor();
        watcher = new WatcherVPSolver(getResultDirectory(), "result", out, stopDirWatcher);
        directoryWatcher = executorWatcher.submit(watcher);
        executorConvResults = Executors.newSingleThreadExecutor();
        timeStart = System.currentTimeMillis();
        convResult = executorConvResults.submit(() -> {
            try {
                Path resultDirectory = Path.of(getResultDirectory().toString());
                reader.lines().forEachOrdered(line -> {
                    Path fileResults = resultDirectory.resolve(line.substring(0, line.indexOf(",")));
                    long timeFileResult = Long.parseLong(line.substring(line.indexOf(",") + 1));
                    parseFileResult(fileResults, timeFileResult, runAlgo, resultInstanceAlgo);
                });
            } finally {
                try {
                    reader.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        });
    }

    protected void parseFileResult(Path fileResults, long timeResult, RunningAlgoVPSolver runAlgo, ResultInstanceAlgo<DataBinPacking1D, ?, RunningAlgoVPSolver> resultInstanceAlgo) {
        getParsedData().setActualTimeResol((timeResult - timeStart) / 1000F);
        getParsedData().setSolutionFound(true);
        getParsedData().setTimeResolBestSolutionFound(getParsedData().getActualTimeResol());
        String solStr;
        try {
            solStr = ExecCmd.execAndWait(runAlgo.getAlgo().getPathVPSolver().toString() + File.separator + "vbpsol " + graphFile.toString() + " " + fileResults.toString());
        } catch (IOException | ExecutionException | InterruptedException e) {
            throw new RuntimeException(e);
        }
        Map<Integer, List<Integer>> itemGrouped = runAlgo.getData().getItemsGroupedBySize();
        List<Integer> keyListSorted = itemGrouped.keySet().stream().sorted().toList();
        AtomicInteger iBin = new AtomicInteger();
        AtomicInteger nbBins = new AtomicInteger();
        int[] itemBin = new int[runAlgo.getData().getNbItems()];
        Pattern pattern = Pattern.compile("^\\d");
        solStr.lines().forEachOrdered(line -> {
            if (line.startsWith("Objective:")) {
                nbBins.set(Integer.parseInt(line.substring(line.indexOf(" ") + 1)));
            }
            if (!pattern.matcher(line).find()) return;
            int mult = Integer.parseInt(line.substring(0, line.indexOf(" ")));
            List<Integer> items = new ArrayList<>();
            int i = line.indexOf("[");
            if (line.charAt(i + 1) == ']') return;
            boolean end = false;
            while (!end){
                int i2 = line.indexOf(",", i);
                if (i2 == -1){
                    end = true;
                    i2 = line.length() - 1;
                }
                items.add(Integer.parseInt(line.substring(line.indexOf("=", i) + 1, i2)));
                i = i2 + 1;
            }
            for (int m = 0; m < mult; m++) {
                int bin = iBin.incrementAndGet();
                for (Integer item : items) {
                    List<Integer> itemsData = itemGrouped.get(keyListSorted.get(item - 1));
                    itemBin[itemsData.removeFirst()] = bin - 1;
                }
            }
        });

        getParsedData().setActualValueFound(nbBins.get());
        getParsedData().setItemBin(itemBin);
        if (resultInstanceAlgo != null) resultInstanceAlgo.addResultSolution(runAlgo);
    }

    @Override
    public void endParse(RunningAlgoVPSolver runAlgo, ResultInstanceAlgo<DataBinPacking1D, ?, RunningAlgoVPSolver> resultInstanceAlgo){
        getParsedData().setActualTimeResol(totalTimeRunning);
        try {
            stopDirWatcher.set(true);
            System.out.println("Wait end parse....");
            if (!watcher.isTakingKeyEmpty()) {
                directoryWatcher.get();
            } else {
                directoryWatcher.cancel(true);
            }
            System.out.println("Wait end parse 2....");
            if (!convResult.isDone())
                convResult.get();
            System.out.println("Ended !");
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException(e);
        } finally {
            executorWatcher.shutdownNow();
            executorConvResults.shutdownNow();
        }
    }

    @Override
    public void parseOutput(String lineOutput, RunningAlgoVPSolver runAlgo, ResultInstanceAlgo<DataBinPacking1D, ?, RunningAlgoVPSolver> resultInstanceAlgo) {
        //System.out.println("---- " + lineOutput);
        if (lineOutput.startsWith("Optimal solution found")) parsedData.setOptimalityProven(true);
        else if (lineOutput.startsWith("Solution count")) {
            totalTimeRunning = (System.currentTimeMillis() - timeStart) / 1000F;
        }
        else if (lineOutput.startsWith("Presolve time:")) {
            int i = lineOutput.indexOf(":");
            parsedData.setTimePresolving(Float.parseFloat(lineOutput.substring(i + 2, lineOutput.indexOf("s", i))));
        }
    }

    public Path getResultDirectory() {
        return resultDirectory;
    }
}
