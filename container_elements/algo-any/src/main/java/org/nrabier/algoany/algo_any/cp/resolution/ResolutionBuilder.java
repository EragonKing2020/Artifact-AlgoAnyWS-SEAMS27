package org.nrabier.algoany.algo_any.cp.resolution;

public class ResolutionBuilder {
	
	@SuppressWarnings("rawtypes")
	public static Resolution<?> buildResolution(Class<? extends Resolution<?>> resolutionType) {
		try {
			if (resolutionType == null) return new ResolutionDefault();
			return resolutionType.getDeclaredConstructor().newInstance();
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}
}
