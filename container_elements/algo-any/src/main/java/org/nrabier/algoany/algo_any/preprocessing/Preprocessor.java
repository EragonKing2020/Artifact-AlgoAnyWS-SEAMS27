package org.nrabier.algoany.algo_any.preprocessing;

import org.nrabier.algoany.algo_any.data.Data;
import org.nrabier.algoany.algo_any.results.result_solution.ResultSolution;

import java.util.ArrayList;
import java.util.List;

public abstract class Preprocessor<D1 extends Data, D2 extends Data, WS1 extends ResultSolution, WS2 extends ResultSolution, S1 extends ResultSolution, S2 extends ResultSolution, P extends Preprocessor<?, D1, ?, WS1, S2, ?, ?>> {
    protected P preprocessorBefore;
    private D1 dataBefore;
    private WS1 warmStartBefore;
    protected float timePreprocessThisData;
    protected float timePreprocessThisWarmStart;
    protected List<Float> timePostprocessThisResultSolution = new ArrayList<>();

    public Preprocessor(D1 data, WS1 warmStart) {
        this.dataBefore = data;
        this.warmStartBefore = warmStart;
    }

    public Preprocessor(P preprocessorBefore) {
        this.preprocessorBefore = preprocessorBefore;
    }

    public D2 preprocessData() {
        D1 dBefore = getDataBefore();
        long startTime = System.currentTimeMillis();
        D2 d2 = preprocessThisData(dBefore);
        long stopTime = System.currentTimeMillis();
        this.timePreprocessThisData = (float) ((stopTime - startTime)/1000.);
        return d2;
    }

    protected abstract D2 preprocessThisData(D1 data);

    public WS2 preprocessWarmStart()  {
        WS1 wSBefore = getWarmStartBefore();
        long startTime = System.currentTimeMillis();
        WS2 ws2 = preprocessWarmStartTestNull(wSBefore);
        long stopTime = System.currentTimeMillis();
        this.timePreprocessThisWarmStart = (float) ((stopTime - startTime)/1000.);
        return ws2;
    }

    protected WS2 preprocessWarmStartTestNull(WS1 warmStart) {
        if (warmStart == null) {
            //System.out.println("Skip Preprocess WarmStart (warmStart == null)");
            return null;
        }
        return preprocessThisWarmStart(warmStart);
    }

    protected abstract WS2 preprocessThisWarmStart(WS1 warmStart);

    public <S extends ResultSolution> S postprocessResultSolution(S1 resultSolution) {
        long startTime = System.currentTimeMillis();
        S2 s2 = postprocessThisResultSolution(resultSolution);
        long stopTime = System.currentTimeMillis();
        this.timePostprocessThisResultSolution.add((float) ((stopTime - startTime)/1000.));
        if (preprocessorBefore == null) return (S) s2;
        return preprocessorBefore.postprocessResultSolution(s2);
    }

    protected abstract S2 postprocessThisResultSolution(S1 resultSolution);

    public P getPreprocessorBefore() {
        return preprocessorBefore;
    }

    public float getTimePreprocessThisData() {
        return timePreprocessThisData;
    }

    public float getTimePreprocessData() {
        return getTimePreprocessThisData() + (preprocessorBefore == null ? 0 : preprocessorBefore.getTimePreprocessData());
    }

    public float getTimePreprocessThisWarmStart() {
        return timePreprocessThisWarmStart;
    }

    public float getTimePreprocessWarmStart() {
        return getTimePreprocessThisWarmStart() + (preprocessorBefore == null ? 0 : preprocessorBefore.getTimePreprocessWarmStart());
    }

    public List<Float> getTimePostprocessThisResultSolution() {
        return timePostprocessThisResultSolution;
    }

    public List<Float> getTimePostprocessResultSolution() {
        if (preprocessorBefore == null) return new ArrayList<>(getTimePostprocessThisResultSolution());
        List<Float> timeBefore = preprocessorBefore.getTimePostprocessResultSolution();
        for (int i = 0; i < timeBefore.size(); i ++) {
            timeBefore.set(i, timeBefore.get(i) + getTimePostprocessThisResultSolution().get(i));
        }
        return timeBefore;
    }

    public List<Class<? extends Preprocessor<?, ?, ?, ?, ?, ?, ?>>> getType() {
        List<Class<? extends Preprocessor<?, ?, ?, ?, ?, ?, ?>>> preprocessorType = preprocessorBefore == null ? new ArrayList<>(): preprocessorBefore.getType();
        preprocessorType.add((Class<? extends Preprocessor<?, ?, ?, ?, ?, ?, ?>>) this.getClass());
        return preprocessorType;
    }

    public D1 getDataBefore() {
        if (dataBefore == null && preprocessorBefore != null) dataBefore = preprocessorBefore.preprocessData();
        return dataBefore;
    }

    public WS1 getWarmStartBefore() {
        if (warmStartBefore == null && preprocessorBefore != null) warmStartBefore = preprocessorBefore.preprocessWarmStart();
        return warmStartBefore;
    }
}