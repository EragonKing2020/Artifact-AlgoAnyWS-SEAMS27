package org.nrabier.algoany.algo_any.results;

import org.nrabier.algoany.algo_any.config.Config;
import org.nrabier.algoany.algo_any.data.Data;
import org.nrabier.algoany.algo_any.utils.Utils;

import java.io.File;
import java.io.IOException;

public class ResultsDataSolutionKnown extends ResultsDataSolution {

    public ResultsDataSolutionKnown(String fileDataSolutionKnown) {
        this(fileDataSolutionKnown, ";");
    }

    public ResultsDataSolutionKnown(String fileDataSolutionKnown, String separator) {
        super();
        try {
            String[] fileContent = Utils.readFile(new File(Config.dataFullPath + File.separator + fileDataSolutionKnown)).split("\n");
            //System.out.println(Arrays.toString(fileContent));
            //Skip first line (headers)
            for (int i = 1; i < fileContent.length; i++) {
                String[] elems = fileContent[i].split(separator);
                //System.out.println(elems[0]);
                valueLB.put(elems[0], Integer.valueOf(elems[1]));
                valueUB.put(elems[0], Integer.valueOf(elems[2]));
                isOptimalProven.put(elems[0], elems[3].equals("Solved"));
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
