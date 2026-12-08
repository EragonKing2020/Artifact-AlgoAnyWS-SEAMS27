package org.nrabier.algoany.algo_any.data.data_filter;

import org.nrabier.algoany.algo_any.config.Config;

import java.io.File;
import java.io.FileFilter;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

public class DataFilterFromFileNameResults extends DataFilter {
    String directoryResults;
    String suffixFileName;
    String prefixFileName;

    public DataFilterFromFileNameResults(String directoryResults, String suffixFileName, String prefixFileName) {
        this.directoryResults = directoryResults;
        this.suffixFileName = suffixFileName;
        this.prefixFileName = prefixFileName;
    }

    public DataFilterFromFileNameResults(String directoryResults) {
        this(directoryResults, "", "");
    }

    public DataFilterFromFileNameResults() {}


    @Override
    public FileFilter getFileFilter() {
        Set<String> fileNames = resDataInDirectory();
        return (f -> !fileNames.contains(prefixFileName + f.getName() + suffixFileName));
    }

    public Set<String> resDataInDirectory(){
        File directory = new File(Config.resultFullPath + File.separator + directoryResults);
        File[] files = directory.listFiles();
        if  (files == null || files.length == 0) return new HashSet<>();
        return Arrays.stream(files).filter(f -> f.getName().endsWith(".json")).map(f -> f.getName().substring(0, f.getName().length() - ".json".length())).collect(Collectors.toSet());
    }

    public String getDirectoryResults() {
        return directoryResults;
    }

    public void setDirectoryResults(String directoryResults) {
        this.directoryResults = directoryResults;
    }

    public String getSuffixFileName() {
        return suffixFileName;
    }

    public void setSuffixFileName(String suffixFileName) {
        this.suffixFileName = suffixFileName;
    }

    public String getPrefixFileName() {
        return prefixFileName;
    }

    public void setPrefixFileName(String prefixFileName) {
        this.prefixFileName = prefixFileName;
    }
}
