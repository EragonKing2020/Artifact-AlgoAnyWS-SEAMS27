package org.nrabier.algoany.algo_any.results;

import com.fasterxml.jackson.annotation.JsonTypeInfo;

import java.util.List;

public abstract class SourceIntermediate<R, S extends Source<? extends R2>, R2> extends Source<R>{
    @JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.WRAPPER_OBJECT)
    S sourceUnder;

    protected SourceIntermediate() {super();}

    public SourceIntermediate(S sourceUnder) {
        this();
        this.sourceUnder = sourceUnder;
    }

    public List<R> read() {
        return sourceUnder.read().stream().map(this::transform).toList();
    }

    public abstract R transform(R2 valUnder);

    public S getSourceUnder() {
        return sourceUnder;
    }

    public void setSourceUnder(S sourceUnder) {
        this.sourceUnder = sourceUnder;
    }
}
