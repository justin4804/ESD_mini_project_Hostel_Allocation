package com.esd.hostel.controller;

import com.esd.hostel.dto.*;
import com.esd.hostel.service.HostelRoomService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Thin layer: bind + validate input, delegate to the service, return DTOs. No business logic here. */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class HostelRoomController {

    private final HostelRoomService service;

    // ---------------- ADMIN (Estate) ----------------

    @GetMapping("/rooms")
    public PagedResponse<RoomResponse> listRooms(
            @RequestParam(required = false) AvailabilityStatus availability,
            @RequestParam(required = false) Integer floor,
            @RequestParam(required = false) String hostelName,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return service.listRooms(new RoomFilterRequest(availability, floor, hostelName, search, page, size));
    }

    @PostMapping("/rooms/allocate")
    public RoomResponse allocate(@Valid @RequestBody AllocateRoomRequest request) {
        return service.allocate(request);
    }

    @PutMapping("/rooms/modify")
    public RoomResponse modify(@Valid @RequestBody ModifyAllocationRequest request) {
        return service.modify(request);
    }

    @DeleteMapping("/rooms/{roomId}/allocation")
    public RoomResponse deallocate(@PathVariable Long roomId) {
        return service.deallocate(roomId);
    }

    @GetMapping("/rooms/hostels")
    public List<String> hostelNames() {
        return service.getHostelNames();
    }

    @GetMapping("/rooms/floors")
    public List<Integer> floors() {
        return service.getFloors();
    }

    @GetMapping("/students/unallocated")
    public List<StudentOptionResponse> unallocatedStudents(@RequestParam(required = false) String search) {
        return service.getUnallocatedStudents(search);
    }

    // ---------------- NORMAL USER (student) ----------------

    @GetMapping("/rooms/my-room")
    public RoomResponse myRoom(@AuthenticationPrincipal OidcUser user) {
        return service.getMyRoom(user.getEmail());
    }
}
