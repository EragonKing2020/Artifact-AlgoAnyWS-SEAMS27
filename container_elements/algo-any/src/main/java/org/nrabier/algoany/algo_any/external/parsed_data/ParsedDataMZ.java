package org.nrabier.algoany.algo_any.external.parsed_data;

import org.nrabier.algoany.algo_any.data.Data;

public class ParsedDataMZ<D extends Data> extends ParsedData<D>{
    private String status = null;
    private float flatzincTime;

    public ParsedDataMZ() {
        super();
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public float getFlatzincTime() {
        return flatzincTime;
    }

    public void setFlatzincTime(float flatzincTime) {
        this.flatzincTime = flatzincTime;
    }
}
