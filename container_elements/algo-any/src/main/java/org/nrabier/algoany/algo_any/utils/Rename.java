package org.nrabier.algoany.algo_any.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.TextNode;
import org.nrabier.algoany.algo_any.config.Config;
import org.nrabier.algoany.algo_any.data.data_source.DataSource;
import org.nrabier.algoany.algo_any.data.data_source.DataSourceBPPLib;
import org.nrabier.algoany.algo_any.data.data_source.DataSourceHuaweiBP1D;
import org.nrabier.algoany.algo_any.data.data_source.DataSourceMinizincBP1D;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

public class Rename {
    public static void main(String[] args) throws IOException {
        Stream<Path> stream = Files.walk(Paths.get(Config.resultFullPath + File.separator + "Tests"));
        //Stream<Path> stream = Files.walk(Paths.get(Config.resultFullPath + File.separator + "MultiKnapsack1D"));
        stream.filter(Files::isRegularFile).filter(p -> p.toString().endsWith(".json"))
                .forEach(path -> {
                    //System.out.println(path.toString());
                    try {
                        System.out.println(path);
                        Utils.writeToFile(path.toString(), renamePackageName(Utils.readFile(path.toFile())), false);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                });
        stream.close();
    }

    public static String renameResults(String actualContent){
        return actualContent.replace("ResultsBP1DMZ", "ResultsPacking1DMZ")
                .replace("ResultsBP1DCP", "ResultsPacking1DCP");
    }
/*
    public static String modifyDataSource(String actualContent){
        int iDataSource = actualContent.indexOf("\"dataSource\"");
        int iEndLine = actualContent.indexOf("\n", iDataSource);
        if (actualContent.charAt(iEndLine - 1) == ',')
            return actualContent;
        int iString = actualContent.indexOf("\"", iDataSource + 13);
        String dataSource = actualContent.substring(actualContent.indexOf("\"", iDataSource + 13), );

        return actualContent;
    }*/

    public static String renameResultInstanceAlgo(String actualContent){
        Map<String, String> rename = new HashMap<>();
        rename.put("ResultInstanceAlgoCPBP1D", "ResultInstanceAlgoCPPacking1D");
        rename.put("ResultInstanceAlgoMZBP1D", "ResultInstanceAlgoMZPacking1D");
        try {
            JsonNode json = Utils.readJsonNodeFromString(actualContent);
            json.valueStream().forEach(p -> {
                p.get("results").forEach(r -> {
                    ObjectNode solution = (ObjectNode) r;
                    for (String oldName : rename.keySet()) {
                        if (solution.has(oldName)) {
                            solution.set(rename.get(oldName), solution.get(oldName));
                            solution.remove(oldName);
                        }
                    }
                });
            });
            return json.toString();
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    public static String repairDataSource(String actualContent){
        try {
            JsonNode json = Utils.readJsonNodeFromString(actualContent);
            json.valueStream().forEach(p -> {
                p.get("results").forEach(r -> {
                    r.valueStream().forEach( c -> {
                        c.get("dataSource").forEach(d -> {
                            JsonNode j = d.get("dataSourceUnder");
                            if (j != null){
                                JsonNode j2 =j.get("dataSourceUnder");
                                if  (j2 != null){
                                    ObjectNode obj = (ObjectNode) d;
                                    ObjectNode node = Utils.om.createObjectNode();
                                    node.put("DataSourceMKPSSP1DFromBP1D", j);
                                    obj.put("dataSourceUnder", node);
                                }
                            }
                        });
                    });
                });
            });
            return json.toString();
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    public static String renameResultSolution(String actualContent){
        Map<String, String> rename = new HashMap<>();
        rename.put("ResultSolutionBP", "ResultSolutionPacking");
        rename.put("ResultSolutionBPCP", "ResultSolutionPackingCP");
        rename.put("ResultSolutionBPMZ", "ResultSolutionPackingMZ");
        try {
            JsonNode json = Utils.readJsonNodeFromString(actualContent);
            json.valueStream().forEach(p -> {
                p.get("results").forEach(r -> {
                    r.valueStream().forEach(c -> {
                        c.get("resultSolutions").forEach(s -> {
                            ObjectNode solution = (ObjectNode) s;
                            for (String oldName : rename.keySet()) {
                                if (solution.has(oldName)) {
                                    solution.set(rename.get(oldName), solution.get(oldName));
                                    solution.remove(oldName);
                                }
                            }
                        });
                    });
                });
            });
            return json.toString();
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    public static String renameDataSource(String actualContent){
        try {
            JsonNode json = Utils.readJsonNodeFromString(actualContent);
            json.valueStream().forEach(p -> {
                p.get("results").forEach(r -> {
                    r.valueStream().forEach(c -> {
                        try {
                            if (!c.get("dataSource").asText().isEmpty())
                                ((ObjectNode) c).set("dataSource", Utils.readJsonNodeFromString(Utils.om.writeValueAsString(getDataSource(c.get("dataSource").asText(), c.get("dataFileName").asText()))));
                        } catch (JsonProcessingException e) {
                            throw new RuntimeException(e);
                        }
                    });
                });
            });
            return json.toString();
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    public static String renameDataFileName(String actualContent) {
        try {
            JsonNode json = Utils.readJsonNodeFromString(actualContent);
            json.valueStream().forEach(p -> {
                p.get("results").forEach(r -> {
                    r.valueStream().forEach(c -> {
                        String fName = c.get("dataFileName").asText();
                        if (fName.startsWith(File.separator)) {
                            System.out.println("fName : " + fName);
                            ((ObjectNode) c).set("dataFileName", new TextNode(fName.substring(1)));
                        }
                    });
                });
            });
            return json.toString();
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    public static String renamePackageName(String actualContent) {
        return actualContent.replace("testsCPVM.tests_cp_vm", "algoany.algo_any");
    }

    public static DataSource<?> getDataSource(String dataSource, String fileName) {
        return switch (dataSource) {
            case "Minizinc2D" -> new DataSourceMinizincBP1D(fileName);
            case "BPPLib" -> new DataSourceBPPLib(fileName);
            case "Huawei2D" -> new DataSourceHuaweiBP1D(fileName, 2, 1);
            default -> null;
        };
    }

    public static Class<?> getDataSourceClass(String dataSource) {
        return switch (dataSource) {
            case "Minizinc2D" -> DataSourceMinizincBP1D.class;
            case "BPPLib" -> DataSourceBPPLib.class;
            case "Huawei2D" -> DataSourceHuaweiBP1D.class;
            default -> null;
        };
    }
}
