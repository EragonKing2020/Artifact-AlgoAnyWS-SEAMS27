package org.nrabier.algoany.algo_any.results;

import org.nrabier.algoany.algo_any.utils.JsonIncludeSubTypes;

import java.util.List;

public class SourceSelector<R> extends SourceIntermediate<R, Source<? extends R>, R>{
    int selectedElem;

    public SourceSelector(Source<? extends R> sourceUnder, int selectedElem) {
        super(sourceUnder);
        this.selectedElem = selectedElem;
    }

    @Override
    public List<R> read() {
        return super.read().subList(selectedElem, selectedElem + 1);
    }

    @Override
    public R transform(R valUnder) {
        return null;
    }

    public int getSelectedElem() {
        return selectedElem;
    }

    public void setSelectedElem(int selectedElem) {
        this.selectedElem = selectedElem;
    }
}
