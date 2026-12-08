package org.nrabier.algoany.algo_any.limit_time;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import org.nrabier.algoany.algo_any.data.Data;
import org.nrabier.algoany.algo_any.utils.JsonIncludeSubTypes;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.WRAPPER_OBJECT)
@JsonIncludeSubTypes
public interface LimitTime {
    public static String[] suffixChoco = new String[]{"s", "m", "h", "d"};
    public static int[] ratioChoco = new int[]{60,60,24};

    public static String convertToChoco(int secondes){
        String limitTime = "";
        int iSuffix = 0;
        int remainingTime = secondes;
        while (remainingTime > 0 && iSuffix < suffixChoco.length - 1) {
            limitTime = " " + remainingTime % ratioChoco[iSuffix] + suffixChoco[iSuffix] + limitTime;
            remainingTime /= ratioChoco[iSuffix];
            iSuffix++;
        }
        if (remainingTime > 0) {
            limitTime = remainingTime + suffixChoco[iSuffix] + limitTime;
        }
        return limitTime;
    }

    @JsonIgnore
    public String getLimitTimeChoco(Data data);

    @JsonIgnore
    public int getLimitTimeSeconds(Data data);
}
