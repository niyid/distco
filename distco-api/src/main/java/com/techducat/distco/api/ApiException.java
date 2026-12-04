package com.techducat.distco.api;

public class ApiException extends RuntimeException {
	private static final long serialVersionUID = 1L;
	public final int status;

	public ApiException(int status, String message) {
		super(message);
		this.status = status;
	}

	public static ApiException badRequest(String m) {
		return new ApiException(400, m);
	}

	public static ApiException notFound(String m) {
		return new ApiException(404, m);
	}
}
