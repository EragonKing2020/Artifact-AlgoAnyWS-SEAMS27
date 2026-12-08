package org.nrabier.algoany.algo_any.data.data_source;

import org.nrabier.algoany.algo_any.config.Config;
import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.utils.Utils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.stream.IntStream;

public class DataSourceBPPLib extends DataSourceFinal<DataBinPacking1D> {
    public static final String name = "BPPLib";

    public DataSourceBPPLib(){
        super(name);
    }

    public DataSourceBPPLib(String dataPathString) {
        super(name, dataPathString);
    }

    @Override
    protected DataBinPacking1D readSingleData(Path completeSingleDataPath) throws IOException {
        File file = completeSingleDataPath.toFile();
        String fileContent = Utils.readFile(file);
        String[] lines = Arrays.stream(fileContent.split("\r\n")).flatMap(s -> Arrays.stream(s.split("\n"))).toArray(String[]::new);
        int nbItems = Integer.parseInt(lines[0]);
        int capacity = Integer.parseInt(lines[1]);
        int[] capacities = IntStream.range(0, nbItems).map(i -> capacity).toArray();
        int[] sizes = new int[nbItems];
        for (int i = 0; i < nbItems; i ++) sizes[i] = Integer.parseInt(lines[i + 2]);
        return new DataBinPacking1D(capacities, sizes, file.getName(), completeSingleDataPath.toString().replaceFirst(Config.dataFullPath + File.separator, ""), this);
    }
}
