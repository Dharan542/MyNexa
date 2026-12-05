package com.mynexa.common.error;

/**
 * Thrown for invalid input that bean validation cannot express (e.g. from &gt; to). Mapped to HTTP 400.
 */
public class BadRequestException extends RuntimeException {

	public BadRequestException(String message) {
		super(message);
	}
}
