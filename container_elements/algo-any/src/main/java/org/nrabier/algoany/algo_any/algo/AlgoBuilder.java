package org.nrabier.algoany.algo_any.algo;

import org.nrabier.algoany.algo_any.config.*;

public class AlgoBuilder {

    public static Algo<?, ?, ?, ?> buildAlgo(ConfigAlgo configAlgo) {
        if (configAlgo == null) throw new IllegalArgumentException("No informations found for the algo ! Verify having the field \"configAlgo\" defined in the configuration file.");
        ConfigForAlgo configForAlgo = configAlgo.getClass().getAnnotation(ConfigForAlgo.class);
        if (configForAlgo == null) throw new IllegalArgumentException("Class " + configAlgo.getClass().getSimpleName() + " needs the annotation ConfigForAlgo(algo) to be used as a configuration for the algorithm to use.");
        @SuppressWarnings("unchecked")
        Class<? extends Algo<?, ?, ?, ?>> classAlgo = (Class<? extends Algo<?, ?,?,?>>) configForAlgo.value();
        try {
            return classAlgo.getDeclaredConstructor(configAlgo.getClass()).newInstance(configAlgo);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
