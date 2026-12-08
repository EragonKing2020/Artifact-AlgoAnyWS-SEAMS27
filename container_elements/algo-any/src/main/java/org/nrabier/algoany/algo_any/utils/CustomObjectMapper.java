package org.nrabier.algoany.algo_any.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.NamedType;
import org.reflections.Reflections;

import java.util.Set;

class CustomObjectMapper extends ObjectMapper {

	public CustomObjectMapper() {
        super();
        Reflections reflections = new Reflections("org.nrabier.algoany.algo_any");
        Set<Class<?>> classes = reflections.getTypesAnnotatedWith(JsonIncludeSubTypes.class);
        classes.forEach(c -> reflections.getSubTypesOf((Class<?>) c)
                    .forEach(sc -> this.registerSubtypes(new NamedType(sc, sc.getSimpleName()))));

        //ConfigTestAlgo, DataFilter, LimitTime, Results, ResultInstanceAlgo, ResultSolution, DataSource
    }
}
