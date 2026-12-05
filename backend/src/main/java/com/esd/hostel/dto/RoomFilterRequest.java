package com.esd.hostel.dto;

/** All fields optional. Defaults: availability=ALL, page=0, size=10. */
public record RoomFilterRequest(
        AvailabilityStatus availability,
        Integer floor,
        String hostelName,
        String search,
        Integer page,
        Integer size
) {}
