package org.nrabier.algoany.algo_any.results.result_instance_algo;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import org.nrabier.algoany.algo_any.algo.RunningAlgo;
import org.nrabier.algoany.algo_any.config.ConfigAlgo;
import org.nrabier.algoany.algo_any.data.Data;
import org.nrabier.algoany.algo_any.data.data_source.DataSource;
import org.nrabier.algoany.algo_any.limit_time.LimitTime;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.nrabier.algoany.algo_any.preprocessing.Preprocessor;
import org.nrabier.algoany.algo_any.preprocessing.PreprocessorBuilder;
import org.nrabier.algoany.algo_any.results.result_solution.IFuncCreateResultSolution;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolutionBuilder;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolutionPackingCP;
import org.nrabier.algoany.algo_any.utils.JsonIncludeSubTypes;
import org.nrabier.algoany.algo_any.warm_start.WarmStartBuilder;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.WRAPPER_OBJECT)
@JsonIncludeSubTypes
public class ResultInstanceAlgo<D extends Data, S extends ResultSolution, RA extends RunningAlgo<D, ?, ?, ?>> {
	public static final IFuncCreateResultSolution<? extends ResultSolution, ? super RunningAlgo<?, ?, ?, ?>> funcCreateResultSolution = (rA -> ResultSolutionBuilder.buildResultSolution(ResultSolution.class, rA));

	private String dataName;
	private String dataFileName;
	@JsonIgnore
	private D data;
	private DataSource<? extends D> dataSource;
	private WarmStartBuilder warmStartBuilder;
	@JsonIgnore
	private Preprocessor<?, ?, ?, ?, ?, ?, ?> preprocessor;
	private Class<Preprocessor<?, ?, ?, ?, ?, ?, ?>>[] preprocessorType;
	private String algoName;
	private ConfigAlgo configAlgo;
	private int limitTime;
	private boolean solutionFound;
	private boolean optimalityProven;
	private float timeToBestSolution;
	private float totalTimeRunning;
	private int bestValueFound;
	private float initTime;
	private float preprocessDataTime;
	private float preprocessWarmStartTime;
	private List<Float> postprocessResultSolutionTime;
	private List<S> resultSolutions;
	private IFuncCreateResultSolution<?, ? super RA> funcCreateResSol = ResultInstanceAlgo.funcCreateResultSolution;
	@JsonIgnore
	private String resultsFileName;

	public ResultInstanceAlgo() {
		resultSolutions = new ArrayList<S>();
	}

	public ResultInstanceAlgo(IFuncCreateResultSolution<?, ? super RA> funcCreateResSol) {
		this();
		if (funcCreateResSol != null) this.funcCreateResSol = funcCreateResSol;
	}

	public ResultInstanceAlgo(RA runAlgo, LimitTime limitTime, WarmStartBuilder warmStartBuilder, Preprocessor<?, ?, ?, ?, ?, ?, ?> preprocessor, IFuncCreateResultSolution<?, ? super RA> funcCreateResSol) {
		this(funcCreateResSol);
		this.dataName = runAlgo.getData().getName();
		this.dataFileName = runAlgo.getData().getFileName();
		this.data = runAlgo.getData();
		this.dataSource = this.data.getSource();
		this.algoName = runAlgo.getAlgo().getName();
		this.configAlgo = runAlgo.getAlgo().getConfigAlgo();
		this.limitTime = limitTime == null ? -1 : limitTime.getLimitTimeSeconds(runAlgo.getData());
		this.warmStartBuilder = warmStartBuilder;
		this.preprocessor = preprocessor;
		this.preprocessorType = preprocessor == null ? null : preprocessor.getType().toArray(Class[]::new);
		this.preprocessDataTime = preprocessor == null ? 0 :preprocessor.getTimePreprocessData();
		this.preprocessWarmStartTime = preprocessor == null ? 0 :preprocessor.getTimePreprocessWarmStart();
	}

