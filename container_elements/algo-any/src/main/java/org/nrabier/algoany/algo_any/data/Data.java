package org.nrabier.algoany.algo_any.data;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import org.nrabier.algoany.algo_any.data.data_source.DataSource;
import org.nrabier.algoany.algo_any.utils.JsonIncludeSubTypes;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.WRAPPER_OBJECT)
@JsonIncludeSubTypes
public abstract class Data implements Cloneable {
	
	private final String fileName;
	private final String name;
	@JsonIgnore
	private final DataSource source;
	
	public Data(String name, String fileName, DataSource source) {
		this.name = name;
		this.fileName = fileName;
		this.source = source;
	}
	
	public String getName() {
		return this.name;
	}
	
	public String getFileName() {
		return this.fileName;
	}

	public DataSource getSource() {return this.source;}
}
