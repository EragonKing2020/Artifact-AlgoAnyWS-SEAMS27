package org.nrabier.algoany.algo_any;

import org.nrabier.algoany.algo_any.config.Config;
import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.data.data_source.DataSourceHuaweiBP1D;
import org.nrabier.algoany.algo_any.utils.Utils;

import java.io.File;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AnalyseHuaweiData {
    public static void main(String[] args) {
        String directory = "BinPacking2D" + File.separator + "Huawei_vm_offline_scheduling" + File.separator + "dataset" + File.separator;
        List<DataBinPacking1D> huawei = new DataSourceHuaweiBP1D(directory, 1, 1).readDatas(null);
        //allSamePMs(huawei);
        //allAllSamePMs(huawei);
        minFactorCapacity(huawei);
        //repartitionItems(huawei, directory);
        //repartitionItemsPerInstance(huawei, directory);
    }

    public static void allSamePMs(List<DataBinPacking1D> huawei) {
        huawei.forEach(d -> {if (Arrays.stream(d.getCapacitiesBins()).anyMatch(c -> c != d.getCapacitiesBins()[0])) System.out.println("Not Same !!! " + d.getFileName());});
    }

    public static void allAllSamePMs(List<DataBinPacking1D> huawei) {
        System.out.println(huawei.stream().allMatch(d -> d.getCapacitiesBins()[0] == huawei.getFirst().getCapacitiesBins()[0]));
    }

    public static void minFactorCapacity(List<DataBinPacking1D> huawei) {
        System.out.println(huawei.stream().mapToDouble(d -> Arrays.stream(d.getSizesItems()).max().orElse(0) / (d.getCapacitiesBins()[0] + 0.)).max().getAsDouble());
    }

    public static void repartitionItems(List<DataBinPacking1D> huawei, String directory) {
        Map<Integer, Integer> repartition = new HashMap<>();
        huawei.forEach(d -> d.getNumberItemsBySize().forEach((key, value) -> repartition.merge(key, value, Integer::sum)));
        int nbTotItems = repartition.values().stream().mapToInt(Integer::intValue).sum();
        System.out.println("nbTotItems: " + nbTotItems);
        String[][] tblCsv = new String[repartition.size() + 1][2];
        tblCsv[0][0] = "Size";
        tblCsv[0][1] = "Occ";
        Integer[] keys = repartition.keySet().toArray(Integer[]::new);
        for  (int i = 0; i < keys.length; i++) {
            tblCsv[i + 1][0] = keys[i].toString();
            tblCsv[i + 1][1] = "" + (0. + repartition.get(keys[i])) / nbTotItems;
        }
        Utils.writeToFile(Config.dataFullPath + File.separator + directory + File.separator + ".." + File.separator + "analyseDistribItems.csv", AnalyseData.tblToCSV(tblCsv) ,false);
    }

    public static void repartitionItemsPerInstance(List<DataBinPacking1D> huawei, String directory) {
        int nbRows = huawei.stream().mapToInt(d -> d.getNumberItemsBySize().size()).sum();

        String[][] tblCsv = new String[nbRows + 1][4];
        tblCsv[0][0] = "Size";
        tblCsv[0][1] = "Occ";
        tblCsv[0][2] = "NbServs";
        tblCsv[0][3] = "Id";
        int[] iTbl = new int[]{0};
        huawei.forEach(d -> {int nbItems = d.getNbItems();
                    d.getNumberItemsBySize().forEach((key, val) -> {iTbl[0] ++;
                                        tblCsv[iTbl[0]][0] = "" + key;
                                        tblCsv[iTbl[0]][1] = "" + ((val + 0.)/nbItems);
                                        tblCsv[iTbl[0]][2] = d.getName().substring(0, d.getName().indexOf("-"));
                                        tblCsv[iTbl[0]][3] = d.getName().substring(d.getName().indexOf("-") + 1, d.getName().indexOf("."));});});
        Utils.writeToFile(Config.dataFullPath + File.separator + directory + File.separator + ".." + File.separator + "analyseDistribItemsPerInstance.csv", AnalyseData.tblToCSV(tblCsv) ,false);
    }
}
