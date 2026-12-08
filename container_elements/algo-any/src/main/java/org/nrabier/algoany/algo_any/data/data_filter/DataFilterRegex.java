package org.nrabier.algoany.algo_any.data.data_filter;

import java.io.FileFilter;
import java.util.regex.Pattern;

public class DataFilterRegex extends DataFilter {
    private String regex;

    public DataFilterRegex() {
    }

    public DataFilterRegex(String regex) {
        this.regex = regex;
    }

    @Override
    public FileFilter getFileFilter() {
        if (regex == null || regex.isEmpty()) return f -> true;
        Pattern pattern = Pattern.compile(regex);
        return (f -> pattern.matcher(f.getName()).matches());
    }

    public String getRegex() {
        return regex;
    }

    public void setRegex(String regex) {
        this.regex = regex;
    }
}