	public ResultInstanceAlgo(RA runAlgo, LimitTime limitTime, WarmStartBuilder warmStartBuilder, Preprocessor<?, ?, ?, ?, ?, ?, ?> preprocessor) {
		this(runAlgo, limitTime, warmStartBuilder, preprocessor, null);
	}


	public ResultInstanceAlgo(String dataName, String dataFileName, DataSource<? extends D> dataSource, String algoName, ConfigAlgo configAlgo, int limitTime,
							  boolean solutionFound, boolean optimalityProven, float timeToBestSolution,
							  float totalTimeRunning, int bestValueFound, float initTime, WarmStartBuilder warmStartBuilder, Preprocessor<?, ?, ?, ?, ?, ?, ?> preprocessor, IFuncCreateResultSolution<?, ? super RA> funcCreateResSol) {
		this(dataName, dataFileName, dataSource, algoName, configAlgo, limitTime, solutionFound, optimalityProven, timeToBestSolution, totalTimeRunning, bestValueFound, initTime, warmStartBuilder, preprocessor);
		this.funcCreateResSol = funcCreateResSol;
	}

	public ResultInstanceAlgo(String dataName, String dataFileName, DataSource<? extends D> dataSource, String algoName, ConfigAlgo configAlgo, int limitTime,
							  boolean solutionFound, boolean optimalityProven, float timeToBestSolution,
							  float totalTimeRunning, int bestValueFound, float initTime, WarmStartBuilder warmStartBuilder, Preprocessor<?, ?, ?, ?, ?, ?, ?> preprocessor) {
		this();
		this.dataName = dataName;
		this.dataFileName = dataFileName;
		this.dataSource = dataSource;
		this.algoName = algoName;
		this.configAlgo = configAlgo;
		this.limitTime = limitTime;
		this.solutionFound = solutionFound;
		this.optimalityProven = optimalityProven;
		this.timeToBestSolution = timeToBestSolution;
		this.totalTimeRunning = totalTimeRunning;
		this.bestValueFound = bestValueFound;
		this.initTime = initTime;
		this.warmStartBuilder = warmStartBuilder;
		this.preprocessor = preprocessor;
		this.preprocessorType = preprocessor == null ? null : preprocessor.getType().toArray(Class[]::new);
		this.preprocessDataTime = preprocessor == null ? 0 :preprocessor.getTimePreprocessData();
		this.preprocessWarmStartTime = preprocessor == null ? 0 :preprocessor.getTimePreprocessWarmStart();
	}

	public ResultInstanceAlgo(ResultInstanceAlgo<D, S, RA> rIA) {
		this(rIA.getDataName(), rIA.getDataFileName(), rIA.getDataSource(), rIA.getAlgoName(), rIA.getConfigAlgo(), rIA.getLimitTime(),
				rIA.isSolutionFound(), rIA.isOptimalityProven(), rIA.getTimeToBestSolution(), rIA.getTotalTimeRunning(), rIA.getBestValueFound(), rIA.getInitTime(), rIA.getWarmStartBuilder(), rIA.getPreprocessor(), rIA.funcCreateResSol);
		this.resultSolutions = rIA.getResultSolutions().stream().toList();
	}

	public <RI extends ResultInstanceAlgo<D, S, RA>> RI copy(){return (RI) new ResultInstanceAlgo<D, S, RA>(this);};

	public void cutTime(int newLimitTime) {
		this.setResultSolutions(this.getResultSolutions().stream().filter(s -> s.getTimeResol() < newLimitTime * 1.).sorted((s1,s2) -> (int)((s1.getTimeResol() - s2.getTimeResol()) * 1000)).toList());
		this.setLimitTime(newLimitTime);
		if (this.getTotalTimeRunning() > newLimitTime){
			this.setTotalTimeRunning(newLimitTime);
			this.setOptimalityProven(false);
		}
		if (this.getResultSolutions().isEmpty()){
			this.setSolutionFound(false);
			this.setBestValueFound(-1);
			this.setTimeToBestSolution(0);
		}
		else{
			this.setTimeToBestSolution(this.getResultSolutions().getLast().getTimeResol());
			this.setBestValueFound(this.getResultSolutions().getLast().getValSol());
		}
	}

