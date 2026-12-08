package org.nrabier.algoany.algo_any.data.data_source;

import org.nrabier.algoany.algo_any.config.Config;
import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.utils.Utils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.stream.IntStream;

public class DataSourceMinizincBP1D extends DataSourceFinal<DataBinPacking1D> {
    public static final String name = "MinizincBP1D";

    public DataSourceMinizincBP1D(){
        super(name);
    }

    public DataSourceMinizincBP1D(String dataPathString) {
        super(name, dataPathString);
    }

    @Override
    protected DataBinPacking1D readSingleData(Path completeSingleDataPath) throws IOException {
        File file = completeSingleDataPath.toFile();
        String fileContent = Utils.readFile(file);
        int nbItems = 0;
        int capacity = 0;
        String sizesStr = "";
        for (String line : Arrays.stream(fileContent.split("\r\n")).flatMap(s -> Arrays.stream(s.split("\n"))).toList()) {
            //System.out.println(line);
            int indexEqual = line.indexOf('=');
            String pref = line.substring(0, indexEqual).trim();
            switch (pref) {
                case "N" :
                    nbItems = Integer.parseInt(line.substring(indexEqual + 1, line.lastIndexOf(';')).trim());
                    break;
                case "W" :
                    capacity = Integer.parseInt(line.substring(indexEqual + 1, line.lastIndexOf(';')).trim());
                    break;
                case "ItemWidth" :
                    sizesStr = line.substring(indexEqual + 1);
                    break;
            }
        }
        int capaFinal = capacity;
        int[] capacities = IntStream.range(0, nbItems).map(i -> capaFinal).toArray();
        int[] sizes = Arrays.stream(sizesStr.substring(sizesStr.indexOf('[') + 1, sizesStr.indexOf(']')).split(",")).mapToInt(s -> Integer.parseInt(s.trim())).toArray();
        return new DataBinPacking1D(capacities, sizes, file.getName(), completeSingleDataPath.toString().replaceFirst(Config.dataFullPath + File.separator, ""), this);
    }
}
