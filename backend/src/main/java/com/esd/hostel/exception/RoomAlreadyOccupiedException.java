package com.esd.hostel.exception;

import org.springframework.http.HttpStatus;

public class RoomAlreadyOccupiedException extends ApiException {
    public RoomAlreadyOccupiedException(String hostelName, String roomNumber) {
        super(HttpStatus.CONFLICT, "ROOM_ALREADY_OCCUPIED",
                "Room " + roomNumber + " in " + hostelName + " is already occupied.");
    }
}
