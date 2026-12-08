package org.nrabier.algoany.algo_any.results.results;

import org.nrabier.algoany.algo_any.config.Config;
import org.nrabier.algoany.algo_any.results.ResultsReader;
import org.nrabier.algoany.algo_any.results.Source;
import org.nrabier.algoany.algo_any.utils.JsonIncludeSubTypes;

import java.io.FileNotFoundException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ResultsSourceFromFile<R extends AResults<R, ?>> extends Source<R> {
    protected String fileResult;

    protected ResultsSourceFromFile() {super();}

    public ResultsSourceFromFile(String fileResult) {
        this();
        this.fileResult = fileResult;
    }

    public List<R> read() {
        List<R> results;
        Path pathFileResult = Path.of(Config.resultFullPath, fileResult);
        if (!Files.exists(pathFileResult)) throw new RuntimeException(new FileNotFoundException("The file " + pathFileResult + " was not found."));
        if (Files.isDirectory(pathFileResult))
            results = (List<R>) ResultsReader.readDirectory(fileResult);
        else {
            results = new ArrayList<R>();
            results.add((R) ResultsReader.readResults(fileResult));
        }
        return results;
    }

    public String getFileResult() {
        return fileResult;
    }

    public void setFileResult(String fileResult) {
        this.fileResult = fileResult;
    }
}
