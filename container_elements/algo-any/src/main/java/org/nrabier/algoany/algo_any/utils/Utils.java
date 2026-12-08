package org.nrabier.algoany.algo_any.utils;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import com.fasterxml.jackson.core.TreeNode;
import com.fasterxml.jackson.databind.JsonNode;
import org.chocosolver.solver.variables.IntVar;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import org.nrabier.algoany.algo_any.config.Config;
import org.reflections.Reflections;
import org.reflections.scanners.Scanners;
import org.reflections.util.ConfigurationBuilder;

public class Utils {
	public static final ObjectMapper om = new CustomObjectMapper();
	private static ObjectWriter ow = om.writer().withDefaultPrettyPrinter();
	private static final String packageName = "org.nrabier.algoany.algo_any";

    public static List<Path> tmpFiles = new ArrayList<>();
	
	public static <T> boolean arrayContains(T[] tbl, T elem, int iStart, int iEnd) {
		for (int i = iStart; i < iEnd; i ++)
			if (elem.equals(tbl[i]))
				return true;
		return false;
	}

	public static boolean arrayContains(int[] tbl, int elem, int iStart, int iEnd) {
		for (int i = iStart; i < iEnd; i ++)
			if (elem == tbl[i])
				return true;
		return false;
	}

    public static int[] getPerm(int[] tbl, boolean asc) {
        int multFactor = asc ? 1 : -1;
        int[] perm = IntStream.range(0, tbl.length).mapToObj(i -> new int[] {tbl[i], i}).sorted((a, b) -> multFactor * (a[0] - b[0])).mapToInt(t -> t[1]).toArray();
        return perm;
    }

    public static int[] getPerm(double[] tbl, boolean asc) {
        int multFactor = asc ? 1 : -1;
        int[] perm = IntStream.range(0, tbl.length).boxed().sorted((a, b) -> {double diff = multFactor * tbl[a] - tbl[b]; if (diff == 0) return 0; if (diff > 0) return 1; return -1;}).mapToInt(i -> i).toArray();
        return perm;
    }
	
	public static int[] getPerm(int[] tbl, boolean asc, Boolean[] priority) {
		int multFactor = asc ? 1 : -1; // Penality for thoses that don't have the priority.
		int[] tblWithPrios = IntStream.range(0, tbl.length).map(i -> 2 * tbl[i] + (priority[i] ? 0 : multFactor)).toArray();
		return getPerm(tblWithPrios, asc);
	}
	
	public static int[] applyPermTbl(int[] tbl, int[] perm) {
		int[] newTbl = new int[tbl.length];
		for (int i = 0; i < tbl.length; i ++)
			newTbl[i] = tbl[perm[i]];
		return newTbl;
	}

    public static double[] applyPermTbl(double[] tbl, int[] perm) {
        double[] newTbl = new double[tbl.length];
        for (int i = 0; i < tbl.length; i ++)
            newTbl[i] = tbl[perm[i]];
        return newTbl;
    }
	
	public static IntVar[] applyPermTbl(IntVar[] tbl, int[] perm) {
		IntVar[] newTbl = new IntVar[tbl.length];
		for (int i = 0; i < tbl.length; i ++)
			newTbl[i] = tbl[perm[i]];
		return newTbl;
	}
	
	public static int reversePerm(int[] perm, int index) {
		for (int i = 0; i < perm.length; i ++)
			if (perm[i] == index)
				return i;
		return -1;
	}
	
	public static int[] reversePerm(int[] perm) {
		int[] invPerm = new int[perm.length];
		for (int i = 0; i < perm.length; i ++)
			invPerm[perm[i]] = i;
		return invPerm;
	}
	
	public static int getIndexValue(int[] tbl, int val) {
		for (int i = 0; i < tbl.length; i ++)
			if (val == tbl[i]) return i;
		return -1;
	}
	
	public static <T> int getIndexValue(T[] tbl, T val) {
		for (int i = 0; i < tbl.length; i ++)
			if (val.equals(tbl[i])) return i;
		return -1;
	}
	
	public static int[] getIndexSameThan(int[] sortedTbl, int indexVal) {
		int lb = indexVal;
		int ub = indexVal + 1;
		int val = sortedTbl[indexVal];
		for (;lb - 1 >= 0 && sortedTbl[lb - 1] == val; lb --);
		for (;ub< sortedTbl.length && sortedTbl[ub] == val; ub ++);
		return new int[] {lb, ub};
	}

	public static int[] getIndexBetween(int[] sortedTbl, int minVal, int maxVal) {
		//Flemme dichoto
		int lb = 0;
		int ub = sortedTbl.length - 1;
		for (;lb < sortedTbl.length && (sortedTbl[lb] < minVal || sortedTbl[lb] > maxVal); lb ++);
		for (;ub >= 0 && (sortedTbl[ub] < minVal || sortedTbl[ub] > maxVal); ub --);
		return new int[] {lb, ub};
	}
	
