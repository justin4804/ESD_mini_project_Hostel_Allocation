package com.esd.hostel.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Modify an existing allocation. Provide EXACTLY ONE of:
 *  - newStudentId : replace the current occupant of roomId with this student
 *  - targetRoomId : move the current occupant of roomId into this (free) room
 */
public record ModifyAllocationRequest(
        @NotNull(message = "roomId is required") Long roomId,
        Long newStudentId,
        Long targetRoomId
) {}
