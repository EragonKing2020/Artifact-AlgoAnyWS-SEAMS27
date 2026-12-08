package org.nrabier.algoany.algo_any.config;

import org.nrabier.algoany.algo_any.algo.Algo;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface ConfigForAlgo {
    @SuppressWarnings("rawtypes")
    public Class<? extends Algo> value();
}
