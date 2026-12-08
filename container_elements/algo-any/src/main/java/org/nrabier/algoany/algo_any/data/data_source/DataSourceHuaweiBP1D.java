package org.nrabier.algoany.algo_any.data.data_source;

import com.fasterxml.jackson.databind.JsonNode;
import org.nrabier.algoany.algo_any.config.Config;
import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.utils.Utils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.stream.IntStream;

public class DataSourceHuaweiBP1D extends DataSourceFinal<DataBinPacking1D> {
    public static final String name = "HuaweiBP1D";

    protected float factorCapacity;
    protected float factorSize;

    public DataSourceHuaweiBP1D(){
        super(name);
    }

    public DataSourceHuaweiBP1D(String dataPathString, float factorCapacity, float factorSize) {
        super(name, dataPathString);
        this.factorCapacity = factorCapacity;
        this.factorSize = factorSize;
    }

    @Override
    protected DataBinPacking1D readSingleData(Path completeSingleDataPath) throws IOException{
        File file = completeSingleDataPath.toFile();
        JsonNode allPMs = Utils.readJsonNodeFromString(Utils.readFile(file));
        int[] capacities = IntStream.range(0, (int)(factorSize * allPMs.size())).map(i -> (int) (factorCapacity*allPMs.get(i % allPMs.size()).get("total_cpu").asDouble())).toArray();
        int[] sizes = allPMs.valueStream().flatMap(pm -> pm.get("vms").valueStream()).mapToInt(vm -> vm.get("vcpus").asInt()).toArray();
        return new DataBinPacking1D(capacities, sizes, file.getName(), completeSingleDataPath.toString().replace(Config.dataFullPath, ""), this);
    }

    public float getFactorCapacity() {
        return factorCapacity;
    }

    public float getFactorSize() {
        return factorSize;
    }
}
