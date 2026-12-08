package org.nrabier.algoany.algo_any.results.results;

import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import org.nrabier.algoany.algo_any.algo.RunningAlgo;
import org.nrabier.algoany.algo_any.results.result_instance_algo.IFuncCompInstAlgo;
import org.nrabier.algoany.algo_any.results.result_instance_algo.ResultInstanceAlgo;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;
import org.nrabier.algoany.algo_any.utils.JsonIncludeSubTypes;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.WRAPPER_OBJECT)
@JsonIncludeSubTypes
public class AResults<R extends AResults<R, RI>, RI extends ResultInstanceAlgo<?, ? extends ResultSolution, ? extends RunningAlgo<?, ?, ?, ?>>> {
	@JsonIgnore
    protected final IFuncCreateResultsList<RI, R> funcCreateResultsList;
    @JsonIgnore
    protected final IFuncCreateResults<R> funcCreateResults;


    private String nameResults;
	private List<RI> results;

	
	public AResults(String nameResults, List<RI> results, IFuncCreateResultsList<RI, R> funcCreateResultsList, IFuncCreateResults<R> funcCreateResults) {
		super();
		this.nameResults = nameResults;
		this.results = results;
        this.funcCreateResultsList = funcCreateResultsList;
        this.funcCreateResults =  funcCreateResults;
	}

	public AResults(IFuncCreateResultsList<RI, R> funcCreateResultsList, IFuncCreateResults<R> funcCreateResults) {
		this.results = new ArrayList<RI>();
        this.funcCreateResultsList = funcCreateResultsList;
        this.funcCreateResults =  funcCreateResults;
	}

	public AResults(String nameResults, IFuncCreateResultsList<RI, R> funcCreateResultsList, IFuncCreateResults<R> funcCreateResults) {
		this.results = new ArrayList<RI>();
		this.nameResults = nameResults;
        this.funcCreateResultsList = funcCreateResultsList;
        this.funcCreateResults =  funcCreateResults;
	}
	
	public void addResult(RI r) {
		results.add(r);
	}
	
	public <T> Object[] getFieldsTbl(Function<RI, T> funcField) {
		return this.getResults().stream().map(funcField).toArray();
	}

	public static <RI extends ResultInstanceAlgo<?, ? extends ResultSolution, ? extends RunningAlgo<?, ?, ?, ?>>, R extends AResults<R, RI>> R merge(List<R> results) {
		return merge(results.getFirst().funcCreateResultsList, results);
	}

	public static <RI extends ResultInstanceAlgo<?, ? extends ResultSolution, ? extends RunningAlgo<?, ?, ?, ?>>, R extends AResults<R, RI>> R merge(IFuncCreateResultsList<RI, R> funcCreateResults, List<R> results) {
		return merge(funcCreateResults, results, null);
	}

	public static <RI extends ResultInstanceAlgo<?, ? extends ResultSolution, ? extends RunningAlgo<?, ?, ?, ?>>, R extends AResults<R, RI>> R merge(IFuncCreateResultsList<RI, R> funcCreateResults, List<R> results, String nameMerge) {
		List<RI> resultInstanceAlgo = new ArrayList<RI>();
		String name = nameMerge == null ? "Merge" : nameMerge;
		for (R result : results) {
			resultInstanceAlgo.addAll(result.getResults());
			if (nameMerge == null) name += ":" + result.getNameResults().replace(".json","");
		}
		return funcCreateResults.apply(name,  resultInstanceAlgo);
	}

    public <T> Set<T> getFieldsSet(Function<RI, T> funcField) {
        return this.getResults().stream().map(funcField).collect(Collectors.toSet());
    }

    public Set<String> datasInResults() {
        return getFieldsSet(ResultInstanceAlgo::getDataName);
    }

	public R cutTime(Function<? super RI, Integer> newLimitTime, String filterName){
        List<RI> resultInstanceAlgo = new ArrayList<RI>();
        for (RI resInstAlgo : getResults()){
            RI cpRIA = (RI) resInstAlgo.copy();
            cpRIA.cutTime(newLimitTime.apply(cpRIA));
            resultInstanceAlgo.add(cpRIA);
        }
        return funcCreateResultsList.apply(getNameResults() + "-" + filterName, resultInstanceAlgo);
	}

    public R ensureMonotoneResultSolution(boolean maximizeOpti){
        List<RI> resultInstanceAlgo = new ArrayList<RI>();
        for (RI resInstAlgo : getResults()){
            RI cpRIA = (RI) resInstAlgo.copy();
            cpRIA.ensureMonotoneResultSolution(maximizeOpti);
            resultInstanceAlgo.add(cpRIA);
        }
        return funcCreateResultsList.apply(getNameResults() + "-Decr", resultInstanceAlgo);
    }
	
	public R filter(Predicate<? super RI> filter, String filterName) {
        return funcCreateResultsList.apply(getNameResults() + "-" + filterName, getResults().stream().filter(filter).toList());
    }

	public Collection<R> groupBy(IFuncCompInstAlgo<? super RI> comparison){
        return mapGroupBy(comparison).values();
	}

    public <T> Map<T, R> mapGroupBy(Function<? super RI, ? extends T> funcGroup) {
        Map<T, R> groupedRes = new HashMap<T, R>();
        for (RI res : getResults()) {
            T val = funcGroup.apply(res);
            if (!groupedRes.containsKey(val)) groupedRes.put(val, funcCreateResults.apply(getNameResults() + "-" + val));
            groupedRes.get(val).addResult(res);
        }
        return groupedRes;
    }

