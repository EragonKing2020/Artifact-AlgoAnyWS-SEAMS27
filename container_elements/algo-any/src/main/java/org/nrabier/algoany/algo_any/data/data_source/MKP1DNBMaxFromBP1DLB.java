package org.nrabier.algoany.algo_any.data.data_source;

import org.nrabier.algoany.algo_any.data.BPLB;
import org.nrabier.algoany.algo_any.data.DataBinPacking1D;

import java.util.function.Function;

public class MKP1DNBMaxFromBP1DLB extends MKP1DNBMaxFromBP1D {
    float factor;

    public MKP1DNBMaxFromBP1DLB() {
        super();
    }

    public MKP1DNBMaxFromBP1DLB(float factor) {
        super();
        this.factor = factor;
    }

    @Override
    public Function<DataBinPacking1D, Integer> getFuncNBMax(){
        return data -> (int) (BPLB.getLBMax(data) * factor);
    }

    public float getFactor() {
        return factor;
    }

    public void setFactor(float factor) {
        this.factor = factor;
    }
}
