package org.nrabier.algoany.algo_any.results.results;

import org.nrabier.algoany.algo_any.results.Source;
import org.nrabier.algoany.algo_any.results.SourceIntermediate;

public class ResultsSourceCutTimeConstant<R extends AResults<R, ?>> extends SourceIntermediate<R, Source<? extends R>, R> {
    int timeCutSecond;

    protected ResultsSourceCutTimeConstant() {super();}

    public ResultsSourceCutTimeConstant(Source<? extends R> resultsSourceUnder, int timeCutSecond) {
        super(resultsSourceUnder);
        this.timeCutSecond = timeCutSecond;
    }

    @Override
    public R transform(R res) {
        return res.cutTime(ria -> timeCutSecond, "-cutTime_" + timeCutSecond + "s");
    }

    public int getTimeCutSecond() {
        return timeCutSecond;
    }

    public void setTimeCutSecond(int timeCutSecond) {
        this.timeCutSecond = timeCutSecond;
    }
}