	public void ensureMonotoneResultSolution(boolean maximizeOpti) {
		if (this.getResultSolutions() == null || this.getResultSolutions().isEmpty()) {
			System.out.println("No solutions (monotone) !");
			return;
		}
		List<S> resultSolutions = this.getResultSolutions().stream().sorted(Comparator.comparingDouble(ResultSolution::getTimeResol)).collect(Collectors.toList());
		int currentValue = -1;
		int iSol = 0;
		while (iSol < resultSolutions.size()) {
			if (currentValue == -1 || (maximizeOpti ? 1 : -1) * (currentValue - resultSolutions.get(iSol).getValSol()) <= 0) {
				currentValue = resultSolutions.get(iSol).getValSol();
				iSol++;
			} else {
				resultSolutions.remove(iSol);
				System.out.println("Removed some data ! (not monotone solution)");
			}
		}
		this.setResultSolutions(resultSolutions);
		this.setTimeToBestSolution(resultSolutions.getLast().getTimeResol());
	}

	public void addFinalsDatas(RA runAlgo) {
		this.solutionFound = runAlgo.isSolutionFound();
		this.optimalityProven = runAlgo.isOptimalityProven();
		this.bestValueFound = runAlgo.getBestValueFound();
		this.totalTimeRunning = runAlgo.getTotalTimeRunning();
		this.timeToBestSolution = runAlgo.getTimeToBestSolution();
		this.initTime = runAlgo.getInitTime();
		this.postprocessResultSolutionTime = preprocessor == null ? IntStream.range(0, this.resultSolutions.size()).mapToDouble(i -> 0).boxed().map(Double::floatValue).toList() : preprocessor.getTimePostprocessResultSolution();
	}

	public void addResultSolution(S resSol) {
		this.resultSolutions.add(resSol);
	}

	public <S1 extends ResultSolution> void addResultSolution(RA runAlgo){
		if (funcCreateResSol == null) return;
		S1 resSol = (S1)funcCreateResSol.apply(runAlgo);
		S s = preprocessor == null ? (S) resSol : ((Preprocessor<?, ?, ?, ?, S1, ?, ?>) preprocessor).postprocessResultSolution(resSol);
		this.addResultSolution(s);
	}

	public S bestSolution() {
		List<S> resultSolutions = this.getResultSolutions();
		for (int i = resultSolutions.size() - 1; i >= 0; i--)
			if (resultSolutions.get(i).getValSol() == this.bestValueFound)
				return resultSolutions.get(i);
		throw new RuntimeException("Best solution not found ! (no ResultSolution match bestValueFound)");
	}

	public List<S> getResultSolutions() {
		return resultSolutions;
	}

	public void setResultSolutions(List<S> resultSolutions) {
		this.resultSolutions = resultSolutions;
	}

	public String fullName() {
		return getDataName() + "-" + getAlgoName();
	}

	public String getDataName() {
		return dataName;
	}

	public void setDataName(String dataName) {
		this.dataName = dataName;
	}

	public String getDataFileName() {
		return dataFileName;
	}

	public void setDataFileName(String dataFileName) {
		this.dataFileName = dataFileName;
	}

	@JsonIgnore
	public D getData() {
		if (this.data == null) {
			this.data = (D) dataSource.readData(Path.of(getDataFileName()));
		}
		return this.data;
	}

	/*public void setData(D data) {
		this.data = data;
	}*/

	public DataSource<? extends D> getDataSource() {
		return (DataSource<? extends D>) dataSource;
	}

	public void setDataSource(DataSource dataSource) {
		this.dataSource = dataSource;
	}

	public WarmStartBuilder<? super D, ?> getWarmStartBuilder() {
		return (WarmStartBuilder<? super D, ?>) warmStartBuilder;
	}

