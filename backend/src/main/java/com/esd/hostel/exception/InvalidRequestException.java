package com.esd.hostel.exception;

import org.springframework.http.HttpStatus;

/** For bad filter values, same-room moves, etc. */
public class InvalidRequestException extends ApiException {
    public InvalidRequestException(String message) {
        super(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", message);
    }
}
