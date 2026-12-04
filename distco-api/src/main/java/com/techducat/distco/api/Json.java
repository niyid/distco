package com.techducat.distco.api;

import java.io.IOException;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

final class Json {
	static final ObjectMapper MAPPER = new ObjectMapper();

	private Json() {
	}

	static Map<String, Object> readMap(InputStream in) {
		try {
			Map<String, Object> m = MAPPER.readValue(in, new TypeReference<LinkedHashMap<String, Object>>() {
			});
			return m == null ? new LinkedHashMap<String, Object>() : m;
		} catch (IOException e) {
			throw ApiException.badRequest("Request body is not valid JSON.");
		}
	}

	static byte[] write(Object o) throws IOException {
		return MAPPER.writeValueAsBytes(o);
	}
}
