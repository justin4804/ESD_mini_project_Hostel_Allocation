package com.esd.hostel.exception;

import org.springframework.http.HttpStatus;

public class NoRoomAllocatedException extends ApiException {
    public NoRoomAllocatedException() {
        super(HttpStatus.NOT_FOUND, "NO_ROOM_ALLOCATED", "You have not been allocated a room yet.");
    }
}
