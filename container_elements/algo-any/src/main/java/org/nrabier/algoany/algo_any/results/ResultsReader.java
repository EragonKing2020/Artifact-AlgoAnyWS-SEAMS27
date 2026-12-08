package org.nrabier.algoany.algo_any.results;

import org.nrabier.algoany.algo_any.algo.RunningAlgo;
import org.nrabier.algoany.algo_any.config.Config;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgo;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolutionPacking;
import org.nrabier.algoany.algo_any.results.results.AResults;
import org.nrabier.algoany.algo_any.utils.Utils;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class ResultsReader {
    public static <T extends AResults<?, ?>> T readResults(String fileResult, Class<T> classResult) throws IOException {
        T results = Utils.readObjectFromFile(Config.resultFullPath + File.separator + fileResult, classResult);
        results.getResults().forEach(rIA -> rIA.setResultsFileName(fileResult));
        return results;
    }

    public static AResults<?, ?> readResults(String fileResult) {
        try {
            return readResults(fileResult, AResults.class);
        } catch (FileNotFoundException e) {
            return null;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static <RI extends ResultInstanceAlgo<?, ? extends ResultSolution, ? extends RunningAlgo<?, ?, ?, ?>>, R extends AResults<R, RI>> List<R> readDirectory(String directory) {
        List<R> results = new ArrayList<>();
        try (Stream<Path> lstFiles = Files.list(Path.of(Config.resultFullPath, directory))) {
            for (Path file : lstFiles.toList()) {
                if (!Files.isDirectory(file)) {
                    R res = (R) ResultsReader.readResults(Path.of(directory, file.getFileName().toString()).toString());
                    if (res != null)
                        results.add(res);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return results;
    }
}
