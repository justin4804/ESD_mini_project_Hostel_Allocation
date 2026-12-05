package com.esd.hostel.exception;

import org.springframework.http.HttpStatus;

public class RoomNotFoundException extends ApiException {
    public RoomNotFoundException(Long roomId) {
        super(HttpStatus.NOT_FOUND, "ROOM_NOT_FOUND", "Room with id " + roomId + " was not found.");
    }
}
