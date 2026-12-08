package org.nrabier.algoany.algo_any.config;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.nrabier.algoany.algo_any.algo.AlgoCP;
import org.nrabier.algoany.algo_any.algo.AlgoGurobi;
import org.nrabier.algoany.algo_any.cp.constraint.ConstraintTest;
import org.nrabier.algoany.algo_any.cp.model.ModelTest;
import org.nrabier.algoany.algo_any.cp.resolution.Resolution;
import org.nrabier.algoany.algo_any.cp.strategy.Strategy;
import org.nrabier.algoany.algo_any.gurobi.ModelGurobi;
import org.nrabier.algoany.algo_any.utils.Utils;

import java.util.*;

@ConfigForAlgo(AlgoGurobi.class)
public class ConfigAlgoGurobi extends ConfigAlgo {
    @SuppressWarnings("rawtypes")
    private static final Class<ModelGurobi> modelSuperType = ModelGurobi.class;
    @SuppressWarnings("rawtypes")
    private static final Map<String, Class<? extends ModelGurobi>> modelStrToCls;

    static {
        modelStrToCls = new HashMap<String, Class<? extends ModelGurobi>>();
        Utils.initStrToCls(modelSuperType, modelStrToCls);
    }


    private String modelTypeString;



    public ConfigAlgoGurobi() {
        super();
    }

    public ConfigAlgoGurobi(String modelTypeString) {
        this();
        this.modelTypeString = modelTypeString;
    }


    @SuppressWarnings("unchecked")
    @JsonIgnore
    public Class<? extends ModelGurobi<?, ?>> modelType() {
        return (Class<? extends ModelGurobi<?, ?>>) Utils.getClassOf(modelStrToCls, modelTypeString, Utils.msgErrorClass(modelStrToCls, modelTypeString, "model", "models"));
    }

    @SuppressWarnings("rawtypes")
    public void setModelType(Class<? extends ModelGurobi> modelType) {
        this.modelTypeString = modelType.getSimpleName();
    }

    public String getModelTypeString() {
        return modelTypeString;
    }

    public void setModelTypeString(String modelTypeString) {
        this.modelTypeString = modelTypeString;
    }
}
