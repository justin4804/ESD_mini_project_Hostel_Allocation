package com.esd.hostel.dto;

/** occupant is null when the room is AVAILABLE. */
public record RoomResponse(
        Long id,
        String hostelName,
        Integer floor,
        String roomNumber,
        AvailabilityStatus status,
        OccupantResponse occupant
) {}
