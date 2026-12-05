package com.esd.hostel.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/** Base class for every "expected" business error. The handler turns it into a JSON response. */
@Getter
public abstract class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final String errorCode;

    protected ApiException(HttpStatus status, String errorCode, String message) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
    }
}