	public static int[] getIndexAlmostSameThan(int[] sortedTbl, int indexVal, int below, int above) {
		int lb = indexVal;
		int ub = indexVal;
		int val = sortedTbl[indexVal];
		for (;lb - 1 >= 0 && sortedTbl[lb - 1] >= val - below && sortedTbl[lb - 1] <= val + above; lb --);
		for (;ub + 1 < sortedTbl.length && sortedTbl[ub + 1] >= val - below && sortedTbl[ub + 1] <= val + above; ub ++);
		return new int[] {lb, ub};
	}
	
	public static int[] getIndexValueSameThan(int[] sortedTbl, int val) {
		for (int i = 0; i < sortedTbl.length; i ++)
			if (sortedTbl[i] == val)
				return getIndexSameThan(sortedTbl, i);
		return new int[] {sortedTbl.length, -1};
	}
	
	public static boolean filterTuple(int[] tuple, int[][] filters) {
		for (int[] filter : filters)
			if (filterTuple(tuple, filter))
				return true;
		return false;
	}

	public static boolean filterTuple(int[] tuple, int[] filter) {
		for (int i = 0; i < tuple.length; i ++)
			if (!(filter[i] < 0 || tuple[i] == filter[i]))
				return false;
		return true;
	}
	
	public static String addSpaceEnd(String str, int size) {
		String space = "";
		String nextSpace = " ";
		int sizeSpace = size - str.length();
		while (sizeSpace > 0) {
			if (sizeSpace % 2 == 1) space += nextSpace;
			sizeSpace /= 2;
			nextSpace += nextSpace;
		}
		return str.concat(space);
	}
	
	public static boolean compareTbl(int[] index, int[] maxIndex){
		for (int i = 0; i < index.length; i ++)
			if  (index[i] < maxIndex[i])
				return true;
		return false;
	}

	public static String tblToCSV(String[][] tbl) {
		StringBuilder csv = new StringBuilder();

		for (String[] strings : tbl)
			for (int j = 0; j < tbl[0].length; j++) {
				csv.append(strings[j]);
				if (j == tbl[0].length - 1) csv.append("\n");
				else csv.append(",");
			}

		return csv.toString();
	}

    public static Map<Integer, Integer> getNBOccValues(int[] values) {
        return getNBOccValues(values, new Permutation(Utils.getPerm(values, true)));
    }

    public static Map<Integer, Integer> getNBOccValues(int[] values, Permutation permValuesSorted) {
        Map<Integer, Integer> occValues = new HashMap<Integer, Integer>();
        getIndicesGroupedBySameValue(values, permValuesSorted).forEach((key, value) -> occValues.put(key, value.size()));
        return occValues;
    }

    public static Map<Integer, List<Integer>> getIndicesGroupedBySameValue(int[] values) {
        return getIndicesGroupedBySameValue(values, new Permutation(Utils.getPerm(values, true)));
    }

    public static Map<Integer, List<Integer>> getIndicesGroupedBySameValue(int[] values, Permutation permValues) {
        Map<Integer, List<Integer>> indicesGrouped = new HashMap<Integer, List<Integer>>();
        int[] valuesSorted = permValues.getSortedTbl(values);
        int i = 0;
        while (i < valuesSorted.length) {
            int i2 = i + 1;
            for (; i2 < valuesSorted.length && valuesSorted[i] == valuesSorted[i2]; i2++);
            indicesGrouped.put(valuesSorted[i], new ArrayList<>(i2 - i));
            List<Integer> samesSize = indicesGrouped.get(valuesSorted[i]);
            IntStream.range(i, i2).forEach(k -> samesSize.add(permValues.getUnsorted(k)));
            i = i2;
        }
        return indicesGrouped;
    }

	public static List<Integer> randomsIntsWithoutRepetition(Random randomGen, int min, int max, int nbInts) {
		if (nbInts > max - min) throw new IllegalArgumentException("More Ints requested than existing : " + nbInts + " ints requested; " + max + " - " + min + " = " + (max - min) + " distinct ints possible");
		return randomGen.ints(min, max).distinct().limit(nbInts).sorted().boxed().toList();
	}

	/**
	 * Generate the path for the result file
	 * @param name
	 * @return
	 */
	public static String addTimeResult(String name) {
		Instant instant = Instant.now();
		ZoneId z = ZoneId.of( "Europe/Paris" );
		ZonedDateTime zdt = instant.atZone(z);
		int lastSeparator = name.lastIndexOf(File.separator) + File.separator.length();
		String fileName = name.substring(0, lastSeparator) + zdt.format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")) + "-" + name.substring(lastSeparator);
		return fileName;
	}
	
