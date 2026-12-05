package com.esd.hostel.dto;

import jakarta.validation.constraints.NotNull;

public record AllocateRoomRequest(
        @NotNull(message = "roomId is required") Long roomId,
        @NotNull(message = "studentId is required") Long studentId
) {}
