package org.nrabier.algoany.algo_any.config;

import java.io.File;
import java.io.IOException;
import java.util.*;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.nrabier.algoany.algo_any.cp.constraint.ConstraintTest;
import org.nrabier.algoany.algo_any.cp.strategy.Strategy;
import org.nrabier.algoany.algo_any.data.Data;
import org.nrabier.algoany.algo_any.data.data_filter.DataFilter;
import org.nrabier.algoany.algo_any.data.data_source.DataSource;
import org.nrabier.algoany.algo_any.limit_time.LimitTime;
import org.nrabier.algoany.algo_any.preprocessing.Preprocessor;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgo;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;
import org.nrabier.algoany.algo_any.results.results.AResults;
import org.nrabier.algoany.algo_any.utils.Utils;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.nrabier.algoany.algo_any.warm_start.WarmStartBuilder;
import org.nrabier.algoany.algo_any.warm_start.WarmStartBuilderNull;

@JsonIgnoreProperties(ignoreUnknown=true)
public class Config {
	public static final String resultFullPath = System.getenv("ALGOANY_RESULTS");
	public static final String dataFullPath = System.getenv("ALGOANY_DATA");
	public static final String tmpFullPath = System.getenv("ALGOANY_TMP");

	@SuppressWarnings("rawtypes")
	private static final Class<Preprocessor> preprocessorSuperType = Preprocessor.class;
	@SuppressWarnings("rawtypes")
	private static final Map<String, Class<? extends Preprocessor>> preprocessorStrToCls;
	@SuppressWarnings("rawtypes")
	private static final Class<AResults> resultsSuperType = AResults.class;
	@SuppressWarnings("rawtypes")
	private static final Map<String, Class<? extends AResults>> resultsStrToCls;
	@SuppressWarnings("rawtypes")
	private static final Class<ResultInstanceAlgo> resultInstanceAlgoSuperType = ResultInstanceAlgo.class;
	@SuppressWarnings("rawtypes")
	private static final Map<String, Class<? extends ResultInstanceAlgo>> resultInstanceAlgoStrToCls;
	private static final Class<ResultSolution> resultSolutionSuperType = ResultSolution.class;
	private static final Map<String, Class<? extends ResultSolution>> resultSolutionStrToCls;

	static  {
		preprocessorStrToCls = new HashMap<String, Class<? extends Preprocessor>>();
		Utils.initStrToCls(preprocessorSuperType, preprocessorStrToCls);

		resultsStrToCls = new HashMap<String, Class<? extends AResults>>();
		Utils.initStrToCls(resultsSuperType, resultsStrToCls);

		resultInstanceAlgoStrToCls = new HashMap<String, Class<? extends ResultInstanceAlgo>>();
		Utils.initStrToCls(resultInstanceAlgoSuperType, resultInstanceAlgoStrToCls);

		resultSolutionStrToCls = new HashMap<String, Class<? extends ResultSolution>>();
		Utils.initStrToCls(resultSolutionSuperType, resultSolutionStrToCls);
	}

	@SuppressWarnings("rawtypes")
	private DataSource dataSource;
	private DataFilter dataFilter;
	@SuppressWarnings("rawtypes")
	private WarmStartBuilder warmStartBuilder;
	private String[] preprocessorTypeString;
	private ConfigAlgo configAlgo;
	private LimitTime limitTime;
	private String resultsTypeString;
	private String fileResults;
	private boolean timestampResult;
	private String resultInstanceAlgoTypeString;
	private String resultSolutionTypeString;
	private boolean warmUp;

	public Config() {
	}