	public static String readFile(File file) throws IOException
	{
	    String content = null;
	    FileReader reader = null;
	    try {
	        reader = new FileReader(file);
	        char[] chars = new char[(int) file.length()];
	        reader.read(chars);
	        content = new String(chars);
	        reader.close();
	    } catch (IOException e) {
	        e.printStackTrace();
	    } finally {
	        if(reader != null){
	            reader.close();
	        }
	    }
	    return content;
	}
	
	public static void writeToFile(String fileName, String string) {
		writeToFile(fileName, string, true);
	}
	
	public static void writeToFile(String fileName, String string, boolean append) {
        try {
            Files.createDirectories(Paths.get(fileName.substring(0, fileName.lastIndexOf(File.separator))));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        try (Writer writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(fileName, append), "utf-8"))) {
		    writer.write(string);
		    writer.close();
		}
		catch (IOException e){
	    	 System.err.println("Caught IOException: " + e.getMessage());
	    }
	}

    public static Path createTempFileData(String prefix, String suffix, String data) {
        boolean fileCreated = false;
        int nbAttempts = 0;
        Path tempFile = null;
        while (!fileCreated) {
            try {
                nbAttempts ++;
                Files.createDirectories(Paths.get(Config.tmpFullPath));
                tempFile= Files.createFile(Paths.get(Config.tmpFullPath, prefix + System.currentTimeMillis() + suffix));
                fileCreated = true;
            } catch (FileAlreadyExistsException e) {
                if (nbAttempts > 10) throw new RuntimeException(e);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        try {
            Files.writeString(tempFile, data);
            tmpFiles.add(tempFile);
            return tempFile;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static Path createTempDirData(String prefix, String suffix) {
        boolean dirCreated = false;
        int nbAttempts = 0;
        Path tempDir = null;
        while (!dirCreated) {
            try {
                nbAttempts ++;
                Files.createDirectories(Paths.get(Config.tmpFullPath));
                tempDir= Files.createDirectory(Paths.get(Config.tmpFullPath, prefix + System.currentTimeMillis() + suffix));
                dirCreated = true;
            } catch (FileAlreadyExistsException e) {
                if (nbAttempts > 10) throw new RuntimeException(e);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        tmpFiles.add(tempDir);
        return tempDir;
    }

    public static void deleteTmpFiles() {
        System.out.println("Deleting tmp files");
        for (Path tmpFile : tmpFiles)
            if (Files.isDirectory(tmpFile))
                try (Stream<Path> pathStream = Files.walk(tmpFile)) {
                    pathStream.sorted(Comparator.reverseOrder())
                            .map(Path::toFile)
                            .forEach(File::delete);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            else
                try {
                    Files.deleteIfExists(tmpFile);
                } catch (IOException e) {
                    e.printStackTrace(System.err);
                }
        System.out.println("tmp files deleted !");
    }

	public static <T> void writeObjectToFile(String fileName, T object) {
		try {
			String json = ow.writeValueAsString(object);
			writeToFile(fileName, json, false);
		} catch (JsonProcessingException e1) {
			e1.printStackTrace();
		}
	}
	
	public static <T> T readObjectFromFile(String fileName, Class<T> targetClass) throws IOException {
		return om.readValue(new File(fileName), targetClass);
	}

    public static JsonNode readJsonNodeFromString(String str) throws JsonProcessingException {
        return om.readTree(str);
    }

    public static <T> T readObjectFromTreeNode(TreeNode tree, Class<T> targetClass) {
        try {
            return om.treeToValue(tree, targetClass);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

	public static <T> void initStrToCls(Class<T> superType, Map<String, Class<? extends T>> strToCls) {
		Reflections reflections = new Reflections(
				new ConfigurationBuilder()
						.forPackage(packageName)
						.setScanners(Scanners.SubTypes));
		strToCls.put(superType.getSimpleName(), superType);
		reflections.getSubTypesOf(superType).forEach(s -> strToCls.put(s.getSimpleName(), s));
	}

    public static <T> Class<? extends T> getClassOf(Map<String, Class<? extends T>> strToCls, String classString, String msgErrorIfNotExist) {
        if (strToCls.get(classString) == null)
            throw new IllegalArgumentException(msgErrorIfNotExist);
        return strToCls.get(classString);
    }

    public static String msgErrorClass(Map<String, ?> strToCls, String classStr, String nameTypeClass, String pluralNameTypeClass) {
        return "Error in the configuration file : " + nameTypeClass + " " + classStr + " doesn't exist.\nAvailable " + pluralNameTypeClass + " are : " + strToCls.keySet();
    }
}
