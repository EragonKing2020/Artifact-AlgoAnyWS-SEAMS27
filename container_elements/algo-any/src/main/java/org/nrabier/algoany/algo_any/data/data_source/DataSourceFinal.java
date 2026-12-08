package org.nrabier.algoany.algo_any.data.data_source;

import org.nrabier.algoany.algo_any.config.Config;
import org.nrabier.algoany.algo_any.data.Data;
import org.nrabier.algoany.algo_any.data.data_filter.DataFilter;

import java.io.FileFilter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public abstract class DataSourceFinal<D extends Data> extends DataSource<D> {
    String dataPathString;
    public DataSourceFinal(String name){
        super(name);
    }

    public DataSourceFinal(String name, String dataPathString) {
        this(name);
        this.dataPathString = dataPathString;
    }

    public List<D> readDatas(DataFilter dataFilter) {
        List<D> datas = new ArrayList<D>();
        Path data = Paths.get(Config.dataFullPath, this.getDataPathString());
        Path[] dataFiles;
        FileFilter fileFilter = (dataFilter != null) ? dataFilter.getFileFilter() : f -> true;
        if (Files.isRegularFile(data)) dataFiles = fileFilter.accept(data.toFile())? new Path[] {data} : new Path[]{};
        else {
            try (Stream<Path> stream = Files.list(data)) {
            dataFiles = stream
                    .filter(Files::isRegularFile)
                    .filter(p -> fileFilter.accept(p.toFile()))
                    .toArray(Path[]::new);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        for (Path file : dataFiles) {
            try {
                datas.add(this.readSingleData(file));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        return datas;
    }

    public D readData(Path singleDataPath) {
        Path data = Paths.get(Config.dataFullPath, this.getDataPathString());
        try {
            if (Files.isRegularFile(data)) {
                Path completeSingleDataPath = Path.of(Config.dataFullPath, singleDataPath.toString());
                if (data.equals(completeSingleDataPath)) {
                    return readSingleData(data);
                }
                else {
                    throw new RuntimeException(completeSingleDataPath + " doesn't correspond to a dataFile for this source (only " + data + " can be considered)");
                }
            }
            return readSingleData(data.resolve(singleDataPath.getFileName()));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    protected abstract D readSingleData(Path completeSingleDataPath) throws IOException;

    public String getDataPathString() {
        return dataPathString;
    }

    public void setDataPathString(String dataPathString) {
        this.dataPathString = dataPathString;
    }
}
