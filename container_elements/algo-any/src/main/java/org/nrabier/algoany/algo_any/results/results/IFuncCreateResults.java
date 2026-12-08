package org.nrabier.algoany.algo_any.results.results;

import java.util.function.Function;

/**
 * Functional Interface to create a Results object (or a child of Results), using two String, nameResult and limitTime.
 * @author Nathan RABIER
 *
 * @param <R> The type to create, must extend Results.
 */
@FunctionalInterface
public interface IFuncCreateResults<R extends AResults<R, ?>> extends Function<String, R> {

	public R apply(String nameResults);

}
