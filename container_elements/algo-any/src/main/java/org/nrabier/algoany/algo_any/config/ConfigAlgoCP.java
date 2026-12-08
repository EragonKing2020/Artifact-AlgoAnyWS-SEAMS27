package org.nrabier.algoany.algo_any.config;

import org.nrabier.algoany.algo_any.algo.AlgoCP;
import org.nrabier.algoany.algo_any.cp.constraint.ConstraintTest;
import org.nrabier.algoany.algo_any.cp.model.ModelTest;
import org.nrabier.algoany.algo_any.cp.resolution.Resolution;
import org.nrabier.algoany.algo_any.cp.strategy.Strategy;
import org.nrabier.algoany.algo_any.utils.Utils;

import java.util.*;

@ConfigForAlgo(AlgoCP.class)
public class ConfigAlgoCP extends ConfigAlgo {
    @SuppressWarnings("rawtypes")
    private static final Class<ModelTest> modelSuperType = ModelTest.class;
    @SuppressWarnings("rawtypes")
    private static final Map<String, Class<? extends ModelTest>> modelStrToCls;
    @SuppressWarnings("rawtypes")
    private static final Class<ConstraintTest> constraintSuperType = ConstraintTest.class;
    @SuppressWarnings("rawtypes")
    private static final Map<String, Class<? extends ConstraintTest>> constraintStrToCls;
    @SuppressWarnings("rawtypes")
    private static final Class<Strategy> strategySuperType = Strategy.class;
    @SuppressWarnings("rawtypes")
    private static final Map<String, Class<? extends Strategy>> strategyStrToCls;
    @SuppressWarnings("rawtypes")
    private static final Class<Resolution> resolutionSuperType = Resolution.class;
    @SuppressWarnings("rawtypes")
    private static final Map<String, Class<? extends Resolution>> resolutionStrToCls;


    static  {
        modelStrToCls = new HashMap<String, Class<? extends ModelTest>>();
        Utils.initStrToCls(modelSuperType, modelStrToCls);

        constraintStrToCls = new HashMap<String, Class<? extends ConstraintTest>>();
        Utils.initStrToCls(constraintSuperType, constraintStrToCls);

        strategyStrToCls = new HashMap<String, Class<? extends Strategy>>();
        Utils.initStrToCls(strategySuperType, strategyStrToCls);

        resolutionStrToCls = new HashMap<String, Class<? extends Resolution>>();
        Utils.initStrToCls(resolutionSuperType, resolutionStrToCls);
    }


    private String modelTypeString;
    private String[] constraintTypeString;
    private String[] strategyTypeString;
    private String resolutionTypeString;



    public ConfigAlgoCP() {
        super();
    }

    public ConfigAlgoCP(String resolutionTypeString, String[] strategyTypeString, String[] constraintTypeString, String modelTypeString) {
        this();
        this.resolutionTypeString = resolutionTypeString;
        this.strategyTypeString = strategyTypeString;
        this.constraintTypeString = constraintTypeString;
        this.modelTypeString = modelTypeString;
    }


    @SuppressWarnings("unchecked")
    public Class<? extends ModelTest<?>> modelType() {
        return (Class<? extends ModelTest<?>>) Utils.getClassOf(modelStrToCls, modelTypeString, Utils.msgErrorClass(modelStrToCls, modelTypeString, "model", "models"));
    }

    @SuppressWarnings("rawtypes")
    public void setModelType(Class<? extends ModelTest> modelType) {
        this.modelTypeString = modelType.getSimpleName();
    }

    public String getModelTypeString() {
        return modelTypeString;
    }

    public void setModelTypeString(String modelTypeString) {
        this.modelTypeString = modelTypeString;
    }


    @SuppressWarnings("unchecked")
    public List<Class<? extends ConstraintTest<?>>> constraintType() {
        List<Class<? extends ConstraintTest<?>>> list = new ArrayList<Class<? extends ConstraintTest<?>>>();
        if (constraintTypeString == null) return null;
        for (String cons : constraintTypeString)
            list.add((Class<? extends ConstraintTest<?>>) Utils.getClassOf(constraintStrToCls, cons, Utils.msgErrorClass(constraintStrToCls, cons, "constraint", "constraints")));
        return list;
    }

    @SuppressWarnings("rawtypes")
    public void setConstraintType(Class<? extends ConstraintTest>[] constraintType) {
        this.constraintTypeString = Arrays.stream(constraintType).map(Class::getSimpleName).toArray(String[]::new);
    }

    public String[] getConstraintTypeString() {
        return constraintTypeString;
    }

    public void setConstraintTypeString(String[] constraintTypeString) {
        this.constraintTypeString = constraintTypeString;
    }


    @SuppressWarnings("unchecked")
    public List<Class<? extends Strategy<?, ?>>> strategyType() {
        List<Class<? extends Strategy<?, ?>>> list = new ArrayList<Class<? extends Strategy<?, ?>>>();
        if (strategyTypeString == null) return null;
        for (String strat : strategyTypeString) {
            list.add((Class<? extends Strategy<?, ?>>) Utils.getClassOf(strategyStrToCls, strat, Utils.msgErrorClass(strategyStrToCls, strat, "strategy", "strategies")));
        }
        return list;
    }

    @SuppressWarnings("rawtypes")
    public void setStrategyType(Class<? extends Strategy>[] strategyType) {
        this.strategyTypeString = Arrays.stream(strategyType).map(Class::getSimpleName).toArray(String[]::new);
    }

    public String[] getStrategyTypeString() {
        return strategyTypeString;
    }

    public void setStrategyTypeString(String[] strategyTypeString) {
        this.strategyTypeString = strategyTypeString;
    }


    @SuppressWarnings("unchecked")
    public Class<? extends Resolution<?>> resolutionType() {
        return (Class<? extends Resolution<?>>) Utils.getClassOf(resolutionStrToCls, resolutionTypeString, Utils.msgErrorClass(resolutionStrToCls, resolutionTypeString, "resolution", "resolutions"));
    }

    @SuppressWarnings("rawtypes")
    public void setResolutionType(Class<? extends Resolution> resolutionType) {
        this.resolutionTypeString = resolutionType.getSimpleName();
    }

    public String getResolutionTypeString() {
        return resolutionTypeString;
    }

    public void setResolutionTypeString(String resolutionTypeString) {
        this.resolutionTypeString = resolutionTypeString;
    }
}