	public void setWarmStartBuilder(WarmStartBuilder<? super D, ?> warmStartBuilder) {
		this.warmStartBuilder = warmStartBuilder;
	}

	@JsonIgnore
	public <WS extends ResultSolution> WS getWarmStart() {
		return (WS) this.getWarmStartBuilder().getWarmStart(this.getData());
	}

	@JsonIgnore
	public Preprocessor<?, ?, ?, ?, ?, ?, ?> getPreprocessor() {
		if (preprocessor == null && preprocessorType != null) preprocessor = PreprocessorBuilder.buildPreprocessor(Arrays.asList(preprocessorType), getData(), getWarmStart());
		return preprocessor;
	}

	/*public void setPreprocessor(Preprocessor<?, ?, ?, ?, ?, ?, ?> preprocessor) {
		this.preprocessor = preprocessor;
	}*/

	public Class<Preprocessor<?, ?, ?, ?, ?, ?, ?>>[] getPreprocessorType() {
		return preprocessorType;
	}

	public void setPreprocessorType(Class<Preprocessor<?, ?, ?, ?, ?, ?, ?>>[] preprocessorType) {
		this.preprocessorType = preprocessorType;
	}

	public String getAlgoName() {return algoName;}

	public void setAlgoName(String algoName) {this.algoName = algoName;}

	public ConfigAlgo getConfigAlgo() {
		return configAlgo;
	}

	public void setConfigAlgo(ConfigAlgo configAlgo) {
		this.configAlgo = configAlgo;
	}

	public int getLimitTime() {return limitTime;}

	public void setLimitTime(int limitTime) {this.limitTime = limitTime;}

	public boolean isSolutionFound() {
		return solutionFound;
	}

	public void setSolutionFound(boolean solutionFound) {
		this.solutionFound = solutionFound;
	}

	public boolean isOptimalityProven() {
		return optimalityProven;
	}

	public void setOptimalityProven(boolean optimalityProven) {
		this.optimalityProven = optimalityProven;
	}

	public float getTimeToBestSolution() {
		return timeToBestSolution;
	}

	public void setTimeToBestSolution(float timeToBestSolution) {
		this.timeToBestSolution = timeToBestSolution;
	}

	public float getTotalTimeRunning() {
		return totalTimeRunning;
	}

	public void setTotalTimeRunning(float totalTimeRunning) {
		this.totalTimeRunning = totalTimeRunning;
	}

	public int getBestValueFound() {
		return bestValueFound;
	}

	public void setBestValueFound(int bestValueFound) {
		this.bestValueFound = bestValueFound;
	}

	public float getInitTime() {
		return initTime;
	}

	public void setInitTime(float initTime) {
		this.initTime = initTime;
	}

	public float getPreprocessDataTime() {
		return preprocessDataTime;
	}

	public void setPreprocessDataTime(float preprocessDataTime) {
		this.preprocessDataTime = preprocessDataTime;
	}

	public float getPreprocessWarmStartTime() {
		return preprocessWarmStartTime;
	}

	public void setPreprocessWarmStartTime(float preprocessWarmStartTime) {
		this.preprocessWarmStartTime = preprocessWarmStartTime;
	}

	public List<Float> getPostprocessResultSolutionTime() {
		return postprocessResultSolutionTime;
	}

	public void setPostprocessResultSolutionTime(List<Float> postprocessResultSolutionTime) {
		this.postprocessResultSolutionTime = postprocessResultSolutionTime;
	}

	public String getResultsFileName() {
		return resultsFileName;
	}

	public void setResultsFileName(String resultsFileName) {
		this.resultsFileName = resultsFileName;
	}

	@JsonIgnore
	public String getResultName() {
		String resultNameJ = this.getResultsFileName().substring(this.getResultsFileName().lastIndexOf(File.separator) + 1);
		String resultName = resultNameJ.substring(0, resultNameJ.lastIndexOf(".json"));
		return resultName;
	}
}
