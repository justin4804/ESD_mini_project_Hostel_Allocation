package com.esd.hostel.exception;

import org.springframework.http.HttpStatus;

public class RoomNotOccupiedException extends ApiException {
    public RoomNotOccupiedException(Long roomId) {
        super(HttpStatus.CONFLICT, "ROOM_NOT_OCCUPIED",
                "Room " + roomId + " has no occupant, so there is nothing to modify or deallocate.");
    }
}