    public Map<String, R> mapGroupByData() {
        return mapGroupBy(ResultInstanceAlgo::getDataName);
    }

	public int count() {
		return results.size();
	}
	
	public R solvedInstances(){
		return this.filter(ResultInstanceAlgo::isSolutionFound, "solved");
	}
	
	public R optimalInstances(){
        return this.filter(ResultInstanceAlgo::isOptimalityProven, "optimal");
	}
	
	public Collection<R> groupByData(){
		return this.groupBy(ResultInstanceAlgo::getDataName);
	}
	
	public Collection<R> groupByAlgo(){
        return this.groupBy(ResultInstanceAlgo::getAlgoName);
	}
	
	public double[] statsTimeToBest() {
		return this.solvedInstances().minMaxMeanMedianQuartilesFloat(ResultInstanceAlgo::getTimeToBestSolution);
	}
	
	public double[] statsTimeTotResol() {
		return this.solvedInstances().minMaxMeanMedianQuartilesFloat(ResultInstanceAlgo::getTotalTimeRunning);
	}
	
	public double[] minMaxMeanMedianQuartilesInt(Function<RI, Integer> field) {
		if (this.results.isEmpty()) return new double[7];
		double[] stats = new double[7];//Min, 1Q, Mean, sigma, Median, 3Q, Max
		IntSummaryStatistics intStat = this.results.stream().mapToInt(field::apply).summaryStatistics();
		stats[0] = intStat.getMin();
		stats[6] = intStat.getMax();
		stats[2] = intStat.getAverage();
		int count = (int) intStat.getCount();
		int[] sortedValues = this.results.stream().mapToInt(field::apply).toArray();
		Arrays.sort(sortedValues);
		stats[3] = Math.sqrt(Arrays.stream(sortedValues).mapToDouble(x -> (double) x).reduce(0, (acc, x) -> acc + (x - stats[2]) * (x - stats[2]) / count));
		stats[4] = (count % 2 == 0) ? (sortedValues[count/2 - 1] + sortedValues[count/2])/2. : sortedValues[count/2];
		stats[1] = sortedValues[(count - 1)/4];
		stats[5] = sortedValues[(3 * (count - 1))/4];
		return stats;
	}
	
	public double[] minMaxMeanMedianQuartilesLong(Function<RI, Long> field) {
		if (this.results.isEmpty()) return new double[7];
		double[] stats = new double[7];
		LongSummaryStatistics intStat = this.results.stream().mapToLong(field::apply).summaryStatistics();
		stats[0] = intStat.getMin();
		stats[6] = intStat.getMax();
		stats[2] = intStat.getAverage();
		int count = (int) intStat.getCount();
		long[] sortedValues = this.results.stream().mapToLong(field::apply).toArray();
		Arrays.sort(sortedValues);
		stats[3] = Math.sqrt(Arrays.stream(sortedValues).mapToDouble(x -> (double) x).reduce(0, (acc, x) -> acc + (x - stats[2]) * (x - stats[2]) / count));
		stats[4] = (count % 2 == 0) ? (sortedValues[count/2 - 1] + sortedValues[count/2])/2. : sortedValues[count/2];
		stats[1] = sortedValues[(count - 1)/4];
		stats[5] = sortedValues[(3 * (count - 1))/4];
		return stats;
	}
	
	public double[] minMaxMeanMedianQuartilesFloat(Function<RI, Float> field) {
		return minMaxMeanMedianQuartilesDouble(r -> (double) field.apply(r));
	}
	
	public double[] minMaxMeanMedianQuartilesDouble(Function<RI, Double> field) {
		if (this.results.isEmpty()) return new double[7];
		double[] stats = new double[7];
		DoubleSummaryStatistics intStat = this.results.stream().mapToDouble(field::apply).summaryStatistics();
		stats[0] = intStat.getMin();
		stats[6] = intStat.getMax();
		stats[2] = intStat.getAverage();
		int count = (int) intStat.getCount();
		double[] sortedValues = this.results.stream().mapToDouble(field::apply).toArray();
		Arrays.sort(sortedValues);
		stats[3] = Math.sqrt(Arrays.stream(sortedValues).reduce(0, (acc, x) -> acc + (x - stats[2]) * (x - stats[2]) / count));
		stats[4] = (count % 2 == 0) ? (sortedValues[count/2 - 1] + sortedValues[count/2])/2. : sortedValues[count/2];
		stats[1] = sortedValues[(count - 1)/4];
		stats[5] = sortedValues[(3 * (count - 1))/4];
		return stats;
	}
	
	public List<RI> getResults() {
		return results;
	}

	public void setResults(List<RI> results) {
		this.results = results;
	}

	public String getNameResults() {
		return nameResults;
	}
	
	public void setNameResults(String name) {
		this.nameResults = name;
	}

    public IFuncCreateResultsList<RI, R> getFuncCreateResultsList() {
        return funcCreateResultsList;
    }

    public IFuncCreateResults<R> getFuncCreateResults() {
        return funcCreateResults;
    }

    @Override
	public String toString() {
		return this.getNameResults() + " - Count : " + this.count();
	}
}
