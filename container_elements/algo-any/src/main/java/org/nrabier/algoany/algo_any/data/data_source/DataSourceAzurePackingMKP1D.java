package org.nrabier.algoany.algo_any.data.data_source;

import org.nrabier.algoany.algo_any.config.Config;
import org.nrabier.algoany.algo_any.data.BPLB;
import org.nrabier.algoany.algo_any.data.DataBinPacking1D;
import org.nrabier.algoany.algo_any.data.DataMultiKnapsack1D;
import org.nrabier.algoany.algo_any.utils.Utils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.sql.*;
import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;

public class DataSourceAzurePackingMKP1D extends DataSourceFinal<DataMultiKnapsack1D> {
    public static final String name = "AzureBP1D";

    protected String dimension;
    protected double fractionalTime;
    protected int randomSeed;
    protected int typeMachine;
    protected int nbVMs;
    protected int resolution;
    protected int factorPriority;
    protected MKP1DNBMaxFromBP1D nbMaxBins;

    public DataSourceAzurePackingMKP1D(){
        super(name);
    }

    public DataSourceAzurePackingMKP1D(String dataPathString, String dimension, double fractionalTime, int randomSeed, int typeMachine, int nbVMs, int resolution, int factorPriority, MKP1DNBMaxFromBP1D nbMaxBins) {
        super(name, dataPathString);
        this.dimension = dimension;
        this.fractionalTime = fractionalTime;
        this.randomSeed = randomSeed;
        this.typeMachine = typeMachine;
        this.nbVMs = nbVMs;
        this.resolution = resolution;
        this.factorPriority = factorPriority;
        this.nbMaxBins = nbMaxBins;
    }

    @Override
    protected DataMultiKnapsack1D readSingleData(Path completeSingleDataPath) throws IOException{
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + completeSingleDataPath);
             Statement stmt = connection.createStatement();) {
            /*ResultSet rs = stmt.executeQuery("SELECT machineId, COUNT(vmTypeId) as nbTypes FROM vmType GROUP BY machineId \n" +
                    "\tHAVING nbTypes = (SELECT MAX(nbTypes) FROM (SELECT COUNT(vmTypeId) as nbTypes FROM vmType GROUP BY machineId))");*/
            System.out.println("Read from : " +  completeSingleDataPath);
            if (typeMachine == -1) {
                typeMachine = stmt.executeQuery("WITH tblByMachine AS (SELECT machineId, COUNT(vmTypeId) as nbVmType FROM vmType GROUP BY machineId)\n" +
                        "\tSELECT machineId FROM tblByMachine WHERE nbVmType == (SELECT MAX(nbVmType) FROM (tblByMachine))").getInt(1);
            }
            String nbRowsRequest = "WITH vmTypeMachine AS (SELECT * FROM vmType WHERE machineId == " + typeMachine + "),\n" +
                    "\tvmTypeUsed AS (SELECT vmTypeId, COUNT(vmId) AS nbVms FROM vm WHERE starttime <= " + fractionalTime + " AND (endtime IS NULL OR endtime > " + fractionalTime + ") GROUP BY vmTypeId)\n" +
                    "SELECT SUM(nbVms) FROM vmTypeMachine INNER JOIN vmTypeUsed ON vmTypeMachine.vmTypeId == vmTypeUsed.vmTypeId;";
            //System.out.println(nbRowsRequest);
            int nbRows = stmt.executeQuery(nbRowsRequest).getInt(1);
            if (nbRows < this.nbVMs) throw new IllegalArgumentException("More VMs requested than existing : " + this.nbVMs + " VMs requested; " + nbRowsRequest + " VMs existing");
            String sqlRequest = "WITH vmTypeMachine AS (SELECT * FROM vmType WHERE machineId == " + typeMachine + "),\n" +
                    "\tvmTypeUsed AS (SELECT * FROM vm WHERE vm.starttime <= " + fractionalTime + " AND (vm.endtime IS NULL OR vm.endtime > " + fractionalTime + "))\n" +
                    "SELECT * FROM vmTypeMachine INNER JOIN vmTypeUsed ON vmTypeMachine.vmTypeId == vmTypeUsed.vmTypeId ORDER BY vmId;";
            //System.out.println(sqlRequest);
            ResultSet rs = stmt.executeQuery(sqlRequest);
            Random randomGen = new Random(this.randomSeed);
            List<Integer> rowConsidered = Utils.randomsIntsWithoutRepetition(randomGen, 1, nbRows + 1, nbVMs);
            //System.out.println(rowConsidered);
            int iItem = 0;
            //System.out.println("nbVMsFounds : " + nbRows);
            int[] sizeItems = new int[this.nbVMs];
            int[] valuesItems = new int[this.nbVMs];
            int dimCol = rs.findColumn(dimension);
            int prioCol = rs.findColumn("priority");
            while (rs.next() && iItem < rowConsidered.size())
                if (rs.getRow() == rowConsidered.get(iItem)) {
                    sizeItems[iItem] = (int) Math.ceil(rs.getDouble(dimCol) * this.resolution);
                    valuesItems[iItem] = ((1 - rs.getInt(prioCol)) * (factorPriority - 1)  + 1) * sizeItems[iItem]; //Priority services (0) have 3 time more value.
                    iItem ++;
                }
            int[] capacitiesBinsBP = IntStream.range(0, nbVMs).map(i -> resolution).toArray();
            DataBinPacking1D dataBP = new DataBinPacking1D(capacitiesBinsBP, sizeItems, "", "", this);
            int ub = 2*BPLB.getLB(dataBP, BPLB.L1);
            int[] capacitiesBins = IntStream.range(0, ub).map(i -> resolution).toArray();
            String dataName = completeSingleDataPath.getFileName().toString() + "-" + dimension + "-d" + fractionalTime + "-rSeed"
                    + randomSeed + "-nb" + nbVMs + "-M" + typeMachine + "-R" + resolution;
            String dataFile = completeSingleDataPath.toString().replace(Config.dataFullPath + File.separator, "");
            int nbBinsMax = nbMaxBins == null ? nbVMs : nbMaxBins.getFuncNBMax().apply(dataBP);
            return new DataMultiKnapsack1D(capacitiesBins, nbBinsMax, sizeItems, valuesItems, dataName, dataFile, this);
        }
        catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public String getDimension() {
        return dimension;
    }

    public double getFractionalTime() {
        return fractionalTime;
    }

    public int getRandomSeed() {
        return randomSeed;
    }

    public int getNbVMs() {
        return nbVMs;
    }

    public int getTypeMachine() {
        return typeMachine;
    }

    public int getResolution() {
        return resolution;
    }

    public MKP1DNBMaxFromBP1D getNbMaxBins() {
        return nbMaxBins;
    }
}