	@SuppressWarnings("rawtypes")
	public static Config readConfig(String fileName) {
		try {
			return Utils.readObjectFromFile(fileName, Config.class);
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	@SuppressWarnings("rawtypes")
	public DataSource getDataSource() {
		return dataSource;
	}

	@SuppressWarnings("rawtypes")
	public void setDataSource(DataSource dataSource) {
		this.dataSource = dataSource;
	}


	public DataFilter getDataFilter() {return dataFilter;}

	public void setDataFilter(DataFilter dataFilter) {this.dataFilter = dataFilter;}


	@SuppressWarnings("rawtypes")
	public WarmStartBuilder getWarmStartBuilder() {
		if  (warmStartBuilder == null) warmStartBuilder = new WarmStartBuilderNull();
		return warmStartBuilder;
	}

	@SuppressWarnings("rawtypes")
	public void setWarmStartBuilder(WarmStartBuilder warmStartBuilder) {this.warmStartBuilder = warmStartBuilder;}


	@SuppressWarnings("unchecked")
	public List<Class<? extends Preprocessor<?, ?, ?, ?, ?, ?, ?>>> preprocessorType() {
		List<Class<? extends Preprocessor<?, ?, ?, ?, ?, ?, ?>>> list = new ArrayList<Class<? extends Preprocessor<?, ?, ?, ?, ?, ?, ?>>>();
		if (preprocessorTypeString == null) return null;
		for (String preprocessor : preprocessorTypeString)
			list.add((Class<? extends Preprocessor<?, ?, ?, ?, ?, ?, ?>>) Utils.getClassOf(preprocessorStrToCls, preprocessor, Utils.msgErrorClass(preprocessorStrToCls, preprocessor, "constraint", "constraints")));
		return list;
	}

	public void setPreprocessorType(Class<? extends Preprocessor<?, ?, ?, ?, ?, ?, ?>>[] preprocessorType) {
		this.preprocessorTypeString = Arrays.stream(preprocessorType).map(Class::getSimpleName).toArray(String[]::new);
	}

	public String[] getPreprocessorTypeString() {
		return preprocessorTypeString;
	}

	public void setPreprocessorTypeString(String[] preprocessorTypeString) {
		this.preprocessorTypeString = preprocessorTypeString;
	}

	public ConfigAlgo getConfigAlgo() {
		return configAlgo;
	}

	public void setConfigAlgo(ConfigAlgo configAlgo) {
		this.configAlgo = configAlgo;
	}

	public LimitTime getLimitTime() {
		return limitTime;
	}

	public void setLimitTime(LimitTime limitTime) {
		this.limitTime = limitTime;
	}


	@SuppressWarnings("unchecked")
	public Class<? extends AResults<?, ?>> resultsType() {
		if (resultsTypeString == null) return null;
		return (Class<? extends AResults<?, ?>>) Utils.getClassOf(resultsStrToCls, resultsTypeString, Utils.msgErrorClass(resultsStrToCls, resultsTypeString, "results type", "results types"));
	}

	@SuppressWarnings("rawtypes")
	public void setResultsType(Class<? extends AResults> resultsType) {
		this.resultsTypeString = resultsType.getSimpleName();
	}

	public String getResultsTypeString() {
		return resultsTypeString;
	}

	public void setResultsTypeString(String resultsTypeString) {
		this.resultsTypeString = resultsTypeString;
	}

	@JsonIgnore
	public String getFullFileResults() {return resultFullPath + File.separator + fileResults;}

	public String getFileResults() {
		return fileResults;
	}

	public void setFileResults(String fileResults) {
		this.fileResults = fileResults;
	}


	@SuppressWarnings("unchecked")
	public Class<? extends ResultInstanceAlgo<?, ?, ?>> resultInstanceAlgoType() {
		if (resultInstanceAlgoTypeString == null) return null;
		return (Class<? extends ResultInstanceAlgo<?, ?, ?>>) Utils.getClassOf(resultInstanceAlgoStrToCls, resultInstanceAlgoTypeString, Utils.msgErrorClass(resultInstanceAlgoStrToCls, resultInstanceAlgoTypeString, "resultInstanceAlgo type", "resultInstanceAlgo types"));
	}

	@SuppressWarnings("rawtypes")
	public void setResultInstanceAlgoType(Class<? extends ResultInstanceAlgo> resultInstanceAlgoType) {
		this.resultInstanceAlgoTypeString = resultInstanceAlgoType.getSimpleName();
	}

	public String getResultInstanceAlgoTypeString() {
		return resultInstanceAlgoTypeString;
	}

	public void setResultInstanceAlgoTypeString(String resultInstanceAlgoTypeString) {
		this.resultInstanceAlgoTypeString = resultInstanceAlgoTypeString;
	}

	public Class<? extends ResultSolution> resultSolutionType() {
		try {
			return (Class<? extends ResultSolution>) Utils.getClassOf(resultSolutionStrToCls, resultSolutionTypeString, Utils.msgErrorClass(resultSolutionStrToCls, resultSolutionTypeString, "resultSolution type", "resultSolution types"));
		}
		catch (IllegalArgumentException e) {
			if (e.getStackTrace()[0].getClassName().equals(Utils.class.getName()))
				return null;
			else
				throw e;
		}
	}

	public String getResultSolutionTypeString() {return resultSolutionTypeString;}

	public void setResultSolutionTypeString(String resultSolutionTypeString) {
		this.resultSolutionTypeString = resultSolutionTypeString;
	}

	public boolean isWarmUp() {
		return warmUp;
	}

	public void setWarmUp(boolean warmUp) {
		this.warmUp = warmUp;
	}

	public boolean isTimestampResult() {
		return timestampResult;
	}

	public void setTimestampResult(boolean timestampResult) {
		this.timestampResult = timestampResult;
	}
}
